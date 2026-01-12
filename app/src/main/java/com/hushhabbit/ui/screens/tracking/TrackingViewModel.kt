package com.hushhabbit.ui.screens.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.core.presentation.GoalUiModel
import com.hushhabbit.data.db.entity.GoalWithRelations
import com.hushhabbit.data.repo.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

@HiltViewModel
class TrackingViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    val goals: StateFlow<List<GoalUiModel>> =
        repository.observeActiveGoalsWithRelations()
            .map { list ->
                list.map { it.toUiModel() }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun onToggleGoal(goalId: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(goalId, enabled)
        }
    }
    
    fun onMarkComplete(goalId: Long) {
        viewModelScope.launch {
            repository.setDayStatus(goalId, LocalDate.now(), DayStatus.COMPLETED)
        }
    }
    
    fun onMarkSkip(goalId: Long) {
        viewModelScope.launch {
            repository.setDayStatus(goalId, LocalDate.now(), DayStatus.SKIPPED)
        }
    }

    private fun GoalWithRelations.toUiModel(): GoalUiModel {
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        
        val todayStatusEntity = statuses.find { it.dateEpochDay == todayEpoch }
        val status = when (todayStatusEntity?.status) {
            1 -> DayStatus.COMPLETED
            2 -> DayStatus.SKIPPED
            else -> {
                val mask = schedule?.schedule?.daysOfWeekMask ?: 0
                val dayBit = 1 shl (today.dayOfWeek.value - 1)
                if ((mask and dayBit) != 0) {
                    DayStatus.PENDING
                } else {
                    DayStatus.NEUTRAL
                }
            }
        }

        // Calculate streak - skips break the streak
        val streak = calculateStreak()

        val nextNotif = if (goal.notificationsEnabled) {
            "Active"
        } else {
            "Off"
        }

        return GoalUiModel(
            id = goal.id,
            name = goal.name,
            iconKey = goal.iconKey,
            status = status,
            streak = streak,
            nextNotificationTime = nextNotif,
            notificationsEnabled = goal.notificationsEnabled
        )
    }
    
    // Streak calculation - skips break the streak
    private fun GoalWithRelations.calculateStreak(): Int {
        val today = LocalDate.now()
        val sortedStatuses = statuses.sortedByDescending { it.dateEpochDay }
        
        var streak = 0
        var currentDate = today
        
        // Check if today is completed
        val todayStatus = sortedStatuses.find { it.dateEpochDay == today.toEpochDay() }
        if (todayStatus?.status == 1) {
            streak++
        }
        
        // Go backwards
        currentDate = today.minusDays(1)
        while (true) {
            val statusEntity = sortedStatuses.find { it.dateEpochDay == currentDate.toEpochDay() }
            val dayMask = schedule?.schedule?.daysOfWeekMask ?: 0
            val dayBit = 1 shl (currentDate.dayOfWeek.value - 1)
            val isScheduledDay = (dayMask and dayBit) != 0
            
            when {
                statusEntity?.status == 1 -> {
                    // Completed - add to streak
                    streak++
                    currentDate = currentDate.minusDays(1)
                }
                !isScheduledDay -> {
                    // Not a scheduled day - skip without penalty
                    currentDate = currentDate.minusDays(1)
                }
                else -> {
                    // Skipped or missed on scheduled day - streak broken
                    break
                }
            }
            
            // Safety: don't go back more than 365 days
            if (today.toEpochDay() - currentDate.toEpochDay() > 365) break
        }
        
        return streak
    }
}
