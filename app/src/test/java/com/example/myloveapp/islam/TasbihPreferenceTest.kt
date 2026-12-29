package com.example.myloveapp.islam

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.myloveapp.data.preferences.UserPreferences
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TasbihPreferenceTest {
    @Test
    fun vibrationDefaultsOffAndDoesNotChangeAsr() = runBlocking {
        val file = File.createTempFile("tasbih-prefs", ".preferences_pb")
        file.delete()
        val preferences = UserPreferences(PreferenceDataStoreFactory.create(produceFile = { file }))
        preferences.setAsrMethod(AsrJuristicMethod.HANAFI)
        assertEquals(false, preferences.tasbihVibration.first())
        assertNull(preferences.tasbihSelectedId.first())
        preferences.setTasbihVibration(true)
        preferences.setTasbihSelectedId(6)
        assertEquals(true, preferences.tasbihVibration.first())
        assertEquals(6L, preferences.tasbihSelectedId.first())
        assertEquals(AsrJuristicMethod.HANAFI, preferences.prayerSettings.first().asr)
    }
}
