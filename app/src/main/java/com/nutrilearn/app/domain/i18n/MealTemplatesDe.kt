package com.nutrilearn.app.domain.i18n

import com.nutrilearn.app.domain.model.AppLanguage

data class LocalizedMealCopy(
    val title: String,
    val subtitle: String,
    val synergyNote: String
)

object MealTemplatesDe {

    val byTemplateId: Map<String, LocalizedMealCopy> = mapOf(
        "salmon_sweet_potato_spinach" to LocalizedMealCopy(
            title = "Gebackener Lachs mit Süßkartoffel & Spinat",
            subtitle = "Omega-3-reicher Fisch mit komplexen Kohlenhydraten & Blattgemüse",
            synergyNote = "Olivenöl und Lachsfette erschließen die fettlöslichen Vitamine A, D, E und K."
        ),
        "salmon_potato_broccoli_orange" to LocalizedMealCopy(
            title = "Gebackener Lachs mit Pellkartoffeln & Brokkoli-Bowl",
            subtitle = "Vitamin D, B12, Kalium & Vitamin C Kraftpaket (arm an Vitamin A & Natrium)",
            synergyNote = "Vitamin C aus Brokkoli & Orange verbessert die Spurenelement-Aufnahme, während Lachs bioverfügbares Vitamin D liefert."
        ),
        "mackerel_potato_kale_pepper" to LocalizedMealCopy(
            title = "Gebackene Makrele mit Kartoffeln, Grünkohl & Paprika",
            subtitle = "Sehr reich an Vitamin D, B12, Magnesium, Kalzium & Vitamin C",
            synergyNote = "Vitamin D aus Makrele kombiniert mit oxalatarmem Grünkohl-Kalzium für optimale Knochenaufnahme."
        ),
        "chicken_quinoa_broccoli_kiwi" to LocalizedMealCopy(
            title = "Gegrillte Hähnchenbrust mit Quinoa & gedämpftem Brokkoli",
            subtitle = "Magerer High-Protein-Teller mit B-Vitaminen, Magnesium & Vitamin C",
            synergyNote = "Vitamin C aus Brokkoli & Kiwi verdreifacht die Aufnahme von pflanzlichem Eisen aus Quinoa."
        ),
        "chicken_potato_mushrooms_tomato" to LocalizedMealCopy(
            title = "Kräuter-Hähnchenbrust mit Kartoffeln & UV-Champignons",
            subtitle = "Wenig Vitamin A & Natrium, reich an Vitamin D, B3, B5 & Kalium",
            synergyNote = "Olivenöl unterstützt die Aufnahme des fettlöslichen Vitamin D aus UV-Champignons."
        ),
        "yogurt_oats_banana_berries" to LocalizedMealCopy(
            title = "Vollmilchjoghurt-Hafer-Bowl mit Banane & Heidelbeeren",
            subtitle = "Kalzium, Jod, Kalium, Mangan & B-Vitamine zum Frühstück (wenig Eisen & Natrium)",
            synergyNote = "Fermentierter Joghurt erhöht die Mineralstoff-Bioverfügbarkeit; Vollmilchfett fördert Vitamin E aus Mandeln."
        ),
        "greek_yogurt_banana_citrus_berries" to LocalizedMealCopy(
            title = "Griechischer Joghurt mit Banane, Orange & Heidelbeeren",
            subtitle = "Proteinreiche Kalzium-, Jod-, B12-, Vitamin-C- & Kalium-Bowl (extrem wenig Eisen, Vitamin A & Natrium)",
            synergyNote = "Milch-Kalzium und Vitamin-C-reiches Obst liefern saubere Mikronährstoffe ohne zusätzliches Eisen oder Natrium."
        ),
        "greek_yogurt_chia_strawberries" to LocalizedMealCopy(
            title = "Griechisches Joghurt-Parfait mit Chia, Erdbeeren & Mandeln",
            subtitle = "High-Protein-Bowl mit Kalzium, Magnesium, Vitamin C & E (wenig Vitamin A & Eisen)",
            synergyNote = "Vitamin C aus Erdbeeren regeneriert das Vitamin E der Mandeln und unterstützt die Kollagenbildung."
        ),
        "lentil_potato_pepper_avocado" to LocalizedMealCopy(
            title = "Herzhafte Linsen-, Kartoffel- & rote Paprika-Bowl",
            subtitle = "Pflanzliche Folsäure, Kalium, Magnesium & Vitamin C (sehr wenig Natrium & Selen)",
            synergyNote = "Vitamin C aus roter Paprika steigert die Eisenaufnahme aus Linsen um das 3- bis 4-Fache."
        ),
        "tofu_rice_broccoli_sunflower" to LocalizedMealCopy(
            title = "Kalzium-Tofu mit Vollkornreis & Brokkoli-Pfanne",
            subtitle = "Kalzium, Magnesium, Vitamin E, Vitamin K & B1 Bowl (wenig Natrium & Vitamin A)",
            synergyNote = "Olivenöl verbessert die Vitamin-K-Aufnahme aus Brokkoli, während Tofu hervorragend verfügbares Kalzium liefert."
        ),
        "chickpea_quinoa_avocado_walnut" to LocalizedMealCopy(
            title = "Mediterraner Kichererbsen-Quinoa-Avocado-Salat",
            subtitle = "Folsäure, Magnesium, Kalium, Kupfer & Vitamin C (sehr wenig Natrium & Selen)",
            synergyNote = "Gesunde Avocado-Fette fördern die Carotinoid-Aufnahme zusammen mit Vitamin C aus Paprika."
        ),
        "eggs_sourdough_avocado_kiwi" to LocalizedMealCopy(
            title = "Gekochte Eier, Sauerteigbrot, Avocado & Kiwi",
            subtitle = "Biotin (B7), Jod, B12, Selen, Vitamin C & E Frühstück",
            synergyNote = "Gekochte Eier sichern 100 % Biotin-Verfügbarkeit; Sauerteigfermentation baut hemmende Phytate ab."
        ),
        "steak_potato_mushrooms_broccoli" to LocalizedMealCopy(
            title = "Rumpsteak mit Pellkartoffeln, Champignons & Brokkoli",
            subtitle = "Häm-Eisen, Zink, B12, Vitamin D, Kalium & Vitamin C Abendessen",
            synergyNote = "Häm-Eisen und Zink aus Rindfleisch harmonieren mit Vitamin D aus Champignons und Vitamin C aus Brokkoli."
        ),
        "black_beans_rice_spinach_orange" to LocalizedMealCopy(
            title = "Schwarze-Bohnen-, Vollkornreis- & Spinat-Fiesta-Bowl",
            subtitle = "Magnesium, Folsäure, Vitamin K, Kalium & Vitamin C (sehr wenig Natrium & Selen)",
            synergyNote = "Frisches Orangen-Vitamin-C verbessert die Aufnahme von pflanzlichem Eisen aus Bohnen & Spinat drastisch."
        ),
        "sardines_potato_spinach_tomato" to LocalizedMealCopy(
            title = "Mediterrane Sardinen mit Kartoffeln & Tomaten-Spinat-Salat",
            subtitle = "Kalzium, Vitamin D, B12, Selen, Eisen & Vitamin K Teller",
            synergyNote = "Sardinen mit Gräten kombinieren Kalzium direkt mit Vitamin D und Olivenöl für optimale Verwertung."
        )
    )

    fun localizeDynamicTitle(proteinName: String, produceName: String, language: AppLanguage): String {
        val pName = FoodGermanCatalog.localizeFoodName(proteinName, language).substringBefore(" (")
        val vName = FoodGermanCatalog.localizeFoodName(produceName, language).substringBefore(" (")
        return language.t(
            en = "Custom Gap-Closer: $pName & $vName",
            de = "Individueller Lückenschließer: $pName & $vName"
        )
    }

    fun localizeDynamicSubtitle(language: AppLanguage): String = language.t(
        en = "Auto-composed from your food catalog to maximize missing micronutrients",
        de = "Automatisch aus deiner Datenbank kombiniert, um fehlende Mikronährstoffe optimal zu schließen"
    )

    fun localizeDynamicSynergy(language: AppLanguage): String = language.t(
        en = "Built dynamically from your lowest-conflict protein, complex base, and nutrient-dense produce.",
        de = "Dynamisch zusammengestellt aus konfliktfreiem Protein, komplexer Beilage und nährstoffreichem Gemüse/Obst."
    )
}
