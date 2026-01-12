package com.hushhabbit.core.notification

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hushhabbit.core.scheduling.AlarmScheduler
import com.hushhabbit.data.repo.GoalRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: GoalRepository

    @Inject
    lateinit var scheduler: AlarmScheduler

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("ReminderReceiver", "onReceive triggered!")
        
        val goalId = intent.getLongExtra("goalId", -1L)
        val daysMask = intent.getIntExtra("daysMask", 0)
        
        Log.d("ReminderReceiver", "goalId=$goalId, daysMask=$daysMask")
        
        if (goalId == -1L) {
            Log.w("ReminderReceiver", "Invalid goalId, returning")
            return
        }

        val pendingResult = goAsync()
        scope.launch {
            try {
                val goal = repository.getGoal(goalId)
                Log.d("ReminderReceiver", "Fetched goal: ${goal?.name}")
                
                if (goal == null) {
                    Log.w("ReminderReceiver", "Goal not found for id $goalId")
                    return@launch
                }
                
                if (!goal.notificationsEnabled) {
                    Log.d("ReminderReceiver", "Notifications disabled for goal ${goal.name}")
                    return@launch
                }
                
                // Calculate days since last completion for escalation
                val goalWithRelations = repository.observeGoalWithRelations(goalId).first()
                val daysSinceLastCompletion = calculateDaysSinceLastCompletion(goalWithRelations?.statuses)
                
                showNotification(context, goal.id, goal.name, daysSinceLastCompletion)
                
                // Reschedule for next occurrence
                val timeId = intent.getLongExtra("timeId", -1L)
                
                if (timeId != -1L && daysMask != 0) {
                    goalWithRelations?.schedule?.let { schedule ->
                        val timeEntity = schedule.times.find { it.id == timeId }
                        if (timeEntity != null) {
                            scheduler.schedule(goalId, schedule.schedule.id, timeEntity, daysMask)
                            Log.d("ReminderReceiver", "Rescheduled alarm for goal ${goal.name}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("ReminderReceiver", "Error in onReceive: ${e.message}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
    
    private fun calculateDaysSinceLastCompletion(statuses: List<com.hushhabbit.data.db.entity.GoalDayStatusEntity>?): Int {
        if (statuses.isNullOrEmpty()) return 0
        
        val today = LocalDate.now().toEpochDay()
        val lastCompleted = statuses
            .filter { entity -> entity.status == 1 } // COMPLETED
            .maxOfOrNull { entity -> entity.dateEpochDay }
            ?: return 0
        
        return (today - lastCompleted).toInt()
    }

    private fun showNotification(context: Context, goalId: Long, title: String, daysSinceLastCompletion: Int) {
        Log.d("ReminderReceiver", "Showing notification for $title, days since completion: $daysSinceLastCompletion")
        
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w("ReminderReceiver", "POST_NOTIFICATIONS permission not granted!")
            return
        }

        // Done action
        val doneIntent = Intent(context, ActionReceiver::class.java).apply {
            action = ActionReceiver.ACTION_DONE
            putExtra("goalId", goalId)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            (goalId * 10 + 1).toInt(),
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Skip action
        val skipIntent = Intent(context, ActionReceiver::class.java).apply {
            action = ActionReceiver.ACTION_SKIP
            putExtra("goalId", goalId)
        }
        val skipPendingIntent = PendingIntent.getBroadcast(
            context,
            (goalId * 10 + 2).toInt(),
            skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Humane notification copy based on days since last completion
        val contentText = when {
            daysSinceLastCompletion >= 7 -> "Whenever you're ready. No pressure."
            daysSinceLastCompletion >= 4 -> "It's okay to restart. Just check in."
            daysSinceLastCompletion >= 2 -> "Small steps count. You've got this."
            else -> "Time to check in on your habit!"
        }

        // Build notification with Done and Skip actions
        val builder = NotificationCompat.Builder(context, NotificationChannels.REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addAction(0, "Done", donePendingIntent)
            .addAction(0, "Skip", skipPendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        NotificationManagerCompat.from(context).notify(goalId.toInt(), builder.build())
        Log.d("ReminderReceiver", "Notification posted successfully for $title")
    }
}
