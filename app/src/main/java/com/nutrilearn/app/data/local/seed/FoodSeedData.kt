package com.nutrilearn.app.data.local.seed

import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutrientType.*

object FoodSeedData {

    private fun food(
        name: String,
        category: String,
        unit: String = "g",
        servingLabel: String = "100 $unit",
        servingGrams: Double = 100.0,
        kcal: Double,
        p: Double,
        c: Double,
        f: Double,
        fiber: Double = 0.0,
        micros: Map<NutrientType, Double>
    ): FoodItem = FoodItem(
        name = name,
        category = category,
        per100Unit = unit,
        defaultServingLabel = servingLabel,
        defaultServingGrams = servingGrams,
        source = FoodSource.SEEDED,
        nutrientsPer100 = NutrientProfile(
            kcal = kcal,
            proteinG = p,
            carbsG = c,
            fatG = f,
            fiberG = fiber,
            micronutrients = micros
        )
    )

    /**
     * 116 curated whole foods & staples (48 core + 68 extended meat cuts, dairy, seafood,
     * vegetables & fruits) with USDA-grounded macro and 24-micronutrient profiles per 100g/100ml.
     */
    private val coreFoods: List<FoodItem> = listOf(
        // --- Dairy & Fermented ---
        food(
            name = "Whole Milk Yogurt 3.5%",
            category = "Dairy",
            unit = "g",
            servingLabel = "1 bowl (200 g)",
            servingGrams = 200.0,
            kcal = 61.0, p = 3.5, c = 4.7, f = 3.5,
            micros = mapOf(
                VITAMIN_A to 27.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.14, VITAMIN_B3 to 0.08,
                VITAMIN_B5 to 0.39, VITAMIN_B6 to 0.03, VITAMIN_B7 to 2.9, VITAMIN_B9 to 7.0,
                VITAMIN_B12 to 0.37, VITAMIN_C to 0.5, VITAMIN_D to 0.1, VITAMIN_E to 0.06, VITAMIN_K to 1.5,
                CALCIUM to 121.0, PHOSPHORUS to 95.0, POTASSIUM to 155.0, SODIUM to 46.0, MAGNESIUM to 12.0,
                IRON to 0.05, ZINC to 0.59, IODINE to 26.0, SELENIUM to 2.2, COPPER to 0.01, MANGANESE to 0.01
            )
        ),
        food(
            name = "Ayran (Salted Yogurt Drink)",
            category = "Dairy",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 37.0, p = 2.1, c = 2.8, f = 2.0,
            micros = mapOf(
                VITAMIN_A to 16.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.09, VITAMIN_B3 to 0.05,
                VITAMIN_B5 to 0.23, VITAMIN_B6 to 0.02, VITAMIN_B7 to 1.7, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 0.22, VITAMIN_C to 0.3, VITAMIN_D to 0.05, VITAMIN_E to 0.03, VITAMIN_K to 0.9,
                CALCIUM to 73.0, PHOSPHORUS to 57.0, POTASSIUM to 93.0, SODIUM to 280.0, MAGNESIUM to 7.0,
                IRON to 0.03, ZINC to 0.35, IODINE to 15.0, SELENIUM to 1.3, COPPER to 0.01, MANGANESE to 0.01
            )
        ),
        food(
            name = "Greek Yogurt (Plain 2%)",
            category = "Dairy",
            servingLabel = "1 cup (200 g)",
            servingGrams = 200.0,
            kcal = 73.0, p = 9.9, c = 3.9, f = 1.9,
            micros = mapOf(
                VITAMIN_A to 20.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.23, VITAMIN_B3 to 0.20,
                VITAMIN_B5 to 0.33, VITAMIN_B6 to 0.06, VITAMIN_B7 to 3.2, VITAMIN_B9 to 12.0,
                VITAMIN_B12 to 0.52, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.04, VITAMIN_K to 1.2,
                CALCIUM to 115.0, PHOSPHORUS to 137.0, POTASSIUM to 141.0, SODIUM to 36.0, MAGNESIUM to 11.0,
                IRON to 0.04, ZINC to 0.60, IODINE to 30.0, SELENIUM to 9.7, COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        food(
            name = "Whole Milk 3.5%",
            category = "Dairy",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 61.0, p = 3.2, c = 4.8, f = 3.3,
            micros = mapOf(
                VITAMIN_A to 46.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.17, VITAMIN_B3 to 0.09,
                VITAMIN_B5 to 0.37, VITAMIN_B6 to 0.04, VITAMIN_B7 to 3.0, VITAMIN_B9 to 5.0,
                VITAMIN_B12 to 0.45, VITAMIN_C to 0.0, VITAMIN_D to 1.3, VITAMIN_E to 0.07, VITAMIN_K to 1.2,
                CALCIUM to 113.0, PHOSPHORUS to 84.0, POTASSIUM to 132.0, SODIUM to 43.0, MAGNESIUM to 10.0,
                IRON to 0.03, ZINC to 0.37, IODINE to 34.0, SELENIUM to 3.7, COPPER to 0.02, MANGANESE to 0.0
            )
        ),
        food(
            name = "Cottage Cheese (Low Fat 2%)",
            category = "Dairy",
            servingLabel = "1 tub (200 g)",
            servingGrams = 200.0,
            kcal = 81.0, p = 10.5, c = 4.3, f = 2.3,
            micros = mapOf(
                VITAMIN_A to 20.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.25, VITAMIN_B3 to 0.14,
                VITAMIN_B5 to 0.56, VITAMIN_B6 to 0.06, VITAMIN_B7 to 2.0, VITAMIN_B9 to 12.0,
                VITAMIN_B12 to 0.47, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.05, VITAMIN_K to 1.5,
                CALCIUM to 103.0, PHOSPHORUS to 148.0, POTASSIUM to 120.0, SODIUM to 321.0, MAGNESIUM to 9.0,
                IRON to 0.13, ZINC to 0.51, IODINE to 26.0, SELENIUM to 14.6, COPPER to 0.03, MANGANESE to 0.01
            )
        ),
        food(
            name = "Aged Cheddar Cheese",
            category = "Dairy",
            servingLabel = "1 slice (30 g)",
            servingGrams = 30.0,
            kcal = 403.0, p = 24.9, c = 1.3, f = 33.1,
            micros = mapOf(
                VITAMIN_A to 265.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.38, VITAMIN_B3 to 0.08,
                VITAMIN_B5 to 0.41, VITAMIN_B6 to 0.07, VITAMIN_B7 to 3.8, VITAMIN_B9 to 18.0,
                VITAMIN_B12 to 0.83, VITAMIN_C to 0.0, VITAMIN_D to 0.6, VITAMIN_E to 0.71, VITAMIN_K to 35.0,
                CALCIUM to 721.0, PHOSPHORUS to 512.0, POTASSIUM to 98.0, SODIUM to 621.0, MAGNESIUM to 28.0,
                IRON to 0.68, ZINC to 3.11, IODINE to 39.0, SELENIUM to 13.9, COPPER to 0.03, MANGANESE to 0.01
            )
        ),

        // --- Meats, Organ Meats, Poultry, Eggs, Fish ---
        food(
            name = "Beef Steak (Sirloin, Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 steak (200 g)",
            servingGrams = 200.0,
            kcal = 217.0, p = 27.4, c = 0.0, f = 11.4,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.09, VITAMIN_B2 to 0.19, VITAMIN_B3 to 6.8,
                VITAMIN_B5 to 0.72, VITAMIN_B6 to 0.54, VITAMIN_B7 to 3.1, VITAMIN_B9 to 9.0,
                VITAMIN_B12 to 2.4, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.42, VITAMIN_K to 8.5,
                CALCIUM to 18.0, PHOSPHORUS to 219.0, POTASSIUM to 356.0, SODIUM to 56.0, MAGNESIUM to 24.0,
                IRON to 2.6, ZINC to 5.4, IODINE to 4.0, SELENIUM to 31.8, COPPER to 0.09, MANGANESE to 0.01
            )
        ),
        food(
            name = "Beef Liver (Pan-Seared)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (100 g)",
            servingGrams = 100.0,
            kcal = 175.0, p = 26.5, c = 5.1, f = 4.7,
            micros = mapOf(
                VITAMIN_A to 7740.0, VITAMIN_B1 to 0.19, VITAMIN_B2 to 3.42, VITAMIN_B3 to 17.5,
                VITAMIN_B5 to 7.1, VITAMIN_B6 to 1.03, VITAMIN_B7 to 41.6, VITAMIN_B9 to 253.0,
                VITAMIN_B12 to 70.6, VITAMIN_C to 1.9, VITAMIN_D to 1.2, VITAMIN_E to 0.46, VITAMIN_K to 14.0,
                CALCIUM to 6.0, PHOSPHORUS to 497.0, POTASSIUM to 352.0, SODIUM to 79.0, MAGNESIUM to 21.0,
                IRON to 6.54, ZINC to 5.3, IODINE to 14.0, SELENIUM to 36.1, COPPER to 14.3, MANGANESE to 0.37
            )
        ),
        food(
            name = "Chicken Thighs (Skin-On, Cooked)",
            category = "Meat & Poultry",
            servingLabel = "2 thighs (180 g)",
            servingGrams = 180.0,
            kcal = 229.0, p = 24.0, c = 0.0, f = 14.5,
            micros = mapOf(
                VITAMIN_A to 44.0, VITAMIN_B1 to 0.08, VITAMIN_B2 to 0.22, VITAMIN_B3 to 6.2,
                VITAMIN_B5 to 1.25, VITAMIN_B6 to 0.41, VITAMIN_B7 to 10.0, VITAMIN_B9 to 7.0,
                VITAMIN_B12 to 0.44, VITAMIN_C to 0.0, VITAMIN_D to 0.2, VITAMIN_E to 0.35, VITAMIN_K to 32.0,
                CALCIUM to 12.0, PHOSPHORUS to 188.0, POTASSIUM to 238.0, SODIUM to 84.0, MAGNESIUM to 23.0,
                IRON to 1.1, ZINC to 1.9, IODINE to 7.0, SELENIUM to 24.5, COPPER to 0.08, MANGANESE to 0.02
            )
        ),
        food(
            name = "Chicken Breast (Skinless, Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 breast (170 g)",
            servingGrams = 170.0,
            kcal = 165.0, p = 31.0, c = 0.0, f = 3.6,
            micros = mapOf(
                VITAMIN_A to 6.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.11, VITAMIN_B3 to 13.7,
                VITAMIN_B5 to 0.97, VITAMIN_B6 to 0.60, VITAMIN_B7 to 6.0, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 0.34, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.27, VITAMIN_K to 9.5,
                CALCIUM to 15.0, PHOSPHORUS to 228.0, POTASSIUM to 256.0, SODIUM to 74.0, MAGNESIUM to 29.0,
                IRON to 1.04, ZINC to 1.0, IODINE to 6.0, SELENIUM to 27.6, COPPER to 0.05, MANGANESE to 0.02
            )
        ),
        food(
            name = "Eggs (Whole, Boiled)",
            category = "Eggs & Seafood",
            servingLabel = "2 large eggs (100 g)",
            servingGrams = 100.0,
            kcal = 155.0, p = 12.6, c = 1.1, f = 10.6,
            micros = mapOf(
                VITAMIN_A to 149.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.51, VITAMIN_B3 to 0.06,
                VITAMIN_B5 to 1.40, VITAMIN_B6 to 0.12, VITAMIN_B7 to 20.0, VITAMIN_B9 to 44.0,
                VITAMIN_B12 to 1.11, VITAMIN_C to 0.0, VITAMIN_D to 2.2, VITAMIN_E to 1.03, VITAMIN_K to 13.0,
                CALCIUM to 50.0, PHOSPHORUS to 172.0, POTASSIUM to 126.0, SODIUM to 124.0, MAGNESIUM to 10.0,
                IRON to 1.19, ZINC to 1.05, IODINE to 48.0, SELENIUM to 30.8, COPPER to 0.06, MANGANESE to 0.03
            )
        ),
        food(
            name = "Atlantic Salmon (Baked)",
            category = "Eggs & Seafood",
            servingLabel = "1 fillet (150 g)",
            servingGrams = 150.0,
            kcal = 206.0, p = 22.1, c = 0.0, f = 12.4,
            micros = mapOf(
                VITAMIN_A to 69.0, VITAMIN_B1 to 0.34, VITAMIN_B2 to 0.15, VITAMIN_B3 to 8.0,
                VITAMIN_B5 to 1.46, VITAMIN_B6 to 0.64, VITAMIN_B7 to 5.0, VITAMIN_B9 to 34.0,
                VITAMIN_B12 to 2.8, VITAMIN_C to 3.7, VITAMIN_D to 13.1, VITAMIN_E to 1.14, VITAMIN_K to 0.5,
                CALCIUM to 15.0, PHOSPHORUS to 252.0, POTASSIUM to 384.0, SODIUM to 61.0, MAGNESIUM to 30.0,
                IRON to 0.34, ZINC to 0.43, IODINE to 32.0, SELENIUM to 41.4, COPPER to 0.05, MANGANESE to 0.01
            )
        ),
        food(
            name = "Sardines (Canned in Olive Oil)",
            category = "Eggs & Seafood",
            servingLabel = "1 can drained (92 g)",
            servingGrams = 92.0,
            kcal = 208.0, p = 24.6, c = 0.0, f = 11.5,
            micros = mapOf(
                VITAMIN_A to 32.0, VITAMIN_B1 to 0.08, VITAMIN_B2 to 0.23, VITAMIN_B3 to 5.2,
                VITAMIN_B5 to 0.64, VITAMIN_B6 to 0.17, VITAMIN_B7 to 5.0, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 8.94, VITAMIN_C to 0.0, VITAMIN_D to 4.8, VITAMIN_E to 2.04, VITAMIN_K to 2.6,
                CALCIUM to 382.0, PHOSPHORUS to 490.0, POTASSIUM to 397.0, SODIUM to 307.0, MAGNESIUM to 39.0,
                IRON to 2.92, ZINC to 1.31, IODINE to 36.0, SELENIUM to 52.7, COPPER to 0.19, MANGANESE to 0.11
            )
        ),
        food(
            name = "Mackerel (Baked)",
            category = "Eggs & Seafood",
            servingLabel = "1 fillet (120 g)",
            servingGrams = 120.0,
            kcal = 262.0, p = 23.8, c = 0.0, f = 17.8,
            micros = mapOf(
                VITAMIN_A to 54.0, VITAMIN_B1 to 0.16, VITAMIN_B2 to 0.41, VITAMIN_B3 to 6.8,
                VITAMIN_B5 to 0.99, VITAMIN_B6 to 0.46, VITAMIN_B7 to 6.0, VITAMIN_B9 to 2.0,
                VITAMIN_B12 to 19.0, VITAMIN_C to 0.4, VITAMIN_D to 16.1, VITAMIN_E to 2.38, VITAMIN_K to 7.8,
                CALCIUM to 15.0, PHOSPHORUS to 278.0, POTASSIUM to 401.0, SODIUM to 83.0, MAGNESIUM to 97.0,
                IRON to 1.57, ZINC to 0.94, IODINE to 55.0, SELENIUM to 51.6, COPPER to 0.09, MANGANESE to 0.02
            )
        ),
        food(
            name = "Tuna (Light, Canned in Water)",
            category = "Eggs & Seafood",
            servingLabel = "1 can drained (115 g)",
            servingGrams = 115.0,
            kcal = 116.0, p = 25.5, c = 0.0, f = 0.8,
            micros = mapOf(
                VITAMIN_A to 17.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.12, VITAMIN_B3 to 13.3,
                VITAMIN_B5 to 0.21, VITAMIN_B6 to 0.35, VITAMIN_B7 to 3.0, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 2.99, VITAMIN_C to 0.0, VITAMIN_D to 2.0, VITAMIN_E to 0.85, VITAMIN_K to 2.5,
                CALCIUM to 11.0, PHOSPHORUS to 163.0, POTASSIUM to 237.0, SODIUM to 247.0, MAGNESIUM to 27.0,
                IRON to 1.53, ZINC to 0.77, IODINE to 18.0, SELENIUM to 80.4, COPPER to 0.07, MANGANESE to 0.02
            )
        ),

        // --- Grains, Legumes & Starches ---
        food(
            name = "Rolled Oats (Dry)",
            category = "Grains & Starches",
            servingLabel = "1 bowl (60 g)",
            servingGrams = 60.0,
            kcal = 379.0, p = 13.2, c = 67.7, f = 6.5, fiber = 10.1,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.46, VITAMIN_B2 to 0.15, VITAMIN_B3 to 1.12,
                VITAMIN_B5 to 1.12, VITAMIN_B6 to 0.10, VITAMIN_B7 to 20.0, VITAMIN_B9 to 32.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.42, VITAMIN_K to 2.0,
                CALCIUM to 52.0, PHOSPHORUS to 410.0, POTASSIUM to 362.0, SODIUM to 6.0, MAGNESIUM to 138.0,
                IRON to 4.25, ZINC to 3.64, IODINE to 1.5, SELENIUM to 28.9, COPPER to 0.39, MANGANESE to 3.63
            )
        ),
        food(
            name = "Potatoes (Boiled with Skin)",
            category = "Grains & Starches",
            servingLabel = "1 medium (170 g)",
            servingGrams = 170.0,
            kcal = 87.0, p = 1.9, c = 20.1, f = 0.1, fiber = 1.8,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.11, VITAMIN_B2 to 0.02, VITAMIN_B3 to 1.44,
                VITAMIN_B5 to 0.52, VITAMIN_B6 to 0.30, VITAMIN_B7 to 0.6, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 13.0, VITAMIN_D to 0.0, VITAMIN_E to 0.01, VITAMIN_K to 2.2,
                CALCIUM to 5.0, PHOSPHORUS to 44.0, POTASSIUM to 379.0, SODIUM to 4.0, MAGNESIUM to 22.0,
                IRON to 0.31, ZINC to 0.30, IODINE to 4.5, SELENIUM to 0.3, COPPER to 0.19, MANGANESE to 0.14
            )
        ),
        food(
            name = "Sweet Potato (Baked)",
            category = "Grains & Starches",
            servingLabel = "1 medium (150 g)",
            servingGrams = 150.0,
            kcal = 90.0, p = 2.0, c = 20.7, f = 0.15, fiber = 3.3,
            micros = mapOf(
                VITAMIN_A to 961.0, VITAMIN_B1 to 0.11, VITAMIN_B2 to 0.11, VITAMIN_B3 to 1.49,
                VITAMIN_B5 to 0.88, VITAMIN_B6 to 0.29, VITAMIN_B7 to 4.8, VITAMIN_B9 to 6.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 19.6, VITAMIN_D to 0.0, VITAMIN_E to 0.71, VITAMIN_K to 2.3,
                CALCIUM to 38.0, PHOSPHORUS to 54.0, POTASSIUM to 475.0, SODIUM to 36.0, MAGNESIUM to 27.0,
                IRON to 0.69, ZINC to 0.32, IODINE to 3.0, SELENIUM to 0.2, COPPER to 0.16, MANGANESE to 0.50
            )
        ),
        food(
            name = "Quinoa (Cooked)",
            category = "Grains & Starches",
            servingLabel = "1 cup (185 g)",
            servingGrams = 185.0,
            kcal = 120.0, p = 4.4, c = 21.3, f = 1.9, fiber = 2.8,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.11, VITAMIN_B2 to 0.11, VITAMIN_B3 to 0.41,
                VITAMIN_B5 to 0.28, VITAMIN_B6 to 0.12, VITAMIN_B7 to 2.5, VITAMIN_B9 to 42.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.63, VITAMIN_K to 0.0,
                CALCIUM to 17.0, PHOSPHORUS to 152.0, POTASSIUM to 172.0, SODIUM to 7.0, MAGNESIUM to 64.0,
                IRON to 1.49, ZINC to 1.09, IODINE to 0.5, SELENIUM to 2.8, COPPER to 0.19, MANGANESE to 0.63
            )
        ),
        food(
            name = "Brown Rice (Cooked)",
            category = "Grains & Starches",
            servingLabel = "1 cup (195 g)",
            servingGrams = 195.0,
            kcal = 123.0, p = 2.7, c = 25.6, f = 1.0, fiber = 1.6,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.18, VITAMIN_B2 to 0.07, VITAMIN_B3 to 2.56,
                VITAMIN_B5 to 0.39, VITAMIN_B6 to 0.12, VITAMIN_B7 to 3.0, VITAMIN_B9 to 9.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.18, VITAMIN_K to 0.2,
                CALCIUM to 3.0, PHOSPHORUS to 103.0, POTASSIUM to 86.0, SODIUM to 4.0, MAGNESIUM to 39.0,
                IRON to 0.56, ZINC to 0.71, IODINE to 1.0, SELENIUM to 5.8, COPPER to 0.11, MANGANESE to 0.97
            )
        ),
        food(
            name = "Whole Wheat Sourdough Bread",
            category = "Grains & Starches",
            servingLabel = "2 slices (80 g)",
            servingGrams = 80.0,
            kcal = 252.0, p = 10.5, c = 43.3, f = 3.5, fiber = 6.0,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.39, VITAMIN_B2 to 0.17, VITAMIN_B3 to 4.4,
                VITAMIN_B5 to 0.65, VITAMIN_B6 to 0.21, VITAMIN_B7 to 6.0, VITAMIN_B9 to 44.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 1.6, VITAMIN_K to 7.8,
                CALCIUM to 107.0, PHOSPHORUS to 212.0, POTASSIUM to 254.0, SODIUM to 450.0, MAGNESIUM to 75.0,
                IRON to 2.47, ZINC to 1.76, IODINE to 8.0, SELENIUM to 30.0, COPPER to 0.25, MANGANESE to 2.13
            )
        ),
        food(
            name = "Lentils (Cooked)",
            category = "Legumes & Soy",
            servingLabel = "1 cup (198 g)",
            servingGrams = 198.0,
            kcal = 116.0, p = 9.0, c = 20.1, f = 0.4, fiber = 7.9,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.17, VITAMIN_B2 to 0.07, VITAMIN_B3 to 1.06,
                VITAMIN_B5 to 0.64, VITAMIN_B6 to 0.18, VITAMIN_B7 to 4.0, VITAMIN_B9 to 181.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 1.5, VITAMIN_D to 0.0, VITAMIN_E to 0.11, VITAMIN_K to 1.7,
                CALCIUM to 19.0, PHOSPHORUS to 180.0, POTASSIUM to 369.0, SODIUM to 2.0, MAGNESIUM to 36.0,
                IRON to 3.33, ZINC to 1.27, IODINE to 1.0, SELENIUM to 2.8, COPPER to 0.25, MANGANESE to 0.49
            )
        ),
        food(
            name = "Chickpeas (Cooked)",
            category = "Legumes & Soy",
            servingLabel = "1 cup (164 g)",
            servingGrams = 164.0,
            kcal = 164.0, p = 8.9, c = 27.4, f = 2.6, fiber = 7.6,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.12, VITAMIN_B2 to 0.06, VITAMIN_B3 to 0.53,
                VITAMIN_B5 to 0.29, VITAMIN_B6 to 0.14, VITAMIN_B7 to 3.0, VITAMIN_B9 to 172.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 1.3, VITAMIN_D to 0.0, VITAMIN_E to 0.35, VITAMIN_K to 4.0,
                CALCIUM to 49.0, PHOSPHORUS to 168.0, POTASSIUM to 291.0, SODIUM to 7.0, MAGNESIUM to 48.0,
                IRON to 2.89, ZINC to 1.53, IODINE to 1.5, SELENIUM to 3.7, COPPER to 0.35, MANGANESE to 1.03
            )
        ),
        food(
            name = "Black Beans (Cooked)",
            category = "Legumes & Soy",
            servingLabel = "1 cup (172 g)",
            servingGrams = 172.0,
            kcal = 132.0, p = 8.9, c = 23.7, f = 0.5, fiber = 8.7,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.24, VITAMIN_B2 to 0.06, VITAMIN_B3 to 0.51,
                VITAMIN_B5 to 0.24, VITAMIN_B6 to 0.07, VITAMIN_B7 to 2.5, VITAMIN_B9 to 149.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.87, VITAMIN_K to 3.3,
                CALCIUM to 27.0, PHOSPHORUS to 140.0, POTASSIUM to 355.0, SODIUM to 1.0, MAGNESIUM to 70.0,
                IRON to 2.10, ZINC to 1.12, IODINE to 1.0, SELENIUM to 1.2, COPPER to 0.21, MANGANESE to 0.44
            )
        ),
        food(
            name = "Firm Tofu (Calcium-Set)",
            category = "Legumes & Soy",
            servingLabel = "1/2 block (150 g)",
            servingGrams = 150.0,
            kcal = 144.0, p = 17.3, c = 2.8, f = 8.7, fiber = 2.3,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.16, VITAMIN_B2 to 0.10, VITAMIN_B3 to 0.38,
                VITAMIN_B5 to 0.13, VITAMIN_B6 to 0.09, VITAMIN_B7 to 5.0, VITAMIN_B9 to 29.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.2, VITAMIN_D to 0.0, VITAMIN_E to 0.01, VITAMIN_K to 2.4,
                CALCIUM to 683.0, PHOSPHORUS to 190.0, POTASSIUM to 237.0, SODIUM to 14.0, MAGNESIUM to 58.0,
                IRON to 2.66, ZINC to 1.57, IODINE to 1.0, SELENIUM to 17.4, COPPER to 0.38, MANGANESE to 1.18
            )
        ),

        // --- Vegetables & Fermented Veg ---
        food(
            name = "Spinach (Raw)",
            category = "Vegetables",
            servingLabel = "2 cups (60 g)",
            servingGrams = 60.0,
            kcal = 23.0, p = 2.9, c = 3.6, f = 0.4, fiber = 2.2,
            micros = mapOf(
                VITAMIN_A to 469.0, VITAMIN_B1 to 0.08, VITAMIN_B2 to 0.19, VITAMIN_B3 to 0.72,
                VITAMIN_B5 to 0.07, VITAMIN_B6 to 0.20, VITAMIN_B7 to 6.9, VITAMIN_B9 to 194.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 28.1, VITAMIN_D to 0.0, VITAMIN_E to 2.03, VITAMIN_K to 483.0,
                CALCIUM to 99.0, PHOSPHORUS to 49.0, POTASSIUM to 558.0, SODIUM to 79.0, MAGNESIUM to 79.0,
                IRON to 2.71, ZINC to 0.53, IODINE to 12.0, SELENIUM to 1.0, COPPER to 0.13, MANGANESE to 0.90
            )
        ),
        food(
            name = "Broccoli (Steamed)",
            category = "Vegetables",
            servingLabel = "1.5 cups (150 g)",
            servingGrams = 150.0,
            kcal = 35.0, p = 2.4, c = 7.2, f = 0.4, fiber = 3.3,
            micros = mapOf(
                VITAMIN_A to 77.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.12, VITAMIN_B3 to 0.55,
                VITAMIN_B5 to 0.62, VITAMIN_B6 to 0.20, VITAMIN_B7 to 0.9, VITAMIN_B9 to 108.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 64.9, VITAMIN_D to 0.0, VITAMIN_E to 1.45, VITAMIN_K to 141.0,
                CALCIUM to 40.0, PHOSPHORUS to 67.0, POTASSIUM to 293.0, SODIUM to 41.0, MAGNESIUM to 21.0,
                IRON to 0.67, ZINC to 0.45, IODINE to 15.0, SELENIUM to 1.6, COPPER to 0.06, MANGANESE to 0.19
            )
        ),
        food(
            name = "Sauerkraut (Fermented Cabbage)",
            category = "Vegetables",
            servingLabel = "1/2 cup (75 g)",
            servingGrams = 75.0,
            kcal = 19.0, p = 0.9, c = 4.3, f = 0.14, fiber = 2.9,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.14,
                VITAMIN_B5 to 0.09, VITAMIN_B6 to 0.13, VITAMIN_B7 to 0.5, VITAMIN_B9 to 24.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 14.7, VITAMIN_D to 0.0, VITAMIN_E to 0.14, VITAMIN_K to 18.0,
                CALCIUM to 30.0, PHOSPHORUS to 20.0, POTASSIUM to 170.0, SODIUM to 661.0, MAGNESIUM to 13.0,
                IRON to 1.47, ZINC to 0.19, IODINE to 3.0, SELENIUM to 0.6, COPPER to 0.10, MANGANESE to 0.15
            )
        ),
        food(
            name = "Kale (Raw)",
            category = "Vegetables",
            servingLabel = "2 cups chopped (70 g)",
            servingGrams = 70.0,
            kcal = 35.0, p = 2.9, c = 4.4, f = 1.5, fiber = 4.1,
            micros = mapOf(
                VITAMIN_A to 241.0, VITAMIN_B1 to 0.11, VITAMIN_B2 to 0.35, VITAMIN_B3 to 1.18,
                VITAMIN_B5 to 0.37, VITAMIN_B6 to 0.15, VITAMIN_B7 to 0.5, VITAMIN_B9 to 62.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 93.4, VITAMIN_D to 0.0, VITAMIN_E to 0.66, VITAMIN_K to 390.0,
                CALCIUM to 254.0, PHOSPHORUS to 55.0, POTASSIUM to 348.0, SODIUM to 53.0, MAGNESIUM to 33.0,
                IRON to 1.60, ZINC to 0.39, IODINE to 3.0, SELENIUM to 0.9, COPPER to 0.05, MANGANESE to 0.92
            )
        ),
        food(
            name = "Red Bell Pepper (Raw)",
            category = "Vegetables",
            servingLabel = "1 medium pepper (120 g)",
            servingGrams = 120.0,
            kcal = 31.0, p = 1.0, c = 6.0, f = 0.3, fiber = 2.1,
            micros = mapOf(
                VITAMIN_A to 157.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.09, VITAMIN_B3 to 0.98,
                VITAMIN_B5 to 0.32, VITAMIN_B6 to 0.29, VITAMIN_B7 to 1.0, VITAMIN_B9 to 46.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 127.7, VITAMIN_D to 0.0, VITAMIN_E to 1.58, VITAMIN_K to 4.9,
                CALCIUM to 7.0, PHOSPHORUS to 26.0, POTASSIUM to 211.0, SODIUM to 4.0, MAGNESIUM to 12.0,
                IRON to 0.43, ZINC to 0.25, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.02, MANGANESE to 0.11
            )
        ),
        food(
            name = "Carrots (Raw)",
            category = "Vegetables",
            servingLabel = "2 medium carrots (120 g)",
            servingGrams = 120.0,
            kcal = 41.0, p = 0.9, c = 9.6, f = 0.24, fiber = 2.8,
            micros = mapOf(
                VITAMIN_A to 835.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.06, VITAMIN_B3 to 0.98,
                VITAMIN_B5 to 0.27, VITAMIN_B6 to 0.14, VITAMIN_B7 to 3.0, VITAMIN_B9 to 19.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 5.9, VITAMIN_D to 0.0, VITAMIN_E to 0.66, VITAMIN_K to 13.2,
                CALCIUM to 33.0, PHOSPHORUS to 35.0, POTASSIUM to 320.0, SODIUM to 69.0, MAGNESIUM to 12.0,
                IRON to 0.30, ZINC to 0.24, IODINE to 2.0, SELENIUM to 0.1, COPPER to 0.05, MANGANESE to 0.14
            )
        ),
        food(
            name = "Tomatoes (Fresh)",
            category = "Vegetables",
            servingLabel = "1 medium tomato (125 g)",
            servingGrams = 125.0,
            kcal = 18.0, p = 0.9, c = 3.9, f = 0.2, fiber = 1.2,
            micros = mapOf(
                VITAMIN_A to 42.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.59,
                VITAMIN_B5 to 0.09, VITAMIN_B6 to 0.08, VITAMIN_B7 to 1.5, VITAMIN_B9 to 15.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 13.7, VITAMIN_D to 0.0, VITAMIN_E to 0.54, VITAMIN_K to 7.9,
                CALCIUM to 10.0, PHOSPHORUS to 24.0, POTASSIUM to 237.0, SODIUM to 5.0, MAGNESIUM to 11.0,
                IRON to 0.27, ZINC to 0.17, IODINE to 1.0, SELENIUM to 0.0, COPPER to 0.06, MANGANESE to 0.11
            )
        ),
        food(
            name = "Mushrooms (Cremini / UV-Exposed)",
            category = "Vegetables",
            servingLabel = "1 cup sliced (90 g)",
            servingGrams = 90.0,
            kcal = 22.0, p = 2.5, c = 4.3, f = 0.1, fiber = 0.6,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.10, VITAMIN_B2 to 0.49, VITAMIN_B3 to 3.80,
                VITAMIN_B5 to 1.50, VITAMIN_B6 to 0.11, VITAMIN_B7 to 12.0, VITAMIN_B9 to 25.0,
                VITAMIN_B12 to 0.04, VITAMIN_C to 0.0, VITAMIN_D to 10.0, VITAMIN_E to 0.01, VITAMIN_K to 0.0,
                CALCIUM to 18.0, PHOSPHORUS to 120.0, POTASSIUM to 448.0, SODIUM to 6.0, MAGNESIUM to 9.0,
                IRON to 0.40, ZINC to 1.10, IODINE to 3.0, SELENIUM to 26.0, COPPER to 0.50, MANGANESE to 0.14
            )
        ),
        food(
            name = "Nori Seaweed (Dried Sheets)",
            category = "Vegetables",
            servingLabel = "2 sheets (5 g)",
            servingGrams = 5.0,
            kcal = 35.0, p = 5.8, c = 5.1, f = 0.3, fiber = 0.3,
            micros = mapOf(
                VITAMIN_A to 260.0, VITAMIN_B1 to 0.10, VITAMIN_B2 to 0.45, VITAMIN_B3 to 1.47,
                VITAMIN_B5 to 0.06, VITAMIN_B6 to 0.16, VITAMIN_B7 to 1.0, VITAMIN_B9 to 146.0,
                VITAMIN_B12 to 4.9, VITAMIN_C to 39.0, VITAMIN_D to 0.0, VITAMIN_E to 1.0, VITAMIN_K to 4.0,
                CALCIUM to 70.0, PHOSPHORUS to 58.0, POTASSIUM to 356.0, SODIUM to 48.0, MAGNESIUM to 2.0,
                IRON to 1.80, ZINC to 1.05, IODINE to 2320.0, SELENIUM to 0.7, COPPER to 0.26, MANGANESE to 0.31
            )
        ),

        // --- Fruits ---
        food(
            name = "Bananas",
            category = "Fruits",
            servingLabel = "1 medium banana (118 g)",
            servingGrams = 118.0,
            kcal = 89.0, p = 1.1, c = 22.8, f = 0.33, fiber = 2.6,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.07, VITAMIN_B3 to 0.67,
                VITAMIN_B5 to 0.33, VITAMIN_B6 to 0.37, VITAMIN_B7 to 2.6, VITAMIN_B9 to 20.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 8.7, VITAMIN_D to 0.0, VITAMIN_E to 0.10, VITAMIN_K to 0.5,
                CALCIUM to 5.0, PHOSPHORUS to 22.0, POTASSIUM to 358.0, SODIUM to 1.0, MAGNESIUM to 27.0,
                IRON to 0.26, ZINC to 0.15, IODINE to 3.0, SELENIUM to 1.0, COPPER to 0.08, MANGANESE to 0.27
            )
        ),
        food(
            name = "Oranges (Navel)",
            category = "Fruits",
            servingLabel = "1 medium orange (140 g)",
            servingGrams = 140.0,
            kcal = 49.0, p = 0.9, c = 12.5, f = 0.15, fiber = 2.2,
            micros = mapOf(
                VITAMIN_A to 12.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.43,
                VITAMIN_B5 to 0.26, VITAMIN_B6 to 0.08, VITAMIN_B7 to 1.0, VITAMIN_B9 to 34.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 59.1, VITAMIN_D to 0.0, VITAMIN_E to 0.15, VITAMIN_K to 0.0,
                CALCIUM to 43.0, PHOSPHORUS to 23.0, POTASSIUM to 166.0, SODIUM to 1.0, MAGNESIUM to 11.0,
                IRON to 0.13, ZINC to 0.08, IODINE to 1.0, SELENIUM to 0.5, COPPER to 0.04, MANGANESE to 0.03
            )
        ),
        food(
            name = "Kiwi (Green)",
            category = "Fruits",
            servingLabel = "2 kiwis (150 g)",
            servingGrams = 150.0,
            kcal = 61.0, p = 1.1, c = 14.7, f = 0.52, fiber = 3.0,
            micros = mapOf(
                VITAMIN_A to 4.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.34,
                VITAMIN_B5 to 0.18, VITAMIN_B6 to 0.06, VITAMIN_B7 to 0.5, VITAMIN_B9 to 25.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 92.7, VITAMIN_D to 0.0, VITAMIN_E to 1.46, VITAMIN_K to 40.3,
                CALCIUM to 34.0, PHOSPHORUS to 34.0, POTASSIUM to 312.0, SODIUM to 3.0, MAGNESIUM to 17.0,
                IRON to 0.31, ZINC to 0.14, IODINE to 1.0, SELENIUM to 0.2, COPPER to 0.13, MANGANESE to 0.10
            )
        ),
        food(
            name = "Blueberries (Fresh)",
            category = "Fruits",
            servingLabel = "1 cup (148 g)",
            servingGrams = 148.0,
            kcal = 57.0, p = 0.7, c = 14.5, f = 0.33, fiber = 2.4,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.42,
                VITAMIN_B5 to 0.12, VITAMIN_B6 to 0.05, VITAMIN_B7 to 0.8, VITAMIN_B9 to 6.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 9.7, VITAMIN_D to 0.0, VITAMIN_E to 0.57, VITAMIN_K to 19.3,
                CALCIUM to 6.0, PHOSPHORUS to 12.0, POTASSIUM to 77.0, SODIUM to 1.0, MAGNESIUM to 6.0,
                IRON to 0.28, ZINC to 0.16, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.06, MANGANESE to 0.34
            )
        ),
        food(
            name = "Strawberries (Fresh)",
            category = "Fruits",
            servingLabel = "1 cup (150 g)",
            servingGrams = 150.0,
            kcal = 32.0, p = 0.7, c = 7.7, f = 0.30, fiber = 2.0,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.39,
                VITAMIN_B5 to 0.13, VITAMIN_B6 to 0.05, VITAMIN_B7 to 1.5, VITAMIN_B9 to 24.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 58.8, VITAMIN_D to 0.0, VITAMIN_E to 0.29, VITAMIN_K to 2.2,
                CALCIUM to 16.0, PHOSPHORUS to 24.0, POTASSIUM to 153.0, SODIUM to 1.0, MAGNESIUM to 13.0,
                IRON to 0.41, ZINC to 0.14, IODINE to 13.0, SELENIUM to 0.4, COPPER to 0.05, MANGANESE to 0.39
            )
        ),
        food(
            name = "Avocado",
            category = "Fruits",
            servingLabel = "1/2 avocado (75 g)",
            servingGrams = 75.0,
            kcal = 160.0, p = 2.0, c = 8.5, f = 14.7, fiber = 6.7,
            micros = mapOf(
                VITAMIN_A to 7.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.13, VITAMIN_B3 to 1.74,
                VITAMIN_B5 to 1.39, VITAMIN_B6 to 0.26, VITAMIN_B7 to 3.6, VITAMIN_B9 to 81.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 10.0, VITAMIN_D to 0.0, VITAMIN_E to 2.07, VITAMIN_K to 21.0,
                CALCIUM to 12.0, PHOSPHORUS to 52.0, POTASSIUM to 485.0, SODIUM to 7.0, MAGNESIUM to 29.0,
                IRON to 0.55, ZINC to 0.64, IODINE to 1.0, SELENIUM to 0.4, COPPER to 0.19, MANGANESE to 0.14
            )
        ),

        // --- Nuts, Seeds, Oils & Extras ---
        food(
            name = "Almonds (Raw)",
            category = "Nuts, Seeds & Oils",
            servingLabel = "1 handful (30 g)",
            servingGrams = 30.0,
            kcal = 579.0, p = 21.2, c = 21.6, f = 49.9, fiber = 12.5,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.21, VITAMIN_B2 to 1.14, VITAMIN_B3 to 3.62,
                VITAMIN_B5 to 0.47, VITAMIN_B6 to 0.14, VITAMIN_B7 to 49.0, VITAMIN_B9 to 44.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 25.6, VITAMIN_K to 0.0,
                CALCIUM to 269.0, PHOSPHORUS to 481.0, POTASSIUM to 733.0, SODIUM to 1.0, MAGNESIUM to 270.0,
                IRON to 3.71, ZINC to 3.12, IODINE to 2.0, SELENIUM to 4.1, COPPER to 1.03, MANGANESE to 2.18
            )
        ),
        food(
            name = "Extra Virgin Olive Oil",
            category = "Nuts, Seeds & Oils",
            unit = "ml",
            servingLabel = "1 tbsp (14 ml)",
            servingGrams = 14.0,
            kcal = 884.0, p = 0.0, c = 0.0, f = 100.0,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.0, VITAMIN_B2 to 0.0, VITAMIN_B3 to 0.0,
                VITAMIN_B5 to 0.0, VITAMIN_B6 to 0.0, VITAMIN_B7 to 0.0, VITAMIN_B9 to 0.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 14.35, VITAMIN_K to 60.2,
                CALCIUM to 1.0, PHOSPHORUS to 0.0, POTASSIUM to 1.0, SODIUM to 2.0, MAGNESIUM to 0.0,
                IRON to 0.56, ZINC to 0.0, IODINE to 0.0, SELENIUM to 0.0, COPPER to 0.0, MANGANESE to 0.0
            )
        ),
        food(
            name = "Walnuts (Raw)",
            category = "Nuts, Seeds & Oils",
            servingLabel = "1 handful (30 g)",
            servingGrams = 30.0,
            kcal = 654.0, p = 15.2, c = 13.7, f = 65.2, fiber = 6.7,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.34, VITAMIN_B2 to 0.15, VITAMIN_B3 to 1.13,
                VITAMIN_B5 to 0.57, VITAMIN_B6 to 0.54, VITAMIN_B7 to 19.0, VITAMIN_B9 to 98.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 1.3, VITAMIN_D to 0.0, VITAMIN_E to 0.70, VITAMIN_K to 2.7,
                CALCIUM to 98.0, PHOSPHORUS to 346.0, POTASSIUM to 441.0, SODIUM to 2.0, MAGNESIUM to 158.0,
                IRON to 2.91, ZINC to 3.09, IODINE to 2.0, SELENIUM to 4.9, COPPER to 1.59, MANGANESE to 3.41
            )
        ),
        food(
            name = "Pumpkin Seeds (Pepitas)",
            category = "Nuts, Seeds & Oils",
            servingLabel = "2 tbsp (30 g)",
            servingGrams = 30.0,
            kcal = 559.0, p = 30.2, c = 10.7, f = 49.0, fiber = 6.0,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.27, VITAMIN_B2 to 0.15, VITAMIN_B3 to 4.99,
                VITAMIN_B5 to 0.75, VITAMIN_B6 to 0.14, VITAMIN_B7 to 6.0, VITAMIN_B9 to 58.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 1.9, VITAMIN_D to 0.0, VITAMIN_E to 2.18, VITAMIN_K to 7.3,
                CALCIUM to 46.0, PHOSPHORUS to 1233.0, POTASSIUM to 809.0, SODIUM to 7.0, MAGNESIUM to 592.0,
                IRON to 8.82, ZINC to 7.81, IODINE to 2.0, SELENIUM to 9.4, COPPER to 1.34, MANGANESE to 4.54
            )
        ),
        food(
            name = "Sunflower Seeds (Kernels)",
            category = "Nuts, Seeds & Oils",
            servingLabel = "2 tbsp (30 g)",
            servingGrams = 30.0,
            kcal = 584.0, p = 20.8, c = 20.0, f = 51.5, fiber = 8.6,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 1.48, VITAMIN_B2 to 0.36, VITAMIN_B3 to 8.34,
                VITAMIN_B5 to 1.13, VITAMIN_B6 to 1.35, VITAMIN_B7 to 66.0, VITAMIN_B9 to 227.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 1.4, VITAMIN_D to 0.0, VITAMIN_E to 35.17, VITAMIN_K to 0.0,
                CALCIUM to 78.0, PHOSPHORUS to 660.0, POTASSIUM to 645.0, SODIUM to 9.0, MAGNESIUM to 325.0,
                IRON to 5.25, ZINC to 5.0, IODINE to 2.0, SELENIUM to 53.0, COPPER to 1.80, MANGANESE to 1.95
            )
        ),
        food(
            name = "Brazil Nuts",
            category = "Nuts, Seeds & Oils",
            servingLabel = "2 nuts (10 g)",
            servingGrams = 10.0,
            kcal = 659.0, p = 14.3, c = 11.7, f = 67.1, fiber = 7.5,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.62, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.30,
                VITAMIN_B5 to 0.18, VITAMIN_B6 to 0.10, VITAMIN_B7 to 4.0, VITAMIN_B9 to 22.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.7, VITAMIN_D to 0.0, VITAMIN_E to 5.65, VITAMIN_K to 0.0,
                CALCIUM to 160.0, PHOSPHORUS to 725.0, POTASSIUM to 659.0, SODIUM to 3.0, MAGNESIUM to 376.0,
                IRON to 2.43, ZINC to 4.06, IODINE to 1.0, SELENIUM to 1917.0, COPPER to 1.74, MANGANESE to 1.22
            )
        ),
        food(
            name = "Chia Seeds",
            category = "Nuts, Seeds & Oils",
            servingLabel = "2 tbsp (28 g)",
            servingGrams = 28.0,
            kcal = 486.0, p = 16.5, c = 42.1, f = 30.7, fiber = 34.4,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.62, VITAMIN_B2 to 0.17, VITAMIN_B3 to 8.83,
                VITAMIN_B5 to 0.0, VITAMIN_B6 to 0.0, VITAMIN_B7 to 4.0, VITAMIN_B9 to 49.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 1.6, VITAMIN_D to 0.0, VITAMIN_E to 0.50, VITAMIN_K to 0.0,
                CALCIUM to 631.0, PHOSPHORUS to 860.0, POTASSIUM to 407.0, SODIUM to 16.0, MAGNESIUM to 335.0,
                IRON to 7.72, ZINC to 4.58, IODINE to 1.0, SELENIUM to 55.2, COPPER to 0.92, MANGANESE to 2.72
            )
        ),
        food(
            name = "Dark Chocolate 85% Cocoa",
            category = "Nuts, Seeds & Oils",
            servingLabel = "2 squares (20 g)",
            servingGrams = 20.0,
            kcal = 598.0, p = 7.8, c = 45.9, f = 42.6, fiber = 10.9,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.08, VITAMIN_B3 to 1.05,
                VITAMIN_B5 to 0.42, VITAMIN_B6 to 0.04, VITAMIN_B7 to 2.0, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 0.28, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.59, VITAMIN_K to 7.3,
                CALCIUM to 73.0, PHOSPHORUS to 308.0, POTASSIUM to 715.0, SODIUM to 20.0, MAGNESIUM to 228.0,
                IRON to 11.9, ZINC to 3.31, IODINE to 1.0, SELENIUM to 6.8, COPPER to 1.77, MANGANESE to 1.95
            )
        )
    )

    val initialFoods: List<FoodItem> = coreFoods + FoodSeedDataExtended.extendedFoods
}
