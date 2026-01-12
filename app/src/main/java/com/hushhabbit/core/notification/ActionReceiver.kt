package com.hushhabbit.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.hushhabbit.core.haptics.SystemHaptics
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.data.repo.GoalRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class ActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: GoalRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val ACTION_DONE = "com.hushhabbit.ACTION_DONE"
        const val ACTION_SKIP = "com.hushhabbit.ACTION_SKIP"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val goalId = intent.getLongExtra("goalId", -1L)
        if (goalId == -1L) return

        val action = intent.action
        val pendingResult = goAsync()
        
        // Haptic feedback for notification action
        val haptics = SystemHaptics(context)

        scope.launch {
            try {
                val today = LocalDate.now()
                when (action) {
                    ACTION_DONE -> {
                        // Double click haptic for satisfying completion
                        haptics.doubleClick()
                        repository.setDayStatus(goalId, today, DayStatus.COMPLETED)
                        NotificationManagerCompat.from(context).cancel(goalId.toInt())
                        Log.d("ActionReceiver", "Goal $goalId marked as done with haptic")
                    }
                    ACTION_SKIP -> {
                        // Light tick for skip
                        haptics.tick()
                        repository.setDayStatus(goalId, today, DayStatus.SKIPPED)
                        NotificationManagerCompat.from(context).cancel(goalId.toInt())
                        Log.d("ActionReceiver", "Goal $goalId marked as skipped with haptic")
                    }
                }
            } catch (e: Exception) {
                Log.e("ActionReceiver", "Error: ${e.message}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
