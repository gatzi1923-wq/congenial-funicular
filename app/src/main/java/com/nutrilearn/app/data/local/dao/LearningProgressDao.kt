package com.nutrilearn.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nutrilearn.app.data.local.entity.NutrientProgressEntity
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningProgressDao {
    @Query("SELECT * FROM nutrient_progress")
    fun observeAll(): Flow<List<NutrientProgressEntity>>

    @Query("SELECT * FROM nutrient_progress")
    suspend fun getAllSnapshot(): List<NutrientProgressEntity>

    @Query("SELECT * FROM nutrient_progress WHERE nutrientType = :type LIMIT 1")
    suspend fun get(type: NutrientType): NutrientProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: NutrientProgressEntity)
}
