package com.hushhabbit.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goal_day_status",
    indices = [
        Index(value = ["goalId", "dateEpochDay"], unique = true)
    ]
)
data class GoalDayStatusEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val goalId: Long,

    /**
     * LocalDate.toEpochDay()
     */
    val dateEpochDay: Long,

    /**
     * 0 = Pending
     * 1 = Completed
     * 2 = Skipped
     */
    val status: Int,

    /**
     * 0 = Notification
     * 1 = In-app
     * 2 = Auto rollover
     */
    val source: Int,

    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
