package com.nutrilearn.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nutrilearn.app.data.local.entity.MealLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealLogDao {
    @Query("SELECT * FROM meal_logs WHERE epochDay = :epochDay ORDER BY loggedAtMillis DESC")
    fun observeForDay(epochDay: Long): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE epochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY epochDay ASC, loggedAtMillis ASC")
    fun observeForDayRange(startEpochDay: Long, endEpochDay: Long): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs ORDER BY epochDay ASC, loggedAtMillis ASC")
    suspend fun getAllSnapshot(): List<MealLogEntity>

    @Query("SELECT * FROM meal_logs WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MealLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MealLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<MealLogEntity>)

    @Update
    suspend fun update(entity: MealLogEntity)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteById(id: Long)
}
