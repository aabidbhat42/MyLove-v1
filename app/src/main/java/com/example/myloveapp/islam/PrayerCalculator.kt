package com.example.myloveapp.islam

import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import javax.inject.Inject

/**
 * Turns a method, an Asr setting, and coordinates into the six daily times.
 * Compose does not call Adhan directly.
 */
class PrayerCalculator @Inject constructor() {
    fun calculate(
        settings: PrayerSettings,
        deviceLocation: GeoPoint?,
        date: LocalDate,
        zone: ZoneId,
        locale: Locale
    ): PrayerDayResult {
        val point = when {
            settings.useDeviceLocation && deviceLocation != null -> deviceLocation to "This phone"
            else -> parseManual(settings.manualLatitude, settings.manualLongitude).let { parsed ->
                when (parsed) {
                    is ManualPoint.Missing -> return PrayerDayResult.Unavailable(
                        if (settings.useDeviceLocation) {
                            "A device location fix is not available yet. Save a latitude and longitude, or try again."
                        } else {
                            "Enter a latitude and longitude, or turn on device location."
                        }
                    )
                    is ManualPoint.Invalid -> return PrayerDayResult.Unavailable(parsed.message)
                    is ManualPoint.Ok -> parsed.point to if (settings.useDeviceLocation) {
                        "Saved coordinates, because this phone has not returned a fix"
                    } else {
                        "Saved coordinates"
                    }
                }
            }
        }
        return calculateAt(point.first, settings.method, settings.asr, date, zone, locale, point.second)
    }

    fun calculateAt(
        point: GeoPoint,
        method: PrayerCalculationMethod,
        asr: AsrJuristicMethod,
        date: LocalDate,
        zone: ZoneId,
        locale: Locale,
        sourceLabel: String = "Saved coordinates"
    ): PrayerDayResult {
        if (point.latitude !in -90.0..90.0 || point.longitude !in -180.0..180.0) {
            return PrayerDayResult.Unavailable(
                "Latitude must be between -90 and 90, and longitude between -180 and 180."
            )
        }
        val times = try {
            val parameters = method.adhan.parameters.copy(madhab = asr.adhan)
            PrayerTimes(
                Coordinates(point.latitude, point.longitude),
                DateComponents(date.year, date.monthValue, date.dayOfMonth),
                parameters
            )
        } catch (invalid: IllegalArgumentException) {
            return PrayerDayResult.Unavailable(
                invalid.message ?: "Those coordinates could not be used."
            )
        } catch (failed: IllegalStateException) {
            return PrayerDayResult.Unavailable(
                "These coordinates and date did not produce a full set of times. High latitudes can do this in some seasons. Try another method or check the location."
            )
        }
        val clock = DateTimeFormatter.ofPattern("hh:mm a", locale)
        val rows = listOf(
            "Fajr" to times.fajr,
            "Sunrise" to times.sunrise,
            "Dhuhr" to times.dhuhr,
            "Asr" to times.asr,
            "Maghrib" to times.maghrib,
            "Isha" to times.isha
        ).map { (name, instant) ->
            val zoned = java.time.Instant.ofEpochMilli(instant.toEpochMilliseconds()).atZone(zone)
            PrayerTime(name, clock.format(zoned), instant.toEpochMilliseconds())
        }
        val dateLabel = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
        return PrayerDayResult.Ready(
            dateLabel = dateLabel,
            zoneLabel = zone.id,
            methodLabel = method.label,
            asrLabel = asr.label,
            times = rows,
            sourceLabel = sourceLabel
        )
    }

    private fun parseManual(latitude: String, longitude: String): ManualPoint {
        val latText = latitude.trim()
        val lonText = longitude.trim()
        if (latText.isEmpty() && lonText.isEmpty()) return ManualPoint.Missing
        val lat = latText.toDoubleOrNull()
        val lon = lonText.toDoubleOrNull()
        if (lat == null || lon == null) {
            return ManualPoint.Invalid("Latitude and longitude must be numbers, using a decimal point.")
        }
        if (lat !in -90.0..90.0 || lon !in -180.0..180.0) {
            return ManualPoint.Invalid(
                "Latitude must be between -90 and 90, and longitude between -180 and 180."
            )
        }
        return ManualPoint.Ok(GeoPoint(lat, lon))
    }

    private sealed class ManualPoint {
        data object Missing : ManualPoint()
        data class Invalid(val message: String) : ManualPoint()
        data class Ok(val point: GeoPoint) : ManualPoint()
    }
}
