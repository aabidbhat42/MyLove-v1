package com.example.myloveapp.ai

import com.example.myloveapp.cycle.CyclePrediction
import com.example.myloveapp.data.entity.Memory
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.SleepEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class PersonalContextTest {

    @Test
    fun generalQuestionsAttachNothing() {
        assertTrue(ContextPlan.categories("hello").isEmpty())
        assertTrue(ContextPlan.categories("Help me organise my day.").isEmpty())
        assertFalse(ContextPlan.categories("I want to talk about how I'm feeling.").contains(PersonalDataKind.MOOD))
    }

    @Test
    fun eachCategoryIsDetectedOnItsOwn() {
        assertEquals(setOf(PersonalDataKind.SLEEP), ContextPlan.categories("how long did i sleep"))
        assertEquals(setOf(PersonalDataKind.MOOD), ContextPlan.categories("I feel anxious"))
        assertEquals(setOf(PersonalDataKind.MEMORY), ContextPlan.categories("show my memories"))
        assertEquals(setOf(PersonalDataKind.CYCLE), ContextPlan.categories("what is my next period"))
        assertEquals(
            setOf(PersonalDataKind.SLEEP, PersonalDataKind.MOOD),
            ContextPlan.categories("how long did i sleep and what is my mood")
        )
    }

    @Test
    fun coordinatorOmitsContextWhenTheQuestionDoesNotNeedIt() = runBlocking {
        val prepared = coordinator(allOn()).prepare("Help me organise my day.")
        val ready = prepared as PreparedRequest.Ready
        assertNull(ready.request.personalContext)
        assertEquals("Help me organise my day.", ready.request.messages.single().content)
    }

    @Test
    fun religiousLookupDoesNotRequirePersonalConsent() = runBlocking {
        val prepared = coordinator(AiConsent()).prepare("show the quran verse about my sleep")
        val ready = prepared as PreparedRequest.Ready
        assertEquals(Intent.QURAN_LOOKUP, ready.decision.intent)
        assertNull(ready.request.personalContext)
    }

    @Test
    fun oneDisabledCategoryBlocksTheWholeRequest() = runBlocking {
        val consent = AiConsent(remoteCallsAllowed = true, sleepDataAllowed = true)
        val prepared = coordinator(consent).prepare("how long did i sleep and what is my mood")
        assertTrue(prepared is PreparedRequest.ConsentDenied)
    }

    @Test
    fun factsStaySmallAndLeaveOutNotesPhotosAndTheFertileWindow() {
        val now = LocalDateTime.of(2026, 4, 6, 12, 0)
        val nights = (1..4).map { index ->
            SleepEntry(
                id = index.toLong(),
                bedtime = now.minusDays(index.toLong()).minusHours(8),
                wakeTime = now.minusDays(index.toLong()),
                quality = 3,
                notes = "dream secret $index"
            )
        }
        val open = SleepEntry(id = 9, bedtime = now.minusHours(1), wakeTime = null, notes = "open secret")
        val future = SleepEntry(id = 10, bedtime = now.plusDays(1), wakeTime = now.plusDays(1).plusHours(7), notes = "future secret")
        val sleep = ContextFacts.sleep(nights + open + future, now)
        assertFalse(sleep.contains("secret"))
        assertTrue(sleep.contains("still open"))
        assertFalse(sleep.contains(future.bedtime.toString()))
        assertEquals(3, Regex("Bed ").findAll(sleep).count())
        assertTrue(sleep.contains("8h 0m"))

        val moods = (1..4).map { index ->
            MoodEntry(id = index.toLong(), date = LocalDate.of(2026, 4, index), moods = "low", intensity = index, notes = "mood secret")
        }
        val mood = ContextFacts.mood(moods)
        assertFalse(mood.contains("secret"))
        assertFalse(mood.contains("2026-04-01"))
        assertTrue(mood.contains("2026-04-04"))

        val memory = Memory(
            photoPath = "/data/secret.jpg",
            memoryDate = LocalDate.of(2026, 3, 1),
            caption = "caption text",
            location = "home address",
            title = "Picnic"
        )
        val hidden = ContextFacts.memory(listOf(memory), includeCaption = false)
        assertTrue(hidden.contains("Picnic"))
        assertFalse(hidden.contains("caption text"))
        assertFalse(hidden.contains("secret.jpg"))
        assertFalse(hidden.contains("home address"))
        val shown = ContextFacts.memory(listOf(memory), includeCaption = true)
        assertTrue(shown.contains("caption text"))
        assertFalse(shown.contains("secret.jpg"))

        val prediction = CyclePrediction(
            nextPeriodStart = LocalDate.of(2026, 5, 1),
            averageCycleLength = 28,
            averagePeriodLength = 5,
            currentCycleDay = 10,
            isOnPeriod = false,
            fertileWindowStart = LocalDate.of(2026, 4, 20),
            fertileWindowEnd = LocalDate.of(2026, 4, 25)
        )
        val cycle = ContextFacts.cycle(prediction, true)
        assertTrue(cycle.contains("estimate"))
        assertTrue(cycle.contains("2026-05-01"))
        assertFalse(cycle.contains("2026-04-20"))
        assertEquals("No period records are saved.", ContextFacts.cycle(prediction, false))
        assertEquals("No sleep records are saved.", ContextFacts.sleep(emptyList(), now))
        assertEquals("No mood records are saved.", ContextFacts.mood(emptyList()))
        assertEquals("No memories are saved.", ContextFacts.memory(emptyList(), true))
    }

    @Test
    fun revokedConsentIsNotReadAndIsNotSent() = runBlocking {
        val allowed = AiConsent(remoteCallsAllowed = true, sleepDataAllowed = true)
        var reads = 0
        val transport = CapturingTransport()
        val session = CompanionInteractor(
            coordinator = AiCoordinator(
                HuggingFaceProvider(tokenProvider = { "hf_test" }, transport = transport),
                ScriptedConsent(listOf(allowed, allowed.copy(sleepDataAllowed = false)))
            ),
            cycleStatus = { "unused" },
            logSymptom = { },
            languagePolicy = english(),
            factsFor = { _, _ ->
                reads += 1
                "SECRET CONTEXT"
            }
        )
        val result = session.send(CompanionState(), "how long did i sleep")
        assertEquals(0, reads)
        assertEquals(0, transport.calls)
        assertFalse(result.messages.last().text.contains("SECRET"))
        assertTrue(result.messages.last().text.contains("permission"))
    }

    @Test
    fun revokedConsentAfterReadingDoesNotCallTheNetwork() = runBlocking {
        val allowed = AiConsent(remoteCallsAllowed = true, sleepDataAllowed = true)
        var reads = 0
        val transport = CapturingTransport()
        val script = List(3) { allowed } + allowed.copy(remoteCallsAllowed = false)
        val session = CompanionInteractor(
            coordinator = AiCoordinator(
                HuggingFaceProvider(tokenProvider = { "hf_test" }, transport = transport),
                ScriptedConsent(script)
            ),
            cycleStatus = { "unused" },
            logSymptom = { },
            languagePolicy = english(),
            factsFor = { _, _ ->
                reads += 1
                "SECRET CONTEXT"
            }
        )
        val result = session.send(CompanionState(), "how long did i sleep")
        assertEquals(1, reads)
        assertEquals(0, transport.calls)
        assertFalse(result.messages.joinToString { it.text }.contains("SECRET"))
    }

    @Test
    fun allowedSleepContextIsSentOnceAndOnlyTheFacts() = runBlocking {
        val transport = CapturingTransport(doneChunks())
        val session = CompanionInteractor(
            coordinator = AiCoordinator(
                HuggingFaceProvider(tokenProvider = { "hf_test" }, transport = transport),
                InMemoryAiConsentStore(AiConsent(remoteCallsAllowed = true, sleepDataAllowed = true))
            ),
            cycleStatus = { "unused" },
            logSymptom = { },
            languagePolicy = english(),
            factsFor = { kinds, _ ->
                assertEquals(setOf(PersonalDataKind.SLEEP), kinds)
                "Bed 2026-04-05 22:00, wake 2026-04-06 06:00, duration 8h 0m."
            }
        )
        val result = session.send(CompanionState(), "how long did i sleep")
        assertEquals(1, transport.calls)
        assertTrue(transport.body.orEmpty().contains("duration 8h 0m"))
        assertTrue(transport.body.orEmpty().contains("how long did i sleep"))
        assertFalse(transport.body.orEmpty().contains("hf_test"))
        assertTrue(result.messages.last().text.contains("Allowed context was included: sleep"))
        assertFalse(result.messages.last().text.contains("22:00"))
    }

    private fun allOn() = AiConsent(
        remoteCallsAllowed = true,
        cycleDataAllowed = true,
        moodDataAllowed = true,
        sleepDataAllowed = true,
        memoryDataAllowed = true
    )

    private fun coordinator(consent: AiConsent) = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore(consent))

    private fun english() = LanguagePolicy(object : LanguageIdentifier {
        override fun identify(text: String) = Identification("ENGLISH", 1.0, 0.0)
    })

    private fun doneChunks() = listOf(
        "data: {\"choices\":[{\"delta\":{\"content\":\"Noted.\"}}]}\n",
        "data: [DONE]\n"
    )

    private class CapturingTransport(private val chunks: List<String> = emptyList()) : HuggingFaceTransport {
        var calls = 0
        var body: String? = null
        override suspend fun post(url: String, token: String, body: String) = HttpOutcome.Success("")
        override suspend fun stream(url: String, token: String, body: String, onChunk: suspend (String) -> Unit): HttpOutcome {
            calls += 1
            this.body = body
            chunks.forEach { onChunk(it) }
            return HttpOutcome.Success("")
        }
    }

    private class ScriptedConsent(private val script: List<AiConsent>) : AiConsentStore {
        private var index = 0
        private val state = MutableStateFlow(script.first())
        override val consent: Flow<AiConsent> = state
        override suspend fun current(): AiConsent {
            val value = script[index.coerceAtMost(script.lastIndex)]
            if (index < script.lastIndex) index += 1
            state.value = value
            return value
        }

        override suspend fun setRemoteCallsAllowed(enabled: Boolean) = Unit
        override suspend fun setCycleDataAllowed(enabled: Boolean) = Unit
        override suspend fun setMoodDataAllowed(enabled: Boolean) = Unit
        override suspend fun setSleepDataAllowed(enabled: Boolean) = Unit
        override suspend fun setMemoryDataAllowed(enabled: Boolean) = Unit
    }
}
