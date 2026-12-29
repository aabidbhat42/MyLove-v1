package com.example.myloveapp.islam

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.myloveapp.data.preferences.UserPreferences
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class PrayerPreferencesTest {
    @Test
    fun defaultsAreMuslimWorldLeagueAndShafi() = runBlocking {
        val settings = preferences().prayerSettings.first()
        assertEquals(PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, settings.method)
        assertEquals(AsrJuristicMethod.SHAFI, settings.asr)
        assertEquals(false, settings.useDeviceLocation)
        assertEquals("", settings.manualLatitude)
        assertEquals("", settings.manualLongitude)
    }

    @Test
    fun hanafiStaysWhenTheCalculationMethodChanges() = runBlocking {
        val preferences = preferences()
        preferences.setAsrMethod(AsrJuristicMethod.HANAFI)
        preferences.setPrayerMethod(PrayerCalculationMethod.KARACHI)
        val settings = preferences.prayerSettings.first()
        assertEquals(AsrJuristicMethod.HANAFI, settings.asr)
        assertEquals(PrayerCalculationMethod.KARACHI, settings.method)
    }

    @Test
    fun coordinatesAndLocationChoicePersist() = runBlocking {
        val preferences = preferences()
        preferences.setManualCoordinates(" 19.0760 ", "72.8777")
        preferences.setUseDeviceLocation(true)
        val settings = preferences.prayerSettings.first()
        assertEquals("19.0760", settings.manualLatitude)
        assertEquals("72.8777", settings.manualLongitude)
        assertEquals(true, settings.useDeviceLocation)
    }

    @Test
    fun unknownStoredValuesFallBackWithoutPretendingToBeHanafi() {
        assertEquals(PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, PrayerCalculationMethod.fromStorage(null))
        assertEquals(PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, PrayerCalculationMethod.fromStorage("nope"))
        assertEquals(AsrJuristicMethod.SHAFI, AsrJuristicMethod.fromStorage(null))
        assertEquals(AsrJuristicMethod.SHAFI, AsrJuristicMethod.fromStorage("maliki"))
        assertEquals(AsrJuristicMethod.HANAFI, AsrJuristicMethod.fromStorage("hanafi"))
    }

    private fun preferences(): UserPreferences {
        val file = File.createTempFile("prayer-prefs", ".preferences_pb")
        file.delete()
        val store = PreferenceDataStoreFactory.create(produceFile = { file })
        return UserPreferences(store)
    }
}
