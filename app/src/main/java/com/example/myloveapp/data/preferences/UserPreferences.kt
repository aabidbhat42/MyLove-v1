package com.example.myloveapp.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myloveapp.ai.AiConsent
import com.example.myloveapp.ai.AiConsentMapper
import com.example.myloveapp.ai.AiConsentStore
import com.example.myloveapp.ai.AiTokenStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) : AiConsentStore, AiTokenStore {
    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    private val AI_REMOTE = booleanPreferencesKey("ai_remote_calls_allowed")
    private val AI_CYCLE = booleanPreferencesKey("ai_cycle_data_allowed")
    private val AI_MOOD = booleanPreferencesKey("ai_mood_data_allowed")
    private val AI_SLEEP = booleanPreferencesKey("ai_sleep_data_allowed")
    private val AI_MEMORY = booleanPreferencesKey("ai_memory_data_allowed")
    private val AI_TOKEN = stringPreferencesKey("ai_hf_token")

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[ONBOARDING_COMPLETED] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = completed
        }
    }

    override val consent: Flow<AiConsent> = context.dataStore.data.map { prefs ->
        AiConsentMapper.from(
            remote = prefs[AI_REMOTE],
            cycle = prefs[AI_CYCLE],
            mood = prefs[AI_MOOD],
            sleep = prefs[AI_SLEEP],
            memory = prefs[AI_MEMORY]
        )
    }

    override suspend fun current(): AiConsent = consent.first()

    override suspend fun setRemoteCallsAllowed(enabled: Boolean) = set(AI_REMOTE, enabled)
    override suspend fun setCycleDataAllowed(enabled: Boolean) = set(AI_CYCLE, enabled)
    override suspend fun setMoodDataAllowed(enabled: Boolean) = set(AI_MOOD, enabled)
    override suspend fun setSleepDataAllowed(enabled: Boolean) = set(AI_SLEEP, enabled)
    override suspend fun setMemoryDataAllowed(enabled: Boolean) = set(AI_MEMORY, enabled)

    override val hasToken: Flow<Boolean> = context.dataStore.data.map { prefs ->
        !prefs[AI_TOKEN].isNullOrBlank()
    }

    override suspend fun currentToken(): String? = context.dataStore.data.first()[AI_TOKEN]?.takeIf { it.isNotBlank() }

    override suspend fun setToken(token: String?) {
        context.dataStore.edit { prefs ->
            val value = token?.trim().orEmpty()
            if (value.isBlank()) prefs.remove(AI_TOKEN) else prefs[AI_TOKEN] = value
        }
    }

    private suspend fun set(key: Preferences.Key<Boolean>, enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[key] = enabled }
    }
}
