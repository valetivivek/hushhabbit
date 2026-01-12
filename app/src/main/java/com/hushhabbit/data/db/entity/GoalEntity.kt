package com.hushhabbit.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goals",
    indices = [Index(value = ["name"]), Index(value = ["categoryId"])],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val notes: String? = null,
    val iconKey: String,
    val categoryId: Long? = null,
    val notificationsEnabled: Boolean = true,
    val stopRemindersAfterDone: Boolean = true,
    val stopRemindersAfterSkipped: Boolean = false,
    val allowWeeklyCorrection: Boolean = true,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
