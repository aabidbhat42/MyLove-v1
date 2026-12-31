package com.example.myloveapp.cycle

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class CycleSection { OVERVIEW, CALENDAR, LOG, HISTORY, INSIGHTS, PROFILE }

@HiltViewModel
class CycleViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: CycleRepository,
    private val scheduler: CycleScheduler
) : ViewModel() {
    private val message = MutableStateFlow<String?>(null)
    private val section = MutableStateFlow(CycleSection.OVERVIEW)
    private val selected = MutableStateFlow(LocalDate.now())

    val uiState = combine(
        combine(
            repository.observePeriods(),
            repository.observeSymptoms(),
            repository.observeMoods(),
            repository.observeCheckIns()
        ) { periods, symptoms, moods, checkIns ->
            CycleRecords(periods, symptoms, moods, checkIns)
        },
        combine(repository.observeProfile(), message, section, selected) { profile, status, tab, day ->
            CycleChrome(profile, status, tab, day)
        }
    ) { records, chrome ->
        val today = LocalDate.now()
        val profile = chrome.profile
        val assessment = CycleIntelligence.assess(
            records.periods,
            today,
            profile?.typicalCycleLength,
            records.symptoms,
            records.moods,
            records.checkIns
        )
        CycleUiState(
            entries = records.periods,
            symptoms = records.symptoms,
            moods = records.moods,
            checkIns = records.checkIns,
            profile = profile,
            prediction = assessment.prediction,
            assessment = assessment,
            message = chrome.message,
            section = chrome.section,
            selectedDate = chrome.selected,
            showOnboarding = records.periods.isEmpty() && profile?.onboardingCompleted != true && profile?.onboardingSkipped != true,
            notificationNote = null
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CycleUiState())

    init {
        viewModelScope.launch { message.value = scheduler.reconcile() }
    }

    fun selectSection(value: CycleSection) {
        section.value = value
    }

    fun selectDate(date: LocalDate) {
        selected.value = date
    }

    fun logPeriodStart(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            message.value = text(repository.logPeriodStart(date))
            scheduler.reconcile()
        }
    }

    fun logPeriodEnd(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            message.value = text(repository.logPeriodEnd(date))
            scheduler.reconcile()
        }
    }

    fun deletePeriod(id: Long) {
        viewModelScope.launch {
            repository.deletePeriod(id)
            message.value = "That period record was deleted."
            scheduler.reconcile()
        }
    }

    fun updatePeriod(id: Long, start: LocalDate, end: LocalDate?, flow: String?, notes: String?, exact: Boolean) {
        viewModelScope.launch {
            message.value = text(repository.updatePeriod(id, start, end, flow, notes, exact))
            scheduler.reconcile()
        }
    }

    fun setFlowIntensity(intensity: String) {
        viewModelScope.launch {
            val saved = repository.setFlowIntensity(intensity)
            message.value = if (saved) "Flow saved for the open period." else "Start a period before setting flow."
        }
    }

    fun saveDay(checkIn: DailyCheckIn, symptoms: List<SymptomEntry>, mood: String?) {
        viewModelScope.launch {
            repository.saveCheckIn(checkIn)
            val catalog = CycleCatalog.symptoms.map { it.key }.toSet()
            val existing = uiState.value.symptoms.filter { it.date == checkIn.date && it.symptomType in catalog }
            existing.filter { old -> symptoms.none { it.symptomType == old.symptomType } }.forEach { repository.deleteSymptom(it.id) }
            symptoms.forEach { symptom ->
                repository.logSymptom(symptom.date, symptom.symptomType, symptom.severity, symptom.notes, symptom.timeLabel, symptom.durationMinutes)
            }
            if (mood.isNullOrBlank()) {
                uiState.value.moods.filter { it.date == checkIn.date }.forEach { repository.deleteMood(it.id) }
            } else {
                repository.logMood(checkIn.date, mood, checkIn.wellbeing ?: 5, checkIn.notes)
            }
            message.value = "Saved the check-in for ${checkIn.date}."
            scheduler.reconcile()
        }
    }

    fun deleteSymptom(id: Long) {
        viewModelScope.launch {
            repository.deleteSymptom(id)
            message.value = "That symptom was removed."
        }
    }

    fun deleteCheckIn(date: LocalDate) {
        viewModelScope.launch {
            repository.deleteCheckIn(date)
            message.value = "The check-in for $date was removed."
        }
    }

    fun saveProfile(profile: CycleProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            message.value = "Cycle profile saved."
            scheduler.reconcile()
        }
    }

    fun finishOnboarding(profile: CycleProfile, drafts: List<HistoryDraft>) {
        viewModelScope.launch {
            val notes = repository.importHistory(drafts)
            repository.saveProfile(profile.copy(onboardingCompleted = true, onboardingSkipped = false))
            message.value = if (notes.isEmpty()) "Profile saved. No period dates were entered." else notes.joinToString(" ")
            scheduler.reconcile()
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            val current = uiState.value.profile ?: CycleProfile()
            repository.saveProfile(current.copy(onboardingSkipped = true))
            message.value = "Onboarding skipped. You can add history later from Profile."
        }
    }

    fun clearCycleData() {
        viewModelScope.launch {
            repository.clearCycleData()
            message.value = "Cycle records were deleted from this phone. Other parts of MyLove were left alone."
            scheduler.reconcile()
        }
    }

    fun shareExport() {
        val state = uiState.value
        val body = CycleExport.text(state.entries, state.symptoms, state.moods, state.checkIns, state.profile, state.assessment)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "MyLove cycle export")
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(share, "Export cycle record").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

private data class CycleRecords(
    val periods: List<PeriodEntry>,
    val symptoms: List<SymptomEntry>,
    val moods: List<MoodEntry>,
    val checkIns: List<DailyCheckIn>
)

private data class CycleChrome(
    val profile: CycleProfile?,
    val message: String?,
    val section: CycleSection,
    val selected: LocalDate
)

data class CycleUiState(
    val entries: List<PeriodEntry> = emptyList(),
    val symptoms: List<SymptomEntry> = emptyList(),
    val moods: List<MoodEntry> = emptyList(),
    val checkIns: List<DailyCheckIn> = emptyList(),
    val profile: CycleProfile? = null,
    val prediction: CyclePrediction = CyclePrediction(null, null, null, null, false, null, null),
    val assessment: CycleAssessment = CycleIntelligence.assess(emptyList()),
    val message: String? = null,
    val section: CycleSection = CycleSection.OVERVIEW,
    val selectedDate: LocalDate = LocalDate.now(),
    val showOnboarding: Boolean = false,
    val notificationNote: String? = null
)

private fun text(action: PeriodAction): String = when (action) {
    PeriodAction.Started -> "Period start saved."
    is PeriodAction.Ended -> if (action.inclusiveToday) {
        "Period end saved. Today is still shown as a period day because the end date includes today."
    } else {
        "Period end saved."
    }
    PeriodAction.Updated -> "Period record updated."
    PeriodAction.Deleted -> "That period record was deleted."
    is PeriodAction.Rejected -> action.message
}
