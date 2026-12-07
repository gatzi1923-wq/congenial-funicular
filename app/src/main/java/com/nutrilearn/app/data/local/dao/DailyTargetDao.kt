package com.nutrilearn.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nutrilearn.app.data.local.entity.DailyTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyTargetDao {
    @Query("SELECT * FROM daily_targets WHERE id = :id LIMIT 1")
    fun observe(id: Int = DailyTargetEntity.SINGLETON_ID): Flow<DailyTargetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyTargetEntity)
}
