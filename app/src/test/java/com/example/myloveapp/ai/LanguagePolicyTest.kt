package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguagePolicyTest {

    private val confidentEnglish = object : LanguageIdentifier {
        override fun identify(text: String) = Identification("ENGLISH", 0.95, 0.05)
    }

    private fun policy(identifier: LanguageIdentifier = confidentEnglish) = LanguagePolicy(identifier)

    @Test
    fun numericReference_isAllowed() {
        assertEquals(LanguageDecision.ALLOW, policy().decide("1:1"))
        assertEquals(LanguageDecision.ALLOW, policy().decide("114:6"))
    }

    @Test
    fun normalEnglish_isAllowed() {
        assertEquals(LanguageDecision.ALLOW, policy().decide("Help me organise my day."))
    }

    @Test
    fun romanUrdu_isRejected() {
        assertEquals(LanguageDecision.REJECT, policy().decide("kya haal hai"))
        assertEquals(LanguageDecision.REJECT, policy().decide("main theek hoon"))
    }

    @Test
    fun romanHindi_isRejected() {
        assertEquals(LanguageDecision.REJECT, policy().decide("namaste kaise ho"))
        assertEquals(LanguageDecision.REJECT, policy().decide("main ghar ja raha hoon"))
    }

    @Test
    fun urduAndArabicScripts_areRejected() {
        assertEquals(LanguageDecision.REJECT, policy().decide("مرحبا"))
        assertEquals(LanguageDecision.REJECT, policy().decide("السلام علیکم"))
        assertEquals(LanguageDecision.REJECT, policy().decide("नमस्تे"))
    }

    @Test
    fun mixedEnglishAndNonEnglish_isRejected() {
        assertEquals(LanguageDecision.REJECT, policy().decide("Please help, kya haal hai"))
        assertEquals(
            LanguageDecision.REJECT,
            policy(object : LanguageIdentifier {
                override fun identify(text: String) = Identification("ENGLISH", 0.70, 0.30)
            }).decide("I am tired lekin theek")
        )
    }

    @Test
    fun shortOrAmbiguous_asksToRephrase() {
        assertEquals(LanguageDecision.UNCERTAIN, policy(object : LanguageIdentifier {
            override fun identify(text: String) = Identification("ENGLISH", 0.40, 0.10)
        }).decide("hmm maybe"))
        assertEquals(LanguageDecision.ALLOW, policy().decide("hello"))
    }

    @Test
    fun detectorFailure_doesNotAllow() {
        val failing = object : LanguageIdentifier {
            override fun identify(text: String): Identification? = throw IllegalStateException("detector failed")
        }
        assertEquals(LanguageDecision.UNCERTAIN, policy(failing).decide("this might be english"))
    }

    @Test
    fun rejectedAndUncertain_makeNoNetworkRequest() = runBlocking {
        val transport = CountingTransport()
        val coordinator = AiCoordinator(
            HuggingFaceProvider(tokenProvider = { "not-a-real-token" }, transport = transport),
            InMemoryAiConsentStore(AiConsent(remoteCallsAllowed = true))
        )
        val interactor = CompanionInteractor(
            coordinator,
            { "unused" },
            { },
            policy(object : LanguageIdentifier {
                override fun identify(text: String) = Identification("ENGLISH", 0.40, 0.10)
            })
        )
        val rejected = interactor.send(CompanionState(), "kya haal hai")
        val uncertain = interactor.send(CompanionState(), "hmm maybe")
        assertEquals(LanguagePolicy.ENGLISH_ONLY_MESSAGE, rejected.messages.last().text)
        assertEquals(LanguagePolicy.UNCERTAIN_MESSAGE, uncertain.messages.last().text)
        assertEquals(0, transport.calls)
    }

    private class CountingTransport : HuggingFaceTransport {
        var calls = 0
        override suspend fun post(url: String, token: String, body: String): HttpOutcome {
            calls += 1
            return HttpOutcome.Success("""{"choices":[{"message":{"content":"Hello"}}]}""")
        }
    }
}
