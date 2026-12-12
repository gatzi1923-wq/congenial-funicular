package com.nutrilearn.app.data.local.seed

import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutrientType.*

object FoodSeedDataExtended {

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

    val extendedFoods: List<FoodItem> = listOf(
        // ============================================================
        // MEAT CUTS, ORGAN MEATS & POULTRY (14)
        // ============================================================
        food(
            name = "Beef Ribeye Steak (Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 steak (220 g)",
            servingGrams = 220.0,
            kcal = 291.0, p = 24.4, c = 0.0, f = 21.0,
            micros = mapOf(
                VITAMIN_A to 5.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.21, VITAMIN_B3 to 5.9,
                VITAMIN_B5 to 0.65, VITAMIN_B6 to 0.48, VITAMIN_B7 to 3.0, VITAMIN_B9 to 8.0,
                VITAMIN_B12 to 2.75, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.45, VITAMIN_K to 9.5,
                CALCIUM to 14.0, PHOSPHORUS to 205.0, POTASSIUM to 318.0, SODIUM to 54.0, MAGNESIUM to 21.0,
                IRON to 2.35, ZINC to 5.8, IODINE to 4.0, SELENIUM to 29.0, COPPER to 0.09, MANGANESE to 0.01
            )
        ),
        food(
            name = "Ground Beef 85% Lean (Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 patty (150 g)",
            servingGrams = 150.0,
            kcal = 250.0, p = 25.9, c = 0.0, f = 15.4,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.18, VITAMIN_B3 to 5.4,
                VITAMIN_B5 to 0.62, VITAMIN_B6 to 0.39, VITAMIN_B7 to 3.0, VITAMIN_B9 to 9.0,
                VITAMIN_B12 to 2.64, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.40, VITAMIN_K to 9.0,
                CALCIUM to 18.0, PHOSPHORUS to 198.0, POTASSIUM to 318.0, SODIUM to 72.0, MAGNESIUM to 21.0,
                IRON to 2.60, ZINC to 6.3, IODINE to 4.0, SELENIUM to 21.4, COPPER to 0.08, MANGANESE to 0.01
            )
        ),
        food(
            name = "Beef Tenderloin / Filet (Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 filet (180 g)",
            servingGrams = 180.0,
            kcal = 199.0, p = 28.2, c = 0.0, f = 8.6,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.12, VITAMIN_B2 to 0.29, VITAMIN_B3 to 6.2,
                VITAMIN_B5 to 0.78, VITAMIN_B6 to 0.56, VITAMIN_B7 to 3.2, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 3.2, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.35, VITAMIN_K to 7.5,
                CALCIUM to 12.0, PHOSPHORUS to 229.0, POTASSIUM to 370.0, SODIUM to 55.0, MAGNESIUM to 26.0,
                IRON to 3.0, ZINC to 4.9, IODINE to 4.0, SELENIUM to 33.0, COPPER to 0.11, MANGANESE to 0.01
            )
        ),
        food(
            name = "Beef Chuck Roast / Brisket (Braised)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (170 g)",
            servingGrams = 170.0,
            kcal = 278.0, p = 27.6, c = 0.0, f = 17.8,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.25, VITAMIN_B3 to 4.6,
                VITAMIN_B5 to 0.68, VITAMIN_B6 to 0.38, VITAMIN_B7 to 3.0, VITAMIN_B9 to 9.0,
                VITAMIN_B12 to 3.4, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.42, VITAMIN_K to 9.0,
                CALCIUM to 16.0, PHOSPHORUS to 212.0, POTASSIUM to 310.0, SODIUM to 68.0, MAGNESIUM to 22.0,
                IRON to 3.1, ZINC to 8.4, IODINE to 4.0, SELENIUM to 28.0, COPPER to 0.11, MANGANESE to 0.02
            )
        ),
        food(
            name = "Pork Tenderloin (Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (170 g)",
            servingGrams = 170.0,
            kcal = 143.0, p = 26.2, c = 0.0, f = 3.5,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.95, VITAMIN_B2 to 0.36, VITAMIN_B3 to 7.4,
                VITAMIN_B5 to 1.15, VITAMIN_B6 to 0.74, VITAMIN_B7 to 4.5, VITAMIN_B9 to 5.0,
                VITAMIN_B12 to 0.56, VITAMIN_C to 0.0, VITAMIN_D to 0.7, VITAMIN_E to 0.25, VITAMIN_K to 7.5,
                CALCIUM to 6.0, PHOSPHORUS to 246.0, POTASSIUM to 423.0, SODIUM to 57.0, MAGNESIUM to 28.0,
                IRON to 1.15, ZINC to 2.38, IODINE to 5.0, SELENIUM to 44.0, COPPER to 0.09, MANGANESE to 0.01
            )
        ),
        food(
            name = "Pork Chop (Boneless, Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 chop (160 g)",
            servingGrams = 160.0,
            kcal = 196.0, p = 27.3, c = 0.0, f = 8.9,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.78, VITAMIN_B2 to 0.27, VITAMIN_B3 to 6.6,
                VITAMIN_B5 to 0.88, VITAMIN_B6 to 0.58, VITAMIN_B7 to 4.0, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 0.65, VITAMIN_C to 0.0, VITAMIN_D to 1.1, VITAMIN_E to 0.26, VITAMIN_K to 9.5,
                CALCIUM to 15.0, PHOSPHORUS to 228.0, POTASSIUM to 372.0, SODIUM to 60.0, MAGNESIUM to 26.0,
                IRON to 0.89, ZINC to 2.45, IODINE to 5.0, SELENIUM to 42.0, COPPER to 0.08, MANGANESE to 0.01
            )
        ),
        food(
            name = "Pork Belly (Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (100 g)",
            servingGrams = 100.0,
            kcal = 518.0, p = 9.3, c = 0.0, f = 53.0,
            micros = mapOf(
                VITAMIN_A to 4.0, VITAMIN_B1 to 0.42, VITAMIN_B2 to 0.12, VITAMIN_B3 to 3.8,
                VITAMIN_B5 to 0.45, VITAMIN_B6 to 0.22, VITAMIN_B7 to 2.5, VITAMIN_B9 to 2.0,
                VITAMIN_B12 to 0.80, VITAMIN_C to 0.0, VITAMIN_D to 1.3, VITAMIN_E to 0.35, VITAMIN_K to 12.0,
                CALCIUM to 5.0, PHOSPHORUS to 112.0, POTASSIUM to 185.0, SODIUM to 32.0, MAGNESIUM to 10.0,
                IRON to 0.52, ZINC to 1.05, IODINE to 3.0, SELENIUM to 14.0, COPPER to 0.04, MANGANESE to 0.01
            )
        ),
        food(
            name = "Lamb Chop / Leg of Lamb (Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (160 g)",
            servingGrams = 160.0,
            kcal = 258.0, p = 25.6, c = 0.0, f = 16.5,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.11, VITAMIN_B2 to 0.26, VITAMIN_B3 to 6.5,
                VITAMIN_B5 to 0.70, VITAMIN_B6 to 0.16, VITAMIN_B7 to 3.0, VITAMIN_B9 to 18.0,
                VITAMIN_B12 to 2.60, VITAMIN_C to 0.0, VITAMIN_D to 0.2, VITAMIN_E to 0.20, VITAMIN_K to 9.5,
                CALCIUM to 15.0, PHOSPHORUS to 198.0, POTASSIUM to 310.0, SODIUM to 72.0, MAGNESIUM to 24.0,
                IRON to 1.98, ZINC to 4.46, IODINE to 5.0, SELENIUM to 26.4, COPPER to 0.13, MANGANESE to 0.02
            )
        ),
        food(
            name = "Veal Cutlet (Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 cutlet (150 g)",
            servingGrams = 150.0,
            kcal = 172.0, p = 28.4, c = 0.0, f = 5.6,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.30, VITAMIN_B3 to 8.4,
                VITAMIN_B5 to 1.10, VITAMIN_B6 to 0.45, VITAMIN_B7 to 3.0, VITAMIN_B9 to 14.0,
                VITAMIN_B12 to 1.65, VITAMIN_C to 0.0, VITAMIN_D to 0.2, VITAMIN_E to 0.35, VITAMIN_K to 7.0,
                CALCIUM to 18.0, PHOSPHORUS to 232.0, POTASSIUM to 338.0, SODIUM to 82.0, MAGNESIUM to 26.0,
                IRON to 1.10, ZINC to 4.20, IODINE to 5.0, SELENIUM to 13.0, COPPER to 0.12, MANGANESE to 0.02
            )
        ),
        food(
            name = "Turkey Breast (Skinless, Cooked)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (160 g)",
            servingGrams = 160.0,
            kcal = 147.0, p = 30.1, c = 0.0, f = 2.1,
            micros = mapOf(
                VITAMIN_A to 5.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.14, VITAMIN_B3 to 11.8,
                VITAMIN_B5 to 0.89, VITAMIN_B6 to 0.81, VITAMIN_B7 to 5.0, VITAMIN_B9 to 8.0,
                VITAMIN_B12 to 0.90, VITAMIN_C to 0.0, VITAMIN_D to 0.2, VITAMIN_E to 0.15, VITAMIN_K to 4.5,
                CALCIUM to 14.0, PHOSPHORUS to 230.0, POTASSIUM to 293.0, SODIUM to 68.0, MAGNESIUM to 32.0,
                IRON to 1.07, ZINC to 1.72, IODINE to 6.0, SELENIUM to 30.2, COPPER to 0.06, MANGANESE to 0.02
            )
        ),
        food(
            name = "Duck Breast (Cooked, Skinless)",
            category = "Meat & Poultry",
            servingLabel = "1 breast (160 g)",
            servingGrams = 160.0,
            kcal = 201.0, p = 23.5, c = 0.0, f = 11.2,
            micros = mapOf(
                VITAMIN_A to 23.0, VITAMIN_B1 to 0.26, VITAMIN_B2 to 0.47, VITAMIN_B3 to 5.1,
                VITAMIN_B5 to 1.50, VITAMIN_B6 to 0.25, VITAMIN_B7 to 6.0, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 0.40, VITAMIN_C to 0.0, VITAMIN_D to 0.2, VITAMIN_E to 0.70, VITAMIN_K to 12.0,
                CALCIUM to 12.0, PHOSPHORUS to 203.0, POTASSIUM to 252.0, SODIUM to 65.0, MAGNESIUM to 20.0,
                IRON to 2.70, ZINC to 2.60, IODINE to 6.0, SELENIUM to 22.4, COPPER to 0.23, MANGANESE to 0.02
            )
        ),
        food(
            name = "Chicken Liver (Pan-Seared)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (100 g)",
            servingGrams = 100.0,
            kcal = 172.0, p = 25.8, c = 1.1, f = 6.4,
            micros = mapOf(
                VITAMIN_A to 4296.0, VITAMIN_B1 to 0.30, VITAMIN_B2 to 2.00, VITAMIN_B3 to 11.2,
                VITAMIN_B5 to 6.70, VITAMIN_B6 to 0.76, VITAMIN_B7 to 138.0, VITAMIN_B9 to 560.0,
                VITAMIN_B12 to 16.9, VITAMIN_C to 27.9, VITAMIN_D to 0.7, VITAMIN_E to 0.70, VITAMIN_K to 14.0,
                CALCIUM to 11.0, PHOSPHORUS to 405.0, POTASSIUM to 263.0, SODIUM to 76.0, MAGNESIUM to 25.0,
                IRON to 11.6, ZINC to 3.98, IODINE to 12.0, SELENIUM to 82.4, COPPER to 0.50, MANGANESE to 0.34
            )
        ),
        food(
            name = "Beef Heart (Simmered)",
            category = "Meat & Poultry",
            servingLabel = "1 serving (120 g)",
            servingGrams = 120.0,
            kcal = 165.0, p = 28.5, c = 0.2, f = 4.7,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.12, VITAMIN_B2 to 1.24, VITAMIN_B3 to 7.8,
                VITAMIN_B5 to 1.65, VITAMIN_B6 to 0.25, VITAMIN_B7 to 4.0, VITAMIN_B9 to 3.0,
                VITAMIN_B12 to 10.8, VITAMIN_C to 1.8, VITAMIN_D to 0.2, VITAMIN_E to 0.22, VITAMIN_K to 5.0,
                CALCIUM to 8.0, PHOSPHORUS to 248.0, POTASSIUM to 233.0, SODIUM to 98.0, MAGNESIUM to 25.0,
                IRON to 6.38, ZINC to 2.85, IODINE to 5.0, SELENIUM to 35.0, COPPER to 0.49, MANGANESE to 0.04
            )
        ),
        food(
            name = "Bone Broth (Beef, Simmered)",
            category = "Meat & Poultry",
            unit = "ml",
            servingLabel = "1 mug (250 ml)",
            servingGrams = 250.0,
            kcal = 32.0, p = 7.2, c = 0.2, f = 0.2,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.01, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.70,
                VITAMIN_B5 to 0.08, VITAMIN_B6 to 0.04, VITAMIN_B7 to 0.5, VITAMIN_B9 to 2.0,
                VITAMIN_B12 to 0.15, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.0, VITAMIN_K to 0.0,
                CALCIUM to 15.0, PHOSPHORUS to 34.0, POTASSIUM to 110.0, SODIUM to 180.0, MAGNESIUM to 6.0,
                IRON to 0.20, ZINC to 0.18, IODINE to 2.0, SELENIUM to 1.8, COPPER to 0.02, MANGANESE to 0.01
            )
        ),

        // ============================================================
        // SEAFOOD & EGGS (6)
        // ============================================================
        food(
            name = "Cod Fillet (Baked)",
            category = "Eggs & Seafood",
            servingLabel = "1 fillet (160 g)",
            servingGrams = 160.0,
            kcal = 105.0, p = 22.8, c = 0.0, f = 0.9,
            micros = mapOf(
                VITAMIN_A to 14.0, VITAMIN_B1 to 0.09, VITAMIN_B2 to 0.08, VITAMIN_B3 to 2.5,
                VITAMIN_B5 to 0.18, VITAMIN_B6 to 0.28, VITAMIN_B7 to 2.5, VITAMIN_B9 to 8.0,
                VITAMIN_B12 to 1.05, VITAMIN_C to 1.0, VITAMIN_D to 1.1, VITAMIN_E to 0.81, VITAMIN_K to 0.1,
                CALCIUM to 14.0, PHOSPHORUS to 138.0, POTASSIUM to 244.0, SODIUM to 78.0, MAGNESIUM to 42.0,
                IRON to 0.49, ZINC to 0.58, IODINE to 158.0, SELENIUM to 37.6, COPPER to 0.04, MANGANESE to 0.02
            )
        ),
        food(
            name = "Rainbow Trout (Baked)",
            category = "Eggs & Seafood",
            servingLabel = "1 fillet (150 g)",
            servingGrams = 150.0,
            kcal = 168.0, p = 23.8, c = 0.0, f = 7.2,
            micros = mapOf(
                VITAMIN_A to 86.0, VITAMIN_B1 to 0.22, VITAMIN_B2 to 0.11, VITAMIN_B3 to 8.8,
                VITAMIN_B5 to 2.24, VITAMIN_B6 to 0.41, VITAMIN_B7 to 5.0, VITAMIN_B9 to 19.0,
                VITAMIN_B12 to 6.30, VITAMIN_C to 2.9, VITAMIN_D to 19.0, VITAMIN_E to 2.77, VITAMIN_K to 0.1,
                CALCIUM to 86.0, PHOSPHORUS to 271.0, POTASSIUM to 448.0, SODIUM to 56.0, MAGNESIUM to 32.0,
                IRON to 0.35, ZINC to 0.49, IODINE to 15.0, SELENIUM to 16.2, COPPER to 0.06, MANGANESE to 0.02
            )
        ),
        food(
            name = "Herring (Baked / Pickled)",
            category = "Eggs & Seafood",
            servingLabel = "1 fillet (120 g)",
            servingGrams = 120.0,
            kcal = 203.0, p = 23.0, c = 0.0, f = 11.6,
            micros = mapOf(
                VITAMIN_A to 36.0, VITAMIN_B1 to 0.11, VITAMIN_B2 to 0.30, VITAMIN_B3 to 4.1,
                VITAMIN_B5 to 0.78, VITAMIN_B6 to 0.35, VITAMIN_B7 to 5.0, VITAMIN_B9 to 12.0,
                VITAMIN_B12 to 13.1, VITAMIN_C to 0.7, VITAMIN_D to 5.4, VITAMIN_E to 1.37, VITAMIN_K to 0.1,
                CALCIUM to 74.0, PHOSPHORUS to 303.0, POTASSIUM to 419.0, SODIUM to 115.0, MAGNESIUM to 41.0,
                IRON to 1.41, ZINC to 1.27, IODINE to 52.0, SELENIUM to 46.8, COPPER to 0.12, MANGANESE to 0.04
            )
        ),
        food(
            name = "Shrimp / Prawns (Cooked)",
            category = "Eggs & Seafood",
            servingLabel = "1 serving (120 g)",
            servingGrams = 120.0,
            kcal = 99.0, p = 24.0, c = 0.2, f = 0.3,
            micros = mapOf(
                VITAMIN_A to 90.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.02, VITAMIN_B3 to 2.6,
                VITAMIN_B5 to 0.39, VITAMIN_B6 to 0.24, VITAMIN_B7 to 2.0, VITAMIN_B9 to 24.0,
                VITAMIN_B12 to 1.66, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 2.20, VITAMIN_K to 0.4,
                CALCIUM to 70.0, PHOSPHORUS to 237.0, POTASSIUM to 259.0, SODIUM to 111.0, MAGNESIUM to 39.0,
                IRON to 0.51, ZINC to 1.64, IODINE to 40.0, SELENIUM to 49.5, COPPER to 0.39, MANGANESE to 0.03
            )
        ),
        food(
            name = "Oysters (Cooked)",
            category = "Eggs & Seafood",
            servingLabel = "6 oysters (85 g)",
            servingGrams = 85.0,
            kcal = 102.0, p = 11.4, c = 5.5, f = 3.4,
            micros = mapOf(
                VITAMIN_A to 10.0, VITAMIN_B1 to 0.15, VITAMIN_B2 to 0.14, VITAMIN_B3 to 2.0,
                VITAMIN_B5 to 0.34, VITAMIN_B6 to 0.08, VITAMIN_B7 to 10.0, VITAMIN_B9 to 15.0,
                VITAMIN_B12 to 28.8, VITAMIN_C to 7.4, VITAMIN_D to 1.0, VITAMIN_E to 1.2, VITAMIN_K to 0.2,
                CALCIUM to 62.0, PHOSPHORUS to 198.0, POTASSIUM to 245.0, SODIUM to 176.0, MAGNESIUM to 44.0,
                IRON to 7.80, ZINC to 61.0, IODINE to 93.0, SELENIUM to 77.0, COPPER to 4.45, MANGANESE to 0.65
            )
        ),
        food(
            name = "Egg Yolks (Soft-Boiled)",
            category = "Eggs & Seafood",
            servingLabel = "3 yolks (51 g)",
            servingGrams = 51.0,
            kcal = 322.0, p = 15.9, c = 3.6, f = 26.5,
            micros = mapOf(
                VITAMIN_A to 381.0, VITAMIN_B1 to 0.18, VITAMIN_B2 to 0.53, VITAMIN_B3 to 0.02,
                VITAMIN_B5 to 2.99, VITAMIN_B6 to 0.35, VITAMIN_B7 to 53.0, VITAMIN_B9 to 146.0,
                VITAMIN_B12 to 1.95, VITAMIN_C to 0.0, VITAMIN_D to 5.4, VITAMIN_E to 2.58, VITAMIN_K to 32.0,
                CALCIUM to 129.0, PHOSPHORUS to 390.0, POTASSIUM to 109.0, SODIUM to 48.0, MAGNESIUM to 5.0,
                IRON to 2.73, ZINC to 2.30, IODINE to 110.0, SELENIUM to 56.0, COPPER to 0.08, MANGANESE to 0.06
            )
        ),

        // ============================================================
        // DAIRY (12)
        // ============================================================
        food(
            name = "Quark (Magerquark 0.2% Fat)",
            category = "Dairy",
            servingLabel = "1 bowl (250 g)",
            servingGrams = 250.0,
            kcal = 68.0, p = 12.2, c = 4.0, f = 0.2,
            micros = mapOf(
                VITAMIN_A to 4.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.30, VITAMIN_B3 to 0.16,
                VITAMIN_B5 to 0.45, VITAMIN_B6 to 0.06, VITAMIN_B7 to 4.0, VITAMIN_B9 to 16.0,
                VITAMIN_B12 to 0.85, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.02, VITAMIN_K to 0.6,
                CALCIUM to 120.0, PHOSPHORUS to 175.0, POTASSIUM to 128.0, SODIUM to 38.0, MAGNESIUM to 12.0,
                IRON to 0.15, ZINC to 0.55, IODINE to 24.0, SELENIUM to 10.0, COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        food(
            name = "Quark (Speisequark 20% Fat)",
            category = "Dairy",
            servingLabel = "1 bowl (200 g)",
            servingGrams = 200.0,
            kcal = 109.0, p = 11.1, c = 3.6, f = 5.1,
            micros = mapOf(
                VITAMIN_A to 55.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.27, VITAMIN_B3 to 0.15,
                VITAMIN_B5 to 0.42, VITAMIN_B6 to 0.06, VITAMIN_B7 to 3.8, VITAMIN_B9 to 15.0,
                VITAMIN_B12 to 0.80, VITAMIN_C to 0.0, VITAMIN_D to 0.1, VITAMIN_E to 0.12, VITAMIN_K to 6.5,
                CALCIUM to 108.0, PHOSPHORUS to 160.0, POTASSIUM to 118.0, SODIUM to 36.0, MAGNESIUM to 10.0,
                IRON to 0.14, ZINC to 0.52, IODINE to 22.0, SELENIUM to 9.0, COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        food(
            name = "Skyr (Plain Icelandic Yogurt)",
            category = "Dairy",
            servingLabel = "1 cup (200 g)",
            servingGrams = 200.0,
            kcal = 63.0, p = 11.0, c = 4.0, f = 0.2,
            micros = mapOf(
                VITAMIN_A to 5.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.26, VITAMIN_B3 to 0.15,
                VITAMIN_B5 to 0.40, VITAMIN_B6 to 0.05, VITAMIN_B7 to 3.5, VITAMIN_B9 to 14.0,
                VITAMIN_B12 to 0.72, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.02, VITAMIN_K to 0.6,
                CALCIUM to 150.0, PHOSPHORUS to 165.0, POTASSIUM to 145.0, SODIUM to 40.0, MAGNESIUM to 11.0,
                IRON to 0.08, ZINC to 0.58, IODINE to 28.0, SELENIUM to 9.5, COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        food(
            name = "Kefir (Whole Milk, Plain)",
            category = "Dairy",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 64.0, p = 3.6, c = 4.5, f = 3.5,
            micros = mapOf(
                VITAMIN_A to 44.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.17, VITAMIN_B3 to 0.09,
                VITAMIN_B5 to 0.36, VITAMIN_B6 to 0.05, VITAMIN_B7 to 3.0, VITAMIN_B9 to 9.0,
                VITAMIN_B12 to 0.40, VITAMIN_C to 0.2, VITAMIN_D to 0.15, VITAMIN_E to 0.07, VITAMIN_K to 3.5,
                CALCIUM to 120.0, PHOSPHORUS to 98.0, POTASSIUM to 154.0, SODIUM to 48.0, MAGNESIUM to 12.0,
                IRON to 0.04, ZINC to 0.45, IODINE to 30.0, SELENIUM to 3.6, COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        food(
            name = "Buttermilk (Cultured 1%)",
            category = "Dairy",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 40.0, p = 3.3, c = 4.8, f = 0.9,
            micros = mapOf(
                VITAMIN_A to 14.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.15, VITAMIN_B3 to 0.06,
                VITAMIN_B5 to 0.28, VITAMIN_B6 to 0.03, VITAMIN_B7 to 2.5, VITAMIN_B9 to 5.0,
                VITAMIN_B12 to 0.22, VITAMIN_C to 1.0, VITAMIN_D to 0.05, VITAMIN_E to 0.02, VITAMIN_K to 1.2,
                CALCIUM to 116.0, PHOSPHORUS to 89.0, POTASSIUM to 151.0, SODIUM to 105.0, MAGNESIUM to 11.0,
                IRON to 0.05, ZINC to 0.42, IODINE to 26.0, SELENIUM to 2.0, COPPER to 0.01, MANGANESE to 0.0
            )
        ),
        food(
            name = "Mozzarella (Fresh)",
            category = "Dairy",
            servingLabel = "1 ball (125 g)",
            servingGrams = 125.0,
            kcal = 280.0, p = 22.2, c = 2.2, f = 20.0,
            micros = mapOf(
                VITAMIN_A to 179.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.28, VITAMIN_B3 to 0.10,
                VITAMIN_B5 to 0.14, VITAMIN_B6 to 0.04, VITAMIN_B7 to 2.5, VITAMIN_B9 to 7.0,
                VITAMIN_B12 to 2.28, VITAMIN_C to 0.0, VITAMIN_D to 0.4, VITAMIN_E to 0.19, VITAMIN_K to 10.0,
                CALCIUM to 505.0, PHOSPHORUS to 354.0, POTASSIUM to 76.0, SODIUM to 486.0, MAGNESIUM to 20.0,
                IRON to 0.44, ZINC to 2.92, IODINE to 30.0, SELENIUM to 17.0, COPPER to 0.02, MANGANESE to 0.03
            )
        ),
        food(
            name = "Feta Cheese (Sheep & Goat)",
            category = "Dairy",
            servingLabel = "1 portion (50 g)",
            servingGrams = 50.0,
            kcal = 264.0, p = 14.2, c = 4.1, f = 21.3,
            micros = mapOf(
                VITAMIN_A to 125.0, VITAMIN_B1 to 0.15, VITAMIN_B2 to 0.84, VITAMIN_B3 to 0.99,
                VITAMIN_B5 to 0.97, VITAMIN_B6 to 0.42, VITAMIN_B7 to 2.5, VITAMIN_B9 to 32.0,
                VITAMIN_B12 to 1.69, VITAMIN_C to 0.0, VITAMIN_D to 0.4, VITAMIN_E to 0.18, VITAMIN_K to 14.0,
                CALCIUM to 493.0, PHOSPHORUS to 337.0, POTASSIUM to 62.0, SODIUM to 917.0, MAGNESIUM to 19.0,
                IRON to 0.65, ZINC to 2.88, IODINE to 32.0, SELENIUM to 15.0, COPPER to 0.03, MANGANESE to 0.03
            )
        ),
        food(
            name = "Parmesan Cheese (Parmigiano-Reggiano)",
            category = "Dairy",
            servingLabel = "2 tbsp grated (20 g)",
            servingGrams = 20.0,
            kcal = 420.0, p = 38.5, c = 0.0, f = 28.6,
            micros = mapOf(
                VITAMIN_A to 264.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.36, VITAMIN_B3 to 0.11,
                VITAMIN_B5 to 0.45, VITAMIN_B6 to 0.09, VITAMIN_B7 to 3.5, VITAMIN_B9 to 8.0,
                VITAMIN_B12 to 1.40, VITAMIN_C to 0.0, VITAMIN_D to 0.5, VITAMIN_E to 0.50, VITAMIN_K to 18.0,
                CALCIUM to 1184.0, PHOSPHORUS to 694.0, POTASSIUM to 125.0, SODIUM to 1376.0, MAGNESIUM to 44.0,
                IRON to 0.82, ZINC to 3.19, IODINE to 45.0, SELENIUM to 22.5, COPPER to 0.04, MANGANESE to 0.02
            )
        ),
        food(
            name = "Gouda Cheese",
            category = "Dairy",
            servingLabel = "2 slices (50 g)",
            servingGrams = 50.0,
            kcal = 356.0, p = 24.9, c = 2.2, f = 27.4,
            micros = mapOf(
                VITAMIN_A to 165.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.33, VITAMIN_B3 to 0.06,
                VITAMIN_B5 to 0.34, VITAMIN_B6 to 0.08, VITAMIN_B7 to 3.2, VITAMIN_B9 to 21.0,
                VITAMIN_B12 to 1.54, VITAMIN_C to 0.0, VITAMIN_D to 0.5, VITAMIN_E to 0.35, VITAMIN_K to 68.0,
                CALCIUM to 700.0, PHOSPHORUS to 546.0, POTASSIUM to 121.0, SODIUM to 819.0, MAGNESIUM to 29.0,
                IRON to 0.24, ZINC to 3.90, IODINE to 35.0, SELENIUM to 14.5, COPPER to 0.04, MANGANESE to 0.01
            )
        ),
        food(
            name = "Cream Cheese (Frischkäse)",
            category = "Dairy",
            servingLabel = "2 tbsp (30 g)",
            servingGrams = 30.0,
            kcal = 290.0, p = 6.2, c = 4.1, f = 28.0,
            micros = mapOf(
                VITAMIN_A to 280.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.19, VITAMIN_B3 to 0.14,
                VITAMIN_B5 to 0.52, VITAMIN_B6 to 0.05, VITAMIN_B7 to 2.0, VITAMIN_B9 to 11.0,
                VITAMIN_B12 to 0.42, VITAMIN_C to 0.0, VITAMIN_D to 0.4, VITAMIN_E to 0.65, VITAMIN_K to 10.0,
                CALCIUM to 98.0, PHOSPHORUS to 106.0, POTASSIUM to 138.0, SODIUM to 321.0, MAGNESIUM to 9.0,
                IRON to 0.38, ZINC to 0.51, IODINE to 22.0, SELENIUM to 8.6, COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        food(
            name = "Grass-Fed Butter",
            category = "Dairy",
            servingLabel = "1 tbsp (14 g)",
            servingGrams = 14.0,
            kcal = 717.0, p = 0.85, c = 0.06, f = 81.1,
            micros = mapOf(
                VITAMIN_A to 684.0, VITAMIN_B1 to 0.01, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.04,
                VITAMIN_B5 to 0.11, VITAMIN_B6 to 0.0, VITAMIN_B7 to 0.2, VITAMIN_B9 to 3.0,
                VITAMIN_B12 to 0.17, VITAMIN_C to 0.0, VITAMIN_D to 1.5, VITAMIN_E to 2.32, VITAMIN_K to 21.0,
                CALCIUM to 24.0, PHOSPHORUS to 24.0, POTASSIUM to 24.0, SODIUM to 11.0, MAGNESIUM to 2.0,
                IRON to 0.02, ZINC to 0.09, IODINE to 15.0, SELENIUM to 1.0, COPPER to 0.0, MANGANESE to 0.0
            )
        ),
        food(
            name = "Heavy Whipping Cream 30%",
            category = "Dairy",
            unit = "ml",
            servingLabel = "2 tbsp (30 ml)",
            servingGrams = 30.0,
            kcal = 292.0, p = 2.4, c = 3.2, f = 30.0,
            micros = mapOf(
                VITAMIN_A to 320.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.14, VITAMIN_B3 to 0.04,
                VITAMIN_B5 to 0.26, VITAMIN_B6 to 0.03, VITAMIN_B7 to 2.0, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 0.18, VITAMIN_C to 0.6, VITAMIN_D to 0.8, VITAMIN_E to 0.90, VITAMIN_K to 10.5,
                CALCIUM to 75.0, PHOSPHORUS to 65.0, POTASSIUM to 95.0, SODIUM to 30.0, MAGNESIUM to 7.0,
                IRON to 0.05, ZINC to 0.25, IODINE to 18.0, SELENIUM to 1.2, COPPER to 0.01, MANGANESE to 0.0
            )
        ),

        // ============================================================
        // VEGETABLES (20)
        // ============================================================
        food(
            name = "Zucchini (Raw / Grilled)",
            category = "Vegetables",
            servingLabel = "1 medium (190 g)",
            servingGrams = 190.0,
            kcal = 17.0, p = 1.2, c = 3.1, f = 0.3, fiber = 1.0,
            micros = mapOf(
                VITAMIN_A to 10.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.09, VITAMIN_B3 to 0.45,
                VITAMIN_B5 to 0.20, VITAMIN_B6 to 0.16, VITAMIN_B7 to 1.2, VITAMIN_B9 to 24.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 17.9, VITAMIN_D to 0.0, VITAMIN_E to 0.12, VITAMIN_K to 4.3,
                CALCIUM to 16.0, PHOSPHORUS to 38.0, POTASSIUM to 261.0, SODIUM to 8.0, MAGNESIUM to 18.0,
                IRON to 0.37, ZINC to 0.32, IODINE to 2.0, SELENIUM to 0.2, COPPER to 0.05, MANGANESE to 0.18
            )
        ),
        food(
            name = "Cucumber (with Peel)",
            category = "Vegetables",
            servingLabel = "1/2 cucumber (150 g)",
            servingGrams = 150.0,
            kcal = 15.0, p = 0.7, c = 3.6, f = 0.1, fiber = 0.5,
            micros = mapOf(
                VITAMIN_A to 5.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.10,
                VITAMIN_B5 to 0.26, VITAMIN_B6 to 0.04, VITAMIN_B7 to 0.9, VITAMIN_B9 to 7.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 2.8, VITAMIN_D to 0.0, VITAMIN_E to 0.03, VITAMIN_K to 16.4,
                CALCIUM to 16.0, PHOSPHORUS to 24.0, POTASSIUM to 147.0, SODIUM to 2.0, MAGNESIUM to 13.0,
                IRON to 0.28, ZINC to 0.20, IODINE to 1.5, SELENIUM to 0.3, COPPER to 0.04, MANGANESE to 0.08
            )
        ),
        food(
            name = "Cauliflower (Steamed)",
            category = "Vegetables",
            servingLabel = "1.5 cups (150 g)",
            servingGrams = 150.0,
            kcal = 23.0, p = 1.8, c = 4.1, f = 0.45, fiber = 2.3,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.41,
                VITAMIN_B5 to 0.51, VITAMIN_B6 to 0.17, VITAMIN_B7 to 1.5, VITAMIN_B9 to 44.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 44.3, VITAMIN_D to 0.0, VITAMIN_E to 0.07, VITAMIN_K to 13.8,
                CALCIUM to 16.0, PHOSPHORUS to 32.0, POTASSIUM to 142.0, SODIUM to 15.0, MAGNESIUM to 9.0,
                IRON to 0.32, ZINC to 0.17, IODINE to 1.0, SELENIUM to 0.6, COPPER to 0.02, MANGANESE to 0.13
            )
        ),
        food(
            name = "Brussels Sprouts (Roasted)",
            category = "Vegetables",
            servingLabel = "1 cup (150 g)",
            servingGrams = 150.0,
            kcal = 43.0, p = 3.4, c = 8.9, f = 0.3, fiber = 3.8,
            micros = mapOf(
                VITAMIN_A to 38.0, VITAMIN_B1 to 0.14, VITAMIN_B2 to 0.09, VITAMIN_B3 to 0.74,
                VITAMIN_B5 to 0.31, VITAMIN_B6 to 0.22, VITAMIN_B7 to 0.4, VITAMIN_B9 to 61.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 85.0, VITAMIN_D to 0.0, VITAMIN_E to 0.88, VITAMIN_K to 177.0,
                CALCIUM to 42.0, PHOSPHORUS to 69.0, POTASSIUM to 389.0, SODIUM to 25.0, MAGNESIUM to 23.0,
                IRON to 1.40, ZINC to 0.42, IODINE to 2.0, SELENIUM to 1.6, COPPER to 0.07, MANGANESE to 0.34
            )
        ),
        food(
            name = "Asparagus (Steamed)",
            category = "Vegetables",
            servingLabel = "8 spears (140 g)",
            servingGrams = 140.0,
            kcal = 22.0, p = 2.4, c = 4.1, f = 0.2, fiber = 2.0,
            micros = mapOf(
                VITAMIN_A to 50.0, VITAMIN_B1 to 0.16, VITAMIN_B2 to 0.14, VITAMIN_B3 to 1.08,
                VITAMIN_B5 to 0.22, VITAMIN_B6 to 0.08, VITAMIN_B7 to 2.0, VITAMIN_B9 to 149.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 7.7, VITAMIN_D to 0.0, VITAMIN_E to 1.50, VITAMIN_K to 50.6,
                CALCIUM to 23.0, PHOSPHORUS to 54.0, POTASSIUM to 224.0, SODIUM to 14.0, MAGNESIUM to 14.0,
                IRON to 0.91, ZINC to 0.60, IODINE to 1.5, SELENIUM to 6.1, COPPER to 0.17, MANGANESE to 0.15
            )
        ),
        food(
            name = "Green Beans (Steamed)",
            category = "Vegetables",
            servingLabel = "1.5 cups (150 g)",
            servingGrams = 150.0,
            kcal = 35.0, p = 1.9, c = 7.9, f = 0.3, fiber = 3.2,
            micros = mapOf(
                VITAMIN_A to 32.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.10, VITAMIN_B3 to 0.61,
                VITAMIN_B5 to 0.07, VITAMIN_B6 to 0.06, VITAMIN_B7 to 1.0, VITAMIN_B9 to 33.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 9.7, VITAMIN_D to 0.0, VITAMIN_E to 0.45, VITAMIN_K to 47.9,
                CALCIUM to 44.0, PHOSPHORUS to 29.0, POTASSIUM to 146.0, SODIUM to 1.0, MAGNESIUM to 18.0,
                IRON to 0.65, ZINC to 0.25, IODINE to 2.0, SELENIUM to 0.4, COPPER to 0.06, MANGANESE to 0.29
            )
        ),
        food(
            name = "Green Peas (Cooked)",
            category = "Vegetables",
            servingLabel = "1 cup (160 g)",
            servingGrams = 160.0,
            kcal = 84.0, p = 5.4, c = 15.6, f = 0.2, fiber = 5.5,
            micros = mapOf(
                VITAMIN_A to 40.0, VITAMIN_B1 to 0.26, VITAMIN_B2 to 0.15, VITAMIN_B3 to 2.02,
                VITAMIN_B5 to 0.15, VITAMIN_B6 to 0.22, VITAMIN_B7 to 2.0, VITAMIN_B9 to 63.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 14.2, VITAMIN_D to 0.0, VITAMIN_E to 0.14, VITAMIN_K to 25.9,
                CALCIUM to 27.0, PHOSPHORUS to 117.0, POTASSIUM to 271.0, SODIUM to 3.0, MAGNESIUM to 39.0,
                IRON to 1.54, ZINC to 1.19, IODINE to 2.0, SELENIUM to 1.9, COPPER to 0.17, MANGANESE to 0.53
            )
        ),
        food(
            name = "Beets / Beetroot (Boiled)",
            category = "Vegetables",
            servingLabel = "1 cup sliced (170 g)",
            servingGrams = 170.0,
            kcal = 44.0, p = 1.7, c = 10.0, f = 0.18, fiber = 2.0,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.33,
                VITAMIN_B5 to 0.15, VITAMIN_B6 to 0.07, VITAMIN_B7 to 0.5, VITAMIN_B9 to 80.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 3.6, VITAMIN_D to 0.0, VITAMIN_E to 0.04, VITAMIN_K to 0.2,
                CALCIUM to 16.0, PHOSPHORUS to 38.0, POTASSIUM to 305.0, SODIUM to 77.0, MAGNESIUM to 23.0,
                IRON to 0.79, ZINC to 0.35, IODINE to 1.5, SELENIUM to 0.7, COPPER to 0.07, MANGANESE to 0.33
            )
        ),
        food(
            name = "Red Cabbage (Raw)",
            category = "Vegetables",
            servingLabel = "1.5 cups shredded (110 g)",
            servingGrams = 110.0,
            kcal = 31.0, p = 1.4, c = 7.4, f = 0.16, fiber = 2.1,
            micros = mapOf(
                VITAMIN_A to 56.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.07, VITAMIN_B3 to 0.42,
                VITAMIN_B5 to 0.15, VITAMIN_B6 to 0.21, VITAMIN_B7 to 0.8, VITAMIN_B9 to 18.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 57.0, VITAMIN_D to 0.0, VITAMIN_E to 0.11, VITAMIN_K to 38.2,
                CALCIUM to 45.0, PHOSPHORUS to 30.0, POTASSIUM to 243.0, SODIUM to 27.0, MAGNESIUM to 16.0,
                IRON to 0.80, ZINC to 0.22, IODINE to 2.0, SELENIUM to 0.6, COPPER to 0.02, MANGANESE to 0.24
            )
        ),
        food(
            name = "Green / White Cabbage (Raw)",
            category = "Vegetables",
            servingLabel = "1.5 cups shredded (110 g)",
            servingGrams = 110.0,
            kcal = 25.0, p = 1.3, c = 5.8, f = 0.1, fiber = 2.5,
            micros = mapOf(
                VITAMIN_A to 5.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.23,
                VITAMIN_B5 to 0.21, VITAMIN_B6 to 0.12, VITAMIN_B7 to 0.8, VITAMIN_B9 to 43.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 36.6, VITAMIN_D to 0.0, VITAMIN_E to 0.15, VITAMIN_K to 76.0,
                CALCIUM to 40.0, PHOSPHORUS to 26.0, POTASSIUM to 170.0, SODIUM to 18.0, MAGNESIUM to 12.0,
                IRON to 0.47, ZINC to 0.18, IODINE to 2.0, SELENIUM to 0.3, COPPER to 0.02, MANGANESE to 0.16
            )
        ),
        food(
            name = "Arugula / Rocket (Raw)",
            category = "Vegetables",
            servingLabel = "2 cups (40 g)",
            servingGrams = 40.0,
            kcal = 25.0, p = 2.6, c = 3.7, f = 0.7, fiber = 1.6,
            micros = mapOf(
                VITAMIN_A to 119.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.09, VITAMIN_B3 to 0.31,
                VITAMIN_B5 to 0.44, VITAMIN_B6 to 0.07, VITAMIN_B7 to 1.0, VITAMIN_B9 to 97.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 15.0, VITAMIN_D to 0.0, VITAMIN_E to 0.43, VITAMIN_K to 108.6,
                CALCIUM to 160.0, PHOSPHORUS to 52.0, POTASSIUM to 369.0, SODIUM to 27.0, MAGNESIUM to 47.0,
                IRON to 1.46, ZINC to 0.47, IODINE to 3.0, SELENIUM to 0.3, COPPER to 0.08, MANGANESE to 0.32
            )
        ),
        food(
            name = "Romaine Lettuce (Raw)",
            category = "Vegetables",
            servingLabel = "2 cups (95 g)",
            servingGrams = 95.0,
            kcal = 17.0, p = 1.2, c = 3.3, f = 0.3, fiber = 2.1,
            micros = mapOf(
                VITAMIN_A to 436.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.07, VITAMIN_B3 to 0.31,
                VITAMIN_B5 to 0.14, VITAMIN_B6 to 0.07, VITAMIN_B7 to 1.0, VITAMIN_B9 to 136.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 4.0, VITAMIN_D to 0.0, VITAMIN_E to 0.13, VITAMIN_K to 102.5,
                CALCIUM to 33.0, PHOSPHORUS to 30.0, POTASSIUM to 247.0, SODIUM to 8.0, MAGNESIUM to 14.0,
                IRON to 0.97, ZINC to 0.23, IODINE to 2.0, SELENIUM to 0.4, COPPER to 0.05, MANGANESE to 0.16
            )
        ),
        food(
            name = "Swiss Chard (Cooked)",
            category = "Vegetables",
            servingLabel = "1 cup (175 g)",
            servingGrams = 175.0,
            kcal = 20.0, p = 1.9, c = 4.1, f = 0.08, fiber = 2.1,
            micros = mapOf(
                VITAMIN_A to 306.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.09, VITAMIN_B3 to 0.36,
                VITAMIN_B5 to 0.16, VITAMIN_B6 to 0.09, VITAMIN_B7 to 1.0, VITAMIN_B9 to 9.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 18.0, VITAMIN_D to 0.0, VITAMIN_E to 1.89, VITAMIN_K to 327.0,
                CALCIUM to 58.0, PHOSPHORUS to 33.0, POTASSIUM to 549.0, SODIUM to 179.0, MAGNESIUM to 86.0,
                IRON to 2.26, ZINC to 0.33, IODINE to 4.0, SELENIUM to 0.9, COPPER to 0.16, MANGANESE to 0.33
            )
        ),
        food(
            name = "Butternut Squash / Pumpkin (Roasted)",
            category = "Vegetables",
            servingLabel = "1 cup cubed (180 g)",
            servingGrams = 180.0,
            kcal = 40.0, p = 0.9, c = 10.5, f = 0.09, fiber = 3.2,
            micros = mapOf(
                VITAMIN_A to 558.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.97,
                VITAMIN_B5 to 0.36, VITAMIN_B6 to 0.12, VITAMIN_B7 to 0.8, VITAMIN_B9 to 19.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 15.1, VITAMIN_D to 0.0, VITAMIN_E to 1.29, VITAMIN_K to 1.1,
                CALCIUM to 41.0, PHOSPHORUS to 27.0, POTASSIUM to 284.0, SODIUM to 4.0, MAGNESIUM to 29.0,
                IRON to 0.60, ZINC to 0.13, IODINE to 1.0, SELENIUM to 0.5, COPPER to 0.07, MANGANESE to 0.17
            )
        ),
        food(
            name = "Eggplant / Aubergine (Roasted)",
            category = "Vegetables",
            servingLabel = "1 cup (150 g)",
            servingGrams = 150.0,
            kcal = 35.0, p = 0.8, c = 8.7, f = 0.23, fiber = 2.5,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.08, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.60,
                VITAMIN_B5 to 0.08, VITAMIN_B6 to 0.09, VITAMIN_B7 to 0.6, VITAMIN_B9 to 14.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 1.3, VITAMIN_D to 0.0, VITAMIN_E to 0.41, VITAMIN_K to 2.9,
                CALCIUM to 6.0, PHOSPHORUS to 15.0, POTASSIUM to 123.0, SODIUM to 1.0, MAGNESIUM to 11.0,
                IRON to 0.25, ZINC to 0.12, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.06, MANGANESE to 0.11
            )
        ),
        food(
            name = "Celery (Raw)",
            category = "Vegetables",
            servingLabel = "2 stalks (80 g)",
            servingGrams = 80.0,
            kcal = 14.0, p = 0.7, c = 3.0, f = 0.17, fiber = 1.6,
            micros = mapOf(
                VITAMIN_A to 22.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.06, VITAMIN_B3 to 0.32,
                VITAMIN_B5 to 0.25, VITAMIN_B6 to 0.07, VITAMIN_B7 to 0.5, VITAMIN_B9 to 36.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 3.1, VITAMIN_D to 0.0, VITAMIN_E to 0.27, VITAMIN_K to 29.3,
                CALCIUM to 40.0, PHOSPHORUS to 24.0, POTASSIUM to 260.0, SODIUM to 80.0, MAGNESIUM to 11.0,
                IRON to 0.20, ZINC to 0.13, IODINE to 2.0, SELENIUM to 0.4, COPPER to 0.04, MANGANESE to 0.10
            )
        ),
        food(
            name = "Yellow Onion (Raw)",
            category = "Vegetables",
            servingLabel = "1 medium onion (110 g)",
            servingGrams = 110.0,
            kcal = 40.0, p = 1.1, c = 9.3, f = 0.1, fiber = 1.7,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.12,
                VITAMIN_B5 to 0.12, VITAMIN_B6 to 0.12, VITAMIN_B7 to 1.0, VITAMIN_B9 to 19.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 7.4, VITAMIN_D to 0.0, VITAMIN_E to 0.02, VITAMIN_K to 0.4,
                CALCIUM to 23.0, PHOSPHORUS to 29.0, POTASSIUM to 146.0, SODIUM to 4.0, MAGNESIUM to 10.0,
                IRON to 0.21, ZINC to 0.17, IODINE to 1.5, SELENIUM to 0.5, COPPER to 0.04, MANGANESE to 0.13
            )
        ),
        food(
            name = "Garlic (Raw)",
            category = "Vegetables",
            servingLabel = "3 cloves (10 g)",
            servingGrams = 10.0,
            kcal = 149.0, p = 6.4, c = 33.1, f = 0.5, fiber = 2.1,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.20, VITAMIN_B2 to 0.11, VITAMIN_B3 to 0.70,
                VITAMIN_B5 to 0.60, VITAMIN_B6 to 1.24, VITAMIN_B7 to 1.5, VITAMIN_B9 to 3.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 31.2, VITAMIN_D to 0.0, VITAMIN_E to 0.08, VITAMIN_K to 1.7,
                CALCIUM to 181.0, PHOSPHORUS to 153.0, POTASSIUM to 401.0, SODIUM to 17.0, MAGNESIUM to 25.0,
                IRON to 1.70, ZINC to 1.16, IODINE to 3.0, SELENIUM to 14.2, COPPER to 0.30, MANGANESE to 1.67
            )
        ),
        food(
            name = "Leek (Cooked)",
            category = "Vegetables",
            servingLabel = "1 cup (105 g)",
            servingGrams = 105.0,
            kcal = 31.0, p = 0.8, c = 7.6, f = 0.2, fiber = 1.0,
            micros = mapOf(
                VITAMIN_A to 41.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.20,
                VITAMIN_B5 to 0.07, VITAMIN_B6 to 0.11, VITAMIN_B7 to 0.5, VITAMIN_B9 to 24.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 4.2, VITAMIN_D to 0.0, VITAMIN_E to 0.50, VITAMIN_K to 25.4,
                CALCIUM to 30.0, PHOSPHORUS to 17.0, POTASSIUM to 87.0, SODIUM to 10.0, MAGNESIUM to 14.0,
                IRON to 1.10, ZINC to 0.06, IODINE to 2.0, SELENIUM to 0.5, COPPER to 0.06, MANGANESE to 0.25
            )
        ),
        food(
            name = "Radishes (Raw)",
            category = "Vegetables",
            servingLabel = "1 cup sliced (115 g)",
            servingGrams = 115.0,
            kcal = 16.0, p = 0.7, c = 3.4, f = 0.1, fiber = 1.6,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.01, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.25,
                VITAMIN_B5 to 0.17, VITAMIN_B6 to 0.07, VITAMIN_B7 to 0.5, VITAMIN_B9 to 25.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 14.8, VITAMIN_D to 0.0, VITAMIN_E to 0.0, VITAMIN_K to 1.3,
                CALCIUM to 25.0, PHOSPHORUS to 20.0, POTASSIUM to 233.0, SODIUM to 39.0, MAGNESIUM to 10.0,
                IRON to 0.34, ZINC to 0.28, IODINE to 1.5, SELENIUM to 0.6, COPPER to 0.05, MANGANESE to 0.07
            )
        ),

        // ============================================================
        // FRUITS (16)
        // ============================================================
        food(
            name = "Apple (with Skin)",
            category = "Fruits",
            servingLabel = "1 medium apple (180 g)",
            servingGrams = 180.0,
            kcal = 52.0, p = 0.3, c = 13.8, f = 0.17, fiber = 2.4,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.09,
                VITAMIN_B5 to 0.06, VITAMIN_B6 to 0.04, VITAMIN_B7 to 0.3, VITAMIN_B9 to 3.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 4.6, VITAMIN_D to 0.0, VITAMIN_E to 0.18, VITAMIN_K to 2.2,
                CALCIUM to 6.0, PHOSPHORUS to 11.0, POTASSIUM to 107.0, SODIUM to 1.0, MAGNESIUM to 5.0,
                IRON to 0.12, ZINC to 0.04, IODINE to 1.0, SELENIUM to 0.0, COPPER to 0.03, MANGANESE to 0.04
            )
        ),
        food(
            name = "Pear (Fresh)",
            category = "Fruits",
            servingLabel = "1 medium pear (178 g)",
            servingGrams = 178.0,
            kcal = 57.0, p = 0.4, c = 15.2, f = 0.14, fiber = 3.1,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.01, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.16,
                VITAMIN_B5 to 0.05, VITAMIN_B6 to 0.03, VITAMIN_B7 to 0.3, VITAMIN_B9 to 7.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 4.3, VITAMIN_D to 0.0, VITAMIN_E to 0.12, VITAMIN_K to 4.4,
                CALCIUM to 9.0, PHOSPHORUS to 12.0, POTASSIUM to 116.0, SODIUM to 1.0, MAGNESIUM to 7.0,
                IRON to 0.18, ZINC to 0.10, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.08, MANGANESE to 0.05
            )
        ),
        food(
            name = "Mango (Fresh)",
            category = "Fruits",
            servingLabel = "1 cup diced (165 g)",
            servingGrams = 165.0,
            kcal = 60.0, p = 0.8, c = 15.0, f = 0.38, fiber = 1.6,
            micros = mapOf(
                VITAMIN_A to 54.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.67,
                VITAMIN_B5 to 0.20, VITAMIN_B6 to 0.12, VITAMIN_B7 to 0.5, VITAMIN_B9 to 43.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 36.4, VITAMIN_D to 0.0, VITAMIN_E to 0.90, VITAMIN_K to 4.2,
                CALCIUM to 11.0, PHOSPHORUS to 14.0, POTASSIUM to 168.0, SODIUM to 1.0, MAGNESIUM to 10.0,
                IRON to 0.16, ZINC to 0.09, IODINE to 1.0, SELENIUM to 0.6, COPPER to 0.11, MANGANESE to 0.06
            )
        ),
        food(
            name = "Pineapple (Fresh)",
            category = "Fruits",
            servingLabel = "1 cup chunks (165 g)",
            servingGrams = 165.0,
            kcal = 50.0, p = 0.5, c = 13.1, f = 0.12, fiber = 1.4,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.08, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.50,
                VITAMIN_B5 to 0.21, VITAMIN_B6 to 0.11, VITAMIN_B7 to 0.5, VITAMIN_B9 to 18.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 47.8, VITAMIN_D to 0.0, VITAMIN_E to 0.02, VITAMIN_K to 0.7,
                CALCIUM to 13.0, PHOSPHORUS to 8.0, POTASSIUM to 109.0, SODIUM to 1.0, MAGNESIUM to 12.0,
                IRON to 0.29, ZINC to 0.12, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.11, MANGANESE to 0.93
            )
        ),
        food(
            name = "Raspberries (Fresh)",
            category = "Fruits",
            servingLabel = "1 cup (125 g)",
            servingGrams = 125.0,
            kcal = 52.0, p = 1.2, c = 11.9, f = 0.65, fiber = 6.5,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.60,
                VITAMIN_B5 to 0.33, VITAMIN_B6 to 0.06, VITAMIN_B7 to 1.9, VITAMIN_B9 to 21.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 26.2, VITAMIN_D to 0.0, VITAMIN_E to 0.87, VITAMIN_K to 7.8,
                CALCIUM to 25.0, PHOSPHORUS to 29.0, POTASSIUM to 151.0, SODIUM to 1.0, MAGNESIUM to 22.0,
                IRON to 0.69, ZINC to 0.42, IODINE to 1.0, SELENIUM to 0.2, COPPER to 0.09, MANGANESE to 0.67
            )
        ),
        food(
            name = "Blackberries (Fresh)",
            category = "Fruits",
            servingLabel = "1 cup (145 g)",
            servingGrams = 145.0,
            kcal = 43.0, p = 1.4, c = 9.6, f = 0.49, fiber = 5.3,
            micros = mapOf(
                VITAMIN_A to 11.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.65,
                VITAMIN_B5 to 0.28, VITAMIN_B6 to 0.03, VITAMIN_B7 to 0.5, VITAMIN_B9 to 25.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 21.0, VITAMIN_D to 0.0, VITAMIN_E to 1.17, VITAMIN_K to 19.8,
                CALCIUM to 29.0, PHOSPHORUS to 22.0, POTASSIUM to 162.0, SODIUM to 1.0, MAGNESIUM to 20.0,
                IRON to 0.62, ZINC to 0.53, IODINE to 1.0, SELENIUM to 0.4, COPPER to 0.17, MANGANESE to 0.65
            )
        ),
        food(
            name = "Watermelon (Fresh)",
            category = "Fruits",
            servingLabel = "2 cups diced (300 g)",
            servingGrams = 300.0,
            kcal = 30.0, p = 0.6, c = 7.6, f = 0.15, fiber = 0.4,
            micros = mapOf(
                VITAMIN_A to 28.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.18,
                VITAMIN_B5 to 0.22, VITAMIN_B6 to 0.05, VITAMIN_B7 to 0.4, VITAMIN_B9 to 3.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 8.1, VITAMIN_D to 0.0, VITAMIN_E to 0.05, VITAMIN_K to 0.1,
                CALCIUM to 7.0, PHOSPHORUS to 11.0, POTASSIUM to 112.0, SODIUM to 1.0, MAGNESIUM to 10.0,
                IRON to 0.24, ZINC to 0.10, IODINE to 0.5, SELENIUM to 0.4, COPPER to 0.04, MANGANESE to 0.04
            )
        ),
        food(
            name = "Cantaloupe Melon (Fresh)",
            category = "Fruits",
            servingLabel = "1.5 cups (240 g)",
            servingGrams = 240.0,
            kcal = 34.0, p = 0.8, c = 8.2, f = 0.19, fiber = 0.9,
            micros = mapOf(
                VITAMIN_A to 169.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.73,
                VITAMIN_B5 to 0.11, VITAMIN_B6 to 0.07, VITAMIN_B7 to 0.5, VITAMIN_B9 to 21.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 36.7, VITAMIN_D to 0.0, VITAMIN_E to 0.05, VITAMIN_K to 2.5,
                CALCIUM to 9.0, PHOSPHORUS to 15.0, POTASSIUM to 267.0, SODIUM to 16.0, MAGNESIUM to 12.0,
                IRON to 0.21, ZINC to 0.18, IODINE to 1.0, SELENIUM to 0.4, COPPER to 0.04, MANGANESE to 0.04
            )
        ),
        food(
            name = "Grapes (Red / Green)",
            category = "Fruits",
            servingLabel = "1 cup (150 g)",
            servingGrams = 150.0,
            kcal = 69.0, p = 0.7, c = 18.1, f = 0.16, fiber = 0.9,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.07, VITAMIN_B3 to 0.19,
                VITAMIN_B5 to 0.05, VITAMIN_B6 to 0.09, VITAMIN_B7 to 0.4, VITAMIN_B9 to 2.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 3.2, VITAMIN_D to 0.0, VITAMIN_E to 0.19, VITAMIN_K to 14.6,
                CALCIUM to 10.0, PHOSPHORUS to 20.0, POTASSIUM to 191.0, SODIUM to 2.0, MAGNESIUM to 7.0,
                IRON to 0.36, ZINC to 0.07, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.13, MANGANESE to 0.07
            )
        ),
        food(
            name = "Sweet Cherries (Fresh)",
            category = "Fruits",
            servingLabel = "1 cup (150 g)",
            servingGrams = 150.0,
            kcal = 63.0, p = 1.1, c = 16.0, f = 0.2, fiber = 2.1,
            micros = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.15,
                VITAMIN_B5 to 0.20, VITAMIN_B6 to 0.05, VITAMIN_B7 to 0.4, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 7.0, VITAMIN_D to 0.0, VITAMIN_E to 0.07, VITAMIN_K to 2.1,
                CALCIUM to 13.0, PHOSPHORUS to 21.0, POTASSIUM to 222.0, SODIUM to 0.0, MAGNESIUM to 11.0,
                IRON to 0.36, ZINC to 0.07, IODINE to 1.0, SELENIUM to 0.0, COPPER to 0.06, MANGANESE to 0.07
            )
        ),
        food(
            name = "Peach / Nectarine (Fresh)",
            category = "Fruits",
            servingLabel = "1 medium peach (150 g)",
            servingGrams = 150.0,
            kcal = 39.0, p = 0.9, c = 9.5, f = 0.25, fiber = 1.5,
            micros = mapOf(
                VITAMIN_A to 16.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.81,
                VITAMIN_B5 to 0.15, VITAMIN_B6 to 0.03, VITAMIN_B7 to 0.4, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 6.6, VITAMIN_D to 0.0, VITAMIN_E to 0.73, VITAMIN_K to 2.6,
                CALCIUM to 6.0, PHOSPHORUS to 20.0, POTASSIUM to 190.0, SODIUM to 0.0, MAGNESIUM to 9.0,
                IRON to 0.25, ZINC to 0.17, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.07, MANGANESE to 0.06
            )
        ),
        food(
            name = "Plums (Fresh)",
            category = "Fruits",
            servingLabel = "2 medium plums (130 g)",
            servingGrams = 130.0,
            kcal = 46.0, p = 0.7, c = 11.4, f = 0.28, fiber = 1.4,
            micros = mapOf(
                VITAMIN_A to 17.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.42,
                VITAMIN_B5 to 0.14, VITAMIN_B6 to 0.03, VITAMIN_B7 to 0.4, VITAMIN_B9 to 5.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 9.5, VITAMIN_D to 0.0, VITAMIN_E to 0.26, VITAMIN_K to 6.4,
                CALCIUM to 6.0, PHOSPHORUS to 16.0, POTASSIUM to 157.0, SODIUM to 0.0, MAGNESIUM to 7.0,
                IRON to 0.17, ZINC to 0.10, IODINE to 1.0, SELENIUM to 0.0, COPPER to 0.06, MANGANESE to 0.05
            )
        ),
        food(
            name = "Pomegranate Arils",
            category = "Fruits",
            servingLabel = "1/2 cup (87 g)",
            servingGrams = 87.0,
            kcal = 83.0, p = 1.7, c = 18.7, f = 1.2, fiber = 4.0,
            micros = mapOf(
                VITAMIN_A to 0.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.29,
                VITAMIN_B5 to 0.38, VITAMIN_B6 to 0.08, VITAMIN_B7 to 0.5, VITAMIN_B9 to 38.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 10.2, VITAMIN_D to 0.0, VITAMIN_E to 0.60, VITAMIN_K to 16.4,
                CALCIUM to 10.0, PHOSPHORUS to 36.0, POTASSIUM to 236.0, SODIUM to 3.0, MAGNESIUM to 12.0,
                IRON to 0.30, ZINC to 0.35, IODINE to 1.0, SELENIUM to 0.5, COPPER to 0.16, MANGANESE to 0.12
            )
        ),
        food(
            name = "Grapefruit (Pink / Red)",
            category = "Fruits",
            servingLabel = "1/2 grapefruit (125 g)",
            servingGrams = 125.0,
            kcal = 42.0, p = 0.8, c = 10.7, f = 0.14, fiber = 1.6,
            micros = mapOf(
                VITAMIN_A to 58.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.20,
                VITAMIN_B5 to 0.26, VITAMIN_B6 to 0.05, VITAMIN_B7 to 0.5, VITAMIN_B9 to 13.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 31.2, VITAMIN_D to 0.0, VITAMIN_E to 0.13, VITAMIN_K to 0.0,
                CALCIUM to 22.0, PHOSPHORUS to 18.0, POTASSIUM to 135.0, SODIUM to 0.0, MAGNESIUM to 9.0,
                IRON to 0.08, ZINC to 0.07, IODINE to 1.0, SELENIUM to 0.1, COPPER to 0.03, MANGANESE to 0.02
            )
        ),
        food(
            name = "Lemon (Fresh Juice & Pulp)",
            category = "Fruits",
            servingLabel = "1 whole lemon (60 g)",
            servingGrams = 60.0,
            kcal = 29.0, p = 1.1, c = 9.3, f = 0.3, fiber = 2.8,
            micros = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.10,
                VITAMIN_B5 to 0.19, VITAMIN_B6 to 0.08, VITAMIN_B7 to 0.4, VITAMIN_B9 to 11.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 53.0, VITAMIN_D to 0.0, VITAMIN_E to 0.15, VITAMIN_K to 0.0,
                CALCIUM to 26.0, PHOSPHORUS to 16.0, POTASSIUM to 138.0, SODIUM to 2.0, MAGNESIUM to 8.0,
                IRON to 0.60, ZINC to 0.06, IODINE to 1.0, SELENIUM to 0.4, COPPER to 0.04, MANGANESE to 0.03
            )
        ),
        food(
            name = "Medjool Dates (Dried)",
            category = "Fruits",
            servingLabel = "2 dates (48 g)",
            servingGrams = 48.0,
            kcal = 277.0, p = 1.8, c = 75.0, f = 0.15, fiber = 6.7,
            micros = mapOf(
                VITAMIN_A to 7.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.06, VITAMIN_B3 to 1.61,
                VITAMIN_B5 to 0.81, VITAMIN_B6 to 0.25, VITAMIN_B7 to 1.5, VITAMIN_B9 to 15.0,
                VITAMIN_B12 to 0.0, VITAMIN_C to 0.0, VITAMIN_D to 0.0, VITAMIN_E to 0.0, VITAMIN_K to 2.7,
                CALCIUM to 64.0, PHOSPHORUS to 62.0, POTASSIUM to 696.0, SODIUM to 1.0, MAGNESIUM to 54.0,
                IRON to 0.90, ZINC to 0.44, IODINE to 1.5, SELENIUM to 1.9, COPPER to 0.36, MANGANESE to 0.30
            )
        ),

        // ============================================================
        // NATURAL BEVERAGES & PLANT MILKS (10)
        // ============================================================
        food(
            name = "Coconut Water (100% Pure)",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 bottle (330 ml)",
            servingGrams = 330.0,
            kcal = 19.0, p = 0.7, c = 3.7, f = 0.2, fiber = 1.1,
            micros = mapOf(
                VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.06, VITAMIN_B3 to 0.08, VITAMIN_B5 to 0.04,
                VITAMIN_B6 to 0.03, VITAMIN_B9 to 3.0, VITAMIN_C to 2.4,
                CALCIUM to 24.0, PHOSPHORUS to 20.0, POTASSIUM to 250.0, SODIUM to 105.0, MAGNESIUM to 25.0,
                IRON to 0.29, ZINC to 0.10, SELENIUM to 1.0, COPPER to 0.04, MANGANESE to 0.14
            )
        ),
        food(
            name = "Orange Juice (100% Fresh)",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 45.0, p = 0.7, c = 10.4, f = 0.2, fiber = 0.2,
            micros = mapOf(
                VITAMIN_A to 10.0, VITAMIN_B1 to 0.09, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.40,
                VITAMIN_B5 to 0.19, VITAMIN_B6 to 0.04, VITAMIN_B9 to 30.0, VITAMIN_C to 50.0,
                VITAMIN_E to 0.04, CALCIUM to 11.0, PHOSPHORUS to 17.0, POTASSIUM to 200.0,
                SODIUM to 1.0, MAGNESIUM to 11.0, IRON to 0.20, ZINC to 0.05, COPPER to 0.04, MANGANESE to 0.01
            )
        ),
        food(
            name = "Carrot Juice (100% Pure)",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 40.0, p = 0.9, c = 9.3, f = 0.15, fiber = 0.8,
            micros = mapOf(
                VITAMIN_A to 956.0, VITAMIN_B1 to 0.09, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.39,
                VITAMIN_B5 to 0.23, VITAMIN_B6 to 0.22, VITAMIN_B9 to 4.0, VITAMIN_C to 8.5,
                VITAMIN_E to 1.16, VITAMIN_K to 15.5, CALCIUM to 24.0, PHOSPHORUS to 42.0,
                POTASSIUM to 292.0, SODIUM to 66.0, MAGNESIUM to 14.0, IRON to 0.46,
                ZINC to 0.18, SELENIUM to 0.6, COPPER to 0.05, MANGANESE to 0.13
            )
        ),
        food(
            name = "Tomato Juice",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 17.0, p = 0.8, c = 3.5, f = 0.1, fiber = 0.4,
            micros = mapOf(
                VITAMIN_A to 23.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.67,
                VITAMIN_B5 to 0.25, VITAMIN_B6 to 0.11, VITAMIN_B9 to 20.0, VITAMIN_C to 18.3,
                VITAMIN_E to 0.32, VITAMIN_K to 2.3, CALCIUM to 10.0, PHOSPHORUS to 18.0,
                POTASSIUM to 217.0, SODIUM to 250.0, MAGNESIUM to 11.0, IRON to 0.43,
                ZINC to 0.15, COPPER to 0.06, MANGANESE to 0.07
            )
        ),
        food(
            name = "Beetroot Juice",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 glass (200 ml)",
            servingGrams = 200.0,
            kcal = 38.0, p = 1.2, c = 8.4, f = 0.1, fiber = 0.5,
            micros = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.30,
                VITAMIN_B5 to 0.14, VITAMIN_B6 to 0.06, VITAMIN_B9 to 80.0, VITAMIN_C to 4.5,
                CALCIUM to 16.0, PHOSPHORUS to 36.0, POTASSIUM to 290.0, SODIUM to 65.0,
                MAGNESIUM to 21.0, IRON to 0.75, ZINC to 0.30, COPPER to 0.07, MANGANESE to 0.30
            )
        ),
        food(
            name = "Oat Milk (Calcium-Fortified)",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 46.0, p = 1.0, c = 6.7, f = 1.5, fiber = 0.8,
            micros = mapOf(
                VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.12, VITAMIN_B5 to 0.12, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 0.38, VITAMIN_D to 0.75, VITAMIN_E to 0.25,
                CALCIUM to 120.0, PHOSPHORUS to 50.0, POTASSIUM to 85.0, SODIUM to 40.0,
                MAGNESIUM to 12.0, IRON to 0.25, ZINC to 0.20, SELENIUM to 1.5, MANGANESE to 0.20
            )
        ),
        food(
            name = "Almond Milk (Unsweetened)",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 15.0, p = 0.5, c = 0.3, f = 1.2, fiber = 0.3,
            micros = mapOf(
                VITAMIN_B2 to 0.14, VITAMIN_B12 to 0.38, VITAMIN_D to 0.75, VITAMIN_E to 1.80,
                CALCIUM to 120.0, PHOSPHORUS to 24.0, POTASSIUM to 65.0, SODIUM to 45.0,
                MAGNESIUM to 8.0, IRON to 0.25, ZINC to 0.15, SELENIUM to 1.0, COPPER to 0.04, MANGANESE to 0.07
            )
        ),
        food(
            name = "Soy Milk (Unsweetened)",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 glass (250 ml)",
            servingGrams = 250.0,
            kcal = 33.0, p = 3.3, c = 0.8, f = 1.8, fiber = 0.6,
            micros = mapOf(
                VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.18, VITAMIN_B3 to 0.35, VITAMIN_B6 to 0.05,
                VITAMIN_B9 to 18.0, VITAMIN_B12 to 0.38, VITAMIN_D to 0.75, VITAMIN_E to 0.60,
                CALCIUM to 120.0, PHOSPHORUS to 55.0, POTASSIUM to 118.0, SODIUM to 35.0,
                MAGNESIUM to 19.0, IRON to 0.45, ZINC to 0.25, COPPER to 0.11, MANGANESE to 0.17
            )
        ),
        food(
            name = "Brewed Black Coffee",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 cup (240 ml)",
            servingGrams = 240.0,
            kcal = 2.0, p = 0.1, c = 0.0, f = 0.0, fiber = 0.0,
            micros = mapOf(
                VITAMIN_B2 to 0.08, VITAMIN_B3 to 0.19, VITAMIN_B5 to 0.25, VITAMIN_B9 to 2.0,
                CALCIUM to 2.0, PHOSPHORUS to 3.0, POTASSIUM to 49.0, SODIUM to 2.0,
                MAGNESIUM to 3.0, MANGANESE to 0.02
            )
        ),
        food(
            name = "Green Tea (Brewed)",
            category = "Beverages",
            unit = "ml",
            servingLabel = "1 cup (250 ml)",
            servingGrams = 250.0,
            kcal = 1.0, p = 0.0, c = 0.0, f = 0.0, fiber = 0.0,
            micros = mapOf(
                VITAMIN_B2 to 0.06, VITAMIN_B9 to 5.0,
                POTASSIUM to 18.0, SODIUM to 1.0, MAGNESIUM to 2.0, MANGANESE to 0.22
            )
        )
    )
}
