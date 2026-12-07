package com.nutrilearn.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nutrilearn.app.domain.model.DailyTargets

@Entity(tableName = "daily_targets")
data class DailyTargetEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val targets: DailyTargets,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
