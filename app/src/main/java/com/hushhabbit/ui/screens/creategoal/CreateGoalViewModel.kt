package com.hushhabbit.ui.screens.creategoal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hushhabbit.core.presentation.IconRegistry
import com.hushhabbit.core.presentation.UiDayOfWeek
import com.hushhabbit.core.presentation.UiTime
import com.hushhabbit.core.scheduling.AlarmScheduler
import com.hushhabbit.data.db.entity.GoalEntity
import com.hushhabbit.data.repo.GoalRepository
import com.hushhabbit.data.repo.ScheduleTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import javax.inject.Inject

data class CreateGoalState(
    val goalId: Long? = null,
    val name: String = "",
    val notes: String = "",
    val iconKey: String = IconRegistry.DEFAULT_ICON_KEY,
    val notificationsEnabled: Boolean = true,
    val daysOfWeek: List<UiDayOfWeek> = DayOfWeek.values().map { 
        UiDayOfWeek(it, isSelected = true) 
    },
    val times: List<UiTime> = listOf(UiTime(9, 0)),
    val isSaved: Boolean = false,
    val error: String? = null,
    val isEditMode: Boolean = false
)

@HiltViewModel
class CreateGoalViewModel @Inject constructor(
    private val repository: GoalRepository,
    private val alarmScheduler: AlarmScheduler,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(CreateGoalState())
    val state: StateFlow<CreateGoalState> = _state.asStateFlow()
    
    private val editGoalId: Long? = savedStateHandle.get<Long>("goalId")

    init {
        if (editGoalId != null && editGoalId > 0) {
            loadGoalForEdit(editGoalId)
        }
    }
    
    private fun loadGoalForEdit(goalId: Long) {
        viewModelScope.launch {
            val goalWithRelations = repository.observeGoalWithRelations(goalId).first()
            goalWithRelations?.let { gwr ->
                val goal = gwr.goal
                val schedule = gwr.schedule?.schedule
                val times = gwr.schedule?.times ?: emptyList()
                
                // Parse days from bitmask
                val mask = schedule?.daysOfWeekMask ?: 127
                val days = DayOfWeek.values().map { day ->
                    val bit = 1 shl (day.value - 1)
                    UiDayOfWeek(day, isSelected = (mask and bit) != 0)
                }
                
                // Parse times
                val uiTimes = if (times.isEmpty()) {
                    listOf(UiTime(9, 0))
                } else {
                    times.map { UiTime(it.hour, it.minute) }
                }
                
                _state.update {
                    it.copy(
                        goalId = goalId,
                        name = goal.name,
                        notes = goal.notes ?: "",
                        iconKey = goal.iconKey,
                        notificationsEnabled = goal.notificationsEnabled,
                        daysOfWeek = days,
                        times = uiTimes,
                        isEditMode = true
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _state.update { it.copy(name = name) }
    }

    fun onNotesChange(notes: String) {
        _state.update { it.copy(notes = notes) }
    }

    fun onIconChange(iconKey: String) {
        _state.update { it.copy(iconKey = iconKey) }
    }

    fun onNotificationsToggle(enabled: Boolean) {
        _state.update { it.copy(notificationsEnabled = enabled) }
    }

    fun onDayToggle(day: DayOfWeek) {
        _state.update { currentState ->
            val updatedDays = currentState.daysOfWeek.map {
                if (it.dayOfWeek == day) it.copy(isSelected = !it.isSelected) else it
            }
            currentState.copy(daysOfWeek = updatedDays)
        }
    }

    fun onTimeAdd(hour: Int, minute: Int) {
        _state.update { 
            if (it.times.size >= 5) it 
            else it.copy(times = it.times + UiTime(hour, minute)) 
        }
    }

    fun onTimeRemove(index: Int) {
        _state.update { 
            val newTimes = it.times.toMutableList().apply { removeAt(index) }
            it.copy(times = newTimes)
        }
    }

    fun onTimeUpdate(index: Int, hour: Int, minute: Int) {
        _state.update {
            val newTimes = it.times.toMutableList()
            if (index in newTimes.indices) {
                newTimes[index] = UiTime(hour, minute)
            }
            it.copy(times = newTimes)
        }
    }

    fun onSave() {
        val currentState = _state.value
        
        if (currentState.name.isBlank()) {
            _state.update { it.copy(error = "Name cannot be empty") }
            return
        }
        
        val selectedDays = currentState.daysOfWeek.filter { it.isSelected }
        if (selectedDays.isEmpty()) {
            _state.update { it.copy(error = "Select at least one day") }
            return
        }

        if (currentState.times.isEmpty()) {
            _state.update { it.copy(error = "Add at least one reminder time") }
            return
        }

        viewModelScope.launch {
            try {
                var mask = 0
                selectedDays.forEach {
                    mask = mask or (1 shl (it.dayOfWeek.value - 1))
                }

                val goal = GoalEntity(
                    id = currentState.goalId ?: 0L,
                    name = currentState.name,
                    notes = currentState.notes,
                    iconKey = currentState.iconKey,
                    notificationsEnabled = currentState.notificationsEnabled
                )

                val scheduleTimes = currentState.times.map { 
                    ScheduleTime(it.hour, it.minute)
                }

                val goalId = repository.upsertGoalWithSchedule(goal, mask, scheduleTimes)
                
                if (currentState.notificationsEnabled) {
                    val goalWithRelations = repository.observeGoalWithRelations(goalId).first()
                    goalWithRelations?.schedule?.let { schedule ->
                        schedule.times.forEach { timeEntity ->
                            alarmScheduler.schedule(
                                goalId,
                                schedule.schedule.id,
                                timeEntity,
                                mask
                            )
                        }
                    }
                }
                
                _state.update { it.copy(isSaved = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Unknown error") }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
