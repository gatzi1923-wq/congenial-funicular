package com.nutrilearn.app.domain.calculator

import com.nutrilearn.app.domain.i18n.MealTemplatesDe
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.CompleteMealSuggestion
import com.nutrilearn.app.domain.model.DailyNutritionSummary
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.MealSuggestionResult
import com.nutrilearn.app.domain.model.NutrientGapCoverage
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientStatus
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.SuggestedMealIngredient
import kotlin.math.min
import kotlin.math.roundToInt

object MealSuggestionEngine {

    private const val STRICT_AVOIDED_RDA_CAP = 0.12
    private const val RELAXED_AVOIDED_RDA_CAP = 0.25

    private data class IngredientSpec(
        val foodName: String,
        val grams: Double,
        val optionalBooster: Boolean = false
    )

    private data class MealTemplate(
        val id: String,
        val title: String,
        val subtitle: String,
        val slot: MealSlot,
        val ingredients: List<IngredientSpec>,
        val synergyNote: String
    )

    private val curatedTemplates: List<MealTemplate> = listOf(
        MealTemplate(
            id = "salmon_sweet_potato_spinach",
            title = "Baked Salmon, Sweet Potato & Spinach Plate",
            subtitle = "Omega-3 rich fish with complex carbs & leafy greens",
            slot = MealSlot.DINNER,
            ingredients = listOf(
                IngredientSpec("Atlantic Salmon (Baked)", 150.0),
                IngredientSpec("Sweet Potato (Baked)", 160.0),
                IngredientSpec("Spinach (Raw)", 70.0),
                IngredientSpec("Extra Virgin Olive Oil", 10.0, optionalBooster = true)
            ),
            synergyNote = "Olive oil & salmon lipids unlock fat-soluble Vitamins A, D, E, and K."
        ),
        MealTemplate(
            id = "salmon_potato_broccoli_orange",
            title = "Baked Salmon, Boiled Potatoes & Broccoli Bowl",
            subtitle = "Vitamin D, B12, Potassium & Vitamin C powerhouse (low Vitamin A & low Sodium)",
            slot = MealSlot.DINNER,
            ingredients = listOf(
                IngredientSpec("Atlantic Salmon (Baked)", 140.0),
                IngredientSpec("Potatoes (Boiled with Skin)", 170.0),
                IngredientSpec("Broccoli (Steamed)", 130.0),
                IngredientSpec("Oranges (Navel)", 120.0, optionalBooster = true)
            ),
            synergyNote = "Broccoli & orange Vitamin C enhance trace mineral uptake while salmon supplies bioavailable Vitamin D."
        ),
        MealTemplate(
            id = "mackerel_potato_kale_pepper",
            title = "Baked Mackerel with Potatoes, Kale & Bell Pepper",
            subtitle = "Ultra-rich in Vitamin D, B12, Magnesium, Calcium & Vitamin C",
            slot = MealSlot.DINNER,
            ingredients = listOf(
                IngredientSpec("Mackerel (Baked)", 120.0),
                IngredientSpec("Potatoes (Boiled with Skin)", 160.0),
                IngredientSpec("Kale (Raw)", 65.0),
                IngredientSpec("Red Bell Pepper (Raw)", 100.0, optionalBooster = true)
            ),
            synergyNote = "Mackerel Vitamin D pairs with low-oxalate kale calcium for optimal bone absorption."
        ),
        MealTemplate(
            id = "chicken_quinoa_broccoli_kiwi",
            title = "Grilled Chicken Breast, Quinoa & Steamed Broccoli",
            subtitle = "Lean high-protein plate with B-vitamins, Magnesium & Vitamin C",
            slot = MealSlot.LUNCH,
            ingredients = listOf(
                IngredientSpec("Chicken Breast (Skinless, Cooked)", 160.0),
                IngredientSpec("Quinoa (Cooked)", 160.0),
                IngredientSpec("Broccoli (Steamed)", 140.0),
                IngredientSpec("Kiwi (Green)", 120.0, optionalBooster = true),
                IngredientSpec("Extra Virgin Olive Oil", 10.0, optionalBooster = true)
            ),
            synergyNote = "Vitamin C from broccoli & kiwi triples non-heme iron uptake from quinoa."
        ),
        MealTemplate(
            id = "chicken_potato_mushrooms_tomato",
            title = "Herb Chicken Breast, Potatoes & UV Mushrooms",
            subtitle = "Low-Vitamin-A, low-Sodium plate rich in Vitamin D, B3, B5 & Potassium",
            slot = MealSlot.LUNCH,
            ingredients = listOf(
                IngredientSpec("Chicken Breast (Skinless, Cooked)", 150.0),
                IngredientSpec("Potatoes (Boiled with Skin)", 180.0),
                IngredientSpec("Mushrooms (Cremini / UV-Exposed)", 110.0),
                IngredientSpec("Tomatoes (Fresh)", 125.0, optionalBooster = true),
                IngredientSpec("Extra Virgin Olive Oil", 10.0, optionalBooster = true)
            ),
            synergyNote = "Olive oil supports fat-soluble Vitamin D from UV-exposed mushrooms."
        ),
        MealTemplate(
            id = "yogurt_oats_banana_berries",
            title = "Whole Milk Yogurt & Oats Bowl with Banana & Blueberries",
            subtitle = "Calcium, Iodine, Potassium, Manganese & B-vitamin breakfast (low Iron & low Sodium)",
            slot = MealSlot.BREAKFAST,
            ingredients = listOf(
                IngredientSpec("Whole Milk Yogurt 3.5%", 220.0),
                IngredientSpec("Rolled Oats (Dry)", 55.0),
                IngredientSpec("Bananas", 118.0),
                IngredientSpec("Blueberries (Fresh)", 100.0, optionalBooster = true),
                IngredientSpec("Almonds (Raw)", 20.0, optionalBooster = true)
            ),
            synergyNote = "Fermented yogurt enhances mineral bioavailability while whole milk fat boosts Vitamin E from almonds."
        ),
        MealTemplate(
            id = "greek_yogurt_banana_citrus_berries",
            title = "Greek Yogurt, Banana, Orange & Blueberry Bowl",
            subtitle = "High-protein Calcium, Iodine, B12, Vitamin C & Potassium bowl (ultra-low Iron, Vitamin A & Sodium)",
            slot = MealSlot.BREAKFAST,
            ingredients = listOf(
                IngredientSpec("Greek Yogurt (Plain 2%)", 240.0),
                IngredientSpec("Bananas", 118.0),
                IngredientSpec("Oranges (Navel)", 140.0),
                IngredientSpec("Blueberries (Fresh)", 100.0, optionalBooster = true)
            ),
            synergyNote = "Dairy calcium & Vitamin C fruit deliver clean micronutrients without adding dietary iron or sodium."
        ),
        MealTemplate(
            id = "greek_yogurt_chia_strawberries",
            title = "Greek Yogurt Parfait with Chia, Strawberries & Almonds",
            subtitle = "High-protein Calcium, Magnesium, Vitamin C & Vitamin E bowl (low Vitamin A & low Iron)",
            slot = MealSlot.BREAKFAST,
            ingredients = listOf(
                IngredientSpec("Greek Yogurt (Plain 2%)", 220.0),
                IngredientSpec("Strawberries (Fresh)", 150.0),
                IngredientSpec("Chia Seeds", 20.0),
                IngredientSpec("Almonds (Raw)", 25.0, optionalBooster = true)
            ),
            synergyNote = "Strawberry Vitamin C recycles almond Vitamin E and supports collagen synthesis."
        ),
        MealTemplate(
            id = "lentil_potato_pepper_avocado",
            title = "Hearty Lentil, Potato & Red Bell Pepper Bowl",
            subtitle = "Plant-powered Folate, Potassium, Magnesium & Vitamin C (very low Sodium & Selenium)",
            slot = MealSlot.LUNCH,
            ingredients = listOf(
                IngredientSpec("Lentils (Cooked)", 180.0),
                IngredientSpec("Potatoes (Boiled with Skin)", 150.0),
                IngredientSpec("Red Bell Pepper (Raw)", 120.0),
                IngredientSpec("Avocado", 75.0, optionalBooster = true)
            ),
            synergyNote = "Red bell pepper Vitamin C boosts lentil non-heme iron uptake by 3–4×."
        ),
        MealTemplate(
            id = "tofu_rice_broccoli_sunflower",
            title = "Calcium-Set Tofu, Brown Rice & Broccoli Stir-Fry",
            subtitle = "Calcium, Magnesium, Vitamin E, Vitamin K & B1 bowl (low Sodium & low Vitamin A)",
            slot = MealSlot.DINNER,
            ingredients = listOf(
                IngredientSpec("Firm Tofu (Calcium-Set)", 150.0),
                IngredientSpec("Brown Rice (Cooked)", 170.0),
                IngredientSpec("Broccoli (Steamed)", 130.0),
                IngredientSpec("Sunflower Seeds (Kernels)", 20.0, optionalBooster = true),
                IngredientSpec("Extra Virgin Olive Oil", 10.0, optionalBooster = true)
            ),
            synergyNote = "Olive oil boosts broccoli Vitamin K while tofu delivers highly absorbable calcium."
        ),
        MealTemplate(
            id = "chickpea_quinoa_avocado_walnut",
            title = "Mediterranean Chickpea, Quinoa & Avocado Salad",
            subtitle = "Folate, Magnesium, Potassium, Copper & Vitamin C (very low Sodium & Selenium)",
            slot = MealSlot.LUNCH,
            ingredients = listOf(
                IngredientSpec("Chickpeas (Cooked)", 160.0),
                IngredientSpec("Quinoa (Cooked)", 140.0),
                IngredientSpec("Red Bell Pepper (Raw)", 110.0),
                IngredientSpec("Avocado", 75.0),
                IngredientSpec("Walnuts (Raw)", 20.0, optionalBooster = true)
            ),
            synergyNote = "Avocado healthy fats enhance carotenoid absorption alongside Vitamin C from bell pepper."
        ),
        MealTemplate(
            id = "eggs_sourdough_avocado_kiwi",
            title = "Boiled Eggs, Sourdough Toast, Avocado & Kiwi",
            subtitle = "Biotin (B7), Iodine, B12, Selenium, Vitamin C & E breakfast",
            slot = MealSlot.BREAKFAST,
            ingredients = listOf(
                IngredientSpec("Eggs (Whole, Boiled)", 100.0),
                IngredientSpec("Whole Wheat Sourdough Bread", 80.0),
                IngredientSpec("Avocado", 75.0),
                IngredientSpec("Kiwi (Green)", 140.0, optionalBooster = true)
            ),
            synergyNote = "Cooked eggs ensure 100% biotin bioavailability; sourdough fermentation lowers phytates."
        ),
        MealTemplate(
            id = "steak_potato_mushrooms_broccoli",
            title = "Sirloin Steak, Boiled Potatoes, Mushrooms & Broccoli",
            subtitle = "Heme Iron, Zinc, B12, Vitamin D, Potassium & Vitamin C dinner",
            slot = MealSlot.DINNER,
            ingredients = listOf(
                IngredientSpec("Beef Steak (Sirloin, Cooked)", 160.0),
                IngredientSpec("Potatoes (Boiled with Skin)", 170.0),
                IngredientSpec("Mushrooms (Cremini / UV-Exposed)", 100.0),
                IngredientSpec("Broccoli (Steamed)", 130.0)
            ),
            synergyNote = "Heme iron & zinc from beef pair with mushroom Vitamin D and broccoli Vitamin C."
        ),
        MealTemplate(
            id = "black_beans_rice_spinach_orange",
            title = "Black Bean, Brown Rice & Spinach Fiesta Bowl",
            subtitle = "Magnesium, Folate, Vitamin K, Potassium & Vitamin C (very low Sodium & Selenium)",
            slot = MealSlot.LUNCH,
            ingredients = listOf(
                IngredientSpec("Black Beans (Cooked)", 170.0),
                IngredientSpec("Brown Rice (Cooked)", 160.0),
                IngredientSpec("Spinach (Raw)", 60.0),
                IngredientSpec("Oranges (Navel)", 140.0),
                IngredientSpec("Pumpkin Seeds (Pepitas)", 20.0, optionalBooster = true)
            ),
            synergyNote = "Fresh orange Vitamin C dramatically improves plant iron uptake from black beans & spinach."
        ),
        MealTemplate(
            id = "sardines_potato_spinach_tomato",
            title = "Mediterranean Sardines, Potatoes & Tomato-Spinach Salad",
            subtitle = "Calcium, Vitamin D, B12, Selenium, Iron & Vitamin K plate",
            slot = MealSlot.LUNCH,
            ingredients = listOf(
                IngredientSpec("Sardines (Canned in Olive Oil)", 92.0),
                IngredientSpec("Potatoes (Boiled with Skin)", 160.0),
                IngredientSpec("Spinach (Raw)", 60.0),
                IngredientSpec("Tomatoes (Fresh)", 125.0)
            ),
            synergyNote = "Bone-in sardines naturally pair Calcium with Vitamin D and olive oil for superior uptake."
        )
    )

    fun suggestCompleteMeals(
        summary: DailyNutritionSummary,
        availableFoods: List<FoodItem>,
        maxResults: Int = 4,
        chronicDeficitNutrients: Set<NutrientType> = emptySet(),
        language: AppLanguage = AppLanguage.ENGLISH
    ): MealSuggestionResult {
        val missingNutrients = summary.micronutrientStatuses
            .filter { it.status == NutrientStatus.LOW }
            .sortedBy { it.percentOfRda }
            .map { it.type }

        val avoidedHighNutrients = summary.micronutrientStatuses
            .filter { intake ->
                val ul = intake.type.upperLimit
                intake.status == NutrientStatus.HIGH ||
                    (ul != null && intake.consumed >= ul * 0.75) ||
                    (intake.type == NutrientType.SODIUM && intake.consumed >= 1955.0)
            }
            .map { it.type }

        val safeChronicDeficits = chronicDeficitNutrients - avoidedHighNutrients.toSet()

        if (availableFoods.isEmpty()) {
            return MealSuggestionResult(missingNutrients, avoidedHighNutrients, emptyList())
        }

        val foodsByName = availableFoods.associateBy { it.name }
        val remainingKcal = (summary.targets.kcal - summary.totals.kcal).coerceAtLeast(0.0)

        // Build candidates from curated templates (with smart optional-booster pruning) + dynamic composer
        val rawCandidates = mutableListOf<CompleteMealSuggestion>()

        curatedTemplates.forEach { template ->
            buildCandidateFromTemplate(
                template = template,
                foodsByName = foodsByName,
                summary = summary,
                missingNutrients = missingNutrients,
                avoidedHighNutrients = avoidedHighNutrients,
                remainingKcal = remainingKcal,
                avoidedRdaCap = STRICT_AVOIDED_RDA_CAP,
                chronicDeficitNutrients = safeChronicDeficits,
                language = language
            )?.let { rawCandidates.add(it) }
        }

        buildDynamicCompleteMeal(
            availableFoods = availableFoods,
            summary = summary,
            missingNutrients = missingNutrients,
            avoidedHighNutrients = avoidedHighNutrients,
            remainingKcal = remainingKcal,
            avoidedRdaCap = STRICT_AVOIDED_RDA_CAP,
            chronicDeficitNutrients = safeChronicDeficits,
            language = language
        )?.let { rawCandidates.add(it) }

        // If strict <=12% cap filtered everything (e.g., extreme multi-mineral excess), fall back to <=25%
        if (rawCandidates.isEmpty() && avoidedHighNutrients.isNotEmpty()) {
            curatedTemplates.forEach { template ->
                buildCandidateFromTemplate(
                    template = template,
                    foodsByName = foodsByName,
                    summary = summary,
                    missingNutrients = missingNutrients,
                    avoidedHighNutrients = avoidedHighNutrients,
                    remainingKcal = remainingKcal,
                    avoidedRdaCap = RELAXED_AVOIDED_RDA_CAP,
                    chronicDeficitNutrients = safeChronicDeficits,
                    language = language
                )?.let { rawCandidates.add(it) }
            }
            buildDynamicCompleteMeal(
                availableFoods = availableFoods,
                summary = summary,
                missingNutrients = missingNutrients,
                avoidedHighNutrients = avoidedHighNutrients,
                remainingKcal = remainingKcal,
                avoidedRdaCap = RELAXED_AVOIDED_RDA_CAP,
                chronicDeficitNutrients = safeChronicDeficits,
                language = language
            )?.let { rawCandidates.add(it) }
        }

        // Rank by score descending, ensuring anchor-protein diversity
        val ranked = rawCandidates.sortedByDescending { it.score }
        val diverse = mutableListOf<CompleteMealSuggestion>()
        val usedAnchors = mutableSetOf<String>()

        for (candidate in ranked) {
            val anchor = candidate.ingredients.firstOrNull()?.food?.name ?: candidate.id
            if (anchor !in usedAnchors) {
                diverse.add(candidate)
                usedAnchors.add(anchor)
            }
            if (diverse.size >= maxResults) break
        }
        // Top up if anchor dedup left fewer than maxResults
        if (diverse.size < maxResults) {
            for (candidate in ranked) {
                if (diverse.none { it.id == candidate.id }) {
                    diverse.add(candidate)
                }
                if (diverse.size >= maxResults) break
            }
        }

        return MealSuggestionResult(
            missingNutrients = missingNutrients,
            avoidedHighNutrients = avoidedHighNutrients,
            suggestions = diverse
        )
    }

    private fun buildCandidateFromTemplate(
        template: MealTemplate,
        foodsByName: Map<String, FoodItem>,
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        avoidedHighNutrients: List<NutrientType>,
        remainingKcal: Double,
        avoidedRdaCap: Double,
        chronicDeficitNutrients: Set<NutrientType>,
        language: AppLanguage
    ): CompleteMealSuggestion? {
        val resolvedCore = mutableListOf<SuggestedMealIngredient>()
        val resolvedOptional = mutableListOf<SuggestedMealIngredient>()

        for (spec in template.ingredients) {
            val food = foodsByName[spec.foodName] ?: return null
            val scaled = NutritionCalculator.scalePer100(food.nutrientsPer100, spec.grams)
            val ing = SuggestedMealIngredient(food = food, grams = spec.grams, nutrients = scaled)
            if (spec.optionalBooster) resolvedOptional.add(ing) else resolvedCore.add(ing)
        }

        if (resolvedCore.size < 3) return null

        // Keep optional boosters only if they don't violate avoided high nutrients
        val keptIngredients = resolvedCore.toMutableList()
        var runningTotal = keptIngredients.fold(NutrientProfile.EMPTY) { acc, i -> acc + i.nutrients }

        for (booster in resolvedOptional) {
            val withBooster = runningTotal + booster.nutrients
            val boosterSafe = isWithinAvoidedGuardrail(
                candidateTotal = withBooster,
                summary = summary,
                avoidedHighNutrients = avoidedHighNutrients,
                avoidedRdaCap = avoidedRdaCap
            )
            if (boosterSafe) {
                keptIngredients.add(booster)
                runningTotal = withBooster
            }
        }

        if (!isWithinAvoidedGuardrail(runningTotal, summary, avoidedHighNutrients, avoidedRdaCap)) {
            return null
        }

        val localizedDe = if (language == AppLanguage.GERMAN) MealTemplatesDe.byTemplateId[template.id] else null

        return scoreAndPackageMeal(
            id = template.id,
            title = localizedDe?.title ?: template.title,
            subtitle = localizedDe?.subtitle ?: template.subtitle,
            slot = template.slot,
            ingredients = keptIngredients,
            total = runningTotal,
            synergyNote = localizedDe?.synergyNote ?: template.synergyNote,
            summary = summary,
            missingNutrients = missingNutrients,
            avoidedHighNutrients = avoidedHighNutrients,
            remainingKcal = remainingKcal,
            chronicDeficitNutrients = chronicDeficitNutrients
        )
    }

    /**
     * Dynamically composes a balanced complete meal (Protein + Base + Produce + optional Booster)
     * directly from the Room food catalog (including user's custom foods!).
     */
    private fun buildDynamicCompleteMeal(
        availableFoods: List<FoodItem>,
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        avoidedHighNutrients: List<NutrientType>,
        remainingKcal: Double,
        avoidedRdaCap: Double,
        chronicDeficitNutrients: Set<NutrientType>,
        language: AppLanguage
    ): CompleteMealSuggestion? {
        val targetGaps = missingNutrients.ifEmpty { NutrientType.entries }

        val proteins = availableFoods.filter {
            it.category in setOf("Meat & Poultry", "Eggs & Seafood", "Legumes & Soy", "Dairy") &&
                it.nutrientsPer100.proteinG >= 8.0 &&
                it.name != "Beef Liver (Pan-Seared)"
        }
        val bases = availableFoods.filter {
            it.category == "Grains & Starches" && it.nutrientsPer100.carbsG >= 15.0
        }
        val produce = availableFoods.filter {
            it.category in setOf("Vegetables", "Fruits") && it.name != "Nori Seaweed (Dried Sheets)"
        }
        val boosters = availableFoods.filter {
            it.category == "Nuts, Seeds & Oils" || it.name == "Avocado"
        }

        fun pickBest(
            pool: List<FoodItem>,
            portionFor: (FoodItem) -> Double,
            runningTotal: NutrientProfile,
            alreadyUsed: Set<String>
        ): SuggestedMealIngredient? {
            return pool
                .filter { it.name !in alreadyUsed }
                .map { food ->
                    val grams = portionFor(food)
                    val scaled = NutritionCalculator.scalePer100(food.nutrientsPer100, grams)
                    SuggestedMealIngredient(food, grams, scaled)
                }
                .filter { candidate ->
                    isWithinAvoidedGuardrail(
                        candidateTotal = runningTotal + candidate.nutrients,
                        summary = summary,
                        avoidedHighNutrients = avoidedHighNutrients,
                        avoidedRdaCap = avoidedRdaCap
                    )
                }
                .maxByOrNull { candidate ->
                    gapClosureScore(candidate.nutrients, summary, targetGaps, chronicDeficitNutrients)
                }
        }

        val chosen = mutableListOf<SuggestedMealIngredient>()
        val used = mutableSetOf<String>()
        var running = NutrientProfile.EMPTY

        val proteinPick = pickBest(
            pool = proteins,
            portionFor = { it.defaultServingGrams.coerceIn(100.0, 170.0) },
            runningTotal = running,
            alreadyUsed = used
        ) ?: return null
        chosen.add(proteinPick); used.add(proteinPick.food.name); running += proteinPick.nutrients

        val basePick = pickBest(
            pool = bases,
            portionFor = { it.defaultServingGrams.coerceIn(55.0, 180.0) },
            runningTotal = running,
            alreadyUsed = used
        ) ?: return null
        chosen.add(basePick); used.add(basePick.food.name); running += basePick.nutrients

        val producePick = pickBest(
            pool = produce,
            portionFor = { it.defaultServingGrams.coerceIn(70.0, 150.0) },
            runningTotal = running,
            alreadyUsed = used
        ) ?: return null
        chosen.add(producePick); used.add(producePick.food.name); running += producePick.nutrients

        // Optional 4th item: healthy fat / seed booster if safe
        pickBest(
            pool = boosters,
            portionFor = { it.defaultServingGrams.coerceIn(10.0, 30.0) },
            runningTotal = running,
            alreadyUsed = used
        )?.let { booster ->
            chosen.add(booster)
            running += booster.nutrients
        }

        val title = MealTemplatesDe.localizeDynamicTitle(proteinPick.food.name, producePick.food.name, language)
        return scoreAndPackageMeal(
            id = "dynamic_custom_complete_meal",
            title = title,
            subtitle = MealTemplatesDe.localizeDynamicSubtitle(language),
            slot = MealSlot.DINNER,
            ingredients = chosen,
            total = running,
            synergyNote = MealTemplatesDe.localizeDynamicSynergy(language),
            summary = summary,
            missingNutrients = missingNutrients,
            avoidedHighNutrients = avoidedHighNutrients,
            remainingKcal = remainingKcal,
            chronicDeficitNutrients = chronicDeficitNutrients
        )
    }

    private fun isWithinAvoidedGuardrail(
        candidateTotal: NutrientProfile,
        summary: DailyNutritionSummary,
        avoidedHighNutrients: List<NutrientType>,
        avoidedRdaCap: Double
    ): Boolean {
        val targets = summary.targets

        // 1. Strict cap on all already-high / near-limit nutrients
        for (avoidType in avoidedHighNutrients) {
            val rda = targets.rdaFor(avoidType).coerceAtLeast(0.001)
            val added = candidateTotal.amountOf(avoidType)
            if (added / rda > avoidedRdaCap) return false

            val ul = avoidType.upperLimit
            if (ul != null) {
                val current = summary.totals.amountOf(avoidType)
                if (current < ul && current + added > ul) return false
                if (added > ul * 0.08) return false
            }
        }

        // 2. Also never push any currently-safe nutrient over its Tolerable Upper Limit
        for (type in NutrientType.entries) {
            val ul = type.upperLimit ?: continue
            val current = summary.totals.amountOf(type)
            val added = candidateTotal.amountOf(type)
            if (current < ul && current + added > ul) return false
        }

        return true
    }

    private fun gapClosureScore(
        mealProfile: NutrientProfile,
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        chronicDeficitNutrients: Set<NutrientType> = emptySet()
    ): Double {
        val targets: DailyTargets = summary.targets
        val missingSet = missingNutrients.toSet()
        val todayGapScore = missingNutrients.sumOf { type ->
            val rda = targets.rdaFor(type).coerceAtLeast(0.001)
            val current = summary.totals.amountOf(type)
            val remainingGapFraction = ((rda - current) / rda).coerceIn(0.0, 1.0)
            val mealFraction = (mealProfile.amountOf(type) / rda).coerceAtLeast(0.0)
            val chronicWeight = if (type in chronicDeficitNutrients) 1.65 else 1.0
            min(mealFraction, remainingGapFraction) * chronicWeight
        }
        val chronicExtraScore = chronicDeficitNutrients
            .filter { it !in missingSet }
            .sumOf { type ->
                val rda = targets.rdaFor(type).coerceAtLeast(0.001)
                val mealFraction = (mealProfile.amountOf(type) / rda).coerceIn(0.0, 0.5)
                mealFraction * 0.30
            }
        return todayGapScore + chronicExtraScore
    }

    private fun scoreAndPackageMeal(
        id: String,
        title: String,
        subtitle: String,
        slot: MealSlot,
        ingredients: List<SuggestedMealIngredient>,
        total: NutrientProfile,
        synergyNote: String,
        summary: DailyNutritionSummary,
        missingNutrients: List<NutrientType>,
        avoidedHighNutrients: List<NutrientType>,
        remainingKcal: Double,
        chronicDeficitNutrients: Set<NutrientType> = emptySet()
    ): CompleteMealSuggestion {
        val targets = summary.targets
        val gapTargetList = missingNutrients.ifEmpty { NutrientType.entries }
        val baseScore = gapClosureScore(total, summary, gapTargetList, chronicDeficitNutrients)

        val covered = gapTargetList.mapNotNull { type ->
            val added = total.amountOf(type)
            val rda = targets.rdaFor(type).coerceAtLeast(0.001)
            val pct = ((added / rda) * 100.0).roundToInt()
            if (pct >= 10) NutrientGapCoverage(type, added, pct) else null
        }.sortedByDescending { it.percentOfRdaAdded }

        val maxAvoidedPct = avoidedHighNutrients.maxOfOrNull { type ->
            val rda = targets.rdaFor(type).coerceAtLeast(0.001)
            ((total.amountOf(type) / rda) * 100.0).roundToInt()
        } ?: 0

        // Gentle bonus for fitting remaining calories and covering >= 4 distinct missing nutrients
        val calorieBonus = if (remainingKcal >= 250.0 && total.kcal <= remainingKcal * 1.15) 0.25 else 0.0
        val breadthBonus = (covered.size.coerceAtMost(8) * 0.08)
        val lowConflictBonus = if (avoidedHighNutrients.isNotEmpty()) ((12 - maxAvoidedPct).coerceAtLeast(0) * 0.02) else 0.0

        return CompleteMealSuggestion(
            id = id,
            title = title,
            subtitle = subtitle,
            suggestedSlot = slot,
            ingredients = ingredients,
            totalNutrients = total,
            coveredMissingNutrients = covered.take(8),
            avoidedHighNutrientsRespected = avoidedHighNutrients,
            maxAvoidedRdaPercentAdded = maxAvoidedPct,
            absorptionSynergyNote = synergyNote,
            score = baseScore + calorieBonus + breadthBonus + lowConflictBonus
        )
    }
}
