package com.nutrilearn.app.data.remote.openfoodfacts

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class OpenFoodFactsResponseDto(
    val code: String? = null,
    val status: Int = 0,
    @SerialName("status_verbose") val statusVerbose: String? = null,
    val product: OpenFoodFactsProductDto? = null
)

@Serializable
data class OpenFoodFactsIngredientDto(
    val id: String? = null,
    val text: String? = null,
    @SerialName("percent_estimate") val percentEstimate: Double? = null
)

@Serializable
data class OpenFoodFactsProductDto(
    @SerialName("product_name") val productName: String? = null,
    @SerialName("product_name_de") val productNameDe: String? = null,
    @SerialName("product_name_en") val productNameEn: String? = null,
    @SerialName("generic_name") val genericName: String? = null,
    @SerialName("generic_name_de") val genericNameDe: String? = null,
    @SerialName("generic_name_en") val genericNameEn: String? = null,
    val brands: String? = null,
    @SerialName("serving_size") val servingSize: String? = null,
    @SerialName("serving_quantity") val servingQuantity: Double? = null,
    @SerialName("nutrition_data_per") val nutritionDataPer: String? = null,
    @SerialName("categories_tags") val categoriesTags: List<String> = emptyList(),
    @SerialName("food_groups_tags") val foodGroupsTags: List<String> = emptyList(),
    @SerialName("pnns_groups_1") val pnnsGroups1: String? = null,
    @SerialName("pnns_groups_2") val pnnsGroups2: String? = null,
    @SerialName("ingredients_tags") val ingredientsTags: List<String> = emptyList(),
    val ingredients: List<OpenFoodFactsIngredientDto> = emptyList(),
    val nutriments: JsonObject? = null
)
