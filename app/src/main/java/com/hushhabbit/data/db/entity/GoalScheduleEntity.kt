package com.hushhabbit.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goal_schedules",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["goalId"], unique = true)
    ]
)
data class GoalScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val goalId: Long,

    /**
     * Bitmask for days of week.
     * Bit 0 = Monday ... Bit 6 = Sunday
     */
    val daysOfWeekMask: Int
)
