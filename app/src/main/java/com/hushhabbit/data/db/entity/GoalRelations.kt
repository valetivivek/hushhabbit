package com.hushhabbit.data.db.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ScheduleWithTimes(
    @Embedded val schedule: GoalScheduleEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "scheduleId"
    )
    val times: List<GoalScheduleTimeEntity>
)

data class GoalWithRelations(
    @Embedded val goal: GoalEntity,

    @Relation(
        entity = GoalScheduleEntity::class,
        parentColumn = "id",
        entityColumn = "goalId"
    )
    val schedule: ScheduleWithTimes?,

    @Relation(
        parentColumn = "id",
        entityColumn = "goalId"
    )
    val statuses: List<GoalDayStatusEntity>
)
