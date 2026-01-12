package com.hushhabbit.ui.screens.goaldetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.core.presentation.GoalUiModel
import com.hushhabbit.data.db.entity.GoalWithRelations
import com.hushhabbit.data.prefs.StreakFreezeStatus
import com.hushhabbit.data.prefs.ThemePreferences
import com.hushhabbit.data.repo.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class GoalDetailState(
    val goal: GoalUiModel? = null,
    val history: Map<LocalDate, DayStatus> = emptyMap(),
    val streakFreezeStatus: StreakFreezeStatus = StreakFreezeStatus(false, false, null),
    val streakAtRisk: Boolean = false,
    val freezeUsedMessage: String? = null
)

@HiltViewModel
class GoalDetailViewModel @Inject constructor(
    private val repository: GoalRepository,
    private val themePrefs: ThemePreferences,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val goalId: Long = checkNotNull(savedStateHandle["goalId"])
    
    private val freezeUsedMessage = MutableStateFlow<String?>(null)

    val state: StateFlow<GoalDetailState> = combine(
        repository.observeGoalWithRelations(goalId),
        themePrefs.getStreakFreezeStatus(),
        freezeUsedMessage
    ) { relation, freezeStatus, message ->
        if (relation == null) {
            GoalDetailState()
        } else {
            val uiModel = relation.toUiModel()
            
            // Map history
            val historyMap = relation.statuses.associate { entity ->
                LocalDate.ofEpochDay(entity.dateEpochDay) to when (entity.status) {
                    1 -> DayStatus.COMPLETED
                    2 -> DayStatus.SKIPPED
                    else -> DayStatus.PENDING
                }
            }
            
            // Check if streak is at risk (skipped or missed today on a scheduled day)
            val today = LocalDate.now()
            val todayStatus = historyMap[today]
            val mask = relation.schedule?.schedule?.daysOfWeekMask ?: 0
            val dayBit = 1 shl (today.dayOfWeek.value - 1)
            val isScheduledToday = (mask and dayBit) != 0
            val streakAtRisk = isScheduledToday && todayStatus == DayStatus.SKIPPED
            
            GoalDetailState(
                goal = uiModel,
                history = historyMap,
                streakFreezeStatus = freezeStatus,
                streakAtRisk = streakAtRisk,
                freezeUsedMessage = message
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GoalDetailState()
    )

    fun onToggleNotification(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(goalId, enabled)
        }
    }
    
    fun useStreakFreeze() {
        viewModelScope.launch {
            val success = themePrefs.useStreakFreeze()
            if (success) {
                // Change today's status from SKIPPED to COMPLETED (freeze protects it)
                repository.setDayStatus(goalId, LocalDate.now(), DayStatus.COMPLETED)
                freezeUsedMessage.value = "Streak protected! ❄️"
            } else {
                freezeUsedMessage.value = "Freeze already used this month"
            }
            
            // Clear message after 3 seconds
            kotlinx.coroutines.delay(3000)
            freezeUsedMessage.value = null
        }
    }
    
    fun deleteGoal(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
            onComplete()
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

        val sortedStatuses = statuses.sortedByDescending { it.dateEpochDay }
        var streak = 0
        if (todayStatusEntity?.status == 1) {
            streak++
        }
        var currentCheck = today.minusDays(1)
        while (true) {
             val s = sortedStatuses.find { it.dateEpochDay == currentCheck.toEpochDay() }
             if (s?.status == 1) {
                 streak++
                 currentCheck = currentCheck.minusDays(1)
             } else {
                 break
             }
        }

        val nextNotif = if (goal.notificationsEnabled) "Active" else "Off"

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
}
