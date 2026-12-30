package com.example.myloveapp.quran

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.myloveapp.data.preferences.UserPreferences
import com.example.myloveapp.islam.AsrJuristicMethod
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class QuranDisplayPreferenceTest {
    @Test
    fun englishDefaultsOffAndDoesNotChangePrayerSettings() = runBlocking {
        val file = File.createTempFile("quran-display", ".preferences_pb")
        file.delete()
        val preferences = UserPreferences(PreferenceDataStoreFactory.create(produceFile = { file }))
        preferences.setAsrMethod(AsrJuristicMethod.HANAFI)
        assertEquals(false, preferences.quranShowEnglish.first())
        preferences.setQuranShowEnglish(true)
        assertEquals(true, preferences.quranShowEnglish.first())
        preferences.setQuranShowEnglish(false)
        assertEquals(false, preferences.quranShowEnglish.first())
        assertEquals(AsrJuristicMethod.HANAFI, preferences.prayerSettings.first().asr)
    }
}
