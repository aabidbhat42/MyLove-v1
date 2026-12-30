package com.example.myloveapp.islam

import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerCalculatorTest {
    private val calculator = PrayerCalculator()
    private val raleigh = GeoPoint(35.7750, -78.6336)
    private val date = LocalDate.of(2015, 7, 12)
    private val zone = ZoneId.of("America/New_York")
    private val locale = Locale.US

    @Test
    fun knownNorthAmericaHanafiTimesForRaleigh() {
        val result = calculator.calculateAt(
            raleigh,
            PrayerCalculationMethod.NORTH_AMERICA,
            AsrJuristicMethod.HANAFI,
            date,
            zone,
            locale
        ) as PrayerDayResult.Ready
        assertEquals(
            listOf("04:42 AM", "06:08 AM", "01:21 PM", "06:22 PM", "08:32 PM", "09:57 PM"),
            result.times.map { it.label }
        )
        assertEquals("North America (ISNA)", result.methodLabel)
        assertEquals("Hanafi", result.asrLabel)
        assertEquals("America/New_York", result.zoneLabel)
    }

    @Test
    fun hanafiAsrIsLaterThanShafiAndOtherTimesStayTheSame() {
        val shafi = ready(AsrJuristicMethod.SHAFI)
        val hanafi = ready(AsrJuristicMethod.HANAFI)
        val shafiAsr = shafi.times.first { it.name == "Asr" }.epochMillis
        val hanafiAsr = hanafi.times.first { it.name == "Asr" }.epochMillis
        assertTrue(hanafiAsr > shafiAsr)
        listOf("Fajr", "Sunrise", "Dhuhr", "Maghrib", "Isha").forEach { name ->
            assertEquals(
                shafi.times.first { it.name == name }.epochMillis,
                hanafi.times.first { it.name == name }.epochMillis
            )
        }
    }

    @Test
    fun timesAreInOrder() {
        ready(AsrJuristicMethod.SHAFI).times.zipWithNext().forEach { (earlier, later) ->
            assertTrue(earlier.epochMillis < later.epochMillis)
        }
    }

    @Test
    fun missingDeviceLocationDoesNotInventAPlace() {
        val result = calculator.calculate(
            PrayerSettings(useDeviceLocation = true),
            deviceLocation = null,
            date = date,
            zone = zone,
            locale = locale
        )
        assertTrue(result is PrayerDayResult.Unavailable)
    }

    @Test
    fun blankManualCoordinatesAreMissing() {
        val result = calculator.calculate(
            PrayerSettings(useDeviceLocation = false, manualLatitude = " ", manualLongitude = ""),
            deviceLocation = null,
            date = date,
            zone = zone,
            locale = locale
        )
        assertTrue(result is PrayerDayResult.Unavailable)
    }

    @Test
    fun invalidCoordinatesAreRejected() {
        val result = calculator.calculate(
            PrayerSettings(manualLatitude = "999", manualLongitude = "10"),
            deviceLocation = null,
            date = date,
            zone = zone,
            locale = locale
        )
        val message = (result as PrayerDayResult.Unavailable).message
        assertTrue(message.contains("between -90 and 90"))
    }

    @Test
    fun extremeWinterLatitudeReportsCalculationFailure() {
        val result = calculator.calculateAt(
            GeoPoint(71.275009, -156.761368),
            PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE,
            AsrJuristicMethod.SHAFI,
            LocalDate.of(2018, 1, 1),
            ZoneId.of("America/Anchorage"),
            locale
        )
        assertTrue(result is PrayerDayResult.Unavailable)
    }

    @Test
    fun savedManualCoordinatesAreUsedWhenThePhoneHasNoFix() {
        val result = calculator.calculate(
            PrayerSettings(
                useDeviceLocation = true,
                method = PrayerCalculationMethod.NORTH_AMERICA,
                asr = AsrJuristicMethod.HANAFI,
                manualLatitude = "35.7750",
                manualLongitude = "-78.6336"
            ),
            deviceLocation = null,
            date = date,
            zone = zone,
            locale = locale
        ) as PrayerDayResult.Ready
        assertEquals("04:42 AM", result.times.first { it.name == "Fajr" }.label)
        assertTrue(result.sourceLabel.contains("Saved coordinates"))
    }

    @Test
    fun savedManualCoordinatesAreUsed() {
        val result = calculator.calculate(
            PrayerSettings(
                method = PrayerCalculationMethod.NORTH_AMERICA,
                asr = AsrJuristicMethod.HANAFI,
                manualLatitude = "35.7750",
                manualLongitude = "-78.6336"
            ),
            deviceLocation = null,
            date = date,
            zone = zone,
            locale = locale
        ) as PrayerDayResult.Ready
        assertEquals("06:22 PM", result.times.first { it.name == "Asr" }.label)
    }

    private fun ready(asr: AsrJuristicMethod): PrayerDayResult.Ready {
        return calculator.calculateAt(
            raleigh,
            PrayerCalculationMethod.NORTH_AMERICA,
            asr,
            date,
            zone,
            locale
        ) as PrayerDayResult.Ready
    }
}
