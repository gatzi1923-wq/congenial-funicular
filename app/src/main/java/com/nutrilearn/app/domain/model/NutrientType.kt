package com.nutrilearn.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class NutrientCategory(val label: String) {
    VITAMINS("Vitamins"),
    MINERALS_ELECTROLYTES("Minerals & Electrolytes"),
    TRACE_ELEMENTS("Trace Elements")
}

@Serializable
enum class NutrientUnit(val symbol: String) {
    MG("mg"),
    MCG("µg")
}

@Serializable
enum class NutrientType(
    val displayName: String,
    val shortCode: String,
    val category: NutrientCategory,
    val unit: NutrientUnit,
    val defaultMaleRda: Double,
    val defaultFemaleRda: Double,
    val upperLimit: Double?,
    val aliases: List<String>
) {
    // Vitamins (13)
    VITAMIN_A(
        displayName = "Vitamin A",
        shortCode = "Vit A",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 900.0,
        defaultFemaleRda = 700.0,
        upperLimit = 3000.0,
        aliases = listOf("vitamin_a_mcg", "vitamin_a_ug", "vit_a_mcg", "vitamin_a")
    ),
    VITAMIN_B1(
        displayName = "Vitamin B1 (Thiamine)",
        shortCode = "B1",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 1.2,
        defaultFemaleRda = 1.1,
        upperLimit = null,
        aliases = listOf("vitamin_b1_mg", "thiamine_mg", "b1_mg")
    ),
    VITAMIN_B2(
        displayName = "Vitamin B2 (Riboflavin)",
        shortCode = "B2",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 1.3,
        defaultFemaleRda = 1.1,
        upperLimit = null,
        aliases = listOf("vitamin_b2_mg", "riboflavin_mg", "b2_mg")
    ),
    VITAMIN_B3(
        displayName = "Vitamin B3 (Niacin)",
        shortCode = "B3",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 16.0,
        defaultFemaleRda = 14.0,
        upperLimit = 35.0,
        aliases = listOf("vitamin_b3_mg", "niacin_mg", "b3_mg")
    ),
    VITAMIN_B5(
        displayName = "Vitamin B5 (Pantothenic Acid)",
        shortCode = "B5",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 5.0,
        defaultFemaleRda = 5.0,
        upperLimit = null,
        aliases = listOf("vitamin_b5_mg", "pantothenic_acid_mg", "b5_mg")
    ),
    VITAMIN_B6(
        displayName = "Vitamin B6 (Pyridoxine)",
        shortCode = "B6",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 1.3,
        defaultFemaleRda = 1.3,
        upperLimit = 100.0,
        aliases = listOf("vitamin_b6_mg", "pyridoxine_mg", "b6_mg")
    ),
    VITAMIN_B7(
        displayName = "Vitamin B7 (Biotin)",
        shortCode = "B7",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 30.0,
        defaultFemaleRda = 30.0,
        upperLimit = null,
        aliases = listOf("vitamin_b7_mcg", "biotin_mcg", "b7_mcg")
    ),
    VITAMIN_B9(
        displayName = "Vitamin B9 (Folate)",
        shortCode = "B9",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 400.0,
        defaultFemaleRda = 400.0,
        upperLimit = 1000.0,
        aliases = listOf("vitamin_b9_mcg", "folate_mcg", "folic_acid_mcg", "b9_mcg")
    ),
    VITAMIN_B12(
        displayName = "Vitamin B12 (Cobalamin)",
        shortCode = "B12",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 2.4,
        defaultFemaleRda = 2.4,
        upperLimit = null,
        aliases = listOf("vitamin_b12_mcg", "vitamin_b12_ug", "cobalamin_mcg", "b12_mcg")
    ),
    VITAMIN_C(
        displayName = "Vitamin C",
        shortCode = "Vit C",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 90.0,
        defaultFemaleRda = 75.0,
        upperLimit = 2000.0,
        aliases = listOf("vitamin_c_mg", "ascorbic_acid_mg", "vit_c_mg")
    ),
    VITAMIN_D(
        displayName = "Vitamin D",
        shortCode = "Vit D",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 15.0,
        defaultFemaleRda = 15.0,
        upperLimit = 100.0,
        aliases = listOf("vitamin_d_mcg", "vitamin_d_ug", "vit_d_mcg")
    ),
    VITAMIN_E(
        displayName = "Vitamin E",
        shortCode = "Vit E",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 15.0,
        defaultFemaleRda = 15.0,
        upperLimit = 1000.0,
        aliases = listOf("vitamin_e_mg", "vit_e_mg", "tocopherol_mg")
    ),
    VITAMIN_K(
        displayName = "Vitamin K",
        shortCode = "Vit K",
        category = NutrientCategory.VITAMINS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 120.0,
        defaultFemaleRda = 90.0,
        upperLimit = null,
        aliases = listOf(
            "vitamin_k_mcg", "vitamin_k_ug", "vit_k_mcg",
            "vitamin_k1_mcg", "vitamin_k1_ug", "vit_k1_mcg",
            "vitamin_k2_mcg", "vitamin_k2_ug", "vit_k2_mcg",
            "phylloquinone_mcg", "phylloquinone",
            "menaquinone_mcg", "menaquinone",
            "menaquinone_4_mcg", "menaquinone_4",
            "menaquinone_7_mcg", "menaquinone_7",
            "mk4_mcg", "mk7_mcg", "mk_4_mcg", "mk_7_mcg",
            "mk4", "mk7", "mk_4", "mk_7",
            "vitamin_k1", "vitamin_k2", "vitamin_k"
        )
    ),

    // Minerals & Electrolytes (5)
    CALCIUM(
        displayName = "Calcium",
        shortCode = "Ca",
        category = NutrientCategory.MINERALS_ELECTROLYTES,
        unit = NutrientUnit.MG,
        defaultMaleRda = 1000.0,
        defaultFemaleRda = 1000.0,
        upperLimit = 2500.0,
        aliases = listOf("calcium_mg", "ca_mg")
    ),
    PHOSPHORUS(
        displayName = "Phosphorus",
        shortCode = "P",
        category = NutrientCategory.MINERALS_ELECTROLYTES,
        unit = NutrientUnit.MG,
        defaultMaleRda = 700.0,
        defaultFemaleRda = 700.0,
        upperLimit = 4000.0,
        aliases = listOf("phosphorus_mg", "p_mg")
    ),
    POTASSIUM(
        displayName = "Potassium",
        shortCode = "K",
        category = NutrientCategory.MINERALS_ELECTROLYTES,
        unit = NutrientUnit.MG,
        defaultMaleRda = 3400.0,
        defaultFemaleRda = 2600.0,
        upperLimit = null,
        aliases = listOf("potassium_mg", "k_mg")
    ),
    SODIUM(
        displayName = "Sodium",
        shortCode = "Na",
        category = NutrientCategory.MINERALS_ELECTROLYTES,
        unit = NutrientUnit.MG,
        defaultMaleRda = 1500.0,
        defaultFemaleRda = 1500.0,
        upperLimit = 2300.0,
        aliases = listOf("sodium_mg", "na_mg")
    ),
    MAGNESIUM(
        displayName = "Magnesium",
        shortCode = "Mg",
        category = NutrientCategory.MINERALS_ELECTROLYTES,
        unit = NutrientUnit.MG,
        defaultMaleRda = 420.0,
        defaultFemaleRda = 320.0,
        upperLimit = null,
        aliases = listOf("magnesium_mg", "mg_mg")
    ),

    // Trace Elements (6)
    IRON(
        displayName = "Iron",
        shortCode = "Fe",
        category = NutrientCategory.TRACE_ELEMENTS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 8.0,
        defaultFemaleRda = 18.0,
        upperLimit = 45.0,
        aliases = listOf("iron_mg", "fe_mg")
    ),
    ZINC(
        displayName = "Zinc",
        shortCode = "Zn",
        category = NutrientCategory.TRACE_ELEMENTS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 11.0,
        defaultFemaleRda = 8.0,
        upperLimit = 40.0,
        aliases = listOf("zinc_mg", "zn_mg")
    ),
    IODINE(
        displayName = "Iodine",
        shortCode = "I",
        category = NutrientCategory.TRACE_ELEMENTS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 150.0,
        defaultFemaleRda = 150.0,
        upperLimit = 1100.0,
        aliases = listOf("iodine_mcg", "iodine_ug", "i_mcg")
    ),
    SELENIUM(
        displayName = "Selenium",
        shortCode = "Se",
        category = NutrientCategory.TRACE_ELEMENTS,
        unit = NutrientUnit.MCG,
        defaultMaleRda = 55.0,
        defaultFemaleRda = 55.0,
        upperLimit = 400.0,
        aliases = listOf("selenium_mcg", "selenium_ug", "se_mcg")
    ),
    COPPER(
        displayName = "Copper",
        shortCode = "Cu",
        category = NutrientCategory.TRACE_ELEMENTS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 0.9,
        defaultFemaleRda = 0.9,
        upperLimit = 10.0,
        aliases = listOf("copper_mg", "cu_mg")
    ),
    MANGANESE(
        displayName = "Manganese",
        shortCode = "Mn",
        category = NutrientCategory.TRACE_ELEMENTS,
        unit = NutrientUnit.MG,
        defaultMaleRda = 2.3,
        defaultFemaleRda = 1.8,
        upperLimit = 11.0,
        aliases = listOf("manganese_mg", "mn_mg")
    );

    companion object {
        fun fromAlias(rawKey: String): NutrientType? {
            val normalized = rawKey.trim().lowercase().replace("-", "_").replace(" ", "_")
            return entries.firstOrNull { type ->
                type.name.lowercase() == normalized || type.aliases.any { it == normalized }
            }
        }

        fun byCategory(category: NutrientCategory): List<NutrientType> =
            entries.filter { it.category == category }
    }
}
