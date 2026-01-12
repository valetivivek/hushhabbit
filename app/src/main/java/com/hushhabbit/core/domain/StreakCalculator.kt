package com.hushhabbit.core.domain

import com.hushhabbit.core.presentation.DayStatus
import java.time.LocalDate

/**
 * UI-ready result containing streak and consistency metrics
 */
data class StreakResult(
    val currentStreak: Int,
    val consistencyScore: Int,  // 0-100 (percentage of last 7 days)
    val longestStreak: Int,
    val pendingToday: Boolean,
    val completedToday: Boolean,
    val scheduledToday: Boolean
)

/**
 * Goal state for UI display with priority ordering
 */
enum class GoalDisplayState {
    PENDING_TODAY,      // Scheduled + not done → highest priority
    COMPLETED_TODAY,    // Done today → medium priority  
    NOT_SCHEDULED       // Not scheduled today → lowest priority
}

/**
 * Domain calculator for streak logic with grace mechanisms
 */
class StreakCalculator {
    
    /**
     * Calculate streak result for a goal
     * 
     * @param dayStatuses Map of date to status (last 30+ days)
     * @param scheduledDays Set of day-of-week indices (1=Monday, 7=Sunday)
     * @param longestStreakStored Previously stored longest streak
     */
    fun calculate(
        dayStatuses: Map<LocalDate, DayStatus>,
        scheduledDays: Set<Int>,
        longestStreakStored: Int = 0
    ): StreakResult {
        val today = LocalDate.now()
        val todayDayOfWeek = today.dayOfWeek.value
        
        val scheduledToday = scheduledDays.contains(todayDayOfWeek)
        val todayStatus = dayStatuses[today] ?: DayStatus.NEUTRAL
        val completedToday = todayStatus == DayStatus.COMPLETED
        val pendingToday = scheduledToday && todayStatus == DayStatus.NEUTRAL
        
        // Calculate current streak (consecutive completed days, skips don't break)
        val currentStreak = calculateCurrentStreak(dayStatuses, scheduledDays, today)
        
        // Calculate 7-day consistency score
        val consistencyScore = calculateConsistencyScore(dayStatuses, scheduledDays, today)
        
        // Track longest streak
        val longestStreak = maxOf(longestStreakStored, currentStreak)
        
        return StreakResult(
            currentStreak = currentStreak,
            consistencyScore = consistencyScore,
            longestStreak = longestStreak,
            pendingToday = pendingToday,
            completedToday = completedToday,
            scheduledToday = scheduledToday
        )
    }
    
    /**
     * Calculate current streak - consecutive completed scheduled days
     * Skipped days don't break the streak, only missed days do
     */
    private fun calculateCurrentStreak(
        dayStatuses: Map<LocalDate, DayStatus>,
        scheduledDays: Set<Int>,
        today: LocalDate
    ): Int {
        var streak = 0
        var date = today
        
        // Check up to 365 days back
        repeat(365) {
            val dayOfWeek = date.dayOfWeek.value
            val isScheduled = scheduledDays.contains(dayOfWeek)
            
            if (isScheduled) {
                val status = dayStatuses[date] ?: DayStatus.NEUTRAL
                when (status) {
                    DayStatus.COMPLETED -> streak++
                    DayStatus.SKIPPED, DayStatus.NEUTRAL, DayStatus.PENDING -> {
                        // Skipped or missed day breaks streak (only give grace for today)
                        if (date != today) {
                            return streak
                        }
                    }
                }
            }
            
            date = date.minusDays(1)
        }
        
        return streak
    }
    
    /**
     * Calculate consistency score for last 7 days
     * Returns percentage (0-100) of scheduled days that were completed
     */
    private fun calculateConsistencyScore(
        dayStatuses: Map<LocalDate, DayStatus>,
        scheduledDays: Set<Int>,
        today: LocalDate
    ): Int {
        var scheduledCount = 0
        var completedCount = 0
        
        // Look at last 7 days
        for (i in 0..6) {
            val date = today.minusDays(i.toLong())
            val dayOfWeek = date.dayOfWeek.value
            
            if (scheduledDays.contains(dayOfWeek)) {
                scheduledCount++
                val status = dayStatuses[date] ?: DayStatus.NEUTRAL
                if (status == DayStatus.COMPLETED) {
                    completedCount++
                }
            }
        }
        
        return if (scheduledCount > 0) {
            ((completedCount.toFloat() / scheduledCount) * 100).toInt()
        } else {
            100 // If nothing scheduled, 100% consistency
        }
    }
    
    /**
     * Determine display state for goal card sorting and styling
     */
    fun getDisplayState(
        dayStatuses: Map<LocalDate, DayStatus>,
        scheduledDays: Set<Int>
    ): GoalDisplayState {
        val today = LocalDate.now()
        val todayDayOfWeek = today.dayOfWeek.value
        val scheduledToday = scheduledDays.contains(todayDayOfWeek)
        
        if (!scheduledToday) {
            return GoalDisplayState.NOT_SCHEDULED
        }
        
        val todayStatus = dayStatuses[today] ?: DayStatus.NEUTRAL
        return when (todayStatus) {
            DayStatus.COMPLETED -> GoalDisplayState.COMPLETED_TODAY
            else -> GoalDisplayState.PENDING_TODAY
        }
    }
}
