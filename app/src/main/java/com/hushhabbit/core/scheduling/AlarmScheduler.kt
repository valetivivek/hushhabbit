package com.hushhabbit.core.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.hushhabbit.core.notification.ReminderReceiver
import com.hushhabbit.data.db.entity.GoalScheduleTimeEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(goalId: Long, scheduleId: Long, timeEntity: GoalScheduleTimeEntity, daysMask: Int) {
        val nextTime = calculateNextOccurrence(timeEntity.hour, timeEntity.minute, daysMask) ?: run {
            Log.w("AlarmScheduler", "No valid next occurrence for goal $goalId")
            return
        }
        
        Log.d("AlarmScheduler", "Scheduling alarm for goal $goalId at $nextTime")
         
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("goalId", goalId)
            putExtra("scheduleId", scheduleId)
            putExtra("timeId", timeEntity.id)
            putExtra("hour", timeEntity.hour)
            putExtra("minute", timeEntity.minute)
            putExtra("daysMask", daysMask)
        }
         
        val requestCode = timeEntity.id.toInt()
         
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val triggerTime = toEpochMillis(nextTime)
        
        try {
            // Check if we can schedule exact alarms on Android 12+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                    Log.d("AlarmScheduler", "Scheduled exact alarm for goal $goalId")
                } else {
                    // Fall back to inexact alarm
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                    Log.w("AlarmScheduler", "Using inexact alarm for goal $goalId (no exact alarm permission)")
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
                Log.d("AlarmScheduler", "Scheduled exact alarm for goal $goalId")
            }
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "SecurityException scheduling alarm: ${e.message}")
            // Try inexact alarm as fallback
            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
                Log.w("AlarmScheduler", "Fell back to inexact alarm for goal $goalId")
            } catch (e2: Exception) {
                Log.e("AlarmScheduler", "Failed to schedule any alarm: ${e2.message}")
            }
        }
    }

    fun cancel(timeEntity: GoalScheduleTimeEntity) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            timeEntity.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun calculateNextOccurrence(hour: Int, minute: Int, daysMask: Int): LocalDateTime? {
        val now = LocalDateTime.now()
        var candidate = now.with(LocalTime.of(hour, minute))
        if (candidate.isBefore(now) || candidate == now) {
            candidate = candidate.plusDays(1)
        }
        
        for (i in 0..7) {
            val dayBit = 1 shl (candidate.dayOfWeek.value - 1)
            if ((daysMask and dayBit) != 0) {
                return candidate
            }
            candidate = candidate.plusDays(1)
        }
        return null
    }

    private fun toEpochMillis(time: LocalDateTime): Long {
        return java.time.ZoneId.systemDefault().let { zone ->
            time.atZone(zone).toInstant().toEpochMilli()
        }
    }
}
