package com.hushhabbit.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goal_schedule_times",
    foreignKeys = [
        ForeignKey(
            entity = GoalScheduleEntity::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["scheduleId"])
    ]
)
data class GoalScheduleTimeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val scheduleId: Long,

    val hour: Int,
    val minute: Int,

    /**
     * Order in which times are shown to the user.
     */
    val orderIndex: Int
)
