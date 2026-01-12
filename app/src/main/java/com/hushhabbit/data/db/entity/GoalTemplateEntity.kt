package com.hushhabbit.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goal_templates")
data class GoalTemplateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val iconKey: String,
    val categoryId: Long? = null,
    val daysOfWeekMask: Int = 127,
    val defaultHour: Int = 9,
    val defaultMinute: Int = 0
)
