package com.hushhabbit.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hushhabbit.ui.theme.AppTheme
import com.hushhabbit.ui.theme.currentThemeState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class ThemePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val themeKey = stringPreferencesKey("app_theme")
    private val streakFreezeEnabledKey = booleanPreferencesKey("streak_freeze_enabled")
    private val streakFreezeLastUsedKey = longPreferencesKey("streak_freeze_last_used_epoch")
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        // Load saved theme on init and update global state
        scope.launch {
            context.dataStore.data.collect { prefs ->
                val themeName = prefs[themeKey] ?: AppTheme.ZEN.name
                val theme = try {
                    AppTheme.valueOf(themeName)
                } catch (e: Exception) {
                    AppTheme.ZEN
                }
                currentThemeState.value = theme
            }
        }
    }

    val currentTheme: Flow<AppTheme> = context.dataStore.data.map { prefs ->
        val themeName = prefs[themeKey] ?: AppTheme.ZEN.name
        try {
            AppTheme.valueOf(themeName)
        } catch (e: Exception) {
            AppTheme.ZEN
        }
    }

    suspend fun setTheme(theme: AppTheme) {
        currentThemeState.value = theme
        context.dataStore.edit { prefs ->
            prefs[themeKey] = theme.name
        }
    }
    
    // Streak Freeze
    val streakFreezeEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[streakFreezeEnabledKey] ?: false
    }
    
    val streakFreezeLastUsed: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[streakFreezeLastUsedKey]
    }
    
    suspend fun setStreakFreezeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[streakFreezeEnabledKey] = enabled
        }
    }
    
    /**
     * Use the streak freeze. Returns true if successful, false if already used this month.
     */
    suspend fun useStreakFreeze(): Boolean {
        val prefs = context.dataStore.data.first()
        val isEnabled = prefs[streakFreezeEnabledKey] ?: false
        if (!isEnabled) return false
        
        val lastUsedEpoch = prefs[streakFreezeLastUsedKey]
        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        
        // Check if freeze was already used this month
        if (lastUsedEpoch != null) {
            val lastUsedDate = LocalDate.ofEpochDay(lastUsedEpoch)
            val lastUsedMonth = YearMonth.from(lastUsedDate)
            if (lastUsedMonth == currentMonth) {
                return false // Already used this month
            }
        }
        
        // Use the freeze
        context.dataStore.edit { prefs ->
            prefs[streakFreezeLastUsedKey] = today.toEpochDay()
        }
        return true
    }
    
    /**
     * Check if streak freeze can be used (enabled and not used this month)
     */
    suspend fun canUseStreakFreeze(): Boolean {
        val prefs = context.dataStore.data.first()
        val isEnabled = prefs[streakFreezeEnabledKey] ?: false
        if (!isEnabled) return false
        
        val lastUsedEpoch = prefs[streakFreezeLastUsedKey]
        if (lastUsedEpoch == null) return true
        
        val today = LocalDate.now()
        val currentMonth = YearMonth.from(today)
        val lastUsedDate = LocalDate.ofEpochDay(lastUsedEpoch)
        val lastUsedMonth = YearMonth.from(lastUsedDate)
        
        return lastUsedMonth != currentMonth
    }
    
    /**
     * Get info about streak freeze usage
     */
    fun getStreakFreezeStatus(): Flow<StreakFreezeStatus> = context.dataStore.data.map { prefs ->
        val isEnabled = prefs[streakFreezeEnabledKey] ?: false
        val lastUsedEpoch = prefs[streakFreezeLastUsedKey]
        
        if (!isEnabled) {
            StreakFreezeStatus(enabled = false, usedThisMonth = false, lastUsedDate = null)
        } else if (lastUsedEpoch == null) {
            StreakFreezeStatus(enabled = true, usedThisMonth = false, lastUsedDate = null)
        } else {
            val today = LocalDate.now()
            val currentMonth = YearMonth.from(today)
            val lastUsedDate = LocalDate.ofEpochDay(lastUsedEpoch)
            val lastUsedMonth = YearMonth.from(lastUsedDate)
            val usedThisMonth = lastUsedMonth == currentMonth
            
            StreakFreezeStatus(enabled = true, usedThisMonth = usedThisMonth, lastUsedDate = lastUsedDate)
        }
    }
}

data class StreakFreezeStatus(
    val enabled: Boolean,
    val usedThisMonth: Boolean,
    val lastUsedDate: LocalDate?
)
