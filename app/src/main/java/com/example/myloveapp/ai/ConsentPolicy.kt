package com.example.myloveapp.ai

/**
 * Explicit consent before any personal information is sent to a remote provider.
 * Cycle, mood, sleep, and memory data must never be transmitted without consent.
 */
data class AiConsent(
    val remoteCallsAllowed: Boolean = false,
    val cycleDataAllowed: Boolean = false,
    val moodDataAllowed: Boolean = false,
    val sleepDataAllowed: Boolean = false,
    val memoryDataAllowed: Boolean = false
) {
    fun allows(kind: PersonalDataKind): Boolean = when (kind) {
        PersonalDataKind.CYCLE -> remoteCallsAllowed && cycleDataAllowed
        PersonalDataKind.MOOD -> remoteCallsAllowed && moodDataAllowed
        PersonalDataKind.SLEEP -> remoteCallsAllowed && sleepDataAllowed
        PersonalDataKind.MEMORY -> remoteCallsAllowed && memoryDataAllowed
    }
}

object ConsentPolicy {
    fun check(request: AiRequest, consent: AiConsent): AiResult? {
        val context = request.personalContext ?: return null
        if (!consent.allows(context.kind)) {
            return AiResult.Failure(AiError.ConsentRequired)
        }
        return null
    }

    fun disclosure(kind: PersonalDataKind): String = when (kind) {
        PersonalDataKind.CYCLE -> "Menstrual cycle dates and predictions would be sent to the remote AI provider."
        PersonalDataKind.MOOD -> "Mood entries would be sent to the remote AI provider."
        PersonalDataKind.SLEEP -> "Sleep entries would be sent to the remote AI provider."
        PersonalDataKind.MEMORY -> "Private memories would be sent to the remote AI provider."
    }
}
