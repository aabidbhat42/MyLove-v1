package com.example.myloveapp.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.cycle.CycleEngine
import com.example.myloveapp.cycle.CycleRepository
import com.example.myloveapp.dua.DuaCatalog
import com.example.myloveapp.hadith.HadithRepository
import com.example.myloveapp.memories.MemoriesRepository
import com.example.myloveapp.quran.QuranRepository
import com.example.myloveapp.sleep.SleepRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicInteger
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import javax.inject.Inject

@HiltViewModel
class CompanionViewModel @Inject constructor(
    coordinator: AiCoordinator,
    private val cycleRepository: CycleRepository,
    languagePolicy: LanguagePolicy,
    private val conversationStore: ConversationStore,
    private val sleepRepository: SleepRepository,
    private val memoriesRepository: MemoriesRepository,
    private val quranRepository: QuranRepository,
    private val hadithRepository: HadithRepository
) : ViewModel() {

    private val interactor = CompanionInteractor(
        coordinator = coordinator,
        cycleStatus = { describeCycle() },
        logSymptom = { text -> cycleRepository.logSymptom(java.time.LocalDate.now(), text, 3) },
        languagePolicy = languagePolicy,
        lookup = { intent, text -> lookup(intent, text) },
        factsFor = { kinds, question -> facts(kinds, question) }
    )

    private val _state = MutableStateFlow(CompanionState())
    val state: StateFlow<CompanionState> = _state.asStateFlow()

    private val historyReady = CompletableDeferred<Unit>()
    private val transcriptLock = Mutex()
    private val clearGeneration = AtomicInteger(0)
    private var requestJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                val stored = conversationStore.load()
                interactor.adoptExistingIds(stored)
                _state.value = _state.value.copy(messages = stored, historyReady = true)
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                _state.value = _state.value.copy(historyReady = true)
            } finally {
                if (!historyReady.isCompleted) historyReady.complete(Unit)
            }
        }
    }

    fun send(text: String) {
        if (_state.value.isLoading) return
        requestJob = viewModelScope.launch {
            historyReady.await()
            val generation = clearGeneration.get()
            if (_state.value.isLoading || generation != clearGeneration.get()) return@launch
            val result = interactor.send(_state.value, text) { partial ->
                if (generation == clearGeneration.get()) _state.value = partial
            }
            if (generation != clearGeneration.get()) return@launch
            _state.value = result
            persist(generation)
        }
    }

    fun confirm() {
        viewModelScope.launch {
            historyReady.await()
            val generation = clearGeneration.get()
            val result = interactor.confirm(_state.value)
            if (generation != clearGeneration.get()) return@launch
            _state.value = result
            persist(generation)
        }
    }

    fun decline() {
        viewModelScope.launch {
            historyReady.await()
            val generation = clearGeneration.get()
            val result = interactor.decline(_state.value)
            if (generation != clearGeneration.get()) return@launch
            _state.value = result
            persist(generation)
        }
    }

    fun retry() {
        val question = _state.value.messages.lastOrNull { it.author == MessageAuthor.USER }?.text ?: return
        if (_state.value.isLoading) return
        requestJob = viewModelScope.launch {
            historyReady.await()
            val generation = clearGeneration.get()
            val result = interactor.send(_state.value, question, reuseUser = true) { partial ->
                if (generation == clearGeneration.get()) _state.value = partial
            }
            if (generation != clearGeneration.get()) return@launch
            _state.value = result
            persist(generation)
        }
    }

    fun cancel() {
        if (!_state.value.isLoading) return
        val generation = clearGeneration.incrementAndGet()
        requestJob?.cancel()
        requestJob = null
        _state.value = interactor.cancel(_state.value)
        viewModelScope.launch {
            historyReady.await()
            persist(generation)
        }
    }

    fun onClearDialogResult(confirmed: Boolean) {
        if (!confirmed) return
        viewModelScope.launch {
            historyReady.await()
            clearGeneration.incrementAndGet()
            requestJob?.cancel()
            requestJob = null
            transcriptLock.withLock {
                val next = clearCompanionTranscript(
                    store = conversationStore,
                    state = _state.value,
                    resetIds = interactor::resetIds
                )
                _state.value = next
                if (next.messages.isNotEmpty()) {
                    runCatching { conversationStore.replace(next.messages) }
                }
            }
        }
    }

    private suspend fun persist(generation: Int) {
        transcriptLock.withLock {
            if (generation != clearGeneration.get()) return@withLock
            runCatching { conversationStore.replace(_state.value.messages) }
        }
    }

    private suspend fun describeCycle(): String {
        val entries = cycleRepository.observePeriods().first()
        val prediction = CycleEngine.predict(entries)
        if (entries.isEmpty()) {
            return "No period data yet. Log a period in the Cycle tab to see predictions. This is not medical advice."
        }
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        return buildString {
            append("From your logged periods: ")
            append("cycle day ${prediction.currentCycleDay ?: "unknown"}. ")
            append(if (prediction.isOnPeriod) "You are on your period. " else "You are not on your period. ")
            append("Average cycle ${prediction.averageCycleLength ?: "unknown"} days. ")
            append("Next period ${prediction.nextPeriodStart?.format(formatter) ?: "unknown"}. ")
            append("This comes from the cycle engine, not the language model. This is not medical advice.")
        }
    }

    private suspend fun facts(kinds: Set<PersonalDataKind>, question: String): String {
        return buildString {
            if (PersonalDataKind.CYCLE in kinds) {
                val periods = cycleRepository.observePeriods().first()
                appendLine(ContextFacts.cycle(CycleEngine.predict(periods), periods.isNotEmpty()))
            }
            if (PersonalDataKind.MOOD in kinds) {
                appendLine(ContextFacts.mood(cycleRepository.observeMoods().first()))
            }
            if (PersonalDataKind.SLEEP in kinds) {
                appendLine(ContextFacts.sleep(sleepRepository.observe().first(), java.time.LocalDateTime.now()))
            }
            if (PersonalDataKind.MEMORY in kinds) {
                appendLine(ContextFacts.memory(memoriesRepository.library().first().memories, ContextPlan.wantsMemoryCaption(question)))
            }
        }
    }

    private suspend fun lookup(intent: Intent, text: String): String {
        return when (intent) {
            Intent.QURAN_LOOKUP -> ReligiousRetrieval.quran(quranRepository.catalog(), quranRepository.translation(), text)
            Intent.HADITH_LOOKUP -> ReligiousRetrieval.hadith(hadithRepository.library(), text)
            Intent.DUA_LOOKUP -> {
                val catalog = quranRepository.catalog()
                val translation = quranRepository.translation()
                val records = hadithRepository.library().records.associateBy { it.id }
                ReligiousRetrieval.dua(DuaCatalog.resolve(catalog, translation, records), text)
            }
            else -> ReligiousRetrieval.NOT_FOUND
        }
    }
}
