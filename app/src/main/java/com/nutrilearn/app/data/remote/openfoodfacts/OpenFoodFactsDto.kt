package com.nutrilearn.app.data.remote.openfoodfacts

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenFoodFactsResponseDto(
    val code: String? = null,
    val status: Int = 0,
    @SerialName("status_verbose") val statusVerbose: String? = null,
    val product: OpenFoodFactsProductDto? = null
)

@Serializable
data class OpenFoodFactsProductDto(
    @SerialName("product_name") val productName: String? = null,
    @SerialName("product_name_en") val productNameEn: String? = null,
    val brands: String? = null,
    @SerialName("serving_size") val servingSize: String? = null,
    @SerialName("serving_quantity") val servingQuantity: Double? = null,
    @SerialName("nutrition_data_per") val nutritionDataPer: String? = null,
    val nutriments: OpenFoodFactsNutrimentsDto? = null
)

@Serializable
data class OpenFoodFactsNutrimentsDto(
    @SerialName("energy-kcal_100g") val energyKcal100g: Double? = null,
    @SerialName("energy-kj_100g") val energyKj100g: Double? = null,
    @SerialName("proteins_100g") val proteins100g: Double? = null,
    @SerialName("carbohydrates_100g") val carbohydrates100g: Double? = null,
    @SerialName("fat_100g") val fat100g: Double? = null,
    @SerialName("fiber_100g") val fiber100g: Double? = null,

    // OpenFoodFacts stores *_100g nutrient masses in grams (g) per 100g/100ml.
    @SerialName("sodium_100g") val sodium100g: Double? = null,
    @SerialName("salt_100g") val salt100g: Double? = null,
    @SerialName("potassium_100g") val potassium100g: Double? = null,
    @SerialName("calcium_100g") val calcium100g: Double? = null,
    @SerialName("phosphorus_100g") val phosphorus100g: Double? = null,
    @SerialName("magnesium_100g") val magnesium100g: Double? = null,
    @SerialName("iron_100g") val iron100g: Double? = null,
    @SerialName("zinc_100g") val zinc100g: Double? = null,
    @SerialName("iodine_100g") val iodine100g: Double? = null,
    @SerialName("selenium_100g") val selenium100g: Double? = null,
    @SerialName("copper_100g") val copper100g: Double? = null,
    @SerialName("manganese_100g") val manganese100g: Double? = null,

    @SerialName("vitamin-a_100g") val vitaminA100g: Double? = null,
    @SerialName("vitamin-b1_100g") val vitaminB1100g: Double? = null,
    @SerialName("vitamin-b2_100g") val vitaminB2100g: Double? = null,
    @SerialName("vitamin-pp_100g") val vitaminB3100g: Double? = null,
    @SerialName("pantothenic-acid_100g") val vitaminB5100g: Double? = null,
    @SerialName("vitamin-b6_100g") val vitaminB6100g: Double? = null,
    @SerialName("biotin_100g") val vitaminB7100g: Double? = null,
    @SerialName("vitamin-b9_100g") val vitaminB9100g: Double? = null,
    @SerialName("vitamin-b12_100g") val vitaminB12100g: Double? = null,
    @SerialName("vitamin-c_100g") val vitaminC100g: Double? = null,
    @SerialName("vitamin-d_100g") val vitaminD100g: Double? = null,
    @SerialName("vitamin-e_100g") val vitaminE100g: Double? = null,
    @SerialName("vitamin-k_100g") val vitaminK100g: Double? = null
)
