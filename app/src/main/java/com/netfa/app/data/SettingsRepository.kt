package com.netfa.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.netfaDataStore by preferencesDataStore(name = "netfa_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val onboarding = booleanPreferencesKey("onboarding_complete")
        val accent = stringPreferencesKey("accent")
        val blurEnabled = booleanPreferencesKey("blur_enabled")
        val blurStrength = floatPreferencesKey("blur_strength")
        val animations = booleanPreferencesKey("animations_enabled")
        val haptics = booleanPreferencesKey("haptics_enabled")
    }

    val settings: Flow<NetfaSettings> = context.netfaDataStore.data.map { p ->
        NetfaSettings(
            onboardingComplete = p[Keys.onboarding] ?: false,
            accent = runCatching { AccentChoice.valueOf(p[Keys.accent] ?: "") }
                .getOrDefault(AccentChoice.ELECTRIC_CYAN),
            blurEnabled = p[Keys.blurEnabled] ?: false,
            blurStrength = (p[Keys.blurStrength] ?: 12f).coerceIn(0f, 30f),
            animationsEnabled = p[Keys.animations] ?: true,
            hapticsEnabled = p[Keys.haptics] ?: true
        )
    }

    suspend fun setOnboardingComplete(value: Boolean) = context.netfaDataStore.edit {
        it[Keys.onboarding] = value
    }
    suspend fun setAccent(value: AccentChoice) = context.netfaDataStore.edit {
        it[Keys.accent] = value.name
    }
    suspend fun setBlurEnabled(value: Boolean) = context.netfaDataStore.edit {
        it[Keys.blurEnabled] = value
    }
    suspend fun setBlurStrength(value: Float) = context.netfaDataStore.edit {
        it[Keys.blurStrength] = value.coerceIn(0f, 30f)
    }
    suspend fun setAnimationsEnabled(value: Boolean) = context.netfaDataStore.edit {
        it[Keys.animations] = value
    }
    suspend fun setHapticsEnabled(value: Boolean) = context.netfaDataStore.edit {
        it[Keys.haptics] = value
    }
}
