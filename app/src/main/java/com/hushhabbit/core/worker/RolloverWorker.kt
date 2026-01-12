package com.hushhabbit.core.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.data.repo.GoalRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalDate

@HiltWorker
class RolloverWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: GoalRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        
        return try {
            val goals = repository.observeActiveGoalsWithRelations().first()
            goals.forEach { goalRel ->
                val goalId = goalRel.goal.id
                val yesterdayStatus = goalRel.statuses.find { 
                    it.dateEpochDay == yesterday.toEpochDay() 
                }
                
                if (yesterdayStatus == null) {
                    val mask = goalRel.schedule?.schedule?.daysOfWeekMask ?: 0
                    val dayBit = 1 shl (yesterday.dayOfWeek.value - 1)
                    
                    if ((mask and dayBit) != 0) {
                        repository.setDayStatus(goalId, yesterday, DayStatus.SKIPPED)
                    } else {
                        repository.setDayStatus(goalId, yesterday, DayStatus.NEUTRAL)
                    }
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
