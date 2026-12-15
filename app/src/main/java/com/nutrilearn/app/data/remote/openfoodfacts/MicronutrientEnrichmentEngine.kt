package com.nutrilearn.app.data.remote.openfoodfacts

import com.nutrilearn.app.data.local.seed.GenericFoodGroup
import com.nutrilearn.app.data.local.seed.ReferenceMicroProfile
import com.nutrilearn.app.data.local.seed.ReferenceMicroProfiles
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType

data class EnrichmentOutput(
    val mergedMicros: Map<NutrientType, Double>,
    val provenanceNote: String
)

object MicronutrientEnrichmentEngine {

    private const val RICH_LABEL_THRESHOLD = 5
    private const val SPARSE_VISION_THRESHOLD = 8
    private const val INGREDIENT_MIN_COVERAGE_PERCENT = 25.0
    private const val WATER_HEAVY_MIN_COVERAGE_PERCENT = 12.0
    private const val MACRO_FALLBACK_SCALE = 0.70

    fun isStaleUnenriched(food: FoodItem): Boolean {
        if (food.source != com.nutrilearn.app.domain.model.FoodSource.OPEN_FOOD_FACTS) return false
        if (food.nutrientsPer100.micronutrients.size > 2) return false
        val note = food.nutrientsPer100.micronutrientNote
        return note == null ||
            note == "Minimal natural micronutrients" ||
            note.startsWith("Label only")
    }

    fun isNonNutritiveNote(note: String?): Boolean {
        if (note.isNullOrBlank()) return false
        return note == "Minimal natural micronutrients" || note == "Label only (beverage / refined)"
    }

    private val hardNonNutritiveCategorySignals = listOf(
        "en:spring-waters",
        "en:mineral-waters",
        "en:flavored-waters",
        "en:still-waters",
        "en:sparkling-waters",
        "en:sodas",
        "en:artificially-sweetened-beverages",
        "en:colas",
        "en:energy-drinks",
        "en:sugars",
        "en:candies",
        "en:gummy-candies",
        "en:chewing-gum",
        "en:alcoholic-beverages",
        "en:beers",
        "en:wines",
        "en:spirits"
    )

    private val hardNonNutritiveKeywords = listOf(
        "cola", "pepsi", "fanta", "sprite", "limonade", "energy drink", "red bull",
        "mineralwasser", "tafelwasser", "trinkwasser", "still water", "sparkling water",
        "spring water", "sprudel", "selters", "gummibären", "gummibaeren", "haribo",
        "kristallzucker", "kaugummi", "bonbon", "vodka", "whisky", "bier", "wein", "prosecco", "sekt"
    )

    fun enrich(
        productName: String,
        genericName: String?,
        categoriesTags: List<String>,
        foodGroupsTags: List<String>,
        pnnsGroups1: String?,
        pnnsGroups2: String?,
        ingredients: List<OpenFoodFactsIngredientDto>,
        baseMacros: NutrientProfile,
        per100Unit: String,
        labelMicros: Map<NutrientType, Double>
    ): EnrichmentOutput {
        // If the label already provides >= 5 micronutrients, trust the label directly.
        if (labelMicros.size >= RICH_LABEL_THRESHOLD) {
            return EnrichmentOutput(
                mergedMicros = labelMicros,
                provenanceNote = "From product label (${labelMicros.size} micros)"
            )
        }

        val normalizedTags = (categoriesTags + foodGroupsTags).map { it.lowercase().trim() }.toSet()
        val combinedText = listOfNotNull(productName, genericName)
            .joinToString(" ")
            .lowercase()

        // Hard guard: never fabricate vitamins for soda, cola, energy drinks, plain/mineral water, pure sugar, candy, or alcohol
        if (isHardNonNutritiveProduct(normalizedTags, combinedText, pnnsGroups2, baseMacros)) {
            return EnrichmentOutput(
                mergedMicros = labelMicros,
                provenanceNote = if (labelMicros.isNotEmpty()) "Label only (beverage / refined)" else "Minimal natural micronutrients"
            )
        }

        // Stage A: Specific whole-food & natural beverage match (84+ EN/DE USDA profiles)
        // Runs BEFORE soft beverage guards so coconut water, juices, plant milks, smoothies, tea & coffee always enrich!
        findBestSpecificMatch(normalizedTags, combinedText)?.let { matched ->
            val merged = mergePreservingLabel(labelMicros, matched.microsPer100)
            return EnrichmentOutput(
                mergedMicros = merged,
                provenanceNote = buildNote("Est. via ${matched.displayName}", labelMicros.isNotEmpty())
            )
        }

        // Stage B: OpenFoodFacts percentage-weighted ingredients blend
        blendFromIngredients(ingredients)?.let { (blended, ingredientSummary) ->
            val merged = mergePreservingLabel(labelMicros, blended)
            return EnrichmentOutput(
                mergedMicros = merged,
                provenanceNote = buildNote("Est. from ingredients ($ingredientSummary)", labelMicros.isNotEmpty())
            )
        }

        // Soft guard: if neither Stage A nor Stage B recognized a real food/natural drink,
        // avoid fabricating vitamins for unknown sweetened soft drinks or zero/ultra-low-cal waters.
        if (isSoftNonNutritiveProduct(normalizedTags, pnnsGroups2, baseMacros, per100Unit)) {
            return EnrichmentOutput(
                mergedMicros = labelMicros,
                provenanceNote = if (labelMicros.isNotEmpty()) "Label only (beverage / refined)" else "Minimal natural micronutrients"
            )
        }

        // Stage C: Broad food-group generic profile (pnns_groups / food_groups_tags / broad categories)
        matchBroadFoodGroup(normalizedTags, pnnsGroups1, pnnsGroups2, combinedText)?.let { group ->
            val merged = mergePreservingLabel(labelMicros, group.microsPer100)
            return EnrichmentOutput(
                mergedMicros = merged,
                provenanceNote = buildNote("Generic group: ${group.label}", labelMicros.isNotEmpty())
            )
        }

        // Stage D: Macro-signature archetype fallback (conservative 0.7x)
        classifyByMacroSignature(baseMacros, per100Unit)?.let { group ->
            val conservativeMicros = group.microsPer100.mapValues { (_, v) -> v * MACRO_FALLBACK_SCALE }
            val merged = mergePreservingLabel(labelMicros, conservativeMicros)
            return EnrichmentOutput(
                mergedMicros = merged,
                provenanceNote = buildNote("Est. from macro profile: ${group.label}", labelMicros.isNotEmpty())
            )
        }

        return EnrichmentOutput(
            mergedMicros = labelMicros,
            provenanceNote = "Label only (${labelMicros.size} micros) — tap Match Base Food"
        )
    }

    /**
     * Safety-net enrichment for AI Meal Vision & Text-Only Meal Estimation items when Gemini
     * returns a sparse micronutrient map (< 8 nutrients) for a recognizable whole food or dish
     * (e.g. "Fried Pike" / "Gebratener Hecht"). Preserves every non-zero value Gemini estimated
     * verbatim and only fills omitted baseline nutrients from USDA/BLS reference profiles,
     * scaled to the estimated portion weight.
     */
    fun enrichSparseVisionItem(
        itemName: String,
        estimatedGrams: Double,
        portionNutrients: NutrientProfile
    ): NutrientProfile {
        val existingCount = portionNutrients.micronutrients.count { it.value > 0.0 }
        if (existingCount >= SPARSE_VISION_THRESHOLD || estimatedGrams <= 0.0) {
            return portionNutrients
        }

        val per100Macros = portionNutrients.scale(100.0 / estimatedGrams)
        val per100ExistingMicros = per100Macros.micronutrients.filterValues { it > 0.0 }
        val combinedText = itemName.lowercase().trim()

        // Hard guard: never fabricate vitamins for soda, plain/mineral water, pure sugar, candy, or alcohol
        if (isHardNonNutritiveProduct(emptySet(), combinedText, null, per100Macros)) {
            return portionNutrients
        }

        val referencePer100: Map<NutrientType, Double>? =
            findBestSpecificMatch(emptySet(), combinedText)?.microsPer100
                ?: matchBroadFoodGroup(emptySet(), null, null, combinedText)?.microsPer100
                ?: classifyByMacroSignature(per100Macros, "g")?.microsPer100?.mapValues { (_, v) ->
                    v * MACRO_FALLBACK_SCALE
                }

        if (referencePer100 == null) return portionNutrients

        val mergedPer100 = mergePreservingLabel(
            labelMicros = per100ExistingMicros,
            estimatedMicros = referencePer100
        )
        val scaleToPortion = estimatedGrams / 100.0
        val mergedForPortion = mergedPer100.mapValues { (type, per100Val) ->
            portionNutrients.micronutrients[type]?.takeIf { it > 0.0 } ?: (per100Val * scaleToPortion)
        }
        return portionNutrients.copy(micronutrients = mergedForPortion)
    }

    /**
     * Offline fallback enrichment for stale cached barcode products when no network is available.
     */
    fun enrichCachedOffline(food: FoodItem): FoodItem {
        val output = enrich(
            productName = food.name,
            genericName = food.brand,
            categoriesTags = emptyList(),
            foodGroupsTags = emptyList(),
            pnnsGroups1 = null,
            pnnsGroups2 = null,
            ingredients = emptyList(),
            baseMacros = food.nutrientsPer100,
            per100Unit = food.per100Unit,
            labelMicros = food.nutrientsPer100.micronutrients
        )
        return food.copy(
            nutrientsPer100 = food.nutrientsPer100.copy(
                micronutrients = output.mergedMicros,
                micronutrientNote = output.provenanceNote
            )
        )
    }

    fun applyManualBaseFoodMatch(scannedFood: FoodItem, referenceFood: FoodItem): FoodItem {
        val note = scannedFood.nutrientsPer100.micronutrientNote.orEmpty()
        val isPureLabel = note.isBlank() ||
            note.startsWith("From product label") ||
            note.startsWith("Label only")

        val preservedMicros = if (isPureLabel) {
            scannedFood.nutrientsPer100.micronutrients
        } else {
            // When switching away from an earlier estimate, preserve label Sodium while adopting the new base food
            scannedFood.nutrientsPer100.micronutrients
                .filterKeys { it == NutrientType.SODIUM }
        }

        val merged = mergePreservingLabel(
            labelMicros = preservedMicros,
            estimatedMicros = referenceFood.nutrientsPer100.micronutrients
        )
        return scannedFood.copy(
            nutrientsPer100 = scannedFood.nutrientsPer100.copy(
                micronutrients = merged,
                micronutrientNote = "Matched to ${referenceFood.name}"
            )
        )
    }

    private fun mergePreservingLabel(
        labelMicros: Map<NutrientType, Double>,
        estimatedMicros: Map<NutrientType, Double>
    ): Map<NutrientType, Double> {
        val merged = estimatedMicros.filterValues { it > 0.0 }.toMutableMap()
        // Label values ALWAYS take precedence over estimates
        labelMicros.forEach { (type, value) ->
            if (value > 0.0) {
                merged[type] = value
            }
        }
        return merged
    }

    private fun buildNote(detail: String, hadLabelMicros: Boolean): String =
        if (hadLabelMicros) "Label + $detail" else detail

    private fun isHardNonNutritiveProduct(
        tags: Set<String>,
        text: String,
        pnns2: String?,
        macros: NutrientProfile
    ): Boolean {
        if (tags.any { tag -> hardNonNutritiveCategorySignals.any { tag.contains(it) } }) return true
        val p2 = pnns2?.lowercase().orEmpty()
        if (p2.contains("alcoholic")) return true
        if (hardNonNutritiveKeywords.any { kw -> containsWordOrPhrase(text, kw) }) return true
        return false
    }

    private fun isSoftNonNutritiveProduct(
        tags: Set<String>,
        pnns2: String?,
        macros: NutrientProfile,
        unit: String
    ): Boolean {
        val p2 = pnns2?.lowercase().orEmpty()
        if (tags.any { it.contains("en:sweetened-beverages") } || p2.contains("sweetened beverages")) {
            return true
        }
        if (p2.contains("waters") && tags.none { it.contains("coconut") }) {
            return true
        }
        // Unknown zero/ultra-low-cal liquid (e.g., plain/flavored water, zero-cal soda)
        if (unit == "ml" && macros.kcal <= 8.0 && macros.proteinG < 0.5 && macros.fatG < 0.5) {
            return true
        }
        // Pure refined sugar / hard candy signature (checked AFTER Stage A & B so dried fruit/honey/rice cakes with omitted fiber still match!)
        if (macros.carbsG >= 80.0 && macros.proteinG < 1.5 && macros.fiberG < 1.0 && macros.fatG < 2.0) {
            return true
        }
        return false
    }

    private fun findBestSpecificMatch(
        tags: Set<String>,
        combinedText: String
    ): ReferenceMicroProfile? {
        var best: ReferenceMicroProfile? = null
        var bestScore = 0

        for (profile in ReferenceMicroProfiles.allProfiles) {
            var score = 0
            for (tag in profile.categoryTags) {
                if (tag in tags) score += 10
            }
            for (kw in profile.keywords) {
                if (containsWordOrPhrase(combinedText, kw)) {
                    score += if (kw.contains(" ")) 8 else 5
                }
            }
            if (score > bestScore) {
                bestScore = score
                best = profile
            }
        }

        return if (bestScore >= 5) best else null
    }

    private fun blendFromIngredients(
        ingredients: List<OpenFoodFactsIngredientDto>
    ): Pair<Map<NutrientType, Double>, String>? {
        if (ingredients.isEmpty()) return null

        val blended = mutableMapOf<NutrientType, Double>()
        val matchedNames = mutableListOf<String>()
        var coveredPercent = 0.0
        var waterPercent = 0.0

        for (ing in ingredients) {
            val pct = ing.percentEstimate ?: continue
            if (pct <= 1.0) continue

            val idLower = ing.id?.lowercase().orEmpty()
            val textLower = ing.text?.lowercase()?.trim().orEmpty()
            if (idLower == "en:water" || textLower == "water" || textLower == "wasser" || textLower == "trinkwasser") {
                waterPercent += pct
                continue
            }

            val ingTags = ing.id?.lowercase()?.let { setOf(it) } ?: emptySet()
            val ingText = listOfNotNull(
                ing.text?.lowercase(),
                ing.id?.substringAfter(":")?.replace("-", " ")?.lowercase()
            ).joinToString(" ")

            val matched = findBestSpecificMatch(ingTags, ingText) ?: continue
            val weight = (pct / 100.0).coerceIn(0.0, 1.0)
            coveredPercent += pct
            if (matchedNames.size < 3 && matched.displayName !in matchedNames) {
                matchedNames.add(matched.displayName.substringBefore(" ("))
            }
            matched.microsPer100.forEach { (type, amt) ->
                blended[type] = (blended[type] ?: 0.0) + (amt * weight)
            }
        }

        val minRequired = if (waterPercent >= 20.0) WATER_HEAVY_MIN_COVERAGE_PERCENT else INGREDIENT_MIN_COVERAGE_PERCENT
        if (coveredPercent < minRequired || blended.isEmpty()) {
            return null
        }

        return blended to matchedNames.joinToString(", ")
    }

    private fun matchBroadFoodGroup(
        tags: Set<String>,
        pnns1: String?,
        pnns2: String?,
        text: String
    ): GenericFoodGroup? {
        val blob = buildString {
            append(tags.joinToString(" "))
            append(' ')
            append(pnns1.orEmpty().lowercase())
            append(' ')
            append(pnns2.orEmpty().lowercase())
            append(' ')
            append(text)
        }

        return when {
            blob.contains("plant-based-milk") || blob.contains("plant milk") || blob.contains("pflanzendrink") ->
                GenericFoodGroup.PLANT_MILK
            blob.contains("cheese") || blob.contains("käse") || blob.contains("kaese") ->
                GenericFoodGroup.CHEESE
            blob.contains("milk-and-yogurt") || blob.contains("dairies") || blob.contains("dairy") || blob.contains("milchprodukt") ->
                GenericFoodGroup.DAIRY_YOGURT
            blob.contains("fish") || blob.contains("seafood") || blob.contains("fisch") ->
                GenericFoodGroup.FISH_SEAFOOD
            blob.contains("meat") || blob.contains("poultry") || blob.contains("fleisch") || blob.contains("geflügel") || blob.contains("wurst") ->
                GenericFoodGroup.MEAT_POULTRY
            blob.contains("legume") || blob.contains("pulse") || blob.contains("hülsenfrüchte") || blob.contains("huelsenfruechte") ->
                GenericFoodGroup.LEGUMES
            blob.contains("nuts") || blob.contains("seeds") || blob.contains("nüsse") || blob.contains("nuesse") || blob.contains("kerne") ->
                GenericFoodGroup.NUTS_SEEDS
            blob.contains("plant-oils") || blob.contains("vegetable-oils") || blob.contains("fats") || blob.contains("speiseöl") ->
                GenericFoodGroup.PLANT_OILS_FATS
            blob.contains("whole") && (blob.contains("cereal") || blob.contains("bread") || blob.contains("grain")) ->
                GenericFoodGroup.WHOLE_GRAINS_BREAD
            blob.contains("vollkorn") || blob.contains("müsli") || blob.contains("muesli") || blob.contains("granola") ->
                GenericFoodGroup.WHOLE_GRAINS_BREAD
            blob.contains("cereals") || blob.contains("bread") || blob.contains("pasta") || blob.contains("noodles") || blob.contains("getreide") ->
                GenericFoodGroup.REFINED_GRAINS_PASTA
            blob.contains("vegetable-juice") || blob.contains("gemüsesaft") || blob.contains("gemuesesaft") || blob.contains("broth") || blob.contains("brühe") ->
                GenericFoodGroup.VEGETABLE_JUICE
            blob.contains("schorle") || blob.contains("spritzer") || blob.contains("nectar") || blob.contains("nektar") ->
                GenericFoodGroup.FRUIT_SPRITZER
            blob.contains("vegetable") || blob.contains("gemüse") || blob.contains("gemuese") || blob.contains("soup") ->
                GenericFoodGroup.VEGETABLES
            blob.contains("fruit") || blob.contains("obst") || blob.contains("juice") || blob.contains("saft") || blob.contains("smoothie") ->
                GenericFoodGroup.FRUITS
            blob.contains("protein-bar") || blob.contains("proteinriegel") || blob.contains("eiweißriegel") || blob.contains("high-protein") ->
                GenericFoodGroup.PROTEIN_BAR_SNACK
            blob.contains("sauce") || blob.contains("soße") || blob.contains("sosse") || blob.contains("pesto") || blob.contains("spread") || blob.contains("aufstrich") || blob.contains("dip") || blob.contains("dressing") || blob.contains("condiment") ->
                GenericFoodGroup.SAUCES_SPREADS_DIPS
            blob.contains("pizza") || blob.contains("meals") || blob.contains("prepared") || blob.contains("fertiggericht") || blob.contains("sandwich") || blob.contains("wrap") || blob.contains("lasagn") || blob.contains("maultasch") || blob.contains("spätzle") || blob.contains("knödel") || blob.contains("eintopf") ->
                GenericFoodGroup.COMPOSITE_MEAL
            blob.contains("crisps") || blob.contains("chips") || blob.contains("cracker") || blob.contains("pretzel") || blob.contains("brezel") || blob.contains("popcorn") || blob.contains("salty-snacks") || blob.contains("knabber") ->
                GenericFoodGroup.SAVORY_SNACKS
            blob.contains("ice-cream") || blob.contains("pudding") || blob.contains("dessert") || blob.contains("milchreis") || blob.contains("cake") || blob.contains("kuchen") || blob.contains("pastry") || blob.contains("gebäck") ->
                GenericFoodGroup.DESSERTS_ICE_CREAM
            blob.contains("dried-fruit") || blob.contains("trockenobst") || blob.contains("jam") || blob.contains("marmelade") || blob.contains("konfitüre") || blob.contains("honey") || blob.contains("honig") ->
                GenericFoodGroup.DRIED_FRUIT_JAM
            blob.contains("chocolate") || blob.contains("cocoa") || blob.contains("biscuit") || blob.contains("bakery") || blob.contains("keks") || blob.contains("riegel") ->
                GenericFoodGroup.COCOA_BAKERY
            else -> null
        }
    }

    private fun classifyByMacroSignature(
        macros: NutrientProfile,
        unit: String
    ): GenericFoodGroup? {
        if (macros.kcal <= 5.0) return null

        return when {
            // Pure oil / cooking fat
            macros.fatG >= 75.0 && macros.proteinG < 2.5 && macros.carbsG < 3.0 ->
                GenericFoodGroup.PLANT_OILS_FATS
            // Nuts & seeds archetype
            macros.fatG >= 35.0 && macros.proteinG >= 12.0 && macros.fiberG >= 4.0 ->
                GenericFoodGroup.NUTS_SEEDS
            // High-protein, low-carb animal/dairy solid (cheese vs meat by fat/sodium/protein)
            macros.proteinG >= 18.0 && macros.carbsG < 6.0 && macros.fiberG < 1.5 ->
                if (macros.fatG >= 22.0) GenericFoodGroup.CHEESE else GenericFoodGroup.MEAT_POULTRY
            // High-protein mixed bar / protein snack / protein pudding
            macros.proteinG >= 15.0 && macros.carbsG >= 6.0 ->
                GenericFoodGroup.PROTEIN_BAR_SNACK
            // High-fiber whole grain / cereal / muesli
            macros.carbsG >= 38.0 && macros.fiberG >= 5.0 && macros.proteinG >= 7.0 ->
                GenericFoodGroup.WHOLE_GRAINS_BREAD
            // Legume-like balanced protein + fiber
            macros.proteinG >= 6.0 && macros.carbsG >= 12.0 && macros.fiberG >= 4.5 && macros.fatG < 6.0 ->
                GenericFoodGroup.LEGUMES
            // Savory chips / crackers / crunchy snacks
            unit != "ml" && macros.carbsG >= 40.0 && macros.fatG >= 14.0 ->
                GenericFoodGroup.SAVORY_SNACKS
            // Liquid dairy / milk-like beverage
            unit == "ml" && macros.proteinG >= 2.5 && macros.carbsG in 2.5..8.0 && macros.fatG <= 5.0 ->
                GenericFoodGroup.DAIRY_YOGURT
            // Mixed prepared meal / pizza / wrap / hearty savory dish
            unit != "ml" && macros.kcal >= 90.0 && macros.proteinG >= 5.0 && macros.carbsG >= 8.0 && macros.fatG >= 2.0 ->
                GenericFoodGroup.COMPOSITE_MEAL
            // Dairy dessert / pudding / sweet bakery
            macros.kcal in 70.0..230.0 && macros.proteinG >= 2.0 && macros.fatG >= 1.5 && macros.carbsG >= 8.0 ->
                GenericFoodGroup.DESSERTS_ICE_CREAM
            // Produce / fresh fruit-veg solid
            unit != "ml" && macros.kcal in 15.0..95.0 && macros.proteinG < 5.0 && macros.fatG < 3.0 && macros.fiberG >= 1.5 ->
                GenericFoodGroup.VEGETABLES
            // Refined grain / pasta / bread
            macros.carbsG >= 45.0 && macros.proteinG >= 6.0 && macros.fatG < 12.0 ->
                GenericFoodGroup.REFINED_GRAINS_PASTA
            // Savory sauce / spread / soup / vegetable condiment fallback
            unit != "ml" && macros.kcal in 35.0..380.0 && (macros.fatG >= 4.0 || (macros.carbsG >= 6.0 && macros.proteinG >= 1.0)) ->
                GenericFoodGroup.SAUCES_SPREADS_DIPS
            else -> null
        }
    }

    private fun containsWordOrPhrase(text: String, keyword: String): Boolean {
        if (keyword.isBlank()) return false
        val idx = text.indexOf(keyword)
        if (idx < 0) return false
        val beforeOk = idx == 0 || !text[idx - 1].isLetterOrDigit()
        val endIdx = idx + keyword.length
        val afterOk = endIdx == text.length || !text[endIdx].isLetterOrDigit()
        // Allow German compound words (e.g. "Bio-Haferflocken", "Naturjoghurt") when keyword >= 5 chars
        return (beforeOk && afterOk) || keyword.length >= 5
    }
}
