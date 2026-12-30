package com.example.myloveapp.care

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.careStore: DataStore<Preferences> by preferencesDataStore(name = "care_prefs")

@Singleton
class CarePreferenceStore @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext context: Context
) {
    private val dataStore = context.careStore
    private val bedtimeKey = stringPreferencesKey("bedtime")
    private val wakeKey = stringPreferencesKey("wake")
    private val hydrationKey = stringPreferencesKey("hydration")
    private val quietKey = stringPreferencesKey("quiet")
    private val prayerKey = stringPreferencesKey("prayer")
    private val homeKey = stringPreferencesKey("home")

    val settings: Flow<CareSettings> = dataStore.data.map { prefs ->
        CareSettings(
            bedtime = CareCodec.decodeWeekly(prefs[bedtimeKey], 22 * 60 + 30),
            wake = CareCodec.decodeWeekly(prefs[wakeKey], 6 * 60 + 30),
            hydration = CareCodec.decodeHydration(prefs[hydrationKey]),
            quiet = CareCodec.decodeQuiet(prefs[quietKey]),
            prayer = CareCodec.decodePrayer(prefs[prayerKey]),
            home = CareCodec.decodeHome(prefs[homeKey])
        )
    }

    suspend fun current(): CareSettings = settings.first()

    suspend fun setBedtime(value: WeeklyReminder) = put(bedtimeKey, CareCodec.encodeWeekly(value))
    suspend fun setWake(value: WeeklyReminder) = put(wakeKey, CareCodec.encodeWeekly(value))
    suspend fun setHydration(value: HydrationPlan) = put(hydrationKey, CareCodec.encodeHydration(value))
    suspend fun setQuiet(value: QuietWindow) = put(quietKey, CareCodec.encodeQuiet(value))
    suspend fun setPrayer(value: PrayerNotify) = put(prayerKey, CareCodec.encodePrayer(value))
    suspend fun setHome(value: HomeVisibility) = put(homeKey, CareCodec.encodeHome(value))

    private suspend fun put(key: Preferences.Key<String>, value: String) {
        dataStore.edit { prefs -> prefs[key] = value }
    }
}
