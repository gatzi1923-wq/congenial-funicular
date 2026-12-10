package com.nutrilearn.app

import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.dao.ScannedProductDao
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.entity.ScannedProductEntity
import com.nutrilearn.app.data.remote.gemini.GeminiMicroEstimator
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsApi
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsProductDto
import com.nutrilearn.app.data.remote.openfoodfacts.OpenFoodFactsResponseDto
import com.nutrilearn.app.data.repository.BarcodeRepositoryImpl
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.BarcodeLookupResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealEditAndBarcodeCatalogTest {

    @Test
    fun `rescaleMealEntry scales macros and micronutrients proportionally and updates slot and name`() {
        val original = MealLogEntry(
            id = 42L,
            epochDay = 20100L,
            loggedAtMillis = 1796740000000L,
            mealSlot = MealSlot.LUNCH,
            foodName = "Atlantic Salmon (Baked)",
            gramsOrMl = 150.0,
            unit = "g",
            nutrients = NutrientProfile(
                kcal = 312.0,
                proteinG = 33.0,
                carbsG = 0.0,
                fatG = 19.5,
                fiberG = 0.0,
                micronutrients = mapOf(
                    NutrientType.VITAMIN_D to 18.0,
                    NutrientType.VITAMIN_B12 to 4.8,
                    NutrientType.SELENIUM to 60.0
                )
            )
        )

        val doubled = NutritionCalculator.rescaleMealEntry(
            entry = original,
            newGramsOrMl = 300.0,
            newMealSlot = MealSlot.DINNER,
            newFoodName = "Grilled Salmon Fillet"
        )

        assertEquals(42L, doubled.id)
        assertEquals(300.0, doubled.gramsOrMl, 0.001)
        assertEquals(MealSlot.DINNER, doubled.mealSlot)
        assertEquals("Grilled Salmon Fillet", doubled.foodName)
        assertEquals(624.0, doubled.nutrients.kcal, 0.01)
        assertEquals(66.0, doubled.nutrients.proteinG, 0.01)
        assertEquals(39.0, doubled.nutrients.fatG, 0.01)
        assertEquals(36.0, doubled.nutrients.amountOf(NutrientType.VITAMIN_D), 0.01)
        assertEquals(9.6, doubled.nutrients.amountOf(NutrientType.VITAMIN_B12), 0.01)
        assertEquals(120.0, doubled.nutrients.amountOf(NutrientType.SELENIUM), 0.01)

        val halved = NutritionCalculator.rescaleMealEntry(
            entry = original,
            newGramsOrMl = 75.0,
            newMealSlot = MealSlot.SNACK,
            newFoodName = "   "
        )
        assertEquals("Atlantic Salmon (Baked)", halved.foodName)
        assertEquals(MealSlot.SNACK, halved.mealSlot)
        assertEquals(156.0, halved.nutrients.kcal, 0.01)
        assertEquals(9.0, halved.nutrients.amountOf(NutrientType.VITAMIN_D), 0.01)

        val zeroed = NutritionCalculator.rescaleMealEntry(original, newGramsOrMl = 0.0)
        assertEquals(0.0, zeroed.nutrients.kcal, 0.001)
        assertEquals(0.0, zeroed.nutrients.amountOf(NutrientType.VITAMIN_D), 0.001)
    }

    @Test
    fun `barcode lookup auto-saves into searchable FoodDao, deduplicates repeat scans, and updates on base match`() = runBlocking {
        val fakeFoodDao = InMemoryFoodDao()
        val fakeScannedDao = InMemoryScannedProductDao()
        val fakeApi = object : OpenFoodFactsApi {
            override suspend fun getProduct(barcode: String, userAgent: String): OpenFoodFactsResponseDto {
                return OpenFoodFactsResponseDto(
                    code = barcode,
                    status = 1,
                    product = OpenFoodFactsProductDto(
                        productName = "Organic Oat Milk",
                        brands = "Alpro",
                        nutriments = buildJsonObject {
                            put("energy-kcal_100g", 46.0)
                            put("proteins_100g", 1.0)
                            put("carbohydrates_100g", 6.8)
                            put("fat_100g", 1.5)
                            put("fiber_100g", 0.8)
                            put("calcium_100g", 0.12) // 120 mg
                            put("vitamin-d_100g", 0.00000075) // 0.75 mcg
                            put("vitamin-b12_100g", 0.00000038) // 0.38 mcg
                        }
                    )
                )
            }
        }

        val repo = BarcodeRepositoryImpl(fakeApi, fakeScannedDao, fakeFoodDao)

        // 1. First scan hits API and automatically saves to FoodDao under "Scanned Products"
        val firstResult = repo.lookupBarcode("5411188112709")
        assertTrue(firstResult is BarcodeLookupResult.Found)
        val firstFood = (firstResult as BarcodeLookupResult.Found).food
        assertEquals("Scanned Products", firstFood.category)
        assertEquals(1, fakeFoodDao.count())
        assertTrue(firstFood.id > 0L)

        // 2. Second scan hits cache and does NOT create a duplicate in FoodDao
        val secondResult = repo.lookupBarcode("5411188112709")
        assertTrue(secondResult is BarcodeLookupResult.Found)
        val secondFood = (secondResult as BarcodeLookupResult.Found).food
        assertEquals(1, fakeFoodDao.count())
        assertEquals(firstFood.id, secondFood.id)

        // 3. Matching a base food enriches and updates the SAME FoodDao entry in-place
        val referenceFood = FoodItem(
            id = 999L,
            name = "Oat Milk (Fortified)",
            category = "Dairy & Alternatives",
            nutrientsPer100 = NutrientProfile(
                kcal = 46.0,
                micronutrients = mapOf(
                    NutrientType.CALCIUM to 120.0,
                    NutrientType.VITAMIN_B2 to 0.21,
                    NutrientType.POTASSIUM to 160.0
                )
            )
        )
        val enriched = repo.enrichBarcodeWithBaseFood(secondFood, referenceFood)
        assertEquals(1, fakeFoodDao.count())
        assertEquals(firstFood.id, enriched.id)
        val storedInCatalog = fakeFoodDao.getByBarcode("5411188112709")!!.toDomain()
        assertEquals(160.0, storedInCatalog.nutrientsPer100.amountOf(NutrientType.POTASSIUM), 0.01)
    }

    @Test
    fun `Scanned Products category is localized and searchable in German`() {
        assertEquals(
            "Gescannte Produkte",
            FoodGermanCatalog.localizeCategory("Scanned Products", AppLanguage.GERMAN)
        )
        assertEquals(
            "Scanned Products",
            FoodGermanCatalog.localizeCategory("Scanned Products", AppLanguage.ENGLISH)
        )
        val scannedItem = FoodItem(
            name = "Bio Haferdrink",
            brand = "Alpro",
            category = "Scanned Products",
            source = FoodSource.OPEN_FOOD_FACTS,
            nutrientsPer100 = NutrientProfile(kcal = 46.0)
        )
        assertTrue(FoodGermanCatalog.matchesQuery(scannedItem, "gescannte"))
        assertTrue(FoodGermanCatalog.matchesQuery(scannedItem, "alpro"))
    }

    @Test
    fun `stale cached coconut water with Minimal natural micronutrients is automatically upgraded on rescan`() = runBlocking {
        val fakeFoodDao = InMemoryFoodDao()
        val fakeScannedDao = InMemoryScannedProductDao()
        val staleCoconutWater = FoodItem(
            name = "Bio Kokoswasser 100%",
            brand = "dmBio",
            category = "Scanned Products",
            per100Unit = "ml",
            barcode = "4058172555111",
            source = FoodSource.OPEN_FOOD_FACTS,
            nutrientsPer100 = NutrientProfile(
                kcal = 19.0,
                proteinG = 0.0,
                carbsG = 4.2,
                fatG = 0.0,
                micronutrients = emptyMap(),
                micronutrientNote = "Minimal natural micronutrients"
            )
        )
        fakeScannedDao.upsert(ScannedProductEntity.fromFoodItem(staleCoconutWater))

        val offlineApi = object : OpenFoodFactsApi {
            override suspend fun getProduct(barcode: String, userAgent: String): OpenFoodFactsResponseDto {
                throw java.io.IOException("Offline")
            }
        }
        val repo = BarcodeRepositoryImpl(offlineApi, fakeScannedDao, fakeFoodDao)
        val result = repo.lookupBarcode("4058172555111")
        assertTrue(result is BarcodeLookupResult.Found)
        val upgraded = (result as BarcodeLookupResult.Found).food
        assertTrue(
            "Upgraded cached coconut water must gain Potassium (~250mg)",
            upgraded.nutrientsPer100.amountOf(NutrientType.POTASSIUM) >= 200.0
        )
        assertTrue(
            "Upgraded cached coconut water must gain Magnesium (~25mg)",
            upgraded.nutrientsPer100.amountOf(NutrientType.MAGNESIUM) >= 20.0
        )
        val syncedCatalog = fakeFoodDao.getByBarcode("4058172555111")!!.toDomain()
        assertTrue(syncedCatalog.nutrientsPer100.amountOf(NutrientType.POTASSIUM) >= 200.0)
    }

    @Test
    fun `stale cached Label-only sodium-only product upgrades on rescan and GeminiMicroEstimator parses schema cleanly`() = runBlocking {
        val fakeFoodDao = InMemoryFoodDao()
        val fakeScannedDao = InMemoryScannedProductDao()
        val stalePizza = FoodItem(
            name = "Steinofen Pizza Margherita",
            brand = "Dr. Oetker",
            category = "Scanned Products",
            per100Unit = "g",
            barcode = "4001724819000",
            source = FoodSource.OPEN_FOOD_FACTS,
            nutrientsPer100 = NutrientProfile(
                kcal = 245.0,
                proteinG = 10.5,
                carbsG = 28.0,
                fatG = 9.5,
                micronutrients = mapOf(NutrientType.SODIUM to 480.0),
                micronutrientNote = "Label only (1 micros) — tap Match Base Food"
            )
        )
        fakeScannedDao.upsert(ScannedProductEntity.fromFoodItem(stalePizza))

        val offlineApi = object : OpenFoodFactsApi {
            override suspend fun getProduct(barcode: String, userAgent: String): OpenFoodFactsResponseDto {
                throw java.io.IOException("Offline")
            }
        }
        val repo = BarcodeRepositoryImpl(offlineApi, fakeScannedDao, fakeFoodDao)
        val res = repo.lookupBarcode("4001724819000")
        assertTrue(res is BarcodeLookupResult.Found)
        val upgraded = (res as BarcodeLookupResult.Found).food
        assertEquals(480.0, upgraded.nutrientsPer100.amountOf(NutrientType.SODIUM), 0.1)
        assertTrue("Upgraded pizza must gain Calcium & Iron", upgraded.nutrientsPer100.amountOf(NutrientType.CALCIUM) >= 120.0)
        assertTrue(upgraded.nutrientsPer100.micronutrients.size >= 15)

        // Verify GeminiMicroEstimator prompt, schema, and parser
        val schemaText = GeminiVisionParser.wireJson.encodeToString(
            kotlinx.serialization.json.JsonObject.serializer(),
            GeminiMicroEstimator.microEstimateSchema
        )
        assertTrue(schemaText.contains("micronutrients_per_100"))
        assertTrue(!schemaText.contains("additionalProperties"))

        val parsed = GeminiMicroEstimator.parseEstimateJson(
            """{"micronutrients_per_100":{"potassium_mg":250.0,"magnesium_mg":25.0,"vitamin_c_mg":12.5}}"""
        )
        assertEquals(250.0, parsed[NutrientType.POTASSIUM] ?: 0.0, 0.01)
        assertEquals(25.0, parsed[NutrientType.MAGNESIUM] ?: 0.0, 0.01)
        assertEquals(12.5, parsed[NutrientType.VITAMIN_C] ?: 0.0, 0.01)
    }

    @Test
    fun `MealSlot forHour and forTimestamp classify all 24 hours and displayOrder is Breakfast Lunch Snack Dinner`() {
        for (h in 5..10) assertEquals("Hour $h -> BREAKFAST", MealSlot.BREAKFAST, MealSlot.forHour(h))
        for (h in 11..14) assertEquals("Hour $h -> LUNCH", MealSlot.LUNCH, MealSlot.forHour(h))
        for (h in 15..17) assertEquals("Hour $h -> SNACK", MealSlot.SNACK, MealSlot.forHour(h))
        for (h in 18..21) assertEquals("Hour $h -> DINNER", MealSlot.DINNER, MealSlot.forHour(h))
        for (h in listOf(22, 23, 0, 1, 2, 3, 4)) {
            assertEquals("Hour $h -> SNACK", MealSlot.SNACK, MealSlot.forHour(h))
        }

        val berlin = java.time.ZoneId.of("Europe/Berlin")
        val breakfastMillis = java.time.ZonedDateTime.of(2026, 12, 10, 8, 30, 0, 0, berlin).toInstant().toEpochMilli()
        val lunchMillis = java.time.ZonedDateTime.of(2026, 12, 10, 12, 45, 0, 0, berlin).toInstant().toEpochMilli()
        val snackMillis = java.time.ZonedDateTime.of(2026, 12, 10, 16, 15, 0, 0, berlin).toInstant().toEpochMilli()
        val dinnerMillis = java.time.ZonedDateTime.of(2026, 12, 10, 19, 30, 0, 0, berlin).toInstant().toEpochMilli()

        assertEquals(MealSlot.BREAKFAST, MealSlot.forTimestamp(breakfastMillis, berlin))
        assertEquals(MealSlot.LUNCH, MealSlot.forTimestamp(lunchMillis, berlin))
        assertEquals(MealSlot.SNACK, MealSlot.forTimestamp(snackMillis, berlin))
        assertEquals(MealSlot.DINNER, MealSlot.forTimestamp(dinnerMillis, berlin))

        assertEquals(
            listOf(MealSlot.BREAKFAST, MealSlot.LUNCH, MealSlot.SNACK, MealSlot.DINNER),
            MealSlot.displayOrder
        )
    }
}

private class InMemoryFoodDao : FoodDao {
    private var nextId = 1L
    private val items = MutableStateFlow<List<FoodItemEntity>>(emptyList())

    override fun observeAll(): Flow<List<FoodItemEntity>> = items

    override fun search(query: String): Flow<List<FoodItemEntity>> = items.map { list ->
        val q = query.lowercase()
        list.filter {
            it.name.lowercase().contains(q) ||
                (it.brand?.lowercase()?.contains(q) == true) ||
                it.category.lowercase().contains(q)
        }
    }

    override suspend fun getAllSnapshot(): List<FoodItemEntity> = items.value

    override suspend fun getById(id: Long): FoodItemEntity? = items.value.firstOrNull { it.id == id }

    override suspend fun getByBarcode(barcode: String): FoodItemEntity? =
        items.value.firstOrNull { it.barcode == barcode }

    override suspend fun count(): Int = items.value.size

    override suspend fun insert(entity: FoodItemEntity): Long {
        val assignedId = if (entity.id > 0L) entity.id else nextId++
        val saved = entity.copy(id = assignedId)
        val updated = items.value.filterNot { it.id == assignedId } + saved
        items.value = updated
        return assignedId
    }

    override suspend fun insertAll(entities: List<FoodItemEntity>) {
        entities.forEach { insert(it) }
    }
}

private class InMemoryScannedProductDao : ScannedProductDao {
    private val map = LinkedHashMap<String, ScannedProductEntity>()

    override suspend fun getByBarcode(barcode: String): ScannedProductEntity? = map[barcode]

    override suspend fun getAllSnapshot(): List<ScannedProductEntity> = map.values.toList()

    override suspend fun upsert(entity: ScannedProductEntity) {
        map[entity.barcode] = entity
    }
}
