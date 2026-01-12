package com.hushhabbit

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.hushhabbit.app.AppStartupSeeder
import com.hushhabbit.core.notification.NotificationChannels
import com.hushhabbit.core.worker.RolloverWorker
import com.hushhabbit.data.prefs.ThemePreferences
import com.hushhabbit.ui.navigation.RootScaffold
import com.hushhabbit.ui.theme.HushHabbitTheme
import com.hushhabbit.ui.theme.currentThemeState
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var seeder: AppStartupSeeder
    @Inject lateinit var themePrefs: ThemePreferences

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> 
        // Permission granted or denied - alarms will work based on result
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        seeder.seedIfNeeded()
        NotificationChannels.createChannels(this)
        
        // Request permissions
        requestNotificationPermission()
        checkExactAlarmPermission()
        
        // Schedule rollover worker
        val rolloverRequest = PeriodicWorkRequestBuilder<RolloverWorker>(
            1, TimeUnit.DAYS
        ).build()
        
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "rollover_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            rolloverRequest
        )

        setContent {
            HushHabbitTheme(themeFlow = currentThemeState) {
                RootScaffold()
            }
        }
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    
    private fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                // Open settings to allow exact alarms
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }
    }
}
