package com.nutrilearn.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query(
        "SELECT * FROM foods ORDER BY CASE " +
            "WHEN source = 'CUSTOM' THEN 0 " +
            "WHEN source = 'OPEN_FOOD_FACTS' THEN 1 " +
            "ELSE 2 END, name ASC"
    )
    fun observeAll(): Flow<List<FoodItemEntity>>

    @Query(
        "SELECT * FROM foods " +
            "WHERE name LIKE '%' || :query || '%' " +
            "OR brand LIKE '%' || :query || '%' " +
            "OR category LIKE '%' || :query || '%' " +
            "ORDER BY name ASC"
    )
    fun search(query: String): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM foods")
    suspend fun getAllSnapshot(): List<FoodItemEntity>

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FoodItemEntity?

    @Query("SELECT * FROM foods WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): FoodItemEntity?

    @Query("SELECT COUNT(*) FROM foods")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FoodItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<FoodItemEntity>)
}
