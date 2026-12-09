package com.nutrilearn.app.domain.i18n

import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodItem

object FoodGermanCatalog {

    val foodNamesDe: Map<String, String> = mapOf(
        // Core 48 seeded foods
        "Whole Milk Yogurt 3.5%" to "Vollmilchjoghurt 3,5 %",
        "Ayran (Salted Yogurt Drink)" to "Ayran (Gesalzener Joghurt-Drink)",
        "Greek Yogurt (Plain 2%)" to "Griechischer Joghurt (Natur 2 %)",
        "Whole Milk 3.5%" to "Vollmilch 3,5 %",
        "Cottage Cheese (Low Fat 2%)" to "Körniger Frischkäse (2 % Fett)",
        "Aged Cheddar Cheese" to "Gereifter Cheddar-Käse",
        "Beef Steak (Sirloin, Cooked)" to "Rindersteak (Rumpsteak, gebraten)",
        "Beef Liver (Pan-Seared)" to "Rinderleber (gebraten)",
        "Chicken Thighs (Skin-On, Cooked)" to "Hähnchenschenkel (mit Haut, gegart)",
        "Chicken Breast (Skinless, Cooked)" to "Hähnchenbrust (ohne Haut, gegart)",
        "Eggs (Whole, Boiled)" to "Eier (ganz, gekocht)",
        "Atlantic Salmon (Baked)" to "Atlantischer Lachs (gebacken)",
        "Sardines (Canned in Olive Oil)" to "Sardinen (in Olivenöl, Dose)",
        "Mackerel (Baked)" to "Makrele (gebacken)",
        "Tuna (Light, Canned in Water)" to "Thunfisch (im eigenen Saft, Dose)",
        "Rolled Oats (Dry)" to "Haferflocken (trocken)",
        "Potatoes (Boiled with Skin)" to "Pellkartoffeln (gekocht mit Schale)",
        "Sweet Potato (Baked)" to "Süßkartoffel (gebacken)",
        "Quinoa (Cooked)" to "Quinoa (gekocht)",
        "Brown Rice (Cooked)" to "Vollkornreis (gekocht)",
        "Whole Wheat Sourdough Bread" to "Vollkorn-Sauerteigbrot",
        "Lentils (Cooked)" to "Linsen (gekocht)",
        "Chickpeas (Cooked)" to "Kichererbsen (gekocht)",
        "Black Beans (Cooked)" to "Schwarze Bohnen (gekocht)",
        "Firm Tofu (Calcium-Set)" to "Fester Tofu (mit Kalzium)",
        "Spinach (Raw)" to "Spinat (roh)",
        "Broccoli (Steamed)" to "Brokkoli (gedämpft)",
        "Sauerkraut (Fermented Cabbage)" to "Sauerkraut (fermentiert)",
        "Kale (Raw)" to "Grünkohl (roh)",
        "Red Bell Pepper (Raw)" to "Rote Paprika (roh)",
        "Carrots (Raw)" to "Karotten / Möhren (roh)",
        "Tomatoes (Fresh)" to "Tomaten (frisch)",
        "Mushrooms (Cremini / UV-Exposed)" to "Champignons (braun / UV-exponiert)",
        "Nori Seaweed (Dried Sheets)" to "Nori-Algen (getrocknete Blätter)",
        "Bananas" to "Bananen",
        "Oranges (Navel)" to "Orangen",
        "Kiwi (Green)" to "Kiwi (grün)",
        "Blueberries (Fresh)" to "Heidelbeeren / Blaubeeren (frisch)",
        "Strawberries (Fresh)" to "Erdbeeren (frisch)",
        "Avocado" to "Avocado",
        "Almonds (Raw)" to "Mandeln (naturbelassen)",
        "Extra Virgin Olive Oil" to "Natives Olivenöl extra",
        "Walnuts (Raw)" to "Walnüsse (naturbelassen)",
        "Pumpkin Seeds (Pepitas)" to "Kürbiskerne",
        "Sunflower Seeds (Kernels)" to "Sonnenblumenkerne",
        "Brazil Nuts" to "Paranüsse",
        "Chia Seeds" to "Chiasamen",
        "Dark Chocolate 85% Cocoa" to "Zartbitterschokolade (85 % Kakao)",

        // Extended 68 seeded foods (meat cuts, organs, seafood, dairy, veggies, fruits)
        "Beef Ribeye Steak (Cooked)" to "Rinder-Ribeye-Steak (gebraten)",
        "Ground Beef 85% Lean (Cooked)" to "Rinderhackfleisch (mager 15 % Fett, gebraten)",
        "Beef Tenderloin / Filet (Cooked)" to "Rinderfilet (gebraten)",
        "Beef Chuck Roast / Brisket (Braised)" to "Rinderschmorbraten / Rinderbrust (geschmort)",
        "Pork Tenderloin (Cooked)" to "Schweinefilet (gebraten)",
        "Pork Chop (Boneless, Cooked)" to "Schweinekotelett / Schnitzel (ohne Knochen, gebraten)",
        "Pork Belly (Cooked)" to "Schweinebauch (gebraten)",
        "Lamb Chop / Leg of Lamb (Cooked)" to "Lammkotelett / Lammkeule (gebraten)",
        "Veal Cutlet (Cooked)" to "Kalbsschnitzel (natur, gebraten)",
        "Turkey Breast (Skinless, Cooked)" to "Putenbrust (ohne Haut, gegart)",
        "Duck Breast (Cooked, Skinless)" to "Entenbrust (ohne Haut, gebraten)",
        "Chicken Liver (Pan-Seared)" to "Hähnchenleber (gebraten)",
        "Beef Heart (Simmered)" to "Rinderherz (geschmort)",
        "Bone Broth (Beef, Simmered)" to "Knochenbrühe (Rind, geköchelt)",
        "Cod Fillet (Baked)" to "Kabeljaufilet (gebacken)",
        "Rainbow Trout (Baked)" to "Regenbogenforelle (gebacken)",
        "Herring (Baked / Pickled)" to "Hering (gebacken / eingelegt)",
        "Shrimp / Prawns (Cooked)" to "Garnelen / Shrimps (gegart)",
        "Oysters (Cooked)" to "Austern (gegart)",
        "Egg Yolks (Soft-Boiled)" to "Eigelb (weichgekocht)",
        "Quark (Magerquark 0.2% Fat)" to "Magerquark (0,2 % Fett)",
        "Quark (Speisequark 20% Fat)" to "Speisequark (20 % Fett i. Tr.)",
        "Skyr (Plain Icelandic Yogurt)" to "Skyr (Natur)",
        "Kefir (Whole Milk, Plain)" to "Kefir (Vollmilch, Natur)",
        "Buttermilk (Cultured 1%)" to "Buttermilch (1 % Fett)",
        "Mozzarella (Fresh)" to "Mozzarella (frisch)",
        "Feta Cheese (Sheep & Goat)" to "Feta-Käse (Schaf & Ziege)",
        "Parmesan Cheese (Parmigiano-Reggiano)" to "Parmesan (Parmigiano Reggiano)",
        "Gouda Cheese" to "Gouda-Käse",
        "Cream Cheese (Frischkäse)" to "Frischkäse (Doppelrahmstufe)",
        "Grass-Fed Butter" to "Weidebutter",
        "Heavy Whipping Cream 30%" to "Schlagsahne (30 % Fett)",
        "Zucchini (Raw / Grilled)" to "Zucchini (roh / gegrillt)",
        "Cucumber (with Peel)" to "Salatgurke (mit Schale)",
        "Cauliflower (Steamed)" to "Blumenkohl (gedämpft)",
        "Brussels Sprouts (Roasted)" to "Rosenkohl (geröstet)",
        "Asparagus (Steamed)" to "Spargel (gedämpft)",
        "Green Beans (Steamed)" to "Grüne Bohnen (gedämpft)",
        "Green Peas (Cooked)" to "Grüne Erbsen (gekocht)",
        "Beets / Beetroot (Boiled)" to "Rote Bete (gekocht)",
        "Red Cabbage (Raw)" to "Rotkohl / Blaukraut (roh)",
        "Green / White Cabbage (Raw)" to "Weißkohl (roh)",
        "Arugula / Rocket (Raw)" to "Rucola (roh)",
        "Romaine Lettuce (Raw)" to "Römersalat (roh)",
        "Swiss Chard (Cooked)" to "Mangold (gekocht)",
        "Butternut Squash / Pumpkin (Roasted)" to "Butternut-Kürbis (geröstet)",
        "Eggplant / Aubergine (Roasted)" to "Aubergine (geröstet)",
        "Celery (Raw)" to "Staudensellerie (roh)",
        "Yellow Onion (Raw)" to "Speisezwiebel (roh)",
        "Garlic (Raw)" to "Knoblauch (roh)",
        "Leek (Cooked)" to "Lauch / Porree (gegart)",
        "Radishes (Raw)" to "Radieschen (roh)",
        "Apple (with Skin)" to "Apfel (mit Schale)",
        "Pear (Fresh)" to "Birne (frisch)",
        "Mango (Fresh)" to "Mango (frisch)",
        "Pineapple (Fresh)" to "Ananas (frisch)",
        "Raspberries (Fresh)" to "Himbeeren (frisch)",
        "Blackberries (Fresh)" to "Brombeeren (frisch)",
        "Watermelon (Fresh)" to "Wassermelone (frisch)",
        "Cantaloupe Melon (Fresh)" to "Honigmelone / Cantaloupe (frisch)",
        "Grapes (Red / Green)" to "Weintrauben (rot / grün)",
        "Sweet Cherries (Fresh)" to "Süßkirschen (frisch)",
        "Peach / Nectarine (Fresh)" to "Pfirsich / Nektarine (frisch)",
        "Plums (Fresh)" to "Pflaumen / Zwetschgen (frisch)",
        "Pomegranate Arils" to "Granatapfelkerne",
        "Grapefruit (Pink / Red)" to "Grapefruit (rosa / rot)",
        "Lemon (Fresh Juice & Pulp)" to "Zitrone (frischer Saft & Fruchtfleisch)",
        "Medjool Dates (Dried)" to "Medjool-Datteln (getrocknet)",

        // Natural beverages & plant milks (10)
        "Coconut Water (100% Pure)" to "Kokoswasser (100 % pur)",
        "Orange Juice (100% Fresh)" to "Orangensaft (100 % Direktsaft)",
        "Carrot Juice (100% Pure)" to "Karottensaft (100 % pur)",
        "Tomato Juice" to "Tomatensaft",
        "Beetroot Juice" to "Rote-Bete-Saft",
        "Oat Milk (Calcium-Fortified)" to "Haferdrink (mit Kalzium)",
        "Almond Milk (Unsweetened)" to "Mandeldrink (ungesüßt)",
        "Soy Milk (Unsweetened)" to "Sojadrink (ungesüßt)",
        "Brewed Black Coffee" to "Filterkaffee (schwarz)",
        "Green Tea (Brewed)" to "Grüner Tee (aufgebrüht)"
    )

    val categoriesDe: Map<String, String> = mapOf(
        "Beverages" to "Getränke",
        "Dairy" to "Milchprodukte",
        "Eggs & Seafood" to "Eier & Fisch",
        "Fruits" to "Obst",
        "Grains & Starches" to "Getreide & Stärke",
        "Legumes & Soy" to "Hülsenfrüchte & Soja",
        "Meat & Poultry" to "Fleisch & Geflügel",
        "Nuts, Seeds & Oils" to "Nüsse, Samen & Öle",
        "Vegetables" to "Gemüse",
        "Custom" to "Eigene",
        "Custom Foods" to "Eigene Lebensmittel",
        "Scanned" to "Gescannt",
        "Scanned Products" to "Gescannte Produkte",
        "Barcode" to "Barcode"
    )

    fun localizeFoodName(canonicalName: String, language: AppLanguage): String {
        if (language == AppLanguage.ENGLISH) return canonicalName
        foodNamesDe[canonicalName]?.let { return it }
        // Handle dynamic mix names like "Whole Milk Yogurt 3.5% Mix"
        if (canonicalName.endsWith(" Mix")) {
            val base = canonicalName.removeSuffix(" Mix")
            foodNamesDe[base]?.let { return "$it-Mix" }
        }
        return canonicalName
    }

    fun localizeCategory(canonicalCategory: String, language: AppLanguage): String {
        if (language == AppLanguage.ENGLISH) return canonicalCategory
        return categoriesDe[canonicalCategory] ?: canonicalCategory
    }

    /**
     * Bilingual search match: matches English canonical name, German translated name,
     * brand, and both English and German category names.
     */
    fun matchesQuery(food: FoodItem, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val deName = foodNamesDe[food.name]?.lowercase().orEmpty()
        val deCat = categoriesDe[food.category]?.lowercase().orEmpty()
        return food.name.lowercase().contains(q) ||
            deName.contains(q) ||
            food.category.lowercase().contains(q) ||
            deCat.contains(q) ||
            (food.brand?.lowercase()?.contains(q) == true)
    }
}
