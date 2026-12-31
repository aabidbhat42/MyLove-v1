package com.example.myloveapp.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.care.CarePreferenceStore
import com.example.myloveapp.care.CareScheduler
import com.example.myloveapp.care.CareSettings
import com.example.myloveapp.care.ScheduleRules
import com.example.myloveapp.cycle.CycleEngine
import com.example.myloveapp.cycle.CycleRepository
import com.example.myloveapp.cycle.CycleScheduler
import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.dao.CareReminderDao
import com.example.myloveapp.data.entity.CareReminder
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SleepEntry
import com.example.myloveapp.data.preferences.UserPreferences
import com.example.myloveapp.islam.DeviceLocationReader
import com.example.myloveapp.islam.PrayerCalculator
import com.example.myloveapp.islam.PrayerSettings
import com.example.myloveapp.memories.MemoriesRepository
import com.example.myloveapp.memories.MemoryLibrary
import com.example.myloveapp.memories.MemoryRules
import com.example.myloveapp.memories.SpecialDateRules
import com.example.myloveapp.sleep.SleepRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomePersonal(
    val library: MemoryLibrary,
    val sleeps: List<SleepEntry>,
    val periods: List<PeriodEntry>,
    val profile: CycleProfile?
)

data class HomeUiState(
    val dateLabel: String = "",
    val prayerTitle: String = "",
    val prayerDetail: String = "",
    val cycle: String? = null,
    val sleep: String? = null,
    val memoryTitle: String? = null,
    val memoryId: Long? = null,
    val specialTitle: String? = null,
    val specialId: Long? = null,
    val reminder: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val memories: MemoriesRepository,
    private val sleepRepository: SleepRepository,
    private val cycleRepository: CycleRepository,
    private val careStore: CarePreferenceStore,
    private val careReminders: CareReminderDao,
    private val prayerPreferences: UserPreferences,
    private val calculator: PrayerCalculator,
    private val location: DeviceLocationReader,
    private val scheduler: CareScheduler,
    private val cycleScheduler: CycleScheduler
) : ViewModel() {
    private val locationTick = MutableStateFlow(0)

    val state: StateFlow<HomeUiState> = combine(
        combine(
            memories.library(),
            sleepRepository.observe(),
            cycleRepository.observePeriods(),
            cycleRepository.observeProfile()
        ) { library, sleeps, periods, profile ->
            HomePersonal(library, sleeps, periods, profile)
        },
        combine(careStore.settings, careReminders.observe(), prayerPreferences.prayerSettings, locationTick) { settings, reminders, prayers, _ ->
            Triple(settings, reminders, prayers)
        }
    ) { personal, care ->
        build(personal.library, personal.sleeps, personal.periods, personal.profile, care.first, care.second, care.third)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch { memories.refreshReminders() }
        viewModelScope.launch { scheduler.reconcile() }
        viewModelScope.launch { cycleScheduler.reconcile() }
        viewModelScope.launch {
            prayerPreferences.prayerSettings.collect { settings ->
                if (settings.useDeviceLocation) location.resolve()
                locationTick.value = locationTick.value + 1
            }
        }
    }

    private fun build(
        library: MemoryLibrary,
        sleeps: List<SleepEntry>,
        periods: List<PeriodEntry>,
        profile: CycleProfile?,
        settings: CareSettings,
        reminders: List<CareReminder>,
        prayers: PrayerSettings
    ): HomeUiState {
        val zone = ZoneId.systemDefault()
        val now = java.time.ZonedDateTime.now(zone)
        val today = now.toLocalDate()
        val point = if (prayers.useDeviceLocation) location.lastKnown() else null
        val locale = Locale.getDefault()
        val prayerToday = calculator.calculate(prayers, point, today, zone, locale)
        val prayerTomorrow = calculator.calculate(prayers, point, today.plusDays(1), zone, locale)
        val recent = MemoryRules.sorted(library.memories).firstOrNull()
        val upcoming = library.dates.mapNotNull { date ->
            val next = SpecialDateRules.nextOccurrence(date.date, SpecialDateRules.isAnnual(date.recurrence), today)
            val days = SpecialDateRules.daysUntil(next, today) ?: return@mapNotNull null
            Triple(date, days, next)
        }.minByOrNull { it.second }
        val planned = mutableListOf<UpcomingItem>()
        if (settings.bedtime.enabled) {
            ScheduleRules.nextWeekly(now, settings.bedtime.minutes, settings.bedtime.daysMask, settings.quiet)?.let {
                planned.add(UpcomingItem("Bedtime · ${ScheduleRules.formatMinutes(settings.bedtime.minutes)}", it.toInstant().toEpochMilli()))
            }
        }
        if (settings.wake.enabled) {
            ScheduleRules.nextWeekly(now, settings.wake.minutes, settings.wake.daysMask, settings.quiet)?.let {
                planned.add(UpcomingItem("Wake up · ${ScheduleRules.formatMinutes(settings.wake.minutes)}", it.toInstant().toEpochMilli()))
            }
        }
        if (settings.hydration.enabled) {
            ScheduleRules.nextHydration(now, settings.hydration.startMinute, settings.hydration.endMinute, settings.hydration.intervalHours, settings.hydration.daysMask, settings.quiet)?.let {
                planned.add(UpcomingItem("Hydration", it.toInstant().toEpochMilli()))
            }
        }
        reminders.filter { it.enabled }.forEach { reminder ->
            ScheduleRules.nextWeekly(now, reminder.minutes, reminder.daysMask, settings.quiet)?.let {
                planned.add(UpcomingItem(reminder.title.ifBlank { "Reminder" }, it.toInstant().toEpochMilli()))
            }
        }
        val prayerCopy = HomeSummary.prayerCopy(prayerToday, prayerTomorrow, now.toInstant().toEpochMilli())
        return HomeUiState(
            dateLabel = today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
            prayerTitle = prayerCopy.first,
            prayerDetail = prayerCopy.second,
            cycle = if (settings.home.showCycle) {
                val prediction = CycleEngine.predict(periods, today, profile?.typicalCycleLength)
                val line = HomeSummary.cycleLine(prediction)
                if (profile?.wantPredictions == false) line.substringBefore(" · next expected") else line
            } else {
                null
            },
            sleep = if (settings.home.showSleep) HomeSummary.sleepLine(sleeps, LocalDateTime.now()) else null,
            memoryTitle = recent?.let { (it.title.ifBlank { "A saved memory" }) + " · " + it.memoryDate },
            memoryId = recent?.id,
            specialTitle = upcoming?.let { (date, days, _) -> date.title + " · " + if (days == 0) "today" else "in $days days" },
            specialId = upcoming?.first?.id,
            reminder = if (settings.home.showReminders) HomeSummary.soonest(planned, now.toInstant().toEpochMilli()) else null
        )
    }
}
