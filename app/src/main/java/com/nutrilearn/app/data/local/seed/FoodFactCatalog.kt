package com.nutrilearn.app.data.local.seed

import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.FoodFact
import com.nutrilearn.app.domain.model.FoodFactCategory
import com.nutrilearn.app.domain.model.FoodFactCategory.*
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutrientType.*
import kotlin.math.abs

object FoodFactCatalog {

    private data class RawFoodFact(
        val id: String,
        val titleEn: String,
        val titleDe: String,
        val bodyEn: String,
        val bodyDe: String,
        val category: FoodFactCategory,
        val relatedNutrient: NutrientType,
        val sourceOrganization: String,
        val sourceTitleEn: String,
        val sourceTitleDe: String,
        val sourceUrl: String
    ) {
        fun toLocalized(language: AppLanguage): FoodFact = FoodFact(
            id = id,
            emoji = emojiFor(id, category),
            title = if (language == AppLanguage.GERMAN) titleDe else titleEn,
            body = if (language == AppLanguage.GERMAN) bodyDe else bodyEn,
            category = category,
            relatedNutrient = relatedNutrient,
            sourceOrganization = sourceOrganization,
            sourceTitle = if (language == AppLanguage.GERMAN) sourceTitleDe else sourceTitleEn,
            sourceUrl = sourceUrl
        )
    }

    private fun emojiFor(id: String, category: FoodFactCategory): String = when (id) {
        "vitc_plant_iron" -> "🍋"
        "garlic_allicin_rest" -> "🧄"
        "frozen_spinach_vitc" -> "❄️"
        "turmeric_black_pepper" -> "🌶️"
        "cooked_tomato_lycopene" -> "🍅"
        "cooked_eggs_biotin" -> "🥚"
        "uv_mushrooms_vitd" -> "🍄"
        "tea_coffee_iron_timing" -> "☕"
        "cooled_rice_resistant_starch" -> "🍚"
        "fat_soluble_salad_dressing" -> "🥗"
        "soaking_oats_phytates" -> "🥣"
        "sourdough_mineral_unlock" -> "🍞"
        "fermented_foods_k2" -> "🧀"
        "vitd_calcium_partner" -> "🦴"
        "magnesium_activates_vitd" -> "⚡"
        "kale_vs_spinach_calcium" -> "🥬"
        "broccoli_chop_wait" -> "🥦"
        "steaming_beats_boiling_folate" -> "♨️"
        "brazil_nuts_selenium_limit" -> "🌰"
        "potassium_sodium_ratio" -> "🍌"
        "potato_skin_potassium" -> "🥔"
        "vitc_recycles_vite" -> "🍓"
        "b12_liver_stores" -> "🔋"
        "iodized_salt_thyroid" -> "🧂"
        "zinc_copper_balance" -> "⚖️"
        "red_bell_pepper_vitc" -> "🫑"
        "ground_flax_seeds" -> "🌾"
        "milk_light_riboflavin" -> "🥛"
        "olive_oil_dark_bottle" -> "🫒"
        "calcium_iron_separation" -> "⏱️"
        "bone_in_sardines_calcium" -> "🐟"
        "preformed_vit_a_liver_ul" -> "🥕"
        "tryptophan_to_niacin" -> "🍗"
        "thiamin_carb_metabolism" -> "🔥"
        "pumpkin_seeds_zinc_mg" -> "🎃"
        "b6_magnesium_synergy" -> "🧠"
        "folate_b12_masking" -> "🩸"
        "plant_vs_additive_phosphorus" -> "🥤"
        "pantothenic_acid_ubiquitous" -> "🌍"
        "dark_chocolate_minerals" -> "🍫"
        "kiwi_skin_fiber_vitc" -> "🥝"
        "carrots_cooked_beta_carotene" -> "🥕"
        "avocado_carotenoid_booster" -> "🥑"
        "zinc_animal_vs_plant" -> "🌱"
        "winter_sunlight_vitd" -> "☀️"
        "vitd_with_main_meal" -> "🍽️"
        "citrus_peel_zest" -> "🍊"
        "oats_manganese_powerhouse" -> "🥣"
        "egg_yolk_nutrients" -> "🍳"
        "sweat_electrolytes_sodium" -> "💧"
        "fermented_dairy_lactose" -> "🥛"
        "sunflower_seeds_vite" -> "🌻"
        "selenium_thyroid_iodine_pair" -> "🦋"
        "legumes_soak_rinse" -> "🫘"
        "iron_cast_skillet" -> "🍳"
        "whole_grains_vs_refined_bvit" -> "🌾"
        "green_tea_lemon_catechins" -> "🍵"
        "spinach_light_blanch_oxalate" -> "🥬"
        "salmon_wild_vs_farmed_vitd" -> "🐟"
        "berries_freeze_freshness" -> "🫐"
        else -> when (category) {
            ABSORPTION -> "🧬"
            PREPARATION -> "👨‍🍳"
            STORAGE_FRESHNESS -> "❄️"
            FOOD_SYNERGY -> "✨"
            METABOLISM -> "⚡"
        }
    }

    private val rawFacts: List<RawFoodFact> = listOf(
        RawFoodFact(
            id = "vitc_plant_iron",
            titleEn = "Vitamin C Triples Plant Iron Absorption",
            titleDe = "Vitamin C verdreifacht pflanzliche Eisenaufnahme",
            bodyEn = "Squeezing lemon juice or adding bell pepper to lentils, spinach, or oats converts ferric plant iron (Fe3+) into soluble ferrous iron (Fe2+), boosting uptake by up to 3–4× in the same meal.",
            bodyDe = "Ein Spritzer Zitronensaft oder Paprika zu Linsen, Spinat oder Haferflocken wandelt pflanzliches Eisen (Fe3+) in lösliches Fe2+ um und steigert die Aufnahme um das 3- bis 4-Fache.",
            category = FOOD_SYNERGY,
            relatedNutrient = IRON,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Iron — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Eisen (Bioverfügbarkeit)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Iron-HealthProfessional/"
        ),
        RawFoodFact(
            id = "garlic_allicin_rest",
            titleEn = "Let Crushed Garlic Rest 10 Minutes Before Cooking",
            titleDe = "Knoblauch nach dem Hacken 10 Minuten ruhen lassen",
            bodyEn = "Chopping garlic activates the enzyme alliinase, which forms bioactive allicin. Immediate high heat destroys alliinase — letting crushed garlic sit 10 minutes first preserves most of its beneficial sulfur compounds.",
            bodyDe = "Beim Zerkleinern von Knoblauch bildet das Enzym Alliinase bioaktives Allicin. Sofortige Hitze zerstört das Enzym — 10 Minuten Ruhezeit vor dem Braten bewahren die Wirkstoffe.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_B6,
            sourceOrganization = "PubMed — Journal of Nutrition (2001)",
            sourceTitleEn = "Song & Milner: The Influence of Heating on the Anticancer Properties of Garlic",
            sourceTitleDe = "Song & Milner (J. Nutr. 2001): Einfluss von Hitze auf Knoblauch-Alliinase",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/11238807/"
        ),
        RawFoodFact(
            id = "frozen_spinach_vitc",
            titleEn = "Frozen Vegetables Often Beat 3-Day-Old Fresh Produce",
            titleDe = "Tiefkühlgemüse schlägt oft 3 Tage altes Frischgemüse",
            bodyEn = "Vegetables destined for freezing are blanched and flash-frozen within hours of harvest, locking in Vitamin C and folate that fresh produce steadily loses during transport and refrigerator storage.",
            bodyDe = "Tiefkühlgemüse wird wenige Stunden nach der Ernte blanchiert und schockgefrostet. So bleiben Vitamin C und Folsäure oft besser erhalten als bei tagelang gelagerter Frischware.",
            category = STORAGE_FRESHNESS,
            relatedNutrient = VITAMIN_C,
            sourceOrganization = "PubMed — Journal of Food Composition & Analysis (2017)",
            sourceTitleEn = "Li et al.: Selected Nutrient Analyses of Fresh, Fresh-Stored, and Frozen Fruits & Vegetables",
            sourceTitleDe = "Li et al. (2017): Nährstoffvergleich frisches, gelagertes & tiefgefrorenes Gemüse",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/25526594/"
        ),
        RawFoodFact(
            id = "turmeric_black_pepper",
            titleEn = "Black Pepper Unlocks Turmeric Curcumin",
            titleDe = "Schwarzer Pfeffer erschließt Kurkuma-Curcumin",
            bodyEn = "Curcumin on its own is rapidly broken down in the gut and liver. A pinch of black pepper supplies piperine, which slows hepatic glucuronidation and boosts curcumin bioavailability dramatically.",
            bodyDe = "Curcumin allein wird im Darm und in der Leber extrem schnell abgebaut. Eine Prise schwarzer Pfeffer liefert Piperin, das diesen Abbau bremst und die Aufnahme massiv erhöht.",
            category = FOOD_SYNERGY,
            relatedNutrient = MANGANESE,
            sourceOrganization = "PubMed — Planta Medica (1998)",
            sourceTitleEn = "Shoba et al.: Influence of Piperine on the Pharmacokinetics of Curcumin",
            sourceTitleDe = "Shoba et al. (Planta Med. 1998): Einfluss von Piperin auf Curcumin-Aufnahme",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/9619120/"
        ),
        RawFoodFact(
            id = "cooked_tomato_lycopene",
            titleEn = "Cooking Tomatoes With Olive Oil Supercharges Carotenoids",
            titleDe = "Gekochte Tomaten mit Olivenöl steigern Carotinoide",
            bodyEn = "Gentle heat breaks down tomato cell walls and converts trans-lycopene into its more absorbable cis form, while olive oil forms micelles that transport fat-soluble carotenoids into your bloodstream.",
            bodyDe = "Sanftes Erhitzen öffnet die Zellwände der Tomate und macht Lycopin leichter löslich; Olivenöl bildet Mizellen, die fettlösliche Carotinoide effektiv ins Blut transportieren.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_A,
            sourceOrganization = "PubMed — Journal of Agricultural & Food Chemistry (2002)",
            sourceTitleEn = "Dewanto et al.: Thermal Processing Enhances the Nutritional Value of Tomatoes",
            sourceTitleDe = "Dewanto et al. (2002): Erhitzen erhöht bioverfügbares Lycopin in Tomaten",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/11982434/"
        ),
        RawFoodFact(
            id = "cooked_eggs_biotin",
            titleEn = "Cook Egg Whites to Unlock Biotin (Vitamin B7)",
            titleDe = "Eiweiß garen, um Biotin (Vitamin B7) freizusetzen",
            bodyEn = "Raw egg whites contain avidin, a protein that binds tightly to biotin and prevents absorption. Cooking denatures avidin completely, making egg yolk biotin fully bioavailable.",
            bodyDe = "Rohes Eiklar enthält Avidin, ein Protein, das Biotin fest bindet und dessen Aufnahme blockiert. Durch Erhitzen wird Avidin denaturiert, sodass das Biotin vollständig verfügbar ist.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_B7,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Biotin — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Biotin (Avidin & rohes Eiklar)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Biotin-HealthProfessional/"
        ),
        RawFoodFact(
            id = "uv_mushrooms_vitd",
            titleEn = "Sun-Exposed Mushrooms Generate Real Vitamin D2",
            titleDe = "Sonnenlicht-Champignons bilden echtes Vitamin D2",
            bodyEn = "Just like human skin, mushrooms contain ergosterol that converts to Vitamin D2 under UV light. Placing sliced mushrooms gill-side up in midday sunlight for 15–30 minutes can multiply their Vitamin D content.",
            bodyDe = "Ähnlich wie menschliche Haut enthalten Pilze Ergosterin, das sich unter UV-Licht in Vitamin D2 umwandelt. 15–30 Minuten in der Mittagssonne vervielfachen den Vitamin-D-Gehalt.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_D,
            sourceOrganization = "PubMed — Nutrients (2018)",
            sourceTitleEn = "Cardwell et al.: A Review of Mushrooms as a Potential Source of Dietary Vitamin D",
            sourceTitleDe = "Cardwell et al. (Nutrients 2018): UV-exponierte Pilze als Vitamin-D-Quelle",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/30322118/"
        ),
        RawFoodFact(
            id = "tea_coffee_iron_timing",
            titleEn = "Wait 60 Minutes After Iron-Rich Meals Before Tea or Coffee",
            titleDe = "Nach eisenreichen Mahlzeiten 60 Min. mit Tee & Kaffee warten",
            bodyEn = "Polyphenols and tannins in black tea, green tea, and coffee bind non-heme iron in the digestive tract and can cut iron absorption by 50% or more when drunk right alongside a meal.",
            bodyDe = "Polyphenole und Tannine in Schwarztee, Grüntee und Kaffee binden pflanzliches Eisen im Darm und können die Aufnahme um über 50 % senken, wenn sie direkt zum Essen getrunken werden.",
            category = ABSORPTION,
            relatedNutrient = IRON,
            sourceOrganization = "PubMed — American Journal of Clinical Nutrition (2017)",
            sourceTitleEn = "Ahmad Fuzi et al.: A 1-h Time Interval Between a Meal and Tea Reduces Iron Inhibition",
            sourceTitleDe = "Ahmad Fuzi et al. (AJCN 2017): 1 Stunde Abstand zwischen Mahlzeit & Tee schützt Eisenaufnahme",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/29046302/"
        ),
        RawFoodFact(
            id = "cooled_rice_resistant_starch",
            titleEn = "Cooling Cooked Rice or Potatoes Creates Resistant Starch",
            titleDe = "Abgekühlter Reis & Kartoffeln bilden resistente Stärke",
            bodyEn = "Chilling cooked rice, pasta, or potatoes overnight triggers starch retrogradation. Even after gentle reheating, resistant starch feeds beneficial gut bacteria and softens the blood-glucose spike.",
            bodyDe = "Das Abkühlen gegarter Kartoffeln, Nudeln oder Reis über Nacht lässt Stärke retrogradieren. Selbst nach dem Aufwärmen nährt resistente Stärke die Darmflora und glättet den Blutzucker.",
            category = PREPARATION,
            relatedNutrient = POTASSIUM,
            sourceOrganization = "PubMed — Asia Pacific Journal of Clinical Nutrition (2015)",
            sourceTitleEn = "Sonia et al.: Effect of Cooling of Cooked White Rice on Resistant Starch Content and Glycemic Response",
            sourceTitleDe = "Sonia et al. (2015): Abkühlen von gekochtem Reis erhöht resistente Stärke",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/26693746/"
        ),
        RawFoodFact(
            id = "fat_soluble_salad_dressing",
            titleEn = "Fat-Free Salad Dressing Leaves Vitamins A, E & K Behind",
            titleDe = "Fettfreies Dressing verschenkt Vitamine A, E & K im Salat",
            bodyEn = "Carotenoids (Vitamin A precursors), Vitamin E, and Vitamin K1 in leafy greens require dietary fat to dissolve into intestinal micelles. Adding olive oil, avocado, or nuts boosts absorption several-fold.",
            bodyDe = "Carotinoide (Provitamin A), Vitamin E und Vitamin K1 aus Blattgemüse brauchen Nahrungsfett für die Aufnahme. Schon 1 EL Olivenöl, Avocado oder Nüsse vervielfacht die Ausbeute.",
            category = ABSORPTION,
            relatedNutrient = VITAMIN_K,
            sourceOrganization = "PubMed — American Journal of Clinical Nutrition (2004)",
            sourceTitleEn = "Brown et al.: Carotenoid Bioavailability Is Higher from Salads Ingested with Full-Fat Dressings",
            sourceTitleDe = "Brown et al. (AJCN 2004): Fett im Dressing steigert Aufnahme fettlöslicher Nährstoffe",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/15277161/"
        ),
        RawFoodFact(
            id = "soaking_oats_phytates",
            titleEn = "Overnight Oats Lower Phytates for Better Zinc & Iron Uptake",
            titleDe = "Overnight Oats bauen Phytate ab für mehr Zink & Eisen",
            bodyEn = "Whole grains and legumes naturally store phosphorus as phytic acid, which binds zinc, iron, and magnesium. Soaking oats overnight (especially with a spoon of yogurt or warm water) activates phytase enzymes.",
            bodyDe = "Vollkorngetreide und Hülsenfrüchte enthalten Phytinsäure, die Zink, Eisen und Magnesium bindet. Einweichen über Nacht (besonders mit etwas Joghurt) aktiviert Phytase-Enzyme.",
            category = PREPARATION,
            relatedNutrient = ZINC,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Zinc — Fact Sheet for Health Professionals (Phytates & Soaking)",
            sourceTitleDe = "NIH ODS — Fachinformation Zink (Phytate & Einweichen)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Zinc-HealthProfessional/"
        ),
        RawFoodFact(
            id = "sourdough_mineral_unlock",
            titleEn = "True Sourdough Fermentation Unlocks Grain Minerals",
            titleDe = "Echter Sauerteig macht Getreide-Mineralstoffe verfügbar",
            bodyEn = "Slow lactic-acid fermentation lowers dough pH to the sweet spot where natural grain phytase degrades up to 70% of phytic acid — dramatically increasing absorbable magnesium, iron, and zinc compared to quick yeast bread.",
            bodyDe = "Lange Milchsäuregärung senkt den pH-Wert des Teigs, sodass Getreide-Phytasen bis zu 70 % der Phytinsäure abbauen — Magnesium, Eisen und Zink werden deutlich besser aufgenommen.",
            category = PREPARATION,
            relatedNutrient = MAGNESIUM,
            sourceOrganization = "PubMed — Journal of Agricultural & Food Chemistry (2001)",
            sourceTitleEn = "Lopez et al.: Prolonged Fermentation of Whole Wheat Sourdough Reduces Phytate Level",
            sourceTitleDe = "Lopez et al. (2001): Sauerteigfermentation baut Phytat ab & steigert Mineralaufnahme",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/11368651/"
        ),
        RawFoodFact(
            id = "fermented_foods_k2",
            titleEn = "Aged Cheese & Fermented Foods Supply Vitamin K2",
            titleDe = "Gereifter Käse & Fermentiertes liefern Vitamin K2",
            bodyEn = "While leafy greens provide Vitamin K1, bacterial fermentation in Gouda, Brie, kefir, sauerkraut, and natto creates Vitamin K2 (menaquinones), which stays active in circulation longer to guide calcium into bones.",
            bodyDe = "Während Blattgemüse Vitamin K1 liefert, entsteht durch bakterielle Fermentation in Gouda, Kefir, Sauerkraut und Natto Vitamin K2, das Kalzium gezielt in die Knochen lenkt.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_K,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin K — Fact Sheet for Health Professionals (K1 vs. Menaquinones)",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin K (K1 & K2 / Menachinone)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminK-HealthProfessional/"
        ),
        RawFoodFact(
            id = "vitd_calcium_partner",
            titleEn = "Without Enough Vitamin D, Most Dietary Calcium Passes Through",
            titleDe = "Ohne genug Vitamin D bleibt viel Kalzium ungenutzt",
            bodyEn = "Active vitamin D (calcitriol) switches on intestinal calcium transport proteins. When Vitamin D status is low, gut calcium absorption drops sharply — making Vitamin D + Calcium a vital daily pair.",
            bodyDe = "Aktives Vitamin D (Calcitriol) steuert die Kalzium-Transporter im Darm. Bei niedrigem Vitamin-D-Spiegel sinkt die Kalziumaufnahme deutlich — beide wirken immer im Team.",
            category = FOOD_SYNERGY,
            relatedNutrient = CALCIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Calcium — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Kalzium & Vitamin-D-Synergie",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Calcium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "magnesium_activates_vitd",
            titleEn = "Magnesium Is Required to Activate Vitamin D",
            titleDe = "Magnesium wird zur Aktivierung von Vitamin D benötigt",
            bodyEn = "Every enzyme that converts sunlight or dietary Vitamin D into its active hormone form in the liver and kidneys depends on magnesium as a cofactor. Low magnesium can blunt Vitamin D effectiveness.",
            bodyDe = "Alle Enzyme in Leber und Nieren, die Vitamin D in seine aktive Hormonform umwandeln, brauchen Magnesium als Cofaktor. Ein Magnesiummangel kann Vitamin D ausbremsen.",
            category = METABOLISM,
            relatedNutrient = MAGNESIUM,
            sourceOrganization = "PubMed — Journal of the American Osteopathic Association (2018)",
            sourceTitleEn = "Uwitonze & Razzaque: Role of Magnesium in Vitamin D Activation and Function",
            sourceTitleDe = "Uwitonze & Razzaque (2018): Rolle von Magnesium bei der Vitamin-D-Aktivierung",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/29480918/"
        ),
        RawFoodFact(
            id = "kale_vs_spinach_calcium",
            titleEn = "Kale Delivers Far More Absorbable Calcium Than Spinach",
            titleDe = "Grünkohl liefert viel besser verfügbares Kalzium als Spinat",
            bodyEn = "Spinach is high in oxalates, which lock up ~95% of its calcium. Low-oxalate brassicas like kale, bok choy, and broccoli let your body absorb ~40–50% of their calcium — rivaling dairy.",
            bodyDe = "Spinat enthält viel Oxalsäure, die ca. 95 % seines Kalziums bindet. Oxalatarme Kohlsorten wie Grünkohl, Pak Choi und Brokkoli bieten hingegen ~40–50 % Bioverfügbarkeit.",
            category = ABSORPTION,
            relatedNutrient = CALCIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Calcium — Fact Sheet for Health Professionals (Bioavailability of Plant Sources)",
            sourceTitleDe = "NIH ODS — Fachinformation Kalzium (Oxalat vs. Grünkohl/Brokkoli)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Calcium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "broccoli_chop_wait",
            titleEn = "Chop Broccoli 30–40 Minutes Before Cooking for Sulforaphane",
            titleDe = "Brokkoli vor dem Garen zerkleinern für mehr Sulforaphan",
            bodyEn = "Cutting raw broccoli brings glucoraphanin and the enzyme myrosinase together to form sulforaphane. High heat disables myrosinase — chopping early or sprinkling mustard seed powder after steaming restores it.",
            bodyDe = "Beim Schneiden von rohem Brokkoli bildet das Enzym Myrosinase bioaktives Sulforaphan. Hitze inaktiviert Myrosinase — früheres Schneiden oder etwas Senf nach dem Dämpfen hilft.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_C,
            sourceOrganization = "PubMed — Journal of Agricultural & Food Chemistry (2018)",
            sourceTitleEn = "Wu et al.: Hydrolysis Before Stir-Frying Increases Sulforaphane in Broccoli",
            sourceTitleDe = "Wu et al. (2018): Zerkleinern vor dem Garen steigert Sulforaphan in Brokkoli",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/29345130/"
        ),
        RawFoodFact(
            id = "steaming_beats_boiling_folate",
            titleEn = "Steaming Preserves Far More Folate & Vitamin C Than Boiling",
            titleDe = "Dämpfen bewahrt deutlich mehr Folsäure & Vitamin C als Kochen",
            bodyEn = "Water-soluble vitamins like Folate (B9) and Vitamin C rapidly leach into boiling water that gets poured down the drain. Steaming or microwaving with minimal water keeps most of them on your plate.",
            bodyDe = "Wasserlösliche Vitamine wie Folsäure (B9) und Vitamin C gehen beim Kochen ins Kochwasser über. Dämpfen oder Garen mit wenig Wasser hält den Großteil auf dem Teller.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_B9,
            sourceOrganization = "PubMed — Food Science and Biotechnology (2018)",
            sourceTitleEn = "Lee et al.: Effect of Different Cooking Methods on the Content of Vitamins in Vegetables",
            sourceTitleDe = "Lee et al. (2018): Einfluss von Garmethoden auf Vitamine in Gemüse",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/30263756/"
        ),
        RawFoodFact(
            id = "brazil_nuts_selenium_limit",
            titleEn = "Just 1–2 Brazil Nuts Cover Your Entire Daily Selenium Need",
            titleDe = "Schon 1–2 Paranüsse decken deinen gesamten Tagesbedarf an Selen",
            bodyEn = "Brazil nuts grow in selenium-rich Amazonian soils and can pack 68–91 µg of selenium per single nut (daily RDA is 55 µg). Enjoy 1–2 nuts a day rather than a full handful to stay safely below the 400 µg upper limit.",
            bodyDe = "Paranüsse aus selenreichen Böden enthalten oft 68–91 µg Selen pro einzelner Nuss (Tagesbedarf: 55 µg). 1–2 Nüsse täglich genügen — eine ganze Handvoll kann die Obergrenze sprengen.",
            category = METABOLISM,
            relatedNutrient = SELENIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Selenium — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Selen (Paranüsse & Obergrenze)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Selenium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "potassium_sodium_ratio",
            titleEn = "Potassium Directly Counterbalances High Sodium Intake",
            titleDe = "Kalium wirkt als direkter Gegenspieler zu viel Natrium",
            bodyEn = "High dietary potassium helps kidneys excrete excess sodium and relaxes blood-vessel walls. Potatoes with skin, beans, bananas, and spinach are far richer potassium sources than most sports drinks.",
            bodyDe = "Eine hohe Kaliumzufuhr hilft den Nieren, überschüssiges Natrium auszuscheiden, und entspannt die Gefäße. Pellkartoffeln, Bohnen, Bananen und Spinat schlagen die meisten Sportgetränke.",
            category = METABOLISM,
            relatedNutrient = POTASSIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Potassium — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Kalium (Natrium-Kalium-Balance)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Potassium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "potato_skin_potassium",
            titleEn = "Eat Potato Skins to Keep Potassium & Fiber Intact",
            titleDe = "Kartoffeln mit Schale kochen bewahrt Kalium & Ballaststoffe",
            bodyEn = "Peeling and dicing potatoes before boiling lets potassium leach straight into the water. Boiling whole potatoes in their skins (Pellkartoffeln) or baking them retains substantially more potassium and Vitamin C.",
            bodyDe = "Geschälte, gewürfelte Kartoffeln verlieren im Kochwasser viel Kalium. Ganze Pellkartoffeln oder Ofenkartoffeln mit Schale bewahren deutlich mehr Kalium und Vitamin C.",
            category = PREPARATION,
            relatedNutrient = POTASSIUM,
            sourceOrganization = "USDA FoodData Central",
            sourceTitleEn = "USDA Nutrient Retention Factors & Baked vs. Boiled Potato Profiles",
            sourceTitleDe = "USDA FoodData Central — Nährstoffvergleich Pell- & Ofenkartoffeln",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Potassium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "vitc_recycles_vite",
            titleEn = "Vitamin C Recycles Used Vitamin E Back Into Action",
            titleDe = "Vitamin C regeneriert verbrauchtes Vitamin E im Körper",
            bodyEn = "When fat-soluble Vitamin E neutralizes free radicals in cell membranes, it becomes oxidized. Water-soluble Vitamin C donates an electron to restore Vitamin E — pairing almonds with berries puts this teamwork to work.",
            bodyDe = "Wenn fettlösliches Vitamin E freie Radikale in Zellmembranen abfängt, wird es selbst oxidiert. Wasserlösliches Vitamin C regeneriert es wieder — Mandeln plus Beeren nutzen dieses Team.",
            category = FOOD_SYNERGY,
            relatedNutrient = VITAMIN_E,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin E — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin E (Antioxidantien-Netzwerk)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminE-HealthProfessional/"
        ),
        RawFoodFact(
            id = "b12_liver_stores",
            titleEn = "Your Liver Stores Vitamin B12 for Years — Hiding Early Shortfalls",
            titleDe = "Die Leber speichert Vitamin B12 jahrelang — Mängel bleiben lange still",
            bodyEn = "Unlike most water-soluble B vitamins, the liver stores 1–5 mg of Vitamin B12, which can mask low intake for months or years before fatigue or nerve symptoms appear. Regular animal foods, fortified products, or supplements keep reserves full.",
            bodyDe = "Anders als andere B-Vitamine speichert die Leber 1–5 mg Vitamin B12, wodurch zu geringe Zufuhr monate- bis jahrelang unbemerkt bleiben kann. Regelmäßige Zufuhr hält die Speicher voll.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_B12,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin B12 — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin B12 (Leberspeicher)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminB12-HealthProfessional/"
        ),
        RawFoodFact(
            id = "iodized_salt_thyroid",
            titleEn = "Sea Salt & Pink Salt Usually Contain Almost No Iodine",
            titleDe = "Meersalz & Himalayasalz enthalten meist kaum Jod",
            bodyEn = "Unless explicitly labeled iodized, specialty sea salts and Himalayan pink salt provide negligible iodine. In Central Europe's iodine-poor soils, iodized salt, marine fish, dairy, and eggs are key thyroid supporters.",
            bodyDe = "Solange nicht ausdrücklich jodiert, liefern Meersalz und Himalayasalz kaum Jod. In jodarmen Böden Mitteleuropas sind Jodsalz, Seefisch, Milchprodukte und Eier entscheidend für die Schilddrüse.",
            category = METABOLISM,
            relatedNutrient = IODINE,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Iodine — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Jod (Jodsalz & Meersalz)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Iodine-HealthProfessional/"
        ),
        RawFoodFact(
            id = "zinc_copper_balance",
            titleEn = "High-Dose Zinc Supplements Can Deplete Copper",
            titleDe = "Hochdosiertes Zink kann die Kupferaufnahme blockieren",
            bodyEn = "Zinc and copper compete for absorption in the gut; excess zinc triggers metallothionein, which traps copper in intestinal cells. Getting zinc from whole foods like beef, pumpkin seeds, and legumes keeps the ratio balanced.",
            bodyDe = "Zink und Kupfer konkurrieren im Darm um die Aufnahme; zu viel Zink bildet Metallothionein, das Kupfer blockiert. Vollwertige Lebensmittel wie Rindfleisch, Kürbiskerne und Hülsenfrüchte halten das Gleichgewicht.",
            category = ABSORPTION,
            relatedNutrient = COPPER,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Copper — Fact Sheet for Health Professionals (Zinc Interaction)",
            sourceTitleDe = "NIH ODS — Fachinformation Kupfer (Wechselwirkung mit Zink)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Copper-HealthProfessional/"
        ),
        RawFoodFact(
            id = "red_bell_pepper_vitc",
            titleEn = "Red Bell Peppers Pack Over Twice the Vitamin C of Oranges",
            titleDe = "Rote Paprika liefert mehr als doppelt so viel Vitamin C wie Orangen",
            bodyEn = "Per 100 g, raw red bell pepper delivers ~128 mg of Vitamin C versus ~53 mg in navel oranges — meaning half a medium pepper easily covers your entire daily Vitamin C target.",
            bodyDe = "Pro 100 g liefert rohe rote Paprika rund 128 mg Vitamin C gegenüber ca. 53 mg in Orangen — schon eine halbe Paprika deckt deinen gesamten Tagesbedarf mühelos.",
            category = STORAGE_FRESHNESS,
            relatedNutrient = VITAMIN_C,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin C — Fact Sheet for Health Professionals (Selected Food Sources)",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin C (Lebensmittelquellen)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminC-HealthProfessional/"
        ),
        RawFoodFact(
            id = "ground_flax_seeds",
            titleEn = "Grind Flaxseeds So Nutrients Don't Pass Through Undigested",
            titleDe = "Leinsamen schroten, damit der Körper die Nährstoffe aufnimmt",
            bodyEn = "Whole flaxseeds have a tough outer hull that often survives digestion intact. Freshly ground flaxseeds release omega-3 ALA, magnesium, manganese, and lignans — store ground flax in the fridge to protect delicate fats.",
            bodyDe = "Ganze Leinsamen passieren den Darm oft unverdaut. Frisch geschrotete Leinsamen geben Omega-3 (ALA), Magnesium, Mangan und Lignane frei — kühl und dunkel lagern.",
            category = PREPARATION,
            relatedNutrient = MANGANESE,
            sourceOrganization = "Harvard T.H. Chan School of Public Health",
            sourceTitleEn = "The Nutrition Source — Flaxseeds",
            sourceTitleDe = "Harvard Nutrition Source — Leinsamen (ganz vs. geschrotet)",
            sourceUrl = "https://nutritionsource.hsph.harvard.edu/food-features/flaxseeds/"
        ),
        RawFoodFact(
            id = "milk_light_riboflavin",
            titleEn = "Direct Sunlight Rapidly Destroys Vitamin B2 in Milk",
            titleDe = "Direktes Licht zerstört Vitamin B2 (Riboflavin) in Milch rasch",
            bodyEn = "Riboflavin (Vitamin B2) is highly photosensitive: milk stored in clear glass exposed to bright light can lose a major share of its B2 within hours. That's why milk cartons and opaque bottles protect it so well.",
            bodyDe = "Riboflavin (Vitamin B2) ist extrem lichtempfindlich: Milch in Klarglas unter hellem Licht verliert binnen Stunden viel B2. Lichtdichte Kartons oder dunkle Lagerung schützen das Vitamin.",
            category = STORAGE_FRESHNESS,
            relatedNutrient = VITAMIN_B2,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Riboflavin — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Riboflavin (Lichtempfindlichkeit)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Riboflavin-HealthProfessional/"
        ),
        RawFoodFact(
            id = "olive_oil_dark_bottle",
            titleEn = "Store Extra Virgin Olive Oil Away From the Stove & Light",
            titleDe = "Olivenöl dunkel und nicht direkt neben dem Herd lagern",
            bodyEn = "Heat, light, and oxygen steadily degrade Vitamin E (alpha-tocopherol) and antioxidant polyphenols in extra virgin olive oil. Keeping a dark glass bottle in a cool cabinet preserves both flavor and nutrition.",
            bodyDe = "Wärme, Licht und Sauerstoff bauen Vitamin E und Polyphenole in nativem Olivenöl ab. Eine dunkle Glasflasche im kühlen Schrank schützt Geschmack und Antioxidantien.",
            category = STORAGE_FRESHNESS,
            relatedNutrient = VITAMIN_E,
            sourceOrganization = "PubMed — Food Chemistry (2014)",
            sourceTitleEn = "Pristouri et al.: Effect of Packaging Material, Light, and Temperature on Olive Oil Quality",
            sourceTitleDe = "Pristouri et al.: Einfluss von Licht & Temperatur auf Olivenöl-Qualität",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/20172377/"
        ),
        RawFoodFact(
            id = "calcium_iron_separation",
            titleEn = "Very High Calcium Can Slightly Compete With Iron Absorption",
            titleDe = "Sehr viel Kalzium kann die Eisenaufnahme kurzfristig bremsen",
            bodyEn = "Large calcium doses (e.g., calcium supplements or heavy dairy) taken at the exact same moment as an iron supplement compete at the gut wall. If you're targeting low iron, spacing iron-rich meals and supplements helps.",
            bodyDe = "Große Kalziummengen (z. B. Präparate) direkt zusammen mit Eisen konkurrieren an der Darmwand. Bei niedrigem Eisenwert hilft etwas Abstand zwischen Kalzium- und Eisenquellen.",
            category = ABSORPTION,
            relatedNutrient = IRON,
            sourceOrganization = "PubMed — American Journal of Clinical Nutrition (2011)",
            sourceTitleEn = "Lönnerdal: Calcium and Iron Absorption — Mechanisms and Public Health Relevance",
            sourceTitleDe = "Lönnerdal: Kalzium- und Eisenaufnahme — Mechanismen & Praxis",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/21462112/"
        ),
        RawFoodFact(
            id = "bone_in_sardines_calcium",
            titleEn = "Canned Sardines With Bones Are a Dairy-Free Calcium Powerhouse",
            titleDe = "Sardinen mit Gräten sind eine milchfreie Kalzium-Bombe",
            bodyEn = "Pressure-cooking softens tiny sardine bones until they're completely edible, delivering ~380 mg of calcium per 100 g right alongside natural Vitamin D and omega-3s for superior bone uptake.",
            bodyDe = "Durch das schonende Garen in der Dose werden die feinen Gräten weich und essbar — 100 g liefern ca. 380 mg Kalzium direkt kombiniert mit natürlichem Vitamin D und Omega-3.",
            category = FOOD_SYNERGY,
            relatedNutrient = CALCIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Calcium — Fact Sheet for Health Professionals (Non-Dairy Sources)",
            sourceTitleDe = "NIH ODS — Fachinformation Kalzium (Fisch mit Gräten)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Calcium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "preformed_vit_a_liver_ul",
            titleEn = "Plant Beta-Carotene Won't Cause Vitamin A Toxicity — Liver Can",
            titleDe = "Pflanzliches Beta-Carotin überdosiert nicht — Leber schon",
            bodyEn = "Your body only converts beta-carotene (from carrots or sweet potatoes) into Vitamin A when needed. Preformed retinol in beef liver is absorbed directly — eating liver daily can quickly exceed the 3,000 µg upper limit.",
            bodyDe = "Beta-Carotin aus Karotten oder Süßkartoffeln wandelt der Körper nur bei Bedarf um. Fertiges Retinol aus Leber wird direkt gespeichert — zu häufiger Leberkonsum überschreitet rasch die Obergrenze.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_A,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin A and Carotenoids — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin A & Carotinoide",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminA-HealthProfessional/"
        ),
        RawFoodFact(
            id = "tryptophan_to_niacin",
            titleEn = "Your Body Can Make Vitamin B3 (Niacin) From Protein",
            titleDe = "Dein Körper kann Vitamin B3 (Niacin) aus Eiweiß herstellen",
            bodyEn = "Roughly 60 mg of the amino acid tryptophan (abundant in poultry, eggs, and dairy) converts into 1 mg of Niacin — provided you also have enough Vitamin B6, B2, and Iron for the conversion pathway.",
            bodyDe = "Etwa 60 mg der Aminosäure Tryptophan (reichlich in Geflügel, Eiern und Milchprodukten) wandelt der Körper in 1 mg Niacin um — vorausgesetzt, B6, B2 und Eisen sind ausreichend da.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_B3,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Niacin — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Niacin (Tryptophan-Umwandlung)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Niacin-HealthProfessional/"
        ),
        RawFoodFact(
            id = "thiamin_carb_metabolism",
            titleEn = "Higher Carb Intake Increases Your Need for Vitamin B1",
            titleDe = "Mehr Kohlenhydrate erhöhen den Bedarf an Vitamin B1 (Thiamin)",
            bodyEn = "Thiamin is the spark plug for turning glucose into cellular ATP energy. Diets heavy in refined white flour or sugar strip B1 away, whereas whole grains, pork, sunflower seeds, and legumes replenish it.",
            bodyDe = "Thiamin ist die Zündkerze, die Glukose in Zellenergie (ATP) verwandelt. Weißmehl und Zucker liefern kaum B1, während Vollkorn, Sonnenblumenkerne, Hülsenfrüchte und Schweinefleisch es auffüllen.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_B1,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Thiamin — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Thiamin (Energiestoffwechsel)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Thiamin-HealthProfessional/"
        ),
        RawFoodFact(
            id = "pumpkin_seeds_zinc_mg",
            titleEn = "Lightly Roasting Seeds Improves Crunch Without Losing Minerals",
            titleDe = "Sanftes Rösten erhält Mineralstoffe in Kernen & Nüssen",
            bodyEn = "Unlike heat-sensitive Vitamin C, minerals like magnesium, zinc, iron, and selenium are elements that cannot be destroyed by heat. Lightly toasting pumpkin or sunflower seeds boosts flavor while keeping their mineral density intact.",
            bodyDe = "Anders als hitzeempfindliches Vitamin C sind Mineralstoffe wie Magnesium, Zink, Eisen und Selen chemisch stabil. Leichtes Rösten von Kürbis- oder Sonnenblumenkernen bewahrt alle Mineralien.",
            category = PREPARATION,
            relatedNutrient = MAGNESIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Magnesium — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Magnesium (Kerne & Samen)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Magnesium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "b6_magnesium_synergy",
            titleEn = "Vitamin B6 Helps Shuttle Magnesium Inside Your Cells",
            titleDe = "Vitamin B6 hilft Magnesium in die Zellen hinein",
            bodyEn = "Vitamin B6 supports cellular transport of magnesium across cell membranes and works alongside it in over 100 enzyme reactions involved in neurotransmitter synthesis and energy production.",
            bodyDe = "Vitamin B6 unterstützt den Transport von Magnesium über Zellmembranen und arbeitet mit ihm in über 100 Enzymreaktionen für Energiestoffwechsel und Nervensystem zusammen.",
            category = FOOD_SYNERGY,
            relatedNutrient = VITAMIN_B6,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin B6 — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin B6",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminB6-HealthProfessional/"
        ),
        RawFoodFact(
            id = "folate_b12_masking",
            titleEn = "Folate (B9) and Vitamin B12 Work Together on Red Blood Cells",
            titleDe = "Folsäure (B9) und Vitamin B12 arbeiten bei Blutzellen im Team",
            bodyEn = "Vitamin B12 is needed to reactivate folate inside cells for DNA synthesis. High folic acid intake alone can mask the anemia sign of a B12 deficiency while nerve damage quietly progresses — keep both in balance.",
            bodyDe = "Vitamin B12 aktiviert Folsäure in den Zellen für die DNA-Synthese. Sehr viel Folsäure allein kann eine B12-Mangel-Anämie kaschieren — daher immer beide im Blick behalten.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_B9,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Folate — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Folsäure (B9 & B12 Wechselwirkung)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Folate-HealthProfessional/"
        ),
        RawFoodFact(
            id = "plant_vs_additive_phosphorus",
            titleEn = "Phosphate Additives in Ultra-Processed Foods Absorb Nearly 100%",
            titleDe = "Phosphatzusätze in Fertigprodukten werden fast zu 100 % aufgenommen",
            bodyEn = "While only ~40–60% of natural phosphorus in beans, nuts, and whole grains is absorbed, inorganic phosphate additives in colas and processed meats absorb at ~90–100%, putting extra load on kidneys and calcium balance.",
            bodyDe = "Natürliches Phosphor aus Bohnen, Nüssen und Vollkorn wird nur zu ca. 40–60 % aufgenommen, künstliche Phosphatzusätze in Cola oder Wurst hingegen fast zu 100 %.",
            category = ABSORPTION,
            relatedNutrient = PHOSPHORUS,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Phosphorus — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Phosphor (natürlich vs. Zusatzstoffe)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Phosphorus-HealthProfessional/"
        ),
        RawFoodFact(
            id = "pantothenic_acid_ubiquitous",
            titleEn = "Vitamin B5 Gets Its Name From Being Found Everywhere",
            titleDe = "Vitamin B5 heißt Pantothensäure — vom griechischen Wort für ‚überall‘",
            bodyEn = "From Greek 'pantothen' (everywhere), Vitamin B5 powers Coenzyme A to burn fats and carbs. Mushrooms, avocados, eggs, and whole grains are rich sources — only heavily refined diets run low on it.",
            bodyDe = "Vom griechischen ‚pantothen‘ (überall) abgeleitet, steuert Vitamin B5 als Baustein von Coenzym A den Fett- und Kohlenhydratabbau. Pilze, Avocado, Eier und Vollkorn sind Top-Quellen.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_B5,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Pantothenic Acid — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Pantothensäure (Vitamin B5)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/PantothenicAcid-HealthProfessional/"
        ),
        RawFoodFact(
            id = "dark_chocolate_minerals",
            titleEn = "85% Dark Chocolate Is Packed With Copper, Iron & Magnesium",
            titleDe = "85 % dunkle Schokolade liefert viel Kupfer, Eisen & Magnesium",
            bodyEn = "Just 20 g of 85% cocoa dark chocolate contributes meaningful copper (~39% RDA), manganese, magnesium, and iron — far more micronutrients and far less sugar than milk chocolate.",
            bodyDe = "Schon 20 g dunkle Schokolade (85 % Kakao) liefern nennenswerte Mengen Kupfer (~39 % Bedarf), Mangan, Magnesium und Eisen — bei deutlich weniger Zucker als Vollmilchschokolade.",
            category = FOOD_SYNERGY,
            relatedNutrient = COPPER,
            sourceOrganization = "Harvard T.H. Chan School of Public Health",
            sourceTitleEn = "The Nutrition Source — Dark Chocolate",
            sourceTitleDe = "Harvard Nutrition Source — Dunkle Schokolade & Mineralstoffe",
            sourceUrl = "https://nutritionsource.hsph.harvard.edu/food-features/dark-chocolate/"
        ),
        RawFoodFact(
            id = "kiwi_skin_fiber_vitc",
            titleEn = "Green & Gold Kiwis Outperform Lemons Gram-for-Gram in Vitamin C",
            titleDe = "Kiwis schlagen Zitronen pro 100 g deutlich beim Vitamin C",
            bodyEn = "A single medium green kiwi delivers ~70 mg of Vitamin C (nearly double lemon juice gram-for-gram) plus potassium and digestive enzymes like actinidin that help break down meal proteins.",
            bodyDe = "Schon eine mittelgroße grüne Kiwi liefert ca. 70 mg Vitamin C (fast doppelt so viel wie Zitrone pro 100 g) plus Kalium und das Enzym Actinidin zur Eiweißverdauung.",
            category = FOOD_SYNERGY,
            relatedNutrient = VITAMIN_C,
            sourceOrganization = "PubMed — European Journal of Nutrition (2018)",
            sourceTitleEn = "Richardson et al.: The Nutritional and Health Attributes of Kiwifruit",
            sourceTitleDe = "Richardson et al. (Eur. J. Nutr. 2018): Nährstoffprofil von Kiwis",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/29470689/"
        ),
        RawFoodFact(
            id = "carrots_cooked_beta_carotene",
            titleEn = "Lightly Cooking Carrots Releases More Beta-Carotene Than Raw",
            titleDe = "Leicht gegarte Karotten liefern mehr Beta-Carotin als rohe",
            bodyEn = "Raw carrots have tough cellulose walls that trap carotenoids. Gently steaming or roasting carrots with a drizzle of oil softens cell walls and significantly increases beta-carotene uptake.",
            bodyDe = "Rohe Karotten haben feste Zellwände, die Carotinoide festhalten. Sanftes Dämpfen oder Rösten mit etwas Öl öffnet die Zellen und erhöht die Beta-Carotin-Aufnahme deutlich.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_A,
            sourceOrganization = "PubMed — Journal of Nutrition (1998)",
            sourceTitleEn = "Rock et al.: Bioavailability of Beta-Carotene Is Lower in Raw Than in Processed Carrots",
            sourceTitleDe = "Rock et al. (J. Nutr. 1998): Höhere Beta-Carotin-Aufnahme aus gegarten Karotten",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/9566997/"
        ),
        RawFoodFact(
            id = "avocado_carotenoid_booster",
            titleEn = "Adding Half an Avocado Boosts Carotenoid Uptake From Salsa & Salad",
            titleDe = "Eine halbe Avocado vervielfacht Carotinoide aus Salat & Salsa",
            bodyEn = "Clinical feeding trials showed adding fresh avocado to salads or tomato salsa increased alpha-carotene, beta-carotene, and lutein absorption by 4–15× thanks to avocado's monounsaturated lipids.",
            bodyDe = "Humanstudien zeigten: Frische Avocado im Salat oder in Tomatensalsa steigert die Aufnahme von Alpha-Carotin, Beta-Carotin und Lutein dank einfach ungesättigter Fette um das 4- bis 15-Fache.",
            category = FOOD_SYNERGY,
            relatedNutrient = VITAMIN_A,
            sourceOrganization = "PubMed — Journal of Nutrition (2005)",
            sourceTitleEn = "Unlu et al.: Carotenoid Absorption from Salad and Salsa by Humans Is Enhanced by Avocado",
            sourceTitleDe = "Unlu et al. (J. Nutr. 2005): Avocado steigert Carotinoid-Aufnahme im Menschen",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/15735074/"
        ),
        RawFoodFact(
            id = "zinc_animal_vs_plant",
            titleEn = "Organic Acids & Sprouting Boost Plant Zinc Absorption",
            titleDe = "Keimen & leichte Säure verbessern pflanzliche Zinkaufnahme",
            bodyEn = "Zinc from beans and grains is partially bound by phytates, so sprouting legumes, choosing sourdough bread, or pairing plant meals with fermented foods or lemon helps release more bioavailable zinc.",
            bodyDe = "Zink aus Bohnen und Getreide ist teils an Phytate gebunden. Keimen, Sauerteigbrot oder Kombination mit Fermentiertem und Zitrone verbessert die Verfügbarkeit spürbar.",
            category = ABSORPTION,
            relatedNutrient = ZINC,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Zinc — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Zink (Bioverfügbarkeit)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Zinc-HealthProfessional/"
        ),
        RawFoodFact(
            id = "winter_sunlight_vitd",
            titleEn = "In Northern Winters, Sunlight Angle Can't Trigger Vitamin D Synthesis",
            titleDe = "Im mitteleuropäischen Winter reicht der Sonnenwinkel nicht für Vitamin D",
            bodyEn = "From roughly October to March above ~45°N latitude (including all of Germany), UVB rays are filtered out by the atmosphere even on sunny days — making fatty fish, eggs, UV mushrooms, or supplements essential.",
            bodyDe = "Von etwa Oktober bis März wird die nötige UVB-Strahlung in Deutschland selbst an sonnigen Tagen von der Atmosphäre gefiltert — fetter Fisch, Eier, UV-Pilze oder Supplemente werden entscheidend.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_D,
            sourceOrganization = "DGE — Deutsche Gesellschaft für Ernährung",
            sourceTitleEn = "DGE Reference Values & Seasonal Vitamin D Synthesis",
            sourceTitleDe = "DGE — Referenzwerte & ausgewählte Fragen zu Vitamin D",
            sourceUrl = "https://www.dge.de/wissenschaft/referenzwerte/vitamin-d/"
        ),
        RawFoodFact(
            id = "vitd_with_main_meal",
            titleEn = "Take Vitamin D With Your Largest Meal for ~50% Higher Uptake",
            titleDe = "Vitamin D zur Hauptmahlzeit erhöht die Aufnahme um ca. 50 %",
            bodyEn = "Because Vitamin D is fat-soluble, taking a Vitamin D meal or supplement alongside your biggest meal containing healthy fats stimulated ~50% higher blood 25(OH)D levels in clinical studies versus taking it fasting.",
            bodyDe = "Da Vitamin D fettlöslich ist, führte die Einnahme zur größten Mahlzeit mit gesunden Fetten in Studien zu etwa 50 % höheren 25(OH)D-Blutwerten als auf nüchternen Magen.",
            category = ABSORPTION,
            relatedNutrient = VITAMIN_D,
            sourceOrganization = "PubMed — Journal of Bone and Mineral Research (2010)",
            sourceTitleEn = "Mulligan & Licata: Taking Vitamin D With the Largest Meal Improves Absorption",
            sourceTitleDe = "Mulligan & Licata (JBMR 2010): Vitamin D zur Hauptmahlzeit verbessert Aufnahme",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/20200983/"
        ),
        RawFoodFact(
            id = "citrus_peel_zest",
            titleEn = "Finely Grated Organic Citrus Zest Concentrates Vitamin C & Flavonoids",
            titleDe = "Bio-Zitrusschale enthält geballtes Vitamin C & Flavonoide",
            bodyEn = "Adding a teaspoon of washed organic lemon or orange zest to yogurt, oats, or fish adds fragrant citrus flavonoids and extra Vitamin C with almost zero calories.",
            bodyDe = "Ein Teelöffel abgeriebene Bio-Zitronen- oder Orangenschale in Joghurt, Haferflocken oder über Fisch liefert aromatische Flavonoide und extra Vitamin C bei fast null Kalorien.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_C,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin C — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin C",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminC-HealthProfessional/"
        ),
        RawFoodFact(
            id = "oats_manganese_powerhouse",
            titleEn = "One Bowl of Rolled Oats Covers Nearly Your Full Manganese Need",
            titleDe = "Eine Portion Haferflocken deckt fast den gesamten Mangan-Bedarf",
            bodyEn = "Manganese powers antioxidant SOD enzymes and bone-forming collagen cross-links. Just 60 g of dry rolled oats supplies ~2.2 mg of manganese (~95% of daily needs) plus beta-glucan fiber.",
            bodyDe = "Mangan aktiviert körpereigene antioxidative SOD-Enzyme und unterstützt Knochen- und Bindegewebe. Schon 60 g Haferflocken liefern ca. 2,2 mg Mangan (~95 % Tagesbedarf).",
            category = METABOLISM,
            relatedNutrient = MANGANESE,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Manganese — Fact Sheet for Health Professionals",
            sourceTitleDe = "NIH ODS — Fachinformation Mangan",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Manganese-HealthProfessional/"
        ),
        RawFoodFact(
            id = "egg_yolk_nutrients",
            titleEn = "Almost All of an Egg's Micronutrients Live in the Yolk",
            titleDe = "Fast alle Mikronährstoffe des Eis stecken im Eigelb",
            bodyEn = "Egg whites deliver pure protein, while the yolk holds virtually 100% of the egg's Vitamins A, D, E, K2, B12, folate, iron, zinc, selenium, and choline — tossing the yolk throws away the micronutrient treasure.",
            bodyDe = "Das Eiklar liefert reines Eiweiß, während nahezu 100 % der Vitamine A, D, E, K2, B12, Folsäure, Eisen, Zink, Selen und Cholin im Eigelb stecken.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_B12,
            sourceOrganization = "Harvard T.H. Chan School of Public Health",
            sourceTitleEn = "The Nutrition Source — Eggs",
            sourceTitleDe = "Harvard Nutrition Source — Nährstoffprofil von Eiern",
            sourceUrl = "https://nutritionsource.hsph.harvard.edu/food-features/eggs/"
        ),
        RawFoodFact(
            id = "sweat_electrolytes_sodium",
            titleEn = "Heavy Workouts Increase Sodium & Potassium Sweat Losses",
            titleDe = "Intensives Schwitzen erhöht den Verlust an Natrium & Kalium",
            bodyEn = "An hour of intense exercise can lose 500–1,000+ mg of sodium in sweat. While sedentary diets often overdo salt, endurance athletes benefit from pairing water with electrolytes like sodium and potassium.",
            bodyDe = "Bei einer Stunde intensivem Training gehen leicht 500–1.000+ mg Natrium über den Schweiß verloren. Während im Alltag oft zu viel Salz gegessen wird, brauchen Ausdauersportler gezielt Elektrolyte.",
            category = METABOLISM,
            relatedNutrient = SODIUM,
            sourceOrganization = "PubMed — Sports Medicine (2017)",
            sourceTitleEn = "Baker: Sweating Rate and Sweat Sodium Concentration in Athletes",
            sourceTitleDe = "Baker (Sports Med. 2017): Schweißrate & Natriumverlust bei Sportlern",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/28332116/"
        ),
        RawFoodFact(
            id = "fermented_dairy_lactose",
            titleEn = "Yogurt & Aged Cheese Naturally Break Down Most Lactose",
            titleDe = "Joghurt & gereifter Käse bauen Milchzucker großteils natürlich ab",
            bodyEn = "Live yogurt cultures digest lactose into lactic acid, and hard cheeses like Emmentaler or Parmesan lose virtually all lactose during aging — letting many lactose-sensitive people enjoy dairy calcium and B12.",
            bodyDe = "Milchsäurebakterien bauen Laktose in Joghurt ab, und Hartkäse wie Emmentaler oder Parmesan ist durch die Reifung fast laktosefrei — ideal für Kalzium und B12.",
            category = ABSORPTION,
            relatedNutrient = CALCIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Calcium — Fact Sheet for Health Professionals (Lactose Intolerance)",
            sourceTitleDe = "NIH ODS — Fachinformation Kalzium (Laktose & gereifter Käse)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Calcium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "sunflower_seeds_vite",
            titleEn = "Just 30 g of Sunflower Seeds Covers Over 70% of Daily Vitamin E",
            titleDe = "Schon 30 g Sonnenblumenkerne decken über 70 % Vitamin E",
            bodyEn = "Vitamin E is one of the most commonly under-consumed micronutrients. Sprinkling 2 tablespoons (30 g) of sunflower seeds onto salads, bowls, or yogurt delivers ~10.5 mg of natural alpha-tocopherol.",
            bodyDe = "Vitamin E zählt zu den häufigsten Versorgungslücken. Schon 2 Esslöffel (30 g) Sonnenblumenkerne über Salat, Bowl oder Joghurt liefern ca. 10,5 mg natürliches Alpha-Tocopherol.",
            category = FOOD_SYNERGY,
            relatedNutrient = VITAMIN_E,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin E — Fact Sheet for Health Professionals (Selected Food Sources)",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin E (Lebensmittelquellen)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminE-HealthProfessional/"
        ),
        RawFoodFact(
            id = "selenium_thyroid_iodine_pair",
            titleEn = "Thyroid Health Needs Both Iodine and Selenium Together",
            titleDe = "Die Schilddrüse braucht Jod und Selen im Zusammenspiel",
            bodyEn = "Iodine builds thyroid hormone (T4), while selenium-dependent deiodinase enzymes convert T4 into active T3 and shield thyroid tissue from oxidative stress. Seafood and eggs naturally package both together.",
            bodyDe = "Jod ist Baustein des Schilddrüsenhormons T4, während selenhaltige Dejodasen T4 in aktives T3 umwandeln und die Schilddrüse schützen. Seefisch und Eier liefern beide zusammen.",
            category = FOOD_SYNERGY,
            relatedNutrient = SELENIUM,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Selenium — Fact Sheet for Health Professionals (Thyroid Function)",
            sourceTitleDe = "NIH ODS — Fachinformation Selen (Schilddrüsenfunktion)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Selenium-HealthProfessional/"
        ),
        RawFoodFact(
            id = "legumes_soak_rinse",
            titleEn = "Rinsing Canned Beans Cuts Sodium by ~40% Without Losing Folate",
            titleDe = "Abspülen von Dosenbohnen senkt Natrium um ~40 % ohne Folsäureverlust",
            bodyEn = "Draining and rinsing canned chickpeas, lentils, or black beans under cool water removes up to 40% of the canning brine sodium while keeping their folate, magnesium, potassium, and fiber intact.",
            bodyDe = "Das Abgießen und Abspülen von Kichererbsen, Linsen oder schwarzen Bohnen aus der Dose entfernt bis zu 40 % des Salzes — Folsäure, Magnesium, Kalium und Ballaststoffe bleiben erhalten.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_B9,
            sourceOrganization = "USDA / American Heart Association",
            sourceTitleEn = "Rinsing Canned Beans Reduces Sodium Content While Retaining Nutrients",
            sourceTitleDe = "NIH ODS — Fachinformation Folsäure (Hülsenfrüchte & Zubereitung)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/Folate-HealthProfessional/"
        ),
        RawFoodFact(
            id = "iron_cast_skillet",
            titleEn = "Simmering Acidic Tomato Sauce in Cast Iron Adds Bioavailable Iron",
            titleDe = "Säurereiche Tomatensoße in Gusseisen erhöht den Eisengehalt",
            bodyEn = "Acidic, moist foods like tomato sauce or lentil chili cooked in a seasoned cast-iron pan absorb small, measurable amounts of dietary iron from the cookware — an effortless bonus if you run low on iron.",
            bodyDe = "Säurereiche Gerichte wie Tomatensoße oder Linsen-Chili nehmen beim Köcheln in einer Gusseisenpfanne kleine, messbare Mengen Eisen aus der Pfanne auf.",
            category = PREPARATION,
            relatedNutrient = IRON,
            sourceOrganization = "PubMed — Journal of the American Dietetic Association (1986)",
            sourceTitleEn = "Brittin & Nossaman: Iron Content of Food Cooked in Iron Utensils",
            sourceTitleDe = "Brittin & Nossaman: Eisengehalt von Speisen aus Gusseisen-Kochgeschirr",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/3722654/"
        ),
        RawFoodFact(
            id = "whole_grains_vs_refined_bvit",
            titleEn = "Refining White Flour Strips ~75% of Magnesium & Vitamin B6",
            titleDe = "Weißmehl verliert beim Ausmahlen ~75 % Magnesium & Vitamin B6",
            bodyEn = "Removing the wheat bran and germ eliminates most of the grain's natural magnesium, zinc, manganese, Vitamin E, and B6. Swapping even half your bread or pasta to whole grain noticeably lifts micronutrient density.",
            bodyDe = "Das Entfernen von Kleie und Keimling nimmt dem Korn den Großteil an Magnesium, Zink, Mangan, Vitamin E und B6. Schon teilweiser Wechsel auf Vollkorn hebt die Nährstoffdichte stark an.",
            category = STORAGE_FRESHNESS,
            relatedNutrient = VITAMIN_B6,
            sourceOrganization = "Harvard T.H. Chan School of Public Health",
            sourceTitleEn = "The Nutrition Source — Whole Grains",
            sourceTitleDe = "Harvard Nutrition Source — Vollkorn vs. Auszugsmehl",
            sourceUrl = "https://nutritionsource.hsph.harvard.edu/what-should-you-eat/whole-grains/"
        ),
        RawFoodFact(
            id = "green_tea_lemon_catechins",
            titleEn = "A Splash of Lemon Protects Green Tea Antioxidants in Digestion",
            titleDe = "Ein Spritzer Zitrone schützt Grüntee-Antioxidantien im Darm",
            bodyEn = "Green tea catechins (EGCG) are unstable in alkaline intestinal environments. Research from Purdue University found that adding citrus juice or Vitamin C dramatically increases the fraction of catechins surviving digestion.",
            bodyDe = "Grüntee-Catechine (EGCG) zerfallen im basischen Darmmilieu rasch. Studien zeigten, dass etwas Zitronensaft oder Vitamin C den Anteil stabiler Catechine während der Verdauung vervielfacht.",
            category = FOOD_SYNERGY,
            relatedNutrient = VITAMIN_C,
            sourceOrganization = "PubMed — Molecular Nutrition & Food Research (2007)",
            sourceTitleEn = "Green et al.: Common Tea Formulations Modulate In Vitro Digestive Recovery of Green Tea Catechins",
            sourceTitleDe = "Green et al. (2007): Zitrus-Vitamin-C stabilisiert Grüntee-Catechine",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/17688297/"
        ),
        RawFoodFact(
            id = "spinach_light_blanch_oxalate",
            titleEn = "Briefly Blanching Spinach Lowers Soluble Oxalates",
            titleDe = "Kurzes Blanchieren von Spinat senkt lösliche Oxalsäure",
            bodyEn = "If you eat large amounts of spinach or Swiss chard regularly, briefly blanching the leaves and discarding the cooking water removes 30–60% of soluble oxalates while preserving fat-soluble Vitamin K1 and beta-carotene.",
            bodyDe = "Wer regelmäßig viel Spinat oder Mangold isst, kann durch kurzes Blanchieren (Kochwasser abgießen) 30–60 % der löslichen Oxalsäure entfernen — fettlösliches Vitamin K1 und Carotinoide bleiben.",
            category = PREPARATION,
            relatedNutrient = VITAMIN_K,
            sourceOrganization = "PubMed — Journal of Agricultural & Food Chemistry (2005)",
            sourceTitleEn = "Chai & Liebman: Effect of Different Cooking Methods on Vegetable Oxalate Content",
            sourceTitleDe = "Chai & Liebman (2005): Einfluss von Garmethoden auf Oxalat in Gemüse",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/15826055/"
        ),
        RawFoodFact(
            id = "salmon_wild_vs_farmed_vitd",
            titleEn = "Fatty Cold-Water Fish Like Mackerel & Salmon Top Natural Vitamin D",
            titleDe = "Fetter Kaltwasserfisch wie Makrele & Lachs ist Top-Quelle für Vitamin D",
            bodyEn = "Very few foods naturally contain significant Vitamin D. A single 140 g fillet of baked salmon or mackerel delivers 50–100% of your daily Vitamin D alongside Vitamin B12, selenium, and iodine.",
            bodyDe = "Nur sehr wenige Lebensmittel liefern von Natur aus viel Vitamin D. Schon 140 g gebackener Lachs oder Makrele decken 50–100 % des Tagesbedarfs — plus Vitamin B12, Selen und Jod.",
            category = METABOLISM,
            relatedNutrient = VITAMIN_D,
            sourceOrganization = "NIH Office of Dietary Supplements",
            sourceTitleEn = "Vitamin D — Fact Sheet for Health Professionals (Food Sources)",
            sourceTitleDe = "NIH ODS — Fachinformation Vitamin D (Lebensmittelquellen)",
            sourceUrl = "https://ods.od.nih.gov/factsheets/VitaminD-HealthProfessional/"
        ),
        RawFoodFact(
            id = "berries_freeze_freshness",
            titleEn = "Dark Berries Hold Anthocyanins Best When Frozen Immediately",
            titleDe = "Dunkle Beeren bewahren Anthocyane im Tiefkühlfach optimal",
            bodyEn = "Wild blueberries, raspberries, and blackberries keep their antioxidant anthocyanins, manganese, and Vitamin C remarkably well in the freezer — making frozen berries a smart year-round yogurt or oat topping.",
            bodyDe = "Heidelbeeren, Himbeeren und Brombeeren behalten ihre Anthocyane, Mangan und Vitamin C im Tiefkühlfach hervorragend — ideal als ganzjähriges Topping für Joghurt oder Haferflocken.",
            category = STORAGE_FRESHNESS,
            relatedNutrient = MANGANESE,
            sourceOrganization = "PubMed — Journal of Biomedicine and Biotechnology (2004)",
            sourceTitleEn = "Lohachoompol et al.: The Change of Total Anthocyanins in Blueberries During Freezing & Storage",
            sourceTitleDe = "Lohachoompol et al.: Stabilität von Anthocyanen in tiefgefrorenen Heidelbeeren",
            sourceUrl = "https://pubmed.ncbi.nlm.nih.gov/15577185/"
        )
    )

    val totalCount: Int get() = rawFacts.size

    fun all(language: AppLanguage): List<FoodFact> = rawFacts.map { it.toLocalized(language) }

    fun getById(id: String, language: AppLanguage): FoodFact? =
        rawFacts.firstOrNull { it.id == id }?.toLocalized(language)

    /**
     * Deterministic daily rotation so every device (and Android + Web) shows the same
     * food fact for any given calendar day (`epochDay`).
     */
    fun factForEpochDay(epochDay: Long, language: AppLanguage): FoodFact {
        val index = (abs(epochDay) % rawFacts.size).toInt()
        return rawFacts[index].toLocalized(language)
    }

    /**
     * Returns the next fact in the catalog after [currentId] for clean in-app browsing in Learn.
     */
    fun nextAfter(currentId: String, language: AppLanguage): FoodFact {
        val idx = rawFacts.indexOfFirst { it.id == currentId }
        val nextIdx = if (idx < 0) 0 else (idx + 1) % rawFacts.size
        return rawFacts[nextIdx].toLocalized(language)
    }
}
