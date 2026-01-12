package com.hushhabbit.core.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hushhabbit.data.repo.GoalRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootRescheduleReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: GoalRepository

    @Inject
    lateinit var scheduler: AlarmScheduler

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val pendingResult = goAsync()
            scope.launch {
                try {
                    val goals = repository.observeActiveGoalsWithRelations().first()
                    goals.forEach { goalRel ->
                        if (goalRel.goal.notificationsEnabled) {
                            val schedule = goalRel.schedule
                            if (schedule != null) {
                                schedule.times.forEach { time ->
                                    scheduler.schedule(
                                        goalRel.goal.id,
                                        schedule.schedule.id,
                                        time,
                                        schedule.schedule.daysOfWeekMask
                                    )
                                }
                            }
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
