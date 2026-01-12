package com.hushhabbit.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goal_weekly_corrections",
    indices = [
        Index(value = ["goalId", "isoYear", "isoWeek"], unique = true)
    ]
)
data class GoalWeeklyCorrectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val goalId: Long,
    val isoYear: Int,
    val isoWeek: Int,

    /**
     * 0 or 1
     */
    val usedCount: Int,

    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
