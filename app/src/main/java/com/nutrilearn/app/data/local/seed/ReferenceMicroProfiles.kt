package com.nutrilearn.app.data.local.seed

import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutrientType.*

data class ReferenceMicroProfile(
    val id: String,
    val displayName: String,
    val categoryTags: List<String>,
    val keywords: List<String>,
    val microsPer100: Map<NutrientType, Double>
)

enum class GenericFoodGroup(
    val label: String,
    val microsPer100: Map<NutrientType, Double>
) {
    DAIRY_YOGURT(
        label = "Dairy & Yogurt",
        microsPer100 = mapOf(
            VITAMIN_A to 28.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.18, VITAMIN_B3 to 0.12,
            VITAMIN_B5 to 0.38, VITAMIN_B6 to 0.05, VITAMIN_B7 to 3.0, VITAMIN_B9 to 8.0,
            VITAMIN_B12 to 0.45, VITAMIN_D to 0.2, VITAMIN_E to 0.05, VITAMIN_K to 1.5,
            CALCIUM to 118.0, PHOSPHORUS to 110.0, POTASSIUM to 145.0, SODIUM to 45.0,
            MAGNESIUM to 11.0, IRON to 0.05, ZINC to 0.50, IODINE to 28.0, SELENIUM to 6.0,
            COPPER to 0.02, MANGANESE to 0.01
        )
    ),
    CHEESE(
        label = "Cheese",
        microsPer100 = mapOf(
            VITAMIN_A to 210.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.32, VITAMIN_B3 to 0.10,
            VITAMIN_B5 to 0.35, VITAMIN_B6 to 0.07, VITAMIN_B7 to 3.0, VITAMIN_B9 to 15.0,
            VITAMIN_B12 to 1.10, VITAMIN_D to 0.4, VITAMIN_E to 0.45, VITAMIN_K to 32.0,
            CALCIUM to 580.0, PHOSPHORUS to 430.0, POTASSIUM to 95.0, SODIUM to 550.0,
            MAGNESIUM to 24.0, IRON to 0.40, ZINC to 2.80, IODINE to 35.0, SELENIUM to 15.0,
            COPPER to 0.04, MANGANESE to 0.02
        )
    ),
    MEAT_POULTRY(
        label = "Meat & Poultry",
        microsPer100 = mapOf(
            VITAMIN_A to 12.0, VITAMIN_B1 to 0.20, VITAMIN_B2 to 0.18, VITAMIN_B3 to 8.0,
            VITAMIN_B5 to 0.90, VITAMIN_B6 to 0.50, VITAMIN_B7 to 5.0, VITAMIN_B9 to 6.0,
            VITAMIN_B12 to 1.20, VITAMIN_D to 0.2, VITAMIN_E to 0.32, VITAMIN_K to 9.0,
            CALCIUM to 14.0, PHOSPHORUS to 215.0, POTASSIUM to 310.0, SODIUM to 68.0,
            MAGNESIUM to 25.0, IRON to 1.60, ZINC to 2.80, IODINE to 6.0, SELENIUM to 28.0,
            COPPER to 0.08, MANGANESE to 0.02
        )
    ),
    FISH_SEAFOOD(
        label = "Fish & Seafood",
        microsPer100 = mapOf(
            VITAMIN_A to 40.0, VITAMIN_B1 to 0.14, VITAMIN_B2 to 0.20, VITAMIN_B3 to 7.5,
            VITAMIN_B5 to 0.80, VITAMIN_B6 to 0.40, VITAMIN_B7 to 4.5, VITAMIN_B9 to 14.0,
            VITAMIN_B12 to 4.50, VITAMIN_D to 6.5, VITAMIN_E to 1.30, VITAMIN_K to 2.0,
            CALCIUM to 45.0, PHOSPHORUS to 250.0, POTASSIUM to 340.0, SODIUM to 110.0,
            MAGNESIUM to 38.0, IRON to 1.10, ZINC to 0.90, IODINE to 45.0, SELENIUM to 48.0,
            COPPER to 0.08, MANGANESE to 0.03
        )
    ),
    WHOLE_GRAINS_BREAD(
        label = "Whole Grains & Cereals",
        microsPer100 = mapOf(
            VITAMIN_B1 to 0.36, VITAMIN_B2 to 0.15, VITAMIN_B3 to 3.4, VITAMIN_B5 to 0.75,
            VITAMIN_B6 to 0.20, VITAMIN_B7 to 9.0, VITAMIN_B9 to 38.0, VITAMIN_E to 0.90,
            VITAMIN_K to 3.0, CALCIUM to 55.0, PHOSPHORUS to 260.0, POTASSIUM to 280.0,
            MAGNESIUM to 95.0, IRON to 3.0, ZINC to 2.2, IODINE to 3.0, SELENIUM to 24.0,
            COPPER to 0.30, MANGANESE to 2.2
        )
    ),
    REFINED_GRAINS_PASTA(
        label = "Grains & Pasta",
        microsPer100 = mapOf(
            VITAMIN_B1 to 0.14, VITAMIN_B2 to 0.06, VITAMIN_B3 to 1.8, VITAMIN_B5 to 0.38,
            VITAMIN_B6 to 0.10, VITAMIN_B7 to 2.0, VITAMIN_B9 to 18.0, VITAMIN_E to 0.20,
            CALCIUM to 18.0, PHOSPHORUS to 115.0, POTASSIUM to 140.0, MAGNESIUM to 32.0,
            IRON to 1.1, ZINC to 0.95, IODINE to 1.5, SELENIUM to 18.0,
            COPPER to 0.15, MANGANESE to 0.60
        )
    ),
    LEGUMES(
        label = "Legumes & Pulses",
        microsPer100 = mapOf(
            VITAMIN_B1 to 0.18, VITAMIN_B2 to 0.07, VITAMIN_B3 to 0.75, VITAMIN_B5 to 0.40,
            VITAMIN_B6 to 0.14, VITAMIN_B7 to 3.5, VITAMIN_B9 to 150.0, VITAMIN_C to 1.5,
            VITAMIN_E to 0.40, VITAMIN_K to 3.0, CALCIUM to 35.0, PHOSPHORUS to 165.0,
            POTASSIUM to 340.0, MAGNESIUM to 52.0, IRON to 2.7, ZINC to 1.3,
            IODINE to 1.5, SELENIUM to 3.0, COPPER to 0.27, MANGANESE to 0.65
        )
    ),
    NUTS_SEEDS(
        label = "Nuts & Seeds",
        microsPer100 = mapOf(
            VITAMIN_B1 to 0.45, VITAMIN_B2 to 0.25, VITAMIN_B3 to 3.5, VITAMIN_B5 to 0.65,
            VITAMIN_B6 to 0.35, VITAMIN_B7 to 22.0, VITAMIN_B9 to 75.0, VITAMIN_E to 9.5,
            VITAMIN_K to 2.5, CALCIUM to 110.0, PHOSPHORUS to 520.0, POTASSIUM to 640.0,
            MAGNESIUM to 240.0, IRON to 4.2, ZINC to 3.8, IODINE to 2.0, SELENIUM to 14.0,
            COPPER to 1.25, MANGANESE to 2.4
        )
    ),
    VEGETABLES(
        label = "Vegetables",
        microsPer100 = mapOf(
            VITAMIN_A to 140.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.09, VITAMIN_B3 to 0.65,
            VITAMIN_B5 to 0.25, VITAMIN_B6 to 0.15, VITAMIN_B7 to 1.5, VITAMIN_B9 to 55.0,
            VITAMIN_C to 30.0, VITAMIN_E to 0.75, VITAMIN_K to 70.0, CALCIUM to 36.0,
            PHOSPHORUS to 38.0, POTASSIUM to 290.0, MAGNESIUM to 22.0, IRON to 0.85,
            ZINC to 0.30, IODINE to 4.0, SELENIUM to 0.8, COPPER to 0.07, MANGANESE to 0.22
        )
    ),
    FRUITS(
        label = "Fruits & Fruit Juice",
        microsPer100 = mapOf(
            VITAMIN_A to 12.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.40,
            VITAMIN_B5 to 0.18, VITAMIN_B6 to 0.10, VITAMIN_B7 to 1.0, VITAMIN_B9 to 22.0,
            VITAMIN_C to 36.0, VITAMIN_E to 0.35, VITAMIN_K to 5.0, CALCIUM to 18.0,
            PHOSPHORUS to 22.0, POTASSIUM to 200.0, MAGNESIUM to 13.0, IRON to 0.25,
            ZINC to 0.12, IODINE to 1.5, SELENIUM to 0.4, COPPER to 0.06, MANGANESE to 0.14
        )
    ),
    PLANT_OILS_FATS(
        label = "Plant Oils & Fats",
        microsPer100 = mapOf(
            VITAMIN_E to 16.0, VITAMIN_K to 42.0
        )
    ),
    PLANT_MILK(
        label = "Plant-Based Milk",
        microsPer100 = mapOf(
            VITAMIN_B2 to 0.12, VITAMIN_B12 to 0.35, VITAMIN_D to 0.75, VITAMIN_E to 0.45,
            CALCIUM to 110.0, PHOSPHORUS to 45.0, POTASSIUM to 90.0, MAGNESIUM to 12.0,
            IRON to 0.25, ZINC to 0.20, SELENIUM to 1.5, COPPER to 0.05, MANGANESE to 0.12
        )
    ),
    COCOA_BAKERY(
        label = "Cocoa & Baked Snacks",
        microsPer100 = mapOf(
            VITAMIN_B1 to 0.09, VITAMIN_B2 to 0.08, VITAMIN_B3 to 1.0, VITAMIN_B5 to 0.30,
            VITAMIN_B6 to 0.05, VITAMIN_B9 to 16.0, VITAMIN_E to 0.70, VITAMIN_K to 3.0,
            CALCIUM to 45.0, PHOSPHORUS to 145.0, POTASSIUM to 240.0, MAGNESIUM to 68.0,
            IRON to 3.2, ZINC to 1.2, SELENIUM to 6.0, COPPER to 0.42, MANGANESE to 0.65
        )
    ),
    VEGETABLE_JUICE(
        label = "Vegetable Juice & Broth",
        microsPer100 = mapOf(
            VITAMIN_A to 180.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.65,
            VITAMIN_B5 to 0.22, VITAMIN_B6 to 0.14, VITAMIN_B9 to 26.0, VITAMIN_C to 14.0,
            VITAMIN_E to 0.45, VITAMIN_K to 8.0, CALCIUM to 18.0, PHOSPHORUS to 26.0,
            POTASSIUM to 230.0, SODIUM to 120.0, MAGNESIUM to 13.0, IRON to 0.45,
            ZINC to 0.16, COPPER to 0.06, MANGANESE to 0.12
        )
    ),
    FRUIT_SPRITZER(
        label = "Fruit Spritzer (Schorle)",
        microsPer100 = mapOf(
            VITAMIN_A to 2.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.10,
            VITAMIN_B5 to 0.06, VITAMIN_B6 to 0.03, VITAMIN_B9 to 6.0, VITAMIN_C to 9.0,
            CALCIUM to 8.0, PHOSPHORUS to 8.0, POTASSIUM to 72.0, SODIUM to 4.0,
            MAGNESIUM to 5.0, IRON to 0.08, ZINC to 0.03, COPPER to 0.02, MANGANESE to 0.03
        )
    ),
    COMPOSITE_MEAL(
        label = "Prepared Meal / Mixed Dish",
        microsPer100 = mapOf(
            VITAMIN_A to 32.0, VITAMIN_B1 to 0.12, VITAMIN_B2 to 0.10, VITAMIN_B3 to 2.2,
            VITAMIN_B5 to 0.42, VITAMIN_B6 to 0.14, VITAMIN_B7 to 2.0, VITAMIN_B9 to 26.0,
            VITAMIN_B12 to 0.35, VITAMIN_C to 4.5, VITAMIN_E to 0.65, VITAMIN_K to 7.0,
            CALCIUM to 62.0, PHOSPHORUS to 125.0, POTASSIUM to 205.0, SODIUM to 420.0,
            MAGNESIUM to 24.0, IRON to 1.25, ZINC to 1.10, IODINE to 8.0, SELENIUM to 12.0,
            COPPER to 0.12, MANGANESE to 0.32
        )
    ),
    SAUCES_SPREADS_DIPS(
        label = "Sauces, Spreads & Dips",
        microsPer100 = mapOf(
            VITAMIN_A to 38.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.85,
            VITAMIN_B5 to 0.25, VITAMIN_B6 to 0.11, VITAMIN_B9 to 18.0, VITAMIN_C to 8.0,
            VITAMIN_E to 2.4, VITAMIN_K to 12.0, CALCIUM to 32.0, PHOSPHORUS to 45.0,
            POTASSIUM to 240.0, SODIUM to 480.0, MAGNESIUM to 19.0, IRON to 0.75,
            ZINC to 0.35, SELENIUM to 1.5, COPPER to 0.12, MANGANESE to 0.18
        )
    ),
    PROTEIN_BAR_SNACK(
        label = "Protein Bar / Athletic Snack",
        microsPer100 = mapOf(
            VITAMIN_B1 to 0.25, VITAMIN_B2 to 0.35, VITAMIN_B3 to 2.4, VITAMIN_B5 to 1.0,
            VITAMIN_B6 to 0.28, VITAMIN_B9 to 35.0, VITAMIN_B12 to 0.85, VITAMIN_E to 2.1,
            CALCIUM to 210.0, PHOSPHORUS to 230.0, POTASSIUM to 280.0, SODIUM to 220.0,
            MAGNESIUM to 62.0, IRON to 2.4, ZINC to 1.8, IODINE to 18.0, SELENIUM to 12.0,
            COPPER to 0.28, MANGANESE to 0.55
        )
    ),
    SAVORY_SNACKS(
        label = "Savory Chips & Snacks",
        microsPer100 = mapOf(
            VITAMIN_B1 to 0.14, VITAMIN_B2 to 0.08, VITAMIN_B3 to 3.2, VITAMIN_B5 to 0.52,
            VITAMIN_B6 to 0.38, VITAMIN_B9 to 28.0, VITAMIN_C to 10.0, VITAMIN_E to 4.5,
            VITAMIN_K to 12.0, CALCIUM to 30.0, PHOSPHORUS to 145.0, POTASSIUM to 620.0,
            SODIUM to 520.0, MAGNESIUM to 52.0, IRON to 1.4, ZINC to 0.95,
            SELENIUM to 8.0, COPPER to 0.22, MANGANESE to 0.42
        )
    ),
    DESSERTS_ICE_CREAM(
        label = "Dairy Desserts & Pastries",
        microsPer100 = mapOf(
            VITAMIN_A to 68.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.16, VITAMIN_B3 to 0.35,
            VITAMIN_B5 to 0.36, VITAMIN_B6 to 0.04, VITAMIN_B9 to 8.0, VITAMIN_B12 to 0.32,
            VITAMIN_D to 0.2, VITAMIN_E to 0.45, CALCIUM to 95.0, PHOSPHORUS to 92.0,
            POTASSIUM to 150.0, SODIUM to 110.0, MAGNESIUM to 14.0, IRON to 0.45,
            ZINC to 0.45, IODINE to 16.0, SELENIUM to 4.5, COPPER to 0.06, MANGANESE to 0.08
        )
    ),
    DRIED_FRUIT_JAM(
        label = "Dried Fruit, Jam & Honey",
        microsPer100 = mapOf(
            VITAMIN_A to 4.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.55,
            VITAMIN_B5 to 0.20, VITAMIN_B6 to 0.12, VITAMIN_B9 to 10.0, VITAMIN_C to 5.0,
            VITAMIN_K to 2.5, CALCIUM to 28.0, PHOSPHORUS to 42.0, POTASSIUM to 340.0,
            SODIUM to 12.0, MAGNESIUM to 20.0, IRON to 0.90, ZINC to 0.22,
            COPPER to 0.16, MANGANESE to 0.18
        )
    )
}

object ReferenceMicroProfiles {

    private val seedByName = FoodSeedData.initialFoods.associateBy { it.name }

    private fun fromSeed(
        id: String,
        seedName: String,
        tags: List<String>,
        keywords: List<String>
    ): ReferenceMicroProfile {
        val food = seedByName[seedName] ?: error("Missing seed food: $seedName")
        return ReferenceMicroProfile(
            id = id,
            displayName = food.name,
            categoryTags = tags,
            keywords = keywords,
            microsPer100 = food.nutrientsPer100.micronutrients
        )
    }

    /**
     * 73 curated USDA-grounded reference micronutrient profiles (48 from FoodSeedData +
     * 25 common European/global supermarket staples) with bilingual EN + DE match signals.
     */
    val allProfiles: List<ReferenceMicroProfile> = listOf(
        // --- Mapped from FoodSeedData (48) ---
        fromSeed(
            "yogurt_whole", "Whole Milk Yogurt 3.5%",
            listOf("en:plain-yogurts", "en:yogurts", "en:whole-milk-yogurts", "de:naturjoghurt"),
            listOf("yogurt", "yoghurt", "joghurt", "naturjoghurt", "vollmilchjoghurt")
        ),
        fromSeed(
            "ayran", "Ayran (Salted Yogurt Drink)",
            listOf("en:ayran", "en:yogurt-drinks"),
            listOf("ayran", "trinkjoghurt")
        ),
        fromSeed(
            "greek_yogurt", "Greek Yogurt (Plain 2%)",
            listOf("en:greek-style-yogurts", "en:strained-yogurts"),
            listOf("greek yogurt", "griechischer joghurt", "griechische art")
        ),
        fromSeed(
            "whole_milk", "Whole Milk 3.5%",
            listOf("en:whole-milks", "en:milks", "en:uht-milks", "en:fresh-milks", "en:semi-skimmed-milks", "en:skimmed-milks"),
            listOf("vollmilch", "frischmilch", "h-milch", "alpenmilch", "weidemilch", "whole milk", "cow milk", "milch")
        ),
        fromSeed(
            "cottage_cheese", "Cottage Cheese (Low Fat 2%)",
            listOf("en:cottage-cheeses"),
            listOf("cottage cheese", "körniger frischkäse", "koerniger frischkaese", "hüttenkäse", "huettenkaese")
        ),
        fromSeed(
            "cheddar", "Aged Cheddar Cheese",
            listOf("en:cheddars", "en:hard-cheeses", "en:gouda", "en:emmentaler", "en:parmesan", "en:edam"),
            listOf("cheddar", "gouda", "emmentaler", "bergkäse", "bergkaese", "parmesan", "grana padano", "edamer", "tilsiter", "schnittkäse", "hartkäse")
        ),
        fromSeed(
            "beef_steak", "Beef Steak (Sirloin, Cooked)",
            listOf("en:beef", "en:beef-steaks"),
            listOf("beef", "steak", "sirloin", "rindfleisch", "rindersteak", "rinderfilet", "roastbeef")
        ),
        fromSeed(
            "beef_liver", "Beef Liver (Pan-Seared)",
            listOf("en:livers", "en:beef-liver"),
            listOf("beef liver", "rinderleber", "kalbsleber", "leber")
        ),
        fromSeed(
            "chicken_thigh", "Chicken Thighs (Skin-On, Cooked)",
            listOf("en:chicken-thighs", "en:chicken-legs"),
            listOf("chicken thigh", "hähnchenschenkel", "haehnchenschenkel", "hähnchenkeule", "geflügelkeule")
        ),
        fromSeed(
            "chicken_breast", "Chicken Breast (Skinless, Cooked)",
            listOf("en:chicken-breasts", "en:chickens", "en:poultry"),
            listOf("chicken breast", "hähnchenbrust", "haehnchenbrust", "hühnerbrust", "huehnerbrust", "hähnchen", "chicken")
        ),
        fromSeed(
            "eggs", "Eggs (Whole, Boiled)",
            listOf("en:eggs", "en:chicken-eggs", "en:free-range-eggs"),
            listOf("eggs", "eier", "freilandeier", "bodenhaltung", "bio-eier", "vollei")
        ),
        fromSeed(
            "salmon", "Atlantic Salmon (Baked)",
            listOf("en:salmons", "en:atlantic-salmons", "en:smoked-salmons"),
            listOf("salmon", "lachs", "räucherlachs", "raeucherlachs", "wildlachs", "lachsfilet")
        ),
        fromSeed(
            "sardines", "Sardines (Canned in Olive Oil)",
            listOf("en:sardines", "en:canned-sardines"),
            listOf("sardines", "sardinen", "ölsardinen")
        ),
        fromSeed(
            "mackerel", "Mackerel (Baked)",
            listOf("en:mackerels"),
            listOf("mackerel", "makrele", "makrelenfilet")
        ),
        fromSeed(
            "tuna", "Tuna (Light, Canned in Water)",
            listOf("en:tunas", "en:canned-tunas"),
            listOf("tuna", "thunfisch", "thunfischfilet")
        ),
        fromSeed(
            "oats", "Rolled Oats (Dry)",
            listOf("en:rolled-oats", "en:oat-flakes", "en:oats", "en:porridge"),
            listOf("oats", "oatmeal", "haferflocken", "kernige haferflocken", "zarte haferflocken", "porridge", "hafer")
        ),
        fromSeed(
            "potatoes", "Potatoes (Boiled with Skin)",
            listOf("en:potatoes"),
            listOf("potato", "potatoes", "kartoffel", "kartoffeln", "pellkartoffeln")
        ),
        fromSeed(
            "sweet_potato", "Sweet Potato (Baked)",
            listOf("en:sweet-potatoes"),
            listOf("sweet potato", "süßkartoffel", "suesskartoffel")
        ),
        fromSeed(
            "quinoa", "Quinoa (Cooked)",
            listOf("en:quinoa"),
            listOf("quinoa")
        ),
        fromSeed(
            "brown_rice", "Brown Rice (Cooked)",
            listOf("en:brown-rices", "en:wholegrain-rices"),
            listOf("brown rice", "vollkornreis", "naturreis")
        ),
        fromSeed(
            "whole_wheat_bread", "Whole Wheat Sourdough Bread",
            listOf("en:wholemeal-breads", "en:sourdough-breads", "en:rye-breads", "en:breads"),
            listOf("vollkornbrot", "sauerteigbrot", "roggenbrot", "dinkelbrot", "bauernbrot", "whole wheat bread", "sourdough", "knäckebrot", "knaeckebrot", "brot")
        ),
        fromSeed(
            "lentils", "Lentils (Cooked)",
            listOf("en:lentils", "en:red-lentils", "en:green-lentils"),
            listOf("lentils", "linsen", "rote linsen", "berg-linsen", "belugalinsen")
        ),
        fromSeed(
            "chickpeas", "Chickpeas (Cooked)",
            listOf("en:chickpeas"),
            listOf("chickpeas", "kichererbsen")
        ),
        fromSeed(
            "black_beans", "Black Beans (Cooked)",
            listOf("en:black-beans", "en:kidney-beans", "en:beans"),
            listOf("black beans", "kidneybohnen", "schwarze bohnen", "weiße bohnen", "bohnen", "kidney beans")
        ),
        fromSeed(
            "tofu", "Firm Tofu (Calcium-Set)",
            listOf("en:tofu", "en:plain-tofu", "en:smoked-tofu"),
            listOf("tofu", "räuchertofu", "raeuchertofu", "naturtofu")
        ),
        fromSeed(
            "spinach", "Spinach (Raw)",
            listOf("en:spinaches", "en:frozen-spinach"),
            listOf("spinach", "spinat", "blattspinat", "rahmsinat", "babyspinat")
        ),
        fromSeed(
            "broccoli", "Broccoli (Steamed)",
            listOf("en:broccolis"),
            listOf("broccoli", "brokkoli")
        ),
        fromSeed(
            "sauerkraut", "Sauerkraut (Fermented Cabbage)",
            listOf("en:sauerkraut", "en:kimchi"),
            listOf("sauerkraut", "weinsauerkraut", "kimchi")
        ),
        fromSeed(
            "kale", "Kale (Raw)",
            listOf("en:kales"),
            listOf("kale", "grünkohl", "gruenkohl")
        ),
        fromSeed(
            "bell_pepper", "Red Bell Pepper (Raw)",
            listOf("en:bell-peppers", "en:sweet-peppers"),
            listOf("bell pepper", "paprika", "spitzpaprika")
        ),
        fromSeed(
            "carrots", "Carrots (Raw)",
            listOf("en:carrots"),
            listOf("carrot", "carrots", "karotte", "karotten", "möhre", "möhren", "moehren")
        ),
        fromSeed(
            "tomatoes", "Tomatoes (Fresh)",
            listOf("en:tomatoes", "en:canned-tomatoes", "en:tomato-purees", "en:passata"),
            listOf("tomato", "tomatoes", "tomaten", "passata", "passierte tomaten", "stückige tomaten", "tomatenmark")
        ),
        fromSeed(
            "mushrooms", "Mushrooms (Cremini / UV-Exposed)",
            listOf("en:mushrooms", "en:cultivated-mushrooms"),
            listOf("mushroom", "mushrooms", "champignons", "pilze", "shiitake", "pfifferlinge")
        ),
        fromSeed(
            "nori", "Nori Seaweed (Dried Sheets)",
            listOf("en:nori", "en:seaweeds"),
            listOf("nori", "seaweed", "algen", "wakame", "sushi-algen")
        ),
        fromSeed(
            "bananas", "Bananas",
            listOf("en:bananas"),
            listOf("banana", "bananas", "banane", "bananen")
        ),
        fromSeed(
            "oranges", "Oranges (Navel)",
            listOf("en:oranges", "en:mandarins", "en:clementines"),
            listOf("orange", "oranges", "orangen", "mandarine", "clementine")
        ),
        fromSeed(
            "kiwi", "Kiwi (Green)",
            listOf("en:kiwis"),
            listOf("kiwi")
        ),
        fromSeed(
            "blueberries", "Blueberries (Fresh)",
            listOf("en:blueberries", "en:berries"),
            listOf("blueberry", "blueberries", "blaubeeren", "heidelbeeren", "waldbeeren", "beerenmix")
        ),
        fromSeed(
            "strawberries", "Strawberries (Fresh)",
            listOf("en:strawberries", "en:raspberries"),
            listOf("strawberry", "strawberries", "erdbeeren", "himbeeren")
        ),
        fromSeed(
            "avocado", "Avocado",
            listOf("en:avocados", "en:guacamoles"),
            listOf("avocado", "guacamole")
        ),
        fromSeed(
            "almonds", "Almonds (Raw)",
            listOf("en:almonds", "en:almond-butters"),
            listOf("almond", "almonds", "mandeln", "mandelmus", "mandelkerne")
        ),
        fromSeed(
            "olive_oil", "Extra Virgin Olive Oil",
            listOf("en:olive-oils", "en:extra-virgin-olive-oils", "en:rapeseed-oils", "en:sunflower-oils"),
            listOf("olive oil", "olivenöl", "olivenoel", "rapsöl", "rapsoel", "sonnenblumenöl")
        ),
        fromSeed(
            "walnuts", "Walnuts (Raw)",
            listOf("en:walnuts"),
            listOf("walnut", "walnuts", "walnüsse", "walnuesse", "walnusskerne")
        ),
        fromSeed(
            "pumpkin_seeds", "Pumpkin Seeds (Pepitas)",
            listOf("en:pumpkin-seeds"),
            listOf("pumpkin seeds", "kürbiskerne", "kuerbiskerne")
        ),
        fromSeed(
            "sunflower_seeds", "Sunflower Seeds (Kernels)",
            listOf("en:sunflower-seeds"),
            listOf("sunflower seeds", "sonnenblumenkerne")
        ),
        fromSeed(
            "brazil_nuts", "Brazil Nuts",
            listOf("en:brazil-nuts"),
            listOf("brazil nuts", "paranüsse", "paranuesse")
        ),
        fromSeed(
            "chia_seeds", "Chia Seeds",
            listOf("en:chia-seeds"),
            listOf("chia", "chiasamen")
        ),
        fromSeed(
            "dark_chocolate", "Dark Chocolate 85% Cocoa",
            listOf("en:dark-chocolates", "en:chocolates", "en:cocoa-powder"),
            listOf("dark chocolate", "zartbitterschokolade", "edelschokolade", "bitterschokolade", "kakao", "backkakao", "schokolade")
        ),

        // --- 25 Additional Supermarket Staple Reference Profiles ---
        ReferenceMicroProfile(
            id = "quark_skyr",
            displayName = "Quark / Skyr",
            categoryTags = listOf("en:quarks", "en:skyr", "en:fromages-blancs", "de:magerquark", "de:speisequark"),
            keywords = listOf("magerquark", "speisequark", "quark", "skyr", "topfen"),
            microsPer100 = mapOf(
                VITAMIN_A to 18.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.28, VITAMIN_B3 to 0.15,
                VITAMIN_B5 to 0.45, VITAMIN_B6 to 0.06, VITAMIN_B7 to 4.0, VITAMIN_B9 to 16.0,
                VITAMIN_B12 to 0.80, VITAMIN_D to 0.05, VITAMIN_E to 0.04, VITAMIN_K to 2.5,
                CALCIUM to 110.0, PHOSPHORUS to 165.0, POTASSIUM to 125.0, SODIUM to 38.0,
                MAGNESIUM to 11.0, IRON to 0.15, ZINC to 0.55, IODINE to 24.0, SELENIUM to 9.5,
                COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        ReferenceMicroProfile(
            id = "mozzarella",
            displayName = "Mozzarella",
            categoryTags = listOf("en:mozzarella", "en:fresh-cheeses"),
            keywords = listOf("mozzarella", "burrata", "feta", "hirtenkäse", "schafskäse"),
            microsPer100 = mapOf(
                VITAMIN_A to 179.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.28, VITAMIN_B3 to 0.10,
                VITAMIN_B5 to 0.14, VITAMIN_B6 to 0.04, VITAMIN_B7 to 2.5, VITAMIN_B9 to 7.0,
                VITAMIN_B12 to 2.28, VITAMIN_D to 0.4, VITAMIN_E to 0.19, VITAMIN_K to 10.0,
                CALCIUM to 505.0, PHOSPHORUS to 354.0, POTASSIUM to 76.0, SODIUM to 486.0,
                MAGNESIUM to 20.0, IRON to 0.44, ZINC to 2.92, IODINE to 30.0, SELENIUM to 17.0,
                COPPER to 0.02, MANGANESE to 0.03
            )
        ),
        ReferenceMicroProfile(
            id = "cream_cheese",
            displayName = "Cream Cheese (Frischkäse)",
            categoryTags = listOf("en:cream-cheeses"),
            keywords = listOf("frischkäse", "frischkaese", "cream cheese", "philadelphia", "ricotta", "mascarpone"),
            microsPer100 = mapOf(
                VITAMIN_A to 280.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.19, VITAMIN_B3 to 0.14,
                VITAMIN_B5 to 0.52, VITAMIN_B6 to 0.05, VITAMIN_B7 to 2.0, VITAMIN_B9 to 11.0,
                VITAMIN_B12 to 0.42, VITAMIN_D to 0.4, VITAMIN_E to 0.65, VITAMIN_K to 10.0,
                CALCIUM to 98.0, PHOSPHORUS to 106.0, POTASSIUM to 138.0, SODIUM to 321.0,
                MAGNESIUM to 9.0, IRON to 0.38, ZINC to 0.51, IODINE to 22.0, SELENIUM to 8.6,
                COPPER to 0.02, MANGANESE to 0.01
            )
        ),
        ReferenceMicroProfile(
            id = "butter",
            displayName = "Butter",
            categoryTags = listOf("en:butters", "en:unsalted-butters", "en:salted-butters"),
            keywords = listOf("butter", "süßrahmbutter", "suessrahmbutter", "markenbutter", "kerrygold", "ghee"),
            microsPer100 = mapOf(
                VITAMIN_A to 684.0, VITAMIN_B2 to 0.03, VITAMIN_B12 to 0.17,
                VITAMIN_D to 1.5, VITAMIN_E to 2.32, VITAMIN_K to 21.0,
                CALCIUM to 24.0, PHOSPHORUS to 24.0, POTASSIUM to 24.0, SODIUM to 11.0,
                MAGNESIUM to 2.0, ZINC to 0.09, IODINE to 15.0, SELENIUM to 1.0
            )
        ),
        ReferenceMicroProfile(
            id = "kefir_buttermilk",
            displayName = "Kefir / Buttermilk",
            categoryTags = listOf("en:kefir", "en:buttermilks", "en:fermented-milk-drinks"),
            keywords = listOf("kefir", "buttermilch", "buttermilk", "dickmilch", "molke"),
            microsPer100 = mapOf(
                VITAMIN_A to 19.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.17, VITAMIN_B3 to 0.08,
                VITAMIN_B5 to 0.35, VITAMIN_B6 to 0.05, VITAMIN_B7 to 2.5, VITAMIN_B9 to 8.0,
                VITAMIN_B12 to 0.35, VITAMIN_D to 0.1, VITAMIN_E to 0.04, VITAMIN_K to 2.5,
                CALCIUM to 116.0, PHOSPHORUS to 92.0, POTASSIUM to 151.0, SODIUM to 50.0,
                MAGNESIUM to 11.0, IRON to 0.05, ZINC to 0.42, IODINE to 26.0, SELENIUM to 3.0
            )
        ),
        ReferenceMicroProfile(
            id = "oat_milk",
            displayName = "Oat Milk (Haferdrink)",
            categoryTags = listOf("en:oat-milks"),
            keywords = listOf("haferdrink", "hafermilch", "oat milk", "oat drink", "oatly"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.12, VITAMIN_B5 to 0.12, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 0.38, VITAMIN_D to 0.75, VITAMIN_E to 0.25,
                CALCIUM to 120.0, PHOSPHORUS to 50.0, POTASSIUM to 85.0, SODIUM to 40.0,
                MAGNESIUM to 12.0, IRON to 0.25, ZINC to 0.20, SELENIUM to 1.5, MANGANESE to 0.20
            )
        ),
        ReferenceMicroProfile(
            id = "soy_milk",
            displayName = "Soy Milk (Sojadrink)",
            categoryTags = listOf("en:soy-milks", "en:plant-based-milk-substitutes"),
            keywords = listOf("sojadrink", "sojamilch", "soy milk", "soy drink"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.18, VITAMIN_B3 to 0.35, VITAMIN_B6 to 0.05,
                VITAMIN_B9 to 18.0, VITAMIN_B12 to 0.38, VITAMIN_D to 0.75, VITAMIN_E to 0.60,
                CALCIUM to 120.0, PHOSPHORUS to 55.0, POTASSIUM to 118.0, SODIUM to 35.0,
                MAGNESIUM to 19.0, IRON to 0.45, ZINC to 0.25, COPPER to 0.11, MANGANESE to 0.17
            )
        ),
        ReferenceMicroProfile(
            id = "almond_coconut_drink",
            displayName = "Almond / Coconut / Rice Drink",
            categoryTags = listOf("en:almond-milks", "en:coconut-milks", "en:rice-milks"),
            keywords = listOf(
                "mandeldrink", "mandelmilch", "almond milk", "almond drink",
                "kokosdrink", "kokosmilch", "coconut drink", "coconut milk",
                "reisdrink", "reismilch", "rice milk", "rice drink"
            ),
            microsPer100 = mapOf(
                VITAMIN_B2 to 0.14, VITAMIN_B12 to 0.38, VITAMIN_D to 0.75, VITAMIN_E to 1.80,
                CALCIUM to 120.0, PHOSPHORUS to 24.0, POTASSIUM to 65.0, SODIUM to 45.0,
                MAGNESIUM to 8.0, IRON to 0.25, ZINC to 0.15, SELENIUM to 1.0,
                COPPER to 0.04, MANGANESE to 0.07
            )
        ),
        ReferenceMicroProfile(
            id = "coconut_water",
            displayName = "Coconut Water (Kokoswasser)",
            categoryTags = listOf("en:coconut-waters", "en:coconut-water", "de:kokoswasser"),
            keywords = listOf(
                "coconut water", "kokoswasser", "kokosnusswasser", "coco water",
                "eau de coco", "agua de coco", "kokosnuss wasser"
            ),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.06, VITAMIN_B3 to 0.08, VITAMIN_B5 to 0.04,
                VITAMIN_B6 to 0.03, VITAMIN_B9 to 3.0, VITAMIN_C to 2.4,
                CALCIUM to 24.0, PHOSPHORUS to 20.0, POTASSIUM to 250.0, SODIUM to 105.0,
                MAGNESIUM to 25.0, IRON to 0.29, ZINC to 0.10, SELENIUM to 1.0,
                COPPER to 0.04, MANGANESE to 0.14
            )
        ),
        ReferenceMicroProfile(
            id = "whey_protein",
            displayName = "Whey Protein Powder",
            categoryTags = listOf("en:protein-powders", "en:whey-proteins"),
            keywords = listOf("whey", "protein powder", "eiweißpulver", "eiweisspulver", "proteinpulver", "casein", "isolat"),
            microsPer100 = mapOf(
                VITAMIN_B2 to 0.80, VITAMIN_B5 to 1.50, VITAMIN_B6 to 0.35, VITAMIN_B12 to 2.0,
                CALCIUM to 450.0, PHOSPHORUS to 340.0, POTASSIUM to 520.0, SODIUM to 220.0,
                MAGNESIUM to 75.0, IRON to 1.0, ZINC to 1.5, IODINE to 40.0, SELENIUM to 18.0
            )
        ),
        ReferenceMicroProfile(
            id = "pasta_dry",
            displayName = "Dry Pasta / Semolina (Nudeln)",
            categoryTags = listOf("en:pastas", "en:dry-pastas", "en:spaghetti", "en:durum-wheat-pasta"),
            keywords = listOf("pasta", "spaghetti", "penne", "fusilli", "nudeln", "teigwaren", "hartweizen", "macaroni", "tagliatelle", "couscous"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.16, VITAMIN_B2 to 0.07, VITAMIN_B3 to 2.2, VITAMIN_B5 to 0.45,
                VITAMIN_B6 to 0.14, VITAMIN_B7 to 2.5, VITAMIN_B9 to 22.0, VITAMIN_E to 0.22,
                CALCIUM to 21.0, PHOSPHORUS to 189.0, POTASSIUM to 223.0, SODIUM to 6.0,
                MAGNESIUM to 53.0, IRON to 1.30, ZINC to 1.41, IODINE to 2.0, SELENIUM to 63.0,
                COPPER to 0.29, MANGANESE to 0.92
            )
        ),
        ReferenceMicroProfile(
            id = "white_rice",
            displayName = "White Rice (Dry / Basmati / Jasmine)",
            categoryTags = listOf("en:white-rices", "en:basmati-rices", "en:jasmine-rices", "en:rices"),
            keywords = listOf("basmati", "jasminreis", "parboiled", "milchreis", "risotto", "white rice", "reis", "rice"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.05, VITAMIN_B3 to 1.60, VITAMIN_B5 to 1.01,
                VITAMIN_B6 to 0.16, VITAMIN_B9 to 8.0, VITAMIN_E to 0.11,
                CALCIUM to 28.0, PHOSPHORUS to 115.0, POTASSIUM to 115.0, SODIUM to 5.0,
                MAGNESIUM to 25.0, IRON to 0.80, ZINC to 1.09, IODINE to 1.5, SELENIUM to 15.1,
                COPPER to 0.22, MANGANESE to 1.09
            )
        ),
        ReferenceMicroProfile(
            id = "wheat_bread_rolls",
            displayName = "Wheat Bread / Rolls (Brötchen / Toast)",
            categoryTags = listOf("en:white-breads", "en:sliced-breads", "en:baguettes", "en:wraps", "en:tortillas"),
            keywords = listOf("toastbrot", "brötchen", "broetchen", "baguette", "ciabatta", "wrap", "tortilla", "weißbrot", "weissbrot", "toast"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.18, VITAMIN_B2 to 0.09, VITAMIN_B3 to 1.80, VITAMIN_B5 to 0.42,
                VITAMIN_B6 to 0.08, VITAMIN_B9 to 26.0, VITAMIN_E to 0.35, VITAMIN_K to 1.8,
                CALCIUM to 60.0, PHOSPHORUS to 98.0, POTASSIUM to 126.0, SODIUM to 490.0,
                MAGNESIUM to 23.0, IRON to 1.25, ZINC to 0.78, IODINE to 5.0, SELENIUM to 22.0,
                COPPER to 0.15, MANGANESE to 0.56
            )
        ),
        ReferenceMicroProfile(
            id = "pork",
            displayName = "Pork (Schwein)",
            categoryTags = listOf("en:pork", "en:hams", "en:cured-hams", "en:sausages"),
            keywords = listOf("pork", "schwein", "schweinefleisch", "schweinefilet", "schinken", "kochschinken", "speck", "bacon", "bratwurst", "wurst", "salami"),
            microsPer100 = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.72, VITAMIN_B2 to 0.24, VITAMIN_B3 to 5.8,
                VITAMIN_B5 to 0.75, VITAMIN_B6 to 0.52, VITAMIN_B7 to 4.0, VITAMIN_B9 to 4.0,
                VITAMIN_B12 to 0.70, VITAMIN_D to 0.8, VITAMIN_E to 0.26, VITAMIN_K to 9.0,
                CALCIUM to 15.0, PHOSPHORUS to 220.0, POTASSIUM to 360.0, SODIUM to 62.0,
                MAGNESIUM to 25.0, IRON to 1.00, ZINC to 2.35, IODINE to 5.0, SELENIUM to 36.0,
                COPPER to 0.08, MANGANESE to 0.01
            )
        ),
        ReferenceMicroProfile(
            id = "turkey",
            displayName = "Turkey Breast (Pute)",
            categoryTags = listOf("en:turkeys", "en:turkey-breasts"),
            keywords = listOf("turkey", "pute", "putenbrust", "putenfilet", "putenfleisch"),
            microsPer100 = mapOf(
                VITAMIN_A to 5.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.14, VITAMIN_B3 to 9.6,
                VITAMIN_B5 to 0.85, VITAMIN_B6 to 0.55, VITAMIN_B7 to 5.0, VITAMIN_B9 to 8.0,
                VITAMIN_B12 to 0.90, VITAMIN_D to 0.2, VITAMIN_E to 0.18, VITAMIN_K to 4.5,
                CALCIUM to 14.0, PHOSPHORUS to 215.0, POTASSIUM to 290.0, SODIUM to 65.0,
                MAGNESIUM to 28.0, IRON to 1.15, ZINC to 1.85, IODINE to 6.0, SELENIUM to 30.0,
                COPPER to 0.07, MANGANESE to 0.02
            )
        ),
        ReferenceMicroProfile(
            id = "shrimp_whitefish",
            displayName = "White Fish / Freshwater Fish / Shrimp (Hecht / Kabeljau / Garnelen)",
            categoryTags = listOf("en:cods", "en:pollocks", "en:shrimps", "en:prawns", "en:white-fishes", "en:freshwater-fishes"),
            keywords = listOf(
                "cod", "kabeljau", "seelachs", "pangasius", "forelle", "trout",
                "shrimp", "garnelen", "fischstäbchen", "fischfilet",
                "pike", "hecht", "zander", "pike-perch", "pikeperch",
                "barsch", "perch", "carp", "karpfen", "dorade", "sea bream",
                "wolfsbarsch", "sea bass", "scholle", "plaice", "heilbutt", "halibut",
                "tilapia", "haddock", "schellfisch", "wels", "catfish",
                "saibling", "char", "dorsch", "rotbarsch", "redfish"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 18.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.07, VITAMIN_B3 to 2.4,
                VITAMIN_B5 to 0.35, VITAMIN_B6 to 0.25, VITAMIN_B7 to 2.5, VITAMIN_B9 to 10.0,
                VITAMIN_B12 to 1.50, VITAMIN_D to 1.2, VITAMIN_E to 0.85,
                CALCIUM to 35.0, PHOSPHORUS to 215.0, POTASSIUM to 320.0, SODIUM to 110.0,
                MAGNESIUM to 34.0, IRON to 0.45, ZINC to 0.85, IODINE to 110.0, SELENIUM to 38.0,
                COPPER to 0.12, MANGANESE to 0.03
            )
        ),
        ReferenceMicroProfile(
            id = "peanut_butter",
            displayName = "Peanut Butter / Peanuts (Erdnussmus)",
            categoryTags = listOf("en:peanut-butters", "en:peanuts"),
            keywords = listOf("peanut butter", "peanuts", "erdnussbutter", "erdnussmus", "erdnüsse", "erdnuesse"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.15, VITAMIN_B2 to 0.19, VITAMIN_B3 to 13.4, VITAMIN_B5 to 1.14,
                VITAMIN_B6 to 0.44, VITAMIN_B7 to 34.0, VITAMIN_B9 to 87.0, VITAMIN_E to 9.1,
                CALCIUM to 49.0, PHOSPHORUS to 339.0, POTASSIUM to 558.0, SODIUM to 17.0,
                MAGNESIUM to 168.0, IRON to 1.74, ZINC to 2.51, IODINE to 2.0, SELENIUM to 4.1,
                COPPER to 0.43, MANGANESE to 1.45
            )
        ),
        ReferenceMicroProfile(
            id = "hummus",
            displayName = "Hummus",
            categoryTags = listOf("en:hummus"),
            keywords = listOf("hummus", "humus", "kichererbsenaufstrich"),
            microsPer100 = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.15, VITAMIN_B2 to 0.06, VITAMIN_B3 to 0.58,
                VITAMIN_B5 to 0.25, VITAMIN_B6 to 0.20, VITAMIN_B9 to 83.0, VITAMIN_C to 0.8,
                VITAMIN_E to 1.2, VITAMIN_K to 4.5, CALCIUM to 49.0, PHOSPHORUS to 176.0,
                POTASSIUM to 228.0, SODIUM to 379.0, MAGNESIUM to 71.0, IRON to 2.44,
                ZINC to 1.83, SELENIUM to 2.6, COPPER to 0.53, MANGANESE to 0.77
            )
        ),
        ReferenceMicroProfile(
            id = "orange_juice",
            displayName = "Orange Juice (Orangensaft)",
            categoryTags = listOf("en:orange-juices", "en:citrus-juices", "en:multivitamin-juices"),
            keywords = listOf("orange juice", "orangensaft", "o-saft", "multivitaminsaft", "grapefruitsaft"),
            microsPer100 = mapOf(
                VITAMIN_A to 10.0, VITAMIN_B1 to 0.09, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.40,
                VITAMIN_B5 to 0.19, VITAMIN_B6 to 0.04, VITAMIN_B9 to 30.0, VITAMIN_C to 50.0,
                VITAMIN_E to 0.04, CALCIUM to 11.0, PHOSPHORUS to 17.0, POTASSIUM to 200.0,
                SODIUM to 1.0, MAGNESIUM to 11.0, IRON to 0.20, ZINC to 0.05, COPPER to 0.04, MANGANESE to 0.01
            )
        ),
        ReferenceMicroProfile(
            id = "apple_juice_apples",
            displayName = "Apples / Apple Juice (Apfel)",
            categoryTags = listOf("en:apples", "en:apple-juices", "en:applesauces"),
            keywords = listOf("apple", "apples", "apfel", "äpfel", "apfelsaft", "apfelmus", "birne", "pear"),
            microsPer100 = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.09,
                VITAMIN_B5 to 0.06, VITAMIN_B6 to 0.04, VITAMIN_B9 to 3.0, VITAMIN_C to 4.6,
                VITAMIN_E to 0.18, VITAMIN_K to 2.2, CALCIUM to 6.0, PHOSPHORUS to 11.0,
                POTASSIUM to 107.0, SODIUM to 1.0, MAGNESIUM to 5.0, IRON to 0.12,
                ZINC to 0.04, COPPER to 0.03, MANGANESE to 0.04
            )
        ),
        ReferenceMicroProfile(
            id = "green_peas",
            displayName = "Green Peas / Sweet Corn (Erbsen / Mais)",
            categoryTags = listOf("en:peas", "en:green-peas", "en:sweet-corn"),
            keywords = listOf("peas", "erbsen", "zuckermais", "mais", "sweet corn"),
            microsPer100 = mapOf(
                VITAMIN_A to 38.0, VITAMIN_B1 to 0.27, VITAMIN_B2 to 0.13, VITAMIN_B3 to 2.09,
                VITAMIN_B5 to 0.10, VITAMIN_B6 to 0.17, VITAMIN_B9 to 65.0, VITAMIN_C to 14.2,
                VITAMIN_E to 0.13, VITAMIN_K to 24.8, CALCIUM to 25.0, PHOSPHORUS to 108.0,
                POTASSIUM to 244.0, SODIUM to 5.0, MAGNESIUM to 33.0, IRON to 1.47,
                ZINC to 1.24, SELENIUM to 1.8, COPPER to 0.18, MANGANESE to 0.41
            )
        ),
        ReferenceMicroProfile(
            id = "cashews",
            displayName = "Cashews",
            categoryTags = listOf("en:cashew-nuts"),
            keywords = listOf("cashew", "cashews", "cashewkerne", "cashewmus"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.42, VITAMIN_B2 to 0.06, VITAMIN_B3 to 1.06, VITAMIN_B5 to 0.86,
                VITAMIN_B6 to 0.42, VITAMIN_B9 to 25.0, VITAMIN_E to 0.90, VITAMIN_K to 34.1,
                CALCIUM to 37.0, PHOSPHORUS to 593.0, POTASSIUM to 660.0, SODIUM to 12.0,
                MAGNESIUM to 292.0, IRON to 6.68, ZINC to 5.78, SELENIUM to 19.9,
                COPPER to 2.20, MANGANESE to 1.66
            )
        ),
        ReferenceMicroProfile(
            id = "hazelnuts",
            displayName = "Hazelnuts (Haselnüsse)",
            categoryTags = listOf("en:hazelnuts", "en:mixed-nuts"),
            keywords = listOf("hazelnut", "hazelnuts", "haselnüsse", "haselnuesse", "haselnuss", "studentenfutter", "nussmix", "trail mix"),
            microsPer100 = mapOf(
                VITAMIN_A to 1.0, VITAMIN_B1 to 0.64, VITAMIN_B2 to 0.11, VITAMIN_B3 to 1.80,
                VITAMIN_B5 to 0.92, VITAMIN_B6 to 0.56, VITAMIN_B7 to 30.0, VITAMIN_B9 to 113.0,
                VITAMIN_C to 6.3, VITAMIN_E to 15.0, VITAMIN_K to 14.2, CALCIUM to 114.0,
                PHOSPHORUS to 290.0, POTASSIUM to 680.0, SODIUM to 0.0, MAGNESIUM to 163.0,
                IRON to 4.70, ZINC to 2.45, SELENIUM to 2.4, COPPER to 1.73, MANGANESE to 6.18
            )
        ),
        ReferenceMicroProfile(
            id = "flaxseeds",
            displayName = "Flaxseeds (Leinsamen)",
            categoryTags = listOf("en:flax-seeds"),
            keywords = listOf("flax", "flaxseed", "leinsamen", "geschrotete leinsamen"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 1.64, VITAMIN_B2 to 0.16, VITAMIN_B3 to 3.08, VITAMIN_B5 to 0.99,
                VITAMIN_B6 to 0.47, VITAMIN_B9 to 87.0, VITAMIN_E to 0.31, VITAMIN_K to 4.3,
                CALCIUM to 255.0, PHOSPHORUS to 642.0, POTASSIUM to 813.0, SODIUM to 30.0,
                MAGNESIUM to 392.0, IRON to 5.73, ZINC to 4.34, SELENIUM to 25.4,
                COPPER to 1.22, MANGANESE to 2.48
            )
        ),
        ReferenceMicroProfile(
            id = "sesame_tahini",
            displayName = "Sesame / Tahini",
            categoryTags = listOf("en:sesame-seeds", "en:tahini"),
            keywords = listOf("sesame", "sesam", "tahini", "tahina", "sesammus"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 1.22, VITAMIN_B2 to 0.47, VITAMIN_B3 to 5.45, VITAMIN_B5 to 0.69,
                VITAMIN_B6 to 0.15, VITAMIN_B9 to 98.0, VITAMIN_E to 0.25,
                CALCIUM to 426.0, PHOSPHORUS to 732.0, POTASSIUM to 414.0, SODIUM to 115.0,
                MAGNESIUM to 95.0, IRON to 8.95, ZINC to 4.62, SELENIUM to 34.4,
                COPPER to 1.61, MANGANESE to 1.45
            )
        ),
        ReferenceMicroProfile(
            id = "rice_cakes_corn",
            displayName = "Rice / Corn Cakes (Reiswaffeln)",
            categoryTags = listOf("en:puffed-rice-cakes", "en:corn-cakes"),
            keywords = listOf("reiswaffel", "reiswaffeln", "maiswaffel", "rice cake", "corn cake", "knusperbrot"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.17, VITAMIN_B3 to 7.8, VITAMIN_B5 to 1.0,
                VITAMIN_B6 to 0.15, VITAMIN_B9 to 21.0, CALCIUM to 11.0, PHOSPHORUS to 360.0,
                POTASSIUM to 290.0, SODIUM to 26.0, MAGNESIUM to 131.0, IRON to 1.49,
                ZINC to 3.00, SELENIUM to 23.4, COPPER to 0.42, MANGANESE to 3.74
            )
        ),
        ReferenceMicroProfile(
            id = "cucumber_lettuce",
            displayName = "Cucumber / Lettuce / Zucchini",
            categoryTags = listOf("en:cucumbers", "en:lettuces", "en:zucchinis", "en:salads"),
            keywords = listOf("cucumber", "gurke", "salatgurke", "salat", "feldsalat", "rucola", "eisbergsalat", "zucchini", "aubergine"),
            microsPer100 = mapOf(
                VITAMIN_A to 35.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.25,
                VITAMIN_B5 to 0.22, VITAMIN_B6 to 0.07, VITAMIN_B9 to 35.0, VITAMIN_C to 9.0,
                VITAMIN_E to 0.15, VITAMIN_K to 45.0, CALCIUM to 24.0, PHOSPHORUS to 28.0,
                POTASSIUM to 195.0, SODIUM to 8.0, MAGNESIUM to 15.0, IRON to 0.45,
                ZINC to 0.22, IODINE to 2.0, SELENIUM to 0.3, COPPER to 0.05, MANGANESE to 0.13
            )
        ),
        ReferenceMicroProfile(
            id = "tomato_juice",
            displayName = "Tomato / Vegetable Juice (Tomatensaft)",
            categoryTags = listOf("en:tomato-juices", "en:vegetable-juices"),
            keywords = listOf("tomato juice", "tomatensaft", "gemüsesaft", "gemuesesaft", "vegetable juice"),
            microsPer100 = mapOf(
                VITAMIN_A to 23.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.67,
                VITAMIN_B5 to 0.25, VITAMIN_B6 to 0.11, VITAMIN_B9 to 20.0, VITAMIN_C to 18.3,
                VITAMIN_E to 0.32, VITAMIN_K to 2.3, CALCIUM to 10.0, PHOSPHORUS to 18.0,
                POTASSIUM to 217.0, SODIUM to 250.0, MAGNESIUM to 11.0, IRON to 0.43,
                ZINC to 0.15, COPPER to 0.06, MANGANESE to 0.07
            )
        ),
        ReferenceMicroProfile(
            id = "carrot_juice",
            displayName = "Carrot Juice (Karottensaft)",
            categoryTags = listOf("en:carrot-juices"),
            keywords = listOf("carrot juice", "karottensaft", "möhrensaft", "moehrensaft"),
            microsPer100 = mapOf(
                VITAMIN_A to 956.0, VITAMIN_B1 to 0.09, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.39,
                VITAMIN_B5 to 0.23, VITAMIN_B6 to 0.22, VITAMIN_B9 to 4.0, VITAMIN_C to 8.5,
                VITAMIN_E to 1.16, VITAMIN_K to 15.5, CALCIUM to 24.0, PHOSPHORUS to 42.0,
                POTASSIUM to 292.0, SODIUM to 66.0, MAGNESIUM to 14.0, IRON to 0.46,
                ZINC to 0.18, SELENIUM to 0.6, COPPER to 0.05, MANGANESE to 0.13
            )
        ),
        ReferenceMicroProfile(
            id = "beetroot_juice",
            displayName = "Beetroot Juice (Rote-Bete-Saft)",
            categoryTags = listOf("en:beetroot-juices", "en:beet-juices"),
            keywords = listOf("beetroot juice", "beet juice", "rote bete saft", "rote-bete-saft", "rote betesaft", "randensaft"),
            microsPer100 = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.03, VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.30,
                VITAMIN_B5 to 0.14, VITAMIN_B6 to 0.06, VITAMIN_B9 to 80.0, VITAMIN_C to 4.5,
                CALCIUM to 16.0, PHOSPHORUS to 36.0, POTASSIUM to 290.0, SODIUM to 65.0,
                MAGNESIUM to 21.0, IRON to 0.75, ZINC to 0.30, COPPER to 0.07, MANGANESE to 0.30
            )
        ),
        ReferenceMicroProfile(
            id = "berry_pomegranate_grape_juice",
            displayName = "Berry / Pomegranate / Grape Juice",
            categoryTags = listOf(
                "en:grape-juices", "en:cranberry-juices", "en:pomegranate-juices",
                "en:berry-juices", "en:blackcurrant-juices", "en:cherry-juices"
            ),
            keywords = listOf(
                "grape juice", "traubensaft", "pomegranate juice", "granatapfelsaft",
                "cranberry juice", "cranberrysaft", "johannisbeersaft", "kirschsaft",
                "holundersaft", "aroniasaft", "heidelbeersaft", "beerensaft", "sauerkirschsaft"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 3.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.25,
                VITAMIN_B5 to 0.10, VITAMIN_B6 to 0.05, VITAMIN_B9 to 16.0, VITAMIN_C to 24.0,
                VITAMIN_E to 0.18, VITAMIN_K to 8.0, CALCIUM to 11.0, PHOSPHORUS to 14.0,
                POTASSIUM to 175.0, SODIUM to 5.0, MAGNESIUM to 9.0, IRON to 0.24,
                ZINC to 0.09, COPPER to 0.05, MANGANESE to 0.18
            )
        ),
        ReferenceMicroProfile(
            id = "tropical_smoothie_juice",
            displayName = "Fruit Smoothie / Direct Juice (Smoothie / Direktsaft)",
            categoryTags = listOf(
                "en:smoothies", "en:fruit-smoothies", "en:pineapple-juices",
                "en:mango-juices", "en:fruit-juices", "en:squeezed-juices", "en:multifruit-juices"
            ),
            keywords = listOf(
                "smoothie", "ananassaft", "pineapple juice", "mangosaft", "mango juice",
                "maracujasaft", "passion fruit juice", "direktsaft", "fruchtsaft",
                "mehrfruchtsaft", "multisaft", "birnensaft", "pfirsichsaft"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 32.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.03, VITAMIN_B3 to 0.35,
                VITAMIN_B5 to 0.15, VITAMIN_B6 to 0.10, VITAMIN_B9 to 22.0, VITAMIN_C to 34.0,
                VITAMIN_E to 0.35, VITAMIN_K to 3.5, CALCIUM to 14.0, PHOSPHORUS to 16.0,
                POTASSIUM to 185.0, SODIUM to 3.0, MAGNESIUM to 13.0, IRON to 0.28,
                ZINC to 0.10, COPPER to 0.06, MANGANESE to 0.25
            )
        ),
        ReferenceMicroProfile(
            id = "fruit_spritzer_schorle",
            displayName = "Fruit Spritzer (Schorle)",
            categoryTags = listOf("en:apple-spritzers", "en:fruit-spritzers", "de:schorlen", "de:apfelschorlen"),
            keywords = listOf(
                "apfelschorle", "saftschorle", "johannisbeerschorle", "maracujaschorle",
                "rhabarberschorle", "traubenschorle", "schorle", "spritzer"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 2.0, VITAMIN_B1 to 0.02, VITAMIN_B2 to 0.02, VITAMIN_B3 to 0.08,
                VITAMIN_B5 to 0.05, VITAMIN_B6 to 0.03, VITAMIN_B9 to 5.0, VITAMIN_C to 7.0,
                CALCIUM to 7.0, PHOSPHORUS to 7.0, POTASSIUM to 65.0, SODIUM to 4.0,
                MAGNESIUM to 4.5, IRON to 0.08, ZINC to 0.03, COPPER to 0.02, MANGANESE to 0.03
            )
        ),
        ReferenceMicroProfile(
            id = "brewed_coffee",
            displayName = "Brewed Coffee / Espresso (Kaffee)",
            categoryTags = listOf("en:coffees", "en:brewed-coffees", "en:espressos", "en:iced-coffees"),
            keywords = listOf("coffee", "kaffee", "espresso", "cold brew", "americano", "filterkaffee"),
            microsPer100 = mapOf(
                VITAMIN_B2 to 0.08, VITAMIN_B3 to 0.19, VITAMIN_B5 to 0.25, VITAMIN_B9 to 2.0,
                CALCIUM to 2.0, PHOSPHORUS to 3.0, POTASSIUM to 49.0, SODIUM to 2.0,
                MAGNESIUM to 3.0, MANGANESE to 0.02
            )
        ),
        ReferenceMicroProfile(
            id = "green_black_tea",
            displayName = "Green / Black Tea & Matcha (Tee)",
            categoryTags = listOf("en:green-teas", "en:black-teas", "en:teas", "en:herbal-teas", "en:matcha", "en:kombucha"),
            keywords = listOf(
                "green tea", "grüner tee", "gruener tee", "grüntee", "gruentee",
                "matcha", "black tea", "schwarztee", "kräutertee", "kraeutertee", "kombucha"
            ),
            microsPer100 = mapOf(
                VITAMIN_B2 to 0.06, VITAMIN_B9 to 5.0,
                POTASSIUM to 18.0, SODIUM to 1.0, MAGNESIUM to 2.0, MANGANESE to 0.22
            )
        ),
        ReferenceMicroProfile(
            id = "vegetable_broth",
            displayName = "Vegetable / Bone Broth (Brühe)",
            categoryTags = listOf("en:broths", "en:vegetable-broths", "en:bouillons"),
            keywords = listOf(
                "broth", "brühe", "bruehe", "gemüsebrühe", "gemuesebruehe",
                "knochenbrühe", "knochenbruehe", "bouillon", "hühnerbrühe", "rinderbrühe"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 18.0, VITAMIN_B3 to 0.35, VITAMIN_B6 to 0.04, VITAMIN_B9 to 4.0,
                CALCIUM to 10.0, PHOSPHORUS to 14.0, POTASSIUM to 85.0, SODIUM to 360.0,
                MAGNESIUM to 6.0, IRON to 0.20, ZINC to 0.10, SELENIUM to 1.5
            )
        ),
        ReferenceMicroProfile(
            id = "cocoa_milk_drink",
            displayName = "Chocolate Milk / Cocoa Drink (Kakao)",
            categoryTags = listOf("en:chocolate-milks", "en:cocoa-drinks"),
            keywords = listOf("chocolate milk", "schokomilch", "kakaodrink", "trinkschokolade", "kakao", "cocoa drink"),
            microsPer100 = mapOf(
                VITAMIN_A to 28.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.17, VITAMIN_B3 to 0.18,
                VITAMIN_B5 to 0.34, VITAMIN_B6 to 0.05, VITAMIN_B9 to 7.0, VITAMIN_B12 to 0.38,
                VITAMIN_D to 0.5, CALCIUM to 112.0, PHOSPHORUS to 105.0, POTASSIUM to 168.0,
                SODIUM to 52.0, MAGNESIUM to 18.0, IRON to 0.35, ZINC to 0.50,
                IODINE to 22.0, SELENIUM to 4.0, COPPER to 0.07, MANGANESE to 0.05
            )
        ),
        ReferenceMicroProfile(
            id = "pizza_flammkuchen",
            displayName = "Pizza / Flammkuchen",
            categoryTags = listOf("en:pizzas", "en:frozen-pizzas", "en:flammekueche"),
            keywords = listOf("pizza", "flammkuchen", "calzone", "pinsa"),
            microsPer100 = mapOf(
                VITAMIN_A to 64.0, VITAMIN_B1 to 0.22, VITAMIN_B2 to 0.19, VITAMIN_B3 to 2.6,
                VITAMIN_B5 to 0.40, VITAMIN_B6 to 0.09, VITAMIN_B9 to 42.0, VITAMIN_B12 to 0.38,
                VITAMIN_C to 2.5, VITAMIN_E to 0.90, VITAMIN_K to 9.0, CALCIUM to 172.0,
                PHOSPHORUS to 185.0, POTASSIUM to 175.0, SODIUM to 540.0, MAGNESIUM to 24.0,
                IRON to 1.85, ZINC to 1.25, IODINE to 14.0, SELENIUM to 18.0, COPPER to 0.11, MANGANESE to 0.34
            )
        ),
        ReferenceMicroProfile(
            id = "tomato_sauce_passata",
            displayName = "Tomato Sauce / Passata / Ketchup",
            categoryTags = listOf("en:tomato-sauces", "en:tomato-purees", "en:ketchups", "en:pasta-sauces"),
            keywords = listOf(
                "passata", "tomatensauce", "tomatensoße", "tomatensosse", "tomato sauce",
                "ketchup", "tomatenmark", "bolognese", "arrabbiata", "napoli", "sugo", "marinara"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 45.0, VITAMIN_B1 to 0.05, VITAMIN_B2 to 0.06, VITAMIN_B3 to 1.15,
                VITAMIN_B5 to 0.30, VITAMIN_B6 to 0.15, VITAMIN_B9 to 15.0, VITAMIN_C to 12.0,
                VITAMIN_E to 1.80, VITAMIN_K to 4.8, CALCIUM to 18.0, PHOSPHORUS to 32.0,
                POTASSIUM to 355.0, SODIUM to 410.0, MAGNESIUM to 19.0, IRON to 0.90,
                ZINC to 0.22, COPPER to 0.14, MANGANESE to 0.16
            )
        ),
        ReferenceMicroProfile(
            id = "pesto",
            displayName = "Pesto",
            categoryTags = listOf("en:pestos", "en:basil-pestos", "en:red-pestos"),
            keywords = listOf("pesto", "pesto genovese", "pesto rosso", "basilikumpesto"),
            microsPer100 = mapOf(
                VITAMIN_A to 115.0, VITAMIN_B1 to 0.07, VITAMIN_B2 to 0.14, VITAMIN_B3 to 0.90,
                VITAMIN_B6 to 0.12, VITAMIN_B9 to 28.0, VITAMIN_B12 to 0.35, VITAMIN_C to 4.0,
                VITAMIN_E to 8.5, VITAMIN_K to 95.0, CALCIUM to 245.0, PHOSPHORUS to 210.0,
                POTASSIUM to 240.0, SODIUM to 780.0, MAGNESIUM to 52.0, IRON to 1.65,
                ZINC to 1.25, SELENIUM to 6.5, COPPER to 0.25, MANGANESE to 0.72
            )
        ),
        ReferenceMicroProfile(
            id = "protein_bar_pudding",
            displayName = "Protein Bar / Protein Pudding (Eiweißriegel)",
            categoryTags = listOf("en:protein-bars", "en:high-protein-desserts", "en:protein-puddings"),
            keywords = listOf(
                "protein bar", "proteinriegel", "eiweißriegel", "eiweissriegel",
                "protein pudding", "high protein pudding", "protein mousse", "protein shake", "protein drink"
            ),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.25, VITAMIN_B2 to 0.35, VITAMIN_B3 to 2.4, VITAMIN_B5 to 1.0,
                VITAMIN_B6 to 0.28, VITAMIN_B9 to 35.0, VITAMIN_B12 to 0.90, VITAMIN_E to 2.0,
                CALCIUM to 215.0, PHOSPHORUS to 235.0, POTASSIUM to 275.0, SODIUM to 220.0,
                MAGNESIUM to 60.0, IRON to 2.2, ZINC to 1.8, IODINE to 20.0, SELENIUM to 12.0,
                COPPER to 0.25, MANGANESE to 0.45
            )
        ),
        ReferenceMicroProfile(
            id = "potato_chips_fries",
            displayName = "Potato Chips / Fries (Chips / Pommes)",
            categoryTags = listOf("en:potato-crisps", "en:chips-and-fries", "en:french-fries", "en:tortilla-chips"),
            keywords = listOf("potato chips", "kartoffelchips", "pommes", "french fries", "tortilla chips", "nachos", "kartoffelpuffer", "rösti", "roesti", "kroketten"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.16, VITAMIN_B2 to 0.08, VITAMIN_B3 to 3.8, VITAMIN_B5 to 0.62,
                VITAMIN_B6 to 0.50, VITAMIN_B9 to 34.0, VITAMIN_C to 14.0, VITAMIN_E to 5.2,
                VITAMIN_K to 15.0, CALCIUM to 22.0, PHOSPHORUS to 148.0, POTASSIUM to 840.0,
                SODIUM to 480.0, MAGNESIUM to 56.0, IRON to 1.35, ZINC to 0.95,
                SELENIUM to 6.0, COPPER to 0.24, MANGANESE to 0.40
            )
        ),
        ReferenceMicroProfile(
            id = "pretzel_laugen",
            displayName = "Pretzel / Lye Bakery (Brezel / Laugengebäck)",
            categoryTags = listOf("en:pretzels", "de:laugengebäck", "en:crackers"),
            keywords = listOf("brezel", "pretzel", "laugenbrötchen", "laugenstange", "laugengebäck", "salzstangen", "cracker", "grissini"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.24, VITAMIN_B2 to 0.12, VITAMIN_B3 to 2.5, VITAMIN_B5 to 0.45,
                VITAMIN_B6 to 0.09, VITAMIN_B9 to 32.0, VITAMIN_E to 0.35, CALCIUM to 34.0,
                PHOSPHORUS to 112.0, POTASSIUM to 155.0, SODIUM to 980.0, MAGNESIUM to 28.0,
                IRON to 1.65, ZINC to 0.95, SELENIUM to 26.0, COPPER to 0.18, MANGANESE to 0.72
            )
        ),
        ReferenceMicroProfile(
            id = "dried_fruit_raisins",
            displayName = "Dried Fruit / Raisins / Dates (Trockenobst)",
            categoryTags = listOf("en:dried-fruits", "en:raisins", "en:dates", "en:dried-apricots", "en:dried-figs"),
            keywords = listOf(
                "raisins", "rosinen", "sultaninen", "datteln", "dates", "trockenobst",
                "getrocknete aprikosen", "dried apricots", "feigen", "dried figs", "cranberries", "pflaumen getrocknet"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 18.0, VITAMIN_B1 to 0.08, VITAMIN_B2 to 0.11, VITAMIN_B3 to 1.15,
                VITAMIN_B5 to 0.45, VITAMIN_B6 to 0.20, VITAMIN_B9 to 10.0, VITAMIN_C to 2.5,
                VITAMIN_E to 0.35, VITAMIN_K to 4.5, CALCIUM to 58.0, PHOSPHORUS to 85.0,
                POTASSIUM to 740.0, SODIUM to 14.0, MAGNESIUM to 42.0, IRON to 1.85,
                ZINC to 0.32, SELENIUM to 1.2, COPPER to 0.32, MANGANESE to 0.30
            )
        ),
        ReferenceMicroProfile(
            id = "jam_honey",
            displayName = "Fruit Jam / Honey (Marmelade / Honig)",
            categoryTags = listOf("en:jams", "en:fruit-preserves", "en:honeys", "en:marmalades", "en:maple-syrups"),
            keywords = listOf(
                "marmelade", "konfitüre", "konfituere", "fruchtaufstrich", "jam", "marmalade",
                "honig", "honey", "blütenhonig", "waldhonig", "ahornsirup", "maple syrup"
            ),
            microsPer100 = mapOf(
                VITAMIN_B2 to 0.04, VITAMIN_B3 to 0.15, VITAMIN_B5 to 0.08, VITAMIN_B6 to 0.04,
                VITAMIN_B9 to 12.0, VITAMIN_C to 8.0, CALCIUM to 18.0, PHOSPHORUS to 14.0,
                POTASSIUM to 85.0, SODIUM to 12.0, MAGNESIUM to 8.0, IRON to 0.42,
                ZINC to 0.15, COPPER to 0.06, MANGANESE to 0.14
            )
        ),
        ReferenceMicroProfile(
            id = "ice_cream_pudding",
            displayName = "Ice Cream / Pudding / Milchreis",
            categoryTags = listOf("en:ice-creams", "en:dairy-desserts", "en:puddings", "en:rice-puddings"),
            keywords = listOf(
                "ice cream", "eiscreme", "speiseeis", "vanilleeis", "schokoeis",
                "pudding", "milchreis", "grießbrei", "griessbrei", "tiramisu", "mousse au chocolat"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 88.0, VITAMIN_B1 to 0.04, VITAMIN_B2 to 0.21, VITAMIN_B3 to 0.14,
                VITAMIN_B5 to 0.48, VITAMIN_B6 to 0.04, VITAMIN_B9 to 6.0, VITAMIN_B12 to 0.36,
                VITAMIN_D to 0.2, VITAMIN_E to 0.28, CALCIUM to 118.0, PHOSPHORUS to 102.0,
                POTASSIUM to 175.0, SODIUM to 72.0, MAGNESIUM to 14.0, IRON to 0.20,
                ZINC to 0.55, IODINE to 20.0, SELENIUM to 3.5, COPPER to 0.04, MANGANESE to 0.03
            )
        ),
        ReferenceMicroProfile(
            id = "vegetable_spread",
            displayName = "Vegetable / Plant Spread (Brotaufstrich)",
            categoryTags = listOf("en:vegetable-spreads", "en:plant-based-spreads", "en:savoury-spreads"),
            keywords = listOf(
                "aufstrich", "brotaufstrich", "gemüseaufstrich", "streichcreme",
                "baba ganoush", "guacamole", "avocadocreme", "tzatziki", "zaziki", "obazda", "kräuterquark"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 62.0, VITAMIN_B1 to 0.08, VITAMIN_B2 to 0.07, VITAMIN_B3 to 1.1,
                VITAMIN_B5 to 0.32, VITAMIN_B6 to 0.14, VITAMIN_B9 to 36.0, VITAMIN_C to 11.0,
                VITAMIN_E to 5.4, VITAMIN_K to 18.0, CALCIUM to 44.0, PHOSPHORUS to 88.0,
                POTASSIUM to 245.0, SODIUM to 430.0, MAGNESIUM to 38.0, IRON to 1.25,
                ZINC to 0.72, SELENIUM to 4.5, COPPER to 0.24, MANGANESE to 0.38
            )
        ),
        ReferenceMicroProfile(
            id = "soup_stew",
            displayName = "Soup / Stew (Suppe / Eintopf)",
            categoryTags = listOf("en:soups", "en:vegetable-soups", "en:stews", "en:lentil-soups", "en:tomato-soups"),
            keywords = listOf(
                "suppe", "eintopf", "soup", "stew", "linsensuppe", "tomatensuppe",
                "kürbissuppe", "kuerbissuppe", "kartoffelsuppe", "erbsensuppe", "gulaschsuppe", "chili con carne", "chili sin carne"
            ),
            microsPer100 = mapOf(
                VITAMIN_A to 68.0, VITAMIN_B1 to 0.06, VITAMIN_B2 to 0.05, VITAMIN_B3 to 0.85,
                VITAMIN_B5 to 0.26, VITAMIN_B6 to 0.10, VITAMIN_B9 to 28.0, VITAMIN_C to 7.5,
                VITAMIN_E to 0.55, VITAMIN_K to 8.5, CALCIUM to 24.0, PHOSPHORUS to 52.0,
                POTASSIUM to 215.0, SODIUM to 340.0, MAGNESIUM to 18.0, IRON to 0.85,
                ZINC to 0.42, SELENIUM to 2.5, COPPER to 0.09, MANGANESE to 0.18
            )
        ),
        ReferenceMicroProfile(
            id = "mayo_dressing",
            displayName = "Mayonnaise / Salad Dressing",
            categoryTags = listOf("en:mayonnaises", "en:salad-dressings", "en:remoulades"),
            keywords = listOf("mayonnaise", "mayo", "remoulade", "salad dressing", "salatdressing", "vinaigrette", "aioli", "senf", "mustard"),
            microsPer100 = mapOf(
                VITAMIN_A to 28.0, VITAMIN_B2 to 0.04, VITAMIN_B9 to 6.0, VITAMIN_B12 to 0.14,
                VITAMIN_D to 0.4, VITAMIN_E to 6.8, VITAMIN_K to 42.0, CALCIUM to 18.0,
                PHOSPHORUS to 34.0, POTASSIUM to 42.0, SODIUM to 620.0, MAGNESIUM to 6.0,
                IRON to 0.35, ZINC to 0.22, SELENIUM to 4.5, COPPER to 0.04, MANGANESE to 0.06
            )
        ),
        ReferenceMicroProfile(
            id = "natto",
            displayName = "Natto (Fermented Soybeans)",
            categoryTags = listOf("en:natto", "en:fermented-soybeans"),
            keywords = listOf("natto", "fermented soybeans", "fermentierte sojabohnen"),
            microsPer100 = mapOf(
                VITAMIN_B1 to 0.16, VITAMIN_B2 to 0.19, VITAMIN_B3 to 0.0, VITAMIN_B5 to 0.22,
                VITAMIN_B6 to 0.13, VITAMIN_B9 to 8.0, VITAMIN_C to 13.0, VITAMIN_E to 0.01,
                VITAMIN_K to 950.0, CALCIUM to 217.0, PHOSPHORUS to 174.0, POTASSIUM to 729.0,
                SODIUM to 7.0, MAGNESIUM to 115.0, IRON to 8.6, ZINC to 3.03,
                SELENIUM to 8.8, COPPER to 0.67, MANGANESE to 1.53
            )
        )
    )
}
