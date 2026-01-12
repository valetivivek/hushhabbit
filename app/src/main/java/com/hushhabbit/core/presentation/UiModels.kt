package com.hushhabbit.core.presentation

import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

data class UiDayOfWeek(
    val dayOfWeek: DayOfWeek,
    val isSelected: Boolean = false
) {
    val displayName: String
        get() = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
}

data class UiTime(
    val hour: Int,
    val minute: Int
) {
    override fun toString(): String {
        return String.format("%02d:%02d", hour, minute)
    }
}

enum class DayStatus { PENDING, COMPLETED, SKIPPED, NEUTRAL }

data class GoalUiModel(
    val id: Long,
    val name: String,
    val iconKey: String,
    val status: DayStatus,
    val streak: Int,
    val nextNotificationTime: String?,
    val notificationsEnabled: Boolean
)
