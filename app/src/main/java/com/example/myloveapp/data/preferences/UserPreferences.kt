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
import com.example.myloveapp.islam.AsrJuristicMethod
import com.example.myloveapp.islam.PrayerCalculationMethod
import com.example.myloveapp.islam.PrayerSettings
import com.example.myloveapp.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(
    private val dataStore: DataStore<Preferences>
) : AiConsentStore {
    constructor(context: Context) : this(context.dataStore)

    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
    private val aiRemote = booleanPreferencesKey("ai_remote_calls_allowed")
    private val aiCycle = booleanPreferencesKey("ai_cycle_data_allowed")
    private val aiMood = booleanPreferencesKey("ai_mood_data_allowed")
    private val aiSleep = booleanPreferencesKey("ai_sleep_data_allowed")
    private val aiMemory = booleanPreferencesKey("ai_memory_data_allowed")
    private val prayerMethod = stringPreferencesKey("prayer_calculation_method")
    private val prayerAsr = stringPreferencesKey("prayer_asr_method")
    private val prayerUseLocation = booleanPreferencesKey("prayer_use_device_location")
    private val prayerLatitude = stringPreferencesKey("prayer_manual_latitude")
    private val prayerLongitude = stringPreferencesKey("prayer_manual_longitude")
    private val tasbihVibrationKey = booleanPreferencesKey("tasbih_vibration")
    private val tasbihSelectedKey = stringPreferencesKey("tasbih_selected_dhikr")
    private val quranShowEnglishKey = booleanPreferencesKey("quran_show_english")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val modelWifiOnlyKey = booleanPreferencesKey("model_wifi_only")

    val onboardingCompleted: Flow<Boolean> = dataStore.data
        .map { prefs -> prefs[onboardingCompletedKey] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[onboardingCompletedKey] = completed
        }
    }

    override val consent: Flow<AiConsent> = dataStore.data.map { prefs ->
        AiConsentMapper.from(
            remote = prefs[aiRemote],
            cycle = prefs[aiCycle],
            mood = prefs[aiMood],
            sleep = prefs[aiSleep],
            memory = prefs[aiMemory]
        )
    }

    override suspend fun current(): AiConsent = consent.first()

    override suspend fun setRemoteCallsAllowed(enabled: Boolean) = set(aiRemote, enabled)
    override suspend fun setCycleDataAllowed(enabled: Boolean) = set(aiCycle, enabled)
    override suspend fun setMoodDataAllowed(enabled: Boolean) = set(aiMood, enabled)
    override suspend fun setSleepDataAllowed(enabled: Boolean) = set(aiSleep, enabled)
    override suspend fun setMemoryDataAllowed(enabled: Boolean) = set(aiMemory, enabled)

    val prayerSettings: Flow<PrayerSettings> = dataStore.data.map { prefs ->
        PrayerSettings(
            method = PrayerCalculationMethod.fromStorage(prefs[prayerMethod]),
            asr = AsrJuristicMethod.fromStorage(prefs[prayerAsr]),
            useDeviceLocation = prefs[prayerUseLocation] ?: false,
            manualLatitude = prefs[prayerLatitude] ?: "",
            manualLongitude = prefs[prayerLongitude] ?: ""
        )
    }

    suspend fun setPrayerMethod(method: PrayerCalculationMethod) {
        dataStore.edit { prefs -> prefs[prayerMethod] = method.storageKey }
    }

    suspend fun setAsrMethod(method: AsrJuristicMethod) {
        dataStore.edit { prefs -> prefs[prayerAsr] = method.storageKey }
    }

    suspend fun setUseDeviceLocation(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[prayerUseLocation] = enabled }
    }

    suspend fun setManualCoordinates(latitude: String, longitude: String) {
        dataStore.edit { prefs ->
            prefs[prayerLatitude] = latitude.trim()
            prefs[prayerLongitude] = longitude.trim()
        }
    }

    val tasbihVibration: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[tasbihVibrationKey] ?: false
    }

    val tasbihSelectedId: Flow<Long?> = dataStore.data.map { prefs ->
        prefs[tasbihSelectedKey]?.toLongOrNull()
    }

    suspend fun setTasbihVibration(enabled: Boolean) = set(tasbihVibrationKey, enabled)

    suspend fun setTasbihSelectedId(id: Long) {
        dataStore.edit { prefs -> prefs[tasbihSelectedKey] = id.toString() }
    }

    val quranShowEnglish: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[quranShowEnglishKey] ?: false
    }

    suspend fun setQuranShowEnglish(enabled: Boolean) = set(quranShowEnglishKey, enabled)

    val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        ThemeMode.fromStorage(prefs[themeModeKey])
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs -> prefs[themeModeKey] = mode.name }
    }

    val modelWifiOnly: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[modelWifiOnlyKey] ?: true
    }

    suspend fun setModelWifiOnly(wifiOnly: Boolean) = set(modelWifiOnlyKey, wifiOnly)

    private suspend fun set(key: Preferences.Key<Boolean>, enabled: Boolean) {
        dataStore.edit { prefs -> prefs[key] = enabled }
    }
}
