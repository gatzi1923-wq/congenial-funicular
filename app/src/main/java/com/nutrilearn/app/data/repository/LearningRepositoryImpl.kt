package com.nutrilearn.app.data.repository

import com.nutrilearn.app.data.local.dao.LearningProgressDao
import com.nutrilearn.app.data.local.entity.NutrientProgressEntity
import com.nutrilearn.app.data.local.seed.NutrientEncyclopediaData
import com.nutrilearn.app.domain.model.NutrientArticle
import com.nutrilearn.app.domain.model.NutrientProgress
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.repository.LearningRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LearningRepositoryImpl(
    private val progressDao: LearningProgressDao,
    private val onProgressChanged: suspend () -> Unit = {}
) : LearningRepository {

    override fun getAllArticles(): List<NutrientArticle> = NutrientEncyclopediaData.articles

    override fun getArticle(type: NutrientType): NutrientArticle = NutrientEncyclopediaData.get(type)

    override fun observeProgress(): Flow<Map<NutrientType, NutrientProgress>> =
        progressDao.observeAll().map { entities ->
            entities.associate { it.nutrientType to it.toDomain() }
        }

    override suspend fun markReviewed(type: NutrientType) {
        val existing = progressDao.get(type)
        progressDao.upsert(
            NutrientProgressEntity(
                nutrientType = type,
                isMastered = existing?.isMastered ?: false,
                lastReviewedAtMillis = System.currentTimeMillis()
            )
        )
        onProgressChanged()
    }

    override suspend fun markMastered(type: NutrientType, mastered: Boolean) {
        progressDao.upsert(
            NutrientProgressEntity(
                nutrientType = type,
                isMastered = mastered,
                lastReviewedAtMillis = System.currentTimeMillis()
            )
        )
        onProgressChanged()
    }
}
