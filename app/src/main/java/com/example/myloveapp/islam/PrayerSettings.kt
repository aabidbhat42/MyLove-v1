package com.example.myloveapp.islam

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Madhab

enum class PrayerCalculationMethod(
    val storageKey: String,
    val label: String,
    val adhan: CalculationMethod
) {
    MUSLIM_WORLD_LEAGUE("mwl", "Muslim World League", CalculationMethod.MUSLIM_WORLD_LEAGUE),
    EGYPTIAN("egyptian", "Egyptian General Authority", CalculationMethod.EGYPTIAN),
    KARACHI("karachi", "University of Islamic Sciences, Karachi", CalculationMethod.KARACHI),
    UMM_AL_QURA("umm_al_qura", "Umm al-Qura, Makkah", CalculationMethod.UMM_AL_QURA),
    DUBAI("dubai", "Dubai", CalculationMethod.DUBAI),
    MOON_SIGHTING_COMMITTEE("moonsighting", "Moonsighting Committee", CalculationMethod.MOON_SIGHTING_COMMITTEE),
    NORTH_AMERICA("north_america", "North America (ISNA)", CalculationMethod.NORTH_AMERICA),
    KUWAIT("kuwait", "Kuwait", CalculationMethod.KUWAIT),
    QATAR("qatar", "Qatar", CalculationMethod.QATAR),
    SINGAPORE("singapore", "Singapore", CalculationMethod.SINGAPORE),
    TURKEY("turkey", "Turkey (Diyanet)", CalculationMethod.TURKEY);

    companion object {
        fun fromStorage(value: String?): PrayerCalculationMethod {
            return entries.firstOrNull { it.storageKey == value } ?: MUSLIM_WORLD_LEAGUE
        }
    }
}

enum class AsrJuristicMethod(
    val storageKey: String,
    val label: String,
    val adhan: Madhab
) {
    SHAFI("shafi", "Shafi'i", Madhab.SHAFI),
    HANAFI("hanafi", "Hanafi", Madhab.HANAFI);

    companion object {
        fun fromStorage(value: String?): AsrJuristicMethod {
            return entries.firstOrNull { it.storageKey == value } ?: SHAFI
        }
    }
}

data class PrayerSettings(
    val method: PrayerCalculationMethod = PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE,
    val asr: AsrJuristicMethod = AsrJuristicMethod.SHAFI,
    val useDeviceLocation: Boolean = false,
    val manualLatitude: String = "",
    val manualLongitude: String = ""
)

data class GeoPoint(val latitude: Double, val longitude: Double)

data class PrayerTime(val name: String, val label: String, val epochMillis: Long)

sealed class PrayerDayResult {
    data class Ready(
        val dateLabel: String,
        val zoneLabel: String,
        val methodLabel: String,
        val asrLabel: String,
        val times: List<PrayerTime>,
        val sourceLabel: String
    ) : PrayerDayResult()

    data class Unavailable(val message: String) : PrayerDayResult()
}
