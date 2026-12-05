package com.example.util

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.esportsPrefsDataStore by preferencesDataStore(name = "esports_user_prefs")

data class FeedbackSettings(
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true
)

class UserPreferencesManager(private val context: Context) {
    private val keyVibration = booleanPreferencesKey("vibration_enabled")
    private val keySound = booleanPreferencesKey("sound_enabled")

    val feedbackSettings: Flow<FeedbackSettings> = context.esportsPrefsDataStore.data.map { prefs ->
        FeedbackSettings(
            vibrationEnabled = prefs[keyVibration] ?: true,
            soundEnabled = prefs[keySound] ?: true
        )
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.esportsPrefsDataStore.edit { prefs ->
            prefs[keyVibration] = enabled
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.esportsPrefsDataStore.edit { prefs ->
            prefs[keySound] = enabled
        }
    }
}
