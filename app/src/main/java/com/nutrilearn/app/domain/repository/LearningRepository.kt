package com.nutrilearn.app.domain.repository

import com.nutrilearn.app.domain.model.NutrientArticle
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.coroutines.flow.Flow

interface LearningRepository {
    fun getAllArticles(): List<NutrientArticle>
    fun getArticle(type: NutrientType): NutrientArticle
    fun observeProgress(): Flow<Map<NutrientType, NutrientProgress>>
    suspend fun markReviewed(type: NutrientType)
    suspend fun markMastered(type: NutrientType, mastered: Boolean)
}
