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
        val kinds = context.kinds.ifEmpty { setOf(context.kind) }
        if (kinds.any { !consent.allows(it) }) {
            return AiResult.Failure(AiError.ConsentRequired)
        }
        return null
    }

    fun disclosure(kind: PersonalDataKind): String = when (kind) {
        PersonalDataKind.CYCLE -> "Cycle dates and the app's own estimates can be sent to the hosted model at Hugging Face. You can turn this off at any time. It is not sent unless remote AI is also on."
        PersonalDataKind.MOOD -> "Recent mood names and dates can be sent to the hosted model. Notes are not included. You can turn this off at any time."
        PersonalDataKind.SLEEP -> "Recent sleep times and durations calculated on this phone can be sent to the hosted model. Notes are not included. You can turn this off at any time."
        PersonalDataKind.MEMORY -> "Recent memory titles and dates can be sent to the hosted model. Photos are never sent. A caption is included only when you ask about what you wrote. You can turn this off at any time."
    }
}
