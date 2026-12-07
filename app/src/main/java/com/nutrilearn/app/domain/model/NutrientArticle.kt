package com.nutrilearn.app.domain.model

data class NutrientArticle(
    val type: NutrientType,
    val tagline: String,
    val whatItDoes: String,
    val whyItMatters: String,
    val absorptionEnhancers: List<String>,
    val absorptionInhibitors: List<String>,
    val absorptionTip: String,
    val deficiencySigns: List<String>,
    val excessNote: String,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int,
    val quizExplanation: String
)

data class NutrientProgress(
    val type: NutrientType,
    val isMastered: Boolean = false,
    val lastReviewedAtMillis: Long? = null
)
