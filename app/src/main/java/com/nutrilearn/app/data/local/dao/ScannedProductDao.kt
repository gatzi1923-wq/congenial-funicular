package com.nutrilearn.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nutrilearn.app.data.local.entity.ScannedProductEntity

@Dao
interface ScannedProductDao {
    @Query("SELECT * FROM scanned_products WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): ScannedProductEntity?

    @Query("SELECT * FROM scanned_products")
    suspend fun getAllSnapshot(): List<ScannedProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ScannedProductEntity)
}
