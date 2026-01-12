package com.hushhabbit.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.data.repo.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class StatsState(
    val totalGoals: Int = 0,
    val completedToday: Int = 0,
    val currentStreak: Int = 0,
    val monthlyStats: List<MonthStat> = emptyList(),
    val weeklyCompletion: List<Float> = List(7) { 0f }
)

data class MonthStat(
    val month: YearMonth,
    val completionRate: Float,
    val totalCompleted: Int,
    val totalScheduled: Int
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    val state: StateFlow<StatsState> = repository.observeActiveGoalsWithRelations()
        .map { goals ->
            val today = LocalDate.now()
            val currentMonth = YearMonth.now()
            
            var totalCompleted = 0
            var totalScheduled = 0
            var completedToday = 0
            
            goals.forEach { goalRel ->
                goalRel.statuses.forEach { status ->
                    val date = LocalDate.ofEpochDay(status.dateEpochDay)
                    if (date.year == today.year && date.month == today.month) {
                        totalScheduled++
                        if (status.status == 1) totalCompleted++
                    }
                    if (date == today && status.status == 1) {
                        completedToday++
                    }
                }
            }
            
            val completionRate = if (totalScheduled > 0) {
                totalCompleted.toFloat() / totalScheduled
            } else 0f
            
            val monthStat = MonthStat(
                month = currentMonth,
                completionRate = completionRate,
                totalCompleted = totalCompleted,
                totalScheduled = totalScheduled
            )
            
            StatsState(
                totalGoals = goals.size,
                completedToday = completedToday,
                currentStreak = calculateOverallStreak(goals),
                monthlyStats = listOf(monthStat)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsState()
        )
    
    private fun calculateOverallStreak(goals: List<com.hushhabbit.data.db.entity.GoalWithRelations>): Int {
        if (goals.isEmpty()) return 0
        
        val today = LocalDate.now()
        var streak = 0
        var checkDate = today
        
        for (i in 0..30) {
            val allCompletedForDay = goals.all { goal ->
                val status = goal.statuses.find { 
                    it.dateEpochDay == checkDate.toEpochDay() 
                }
                status?.status == 1
            }
            
            if (allCompletedForDay && goals.isNotEmpty()) {
                streak++
                checkDate = checkDate.minusDays(1)
            } else if (checkDate != today) {
                break
            } else {
                checkDate = checkDate.minusDays(1)
            }
        }
        
        return streak
    }
}
