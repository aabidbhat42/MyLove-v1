package com.example.myloveapp.care

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.dao.CareReminderDao
import com.example.myloveapp.data.entity.CareReminder
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReminderDraft(
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val time: String = "09:00",
    val daysMask: Int = ScheduleRules.ALL_DAYS,
    val enabled: Boolean = false
)

data class CareUiState(
    val settings: CareSettings = CareSettings(),
    val reminders: List<CareReminder> = emptyList(),
    val draft: ReminderDraft? = null,
    val message: String? = null,
    val askPermission: Boolean = false,
    val pendingDelete: Long? = null
)

@HiltViewModel
class CareViewModel @Inject constructor(
    private val store: CarePreferenceStore,
    private val reminders: CareReminderDao,
    private val scheduler: CareScheduler
) : ViewModel() {
    private val _state = MutableStateFlow(CareUiState())
    val state: StateFlow<CareUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { store.settings.collect { settings -> _state.update { it.copy(settings = settings) } } }
        viewModelScope.launch { reminders.observe().collect { rows -> _state.update { it.copy(reminders = rows) } } }
        viewModelScope.launch { publish(scheduler.reconcile()) }
    }

    fun dismissPermission() = _state.update { it.copy(askPermission = false) }

    fun setBedtimeEnabled(enabled: Boolean) = change(enabled) { current -> store.setBedtime(current.bedtime.copy(enabled = enabled)) }
    fun setWakeEnabled(enabled: Boolean) = change(enabled) { current -> store.setWake(current.wake.copy(enabled = enabled)) }
    fun setHydrationEnabled(enabled: Boolean) = change(enabled) { current -> store.setHydration(current.hydration.copy(enabled = enabled)) }

    fun saveBedtime(text: String) = saveTime(text) { current, minutes -> store.setBedtime(current.bedtime.copy(minutes = minutes)) }
    fun saveWake(text: String) = saveTime(text) { current, minutes -> store.setWake(current.wake.copy(minutes = minutes)) }

    fun toggleBedtimeDay(day: DayOfWeek) = toggle { current ->
        store.setBedtime(current.bedtime.copy(daysMask = current.bedtime.daysMask xor ScheduleRules.dayBit(day)))
    }

    fun toggleWakeDay(day: DayOfWeek) = toggle { current ->
        store.setWake(current.wake.copy(daysMask = current.wake.daysMask xor ScheduleRules.dayBit(day)))
    }

    fun toggleHydrationDay(day: DayOfWeek) = toggle { current ->
        store.setHydration(current.hydration.copy(daysMask = current.hydration.daysMask xor ScheduleRules.dayBit(day)))
    }

    fun saveHydrationWindow(start: String, end: String, interval: Int) {
        val startMinute = ScheduleRules.parseMinutes(start)
        val endMinute = ScheduleRules.parseMinutes(end)
        if (startMinute == null || endMinute == null) {
            publish("Use times like 08:00 and 21:00.")
            return
        }
        if (startMinute >= endMinute) {
            publish("Hydration reminders stay inside one day. The end must be after the start.")
            return
        }
        viewModelScope.launch {
            val current = store.current()
            store.setHydration(current.hydration.copy(startMinute = startMinute, endMinute = endMinute, intervalHours = interval.coerceIn(1, 4)))
            publish(scheduler.reconcile())
        }
    }

    fun saveQuiet(start: String, end: String, enabled: Boolean) {
        val startMinute = ScheduleRules.parseMinutes(start)
        val endMinute = ScheduleRules.parseMinutes(end)
        if (startMinute == null || endMinute == null) {
            publish("Use times like 22:00 and 07:00.")
            return
        }
        viewModelScope.launch {
            store.setQuiet(QuietWindow(enabled, startMinute, endMinute))
            publish(scheduler.reconcile())
        }
    }

    fun setPrayer(name: String, enabled: Boolean) = change(enabled) { current ->
        val prayer = current.prayer
        store.setPrayer(when (name) {
            "Fajr" -> prayer.copy(fajr = enabled)
            "Dhuhr" -> prayer.copy(dhuhr = enabled)
            "Asr" -> prayer.copy(asr = enabled)
            "Maghrib" -> prayer.copy(maghrib = enabled)
            "Isha" -> prayer.copy(isha = enabled)
            else -> prayer
        })
    }

    fun setMinutesBefore(minutes: Int) {
        viewModelScope.launch {
            store.setPrayer(store.current().prayer.copy(minutesBefore = minutes.coerceIn(0, 15)))
            publish(scheduler.reconcile())
        }
    }

    fun setPrayerQuiet(enabled: Boolean) {
        viewModelScope.launch {
            store.setPrayer(store.current().prayer.copy(respectQuietHours = enabled))
            publish(scheduler.reconcile())
        }
    }

    fun setHome(cycle: Boolean? = null, sleep: Boolean? = null, reminders: Boolean? = null) {
        viewModelScope.launch {
            val home = store.current().home
            store.setHome(home.copy(
                showCycle = cycle ?: home.showCycle,
                showSleep = sleep ?: home.showSleep,
                showReminders = reminders ?: home.showReminders
            ))
        }
    }

    fun beginReminder(existing: CareReminder? = null) {
        val draft = if (existing == null) ReminderDraft() else ReminderDraft(
            existing.id, existing.title, existing.description, ScheduleRules.formatMinutes(existing.minutes), existing.daysMask, existing.enabled
        )
        _state.update { it.copy(draft = draft, message = null) }
    }

    fun updateDraft(draft: ReminderDraft) = _state.update { it.copy(draft = draft) }

    fun saveReminder() {
        val draft = _state.value.draft ?: return
        val minutes = ScheduleRules.parseMinutes(draft.time)
        if (draft.title.trim().isEmpty() || minutes == null) {
            publish("Add a title and a time like 09:00.")
            return
        }
        if (draft.enabled && !scheduler.notificationsAllowed()) {
            _state.update { it.copy(askPermission = true, message = "Allow notifications before turning a reminder on.") }
            return
        }
        viewModelScope.launch {
            val reminder = CareReminder(draft.id, draft.title.trim(), draft.description.trim(), minutes, draft.daysMask, draft.enabled)
            if (draft.id == 0L) reminders.insert(reminder) else reminders.update(reminder)
            _state.update { it.copy(draft = null) }
            publish(scheduler.reconcile())
        }
    }

    fun askDelete(id: Long?) = _state.update { it.copy(pendingDelete = id) }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            reminders.delete(id)
            scheduler.cancelReminder(id)
            _state.update { it.copy(pendingDelete = null, draft = null) }
            publish(scheduler.reconcile())
        }
    }

    private fun change(enabling: Boolean, block: suspend (CareSettings) -> Unit) {
        viewModelScope.launch {
            if (enabling && !scheduler.notificationsAllowed()) {
                _state.update { it.copy(askPermission = true, message = "Notifications are needed before this can be turned on.") }
                return@launch
            }
            block(store.current())
            publish(scheduler.reconcile())
        }
    }

    private fun saveTime(text: String, block: suspend (CareSettings, Int) -> Unit) {
        val minutes = ScheduleRules.parseMinutes(text)
        if (minutes == null) {
            publish("Use a time like 22:30.")
            return
        }
        viewModelScope.launch {
            block(store.current(), minutes)
            publish(scheduler.reconcile())
        }
    }

    private fun toggle(block: suspend (CareSettings) -> Unit) {
        viewModelScope.launch {
            block(store.current())
            publish(scheduler.reconcile())
        }
    }

    private fun publish(message: String?) {
        _state.update { it.copy(message = message) }
    }
}
