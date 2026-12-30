package com.example.myloveapp.care

data class WeeklyReminder(
    val enabled: Boolean = false,
    val minutes: Int,
    val daysMask: Int = ScheduleRules.ALL_DAYS
)

data class HydrationPlan(
    val enabled: Boolean = false,
    val intervalHours: Int = 2,
    val startMinute: Int = 8 * 60,
    val endMinute: Int = 21 * 60,
    val daysMask: Int = ScheduleRules.ALL_DAYS
)

data class PrayerNotify(
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val minutesBefore: Int = 0,
    val respectQuietHours: Boolean = false
) {
    fun enabledNames(): Set<String> = buildSet {
        if (fajr) add("Fajr")
        if (dhuhr) add("Dhuhr")
        if (asr) add("Asr")
        if (maghrib) add("Maghrib")
        if (isha) add("Isha")
    }
}

data class HomeVisibility(
    val showCycle: Boolean = true,
    val showSleep: Boolean = true,
    val showReminders: Boolean = true
)

data class CareSettings(
    val bedtime: WeeklyReminder = WeeklyReminder(minutes = 22 * 60 + 30),
    val wake: WeeklyReminder = WeeklyReminder(minutes = 6 * 60 + 30),
    val hydration: HydrationPlan = HydrationPlan(),
    val quiet: QuietWindow = QuietWindow(false, 22 * 60, 7 * 60),
    val prayer: PrayerNotify = PrayerNotify(),
    val home: HomeVisibility = HomeVisibility()
)

data class ShownNotice(val title: String, val body: String)

object CareNotices {
    fun bedtime() = ShownNotice("Bedtime", "Your bedtime reminder.")
    fun wake() = ShownNotice("Wake up", "Your wake-up reminder.")
    fun hydration() = ShownNotice("Hydration", "A reminder to drink something.")
    fun prayer(name: String) = ShownNotice(name, "Calculated prayer reminder. Times can differ from a mosque.")
    fun custom(title: String, description: String): ShownNotice {
        val clean = title.trim().ifBlank { "Reminder" }
        return ShownNotice(clean, if (description.isEmpty()) "Reminder" else "Reminder")
    }
}

object CareCodec {
    fun encodeWeekly(value: WeeklyReminder) = "${value.enabled}|${value.minutes}|${value.daysMask}"

    fun decodeWeekly(text: String?, defaultMinutes: Int): WeeklyReminder {
        val parts = text?.split("|").orEmpty()
        if (parts.size != 3) return WeeklyReminder(minutes = defaultMinutes)
        val minutes = parts[1].toIntOrNull()?.takeIf { it in 0 until 24 * 60 } ?: defaultMinutes
        val mask = parts[2].toIntOrNull()?.coerceIn(0, ScheduleRules.ALL_DAYS) ?: ScheduleRules.ALL_DAYS
        return WeeklyReminder(parts[0] == "true", minutes, mask)
    }

    fun encodeHydration(value: HydrationPlan) =
        "${value.enabled}|${value.intervalHours}|${value.startMinute}|${value.endMinute}|${value.daysMask}"

    fun decodeHydration(text: String?): HydrationPlan {
        val parts = text?.split("|").orEmpty()
        if (parts.size != 5) return HydrationPlan()
        val interval = parts[1].toIntOrNull()?.coerceIn(1, 4) ?: 2
        val start = parts[2].toIntOrNull()?.takeIf { it in 0 until 24 * 60 } ?: 8 * 60
        val end = parts[3].toIntOrNull()?.takeIf { it in 0 until 24 * 60 } ?: 21 * 60
        val mask = parts[4].toIntOrNull()?.coerceIn(0, ScheduleRules.ALL_DAYS) ?: ScheduleRules.ALL_DAYS
        return HydrationPlan(parts[0] == "true", interval, start, end, mask)
    }

    fun encodeQuiet(value: QuietWindow) = "${value.enabled}|${value.startMinute}|${value.endMinute}"

    fun decodeQuiet(text: String?): QuietWindow {
        val parts = text?.split("|").orEmpty()
        if (parts.size != 3) return QuietWindow(false, 22 * 60, 7 * 60)
        val start = parts[1].toIntOrNull()?.takeIf { it in 0 until 24 * 60 } ?: 22 * 60
        val end = parts[2].toIntOrNull()?.takeIf { it in 0 until 24 * 60 } ?: 7 * 60
        return QuietWindow(parts[0] == "true", start, end)
    }

    fun encodePrayer(value: PrayerNotify): String {
        return listOf(value.fajr, value.dhuhr, value.asr, value.maghrib, value.isha).joinToString("|") { it.toString() } +
            "|${value.minutesBefore.coerceIn(0, 15)}|${value.respectQuietHours}"
    }

    fun decodePrayer(text: String?): PrayerNotify {
        val parts = text?.split("|").orEmpty()
        if (parts.size != 7) return PrayerNotify()
        val minutes = parts[5].toIntOrNull()?.coerceIn(0, 15) ?: 0
        return PrayerNotify(
            fajr = parts[0] == "true",
            dhuhr = parts[1] == "true",
            asr = parts[2] == "true",
            maghrib = parts[3] == "true",
            isha = parts[4] == "true",
            minutesBefore = minutes,
            respectQuietHours = parts[6] == "true"
        )
    }

    fun encodeHome(value: HomeVisibility) = "${value.showCycle}|${value.showSleep}|${value.showReminders}"

    fun decodeHome(text: String?): HomeVisibility {
        val parts = text?.split("|").orEmpty()
        if (parts.size != 3) return HomeVisibility()
        return HomeVisibility(parts[0] != "false", parts[1] != "false", parts[2] != "false")
    }
}
