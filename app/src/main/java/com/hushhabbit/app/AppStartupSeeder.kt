package com.hushhabbit.app

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private val Context.seedDataStore by preferencesDataStore(name = "seed_prefs")
private val KEY_SEEDED = booleanPreferencesKey("seeded_v2")

@Singleton
class AppStartupSeeder @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun seedIfNeeded() {
        scope.launch {
            val prefs = context.seedDataStore.data.first()
            if (prefs[KEY_SEEDED] == true) return@launch
            
            // No default habits - user creates their own
            context.seedDataStore.edit { it[KEY_SEEDED] = true }
        }
    }
}
