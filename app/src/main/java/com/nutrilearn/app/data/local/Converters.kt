package com.nutrilearn.app.data.local

import androidx.room.TypeConverter
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.FoodSource
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.model.NutrientProfile
import com.nutrilearn.app.domain.model.NutrientType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    @TypeConverter
    fun fromNutrientProfile(profile: NutrientProfile): String = json.encodeToString(profile)

    @TypeConverter
    fun toNutrientProfile(raw: String): NutrientProfile =
        runCatching { json.decodeFromString<NutrientProfile>(raw) }.getOrDefault(NutrientProfile.EMPTY)

    @TypeConverter
    fun fromDailyTargets(targets: DailyTargets): String = json.encodeToString(targets)

    @TypeConverter
    fun toDailyTargets(raw: String): DailyTargets =
        runCatching { json.decodeFromString<DailyTargets>(raw) }.getOrDefault(DailyTargets())

    @TypeConverter
    fun fromFoodSource(source: FoodSource): String = source.name

    @TypeConverter
    fun toFoodSource(raw: String): FoodSource =
        runCatching { FoodSource.valueOf(raw) }.getOrDefault(FoodSource.SEEDED)

    @TypeConverter
    fun fromMealSlot(slot: MealSlot): String = slot.name

    @TypeConverter
    fun toMealSlot(raw: String): MealSlot =
        runCatching { MealSlot.valueOf(raw) }.getOrDefault(MealSlot.LUNCH)

    @TypeConverter
    fun fromNutrientType(type: NutrientType): String = type.name

    @TypeConverter
    fun toNutrientType(raw: String): NutrientType =
        runCatching { NutrientType.valueOf(raw) }.getOrDefault(NutrientType.VITAMIN_C)
}
