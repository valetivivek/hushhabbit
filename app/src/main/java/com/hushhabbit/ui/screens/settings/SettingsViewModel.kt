package com.hushhabbit.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hushhabbit.data.prefs.StreakFreezeStatus
import com.hushhabbit.data.prefs.ThemePreferences
import com.hushhabbit.ui.theme.AppTheme
import com.hushhabbit.ui.theme.currentThemeState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themePrefs: ThemePreferences
) : ViewModel() {

    val currentTheme: StateFlow<AppTheme> = currentThemeState
    
    val streakFreezeStatus: StateFlow<StreakFreezeStatus> = themePrefs.getStreakFreezeStatus()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StreakFreezeStatus(enabled = false, usedThisMonth = false, lastUsedDate = null)
        )

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            themePrefs.setTheme(theme)
        }
    }
    
    fun setStreakFreezeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            themePrefs.setStreakFreezeEnabled(enabled)
        }
    }
}
