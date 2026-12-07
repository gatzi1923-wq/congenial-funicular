package com.nutrilearn.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nutrilearn.app.data.local.dao.DailyTargetDao
import com.nutrilearn.app.data.local.dao.FoodDao
import com.nutrilearn.app.data.local.dao.LearningProgressDao
import com.nutrilearn.app.data.local.dao.MealLogDao
import com.nutrilearn.app.data.local.dao.ScannedProductDao
import com.nutrilearn.app.data.local.entity.DailyTargetEntity
import com.nutrilearn.app.data.local.entity.FoodItemEntity
import com.nutrilearn.app.data.local.entity.MealLogEntity
import com.nutrilearn.app.data.local.entity.NutrientProgressEntity
import com.nutrilearn.app.data.local.entity.ScannedProductEntity

@Database(
    entities = [
        FoodItemEntity::class,
        MealLogEntity::class,
        ScannedProductEntity::class,
        DailyTargetEntity::class,
        NutrientProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NutriLearnDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun mealLogDao(): MealLogDao
    abstract fun scannedProductDao(): ScannedProductDao
    abstract fun dailyTargetDao(): DailyTargetDao
    abstract fun learningProgressDao(): LearningProgressDao

    companion object {
        fun build(context: Context): NutriLearnDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                NutriLearnDatabase::class.java,
                "nutrilearn.db"
            )
                .fallbackToDestructiveMigration()
                .build()
    }
}
