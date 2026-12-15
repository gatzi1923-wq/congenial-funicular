package com.nutrilearn.app.domain.model

data class NutrientContributor(
    val foodName: String,
    val totalGramsOrMl: Double,
    val unit: String,
    val logCount: Int,
    val amount: Double,
    val shareOfIntakePercent: Float,
    val percentOfRda: Float
)

data class NutrientContributorSlice(
    val foodName: String?,
    val amount: Double,
    val sharePercent: Float,
    val percentOfRda: Float,
    val isOther: Boolean = false,
    val otherCount: Int = 0,
    val colorIndex: Int
)
