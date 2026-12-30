package com.example.myloveapp.ai

import java.util.concurrent.atomic.AtomicLong

enum class MessageAuthor { USER, COMPANION }

data class ConversationMessage(
    val id: Long,
    val author: MessageAuthor,
    val text: String,
    val interrupted: Boolean = false
)

data class PendingConfirmation(
    val userText: String,
    val prompt: String
)

data class CompanionState(
    val messages: List<ConversationMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val providerUnavailable: Boolean = false,
    val pendingConfirmation: PendingConfirmation? = null,
    val historyReady: Boolean = false
)

/**
 * Conversation rules. Never invents a model answer.
 * Cycle status comes from the deterministic reader. Direct Quran, Hadith, and dua lookups
 * are read from local files. Explanations, fatwas, and rulings are refused.
 * Data changes wait for confirmation. Non-English and uncertain input never reach the provider.
 */
class CompanionInteractor(
    private val coordinator: AiCoordinator,
    private val cycleStatus: suspend () -> String,
    private val logSymptom: suspend (String) -> Unit,
    private val languagePolicy: LanguagePolicy,
    private val lookup: suspend (Intent, String) -> String = { _, _ -> ReligiousRetrieval.NOT_FOUND },
    private val factsFor: suspend (Set<PersonalDataKind>, String) -> String = { _, _ -> "" },
    private val ids: AtomicLong = AtomicLong(1)
) {
    /** Next new message id is one past the highest restored id. Never rewinds. */
    fun adoptExistingIds(messages: List<ConversationMessage>) {
        val next = (messages.maxOfOrNull { it.id } ?: 0L) + 1L
        while (true) {
            val current = ids.get()
            if (next <= current) return
            if (ids.compareAndSet(current, next)) return
        }
    }

    /** Used only after the transcript table has been emptied. */
    fun resetIds() {
        ids.set(1L)
    }

    suspend fun send(
        state: CompanionState,
        text: String,
        reuseUser: Boolean = false,
        onUpdate: suspend (CompanionState) -> Unit = {}
    ): CompanionState {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || state.isLoading) return state

        val withUser = if (reuseUser && state.messages.any { it.author == MessageAuthor.USER && it.text == trimmed }) {
            val last = state.messages.lastOrNull()
            val messages = if (last?.author == MessageAuthor.COMPANION) state.messages.dropLast(1) else state.messages
            state.copy(messages = messages, isLoading = true, error = null, providerUnavailable = false, pendingConfirmation = null)
        } else {
            state.copy(
                messages = state.messages + ConversationMessage(ids.getAndIncrement(), MessageAuthor.USER, trimmed),
                isLoading = true,
                error = null,
                providerUnavailable = false,
                pendingConfirmation = null
            )
        }

        val route = IntentRouter.route(trimmed)
        val localLookup = route.intent == Intent.QURAN_LOOKUP || route.intent == Intent.HADITH_LOOKUP || route.intent == Intent.DUA_LOOKUP
        if (!localLookup) {
            val decision = languagePolicy.decide(trimmed)
            if (decision != LanguageDecision.ALLOW) {
                return withUser.copy(
                    isLoading = false,
                    messages = withUser.messages + companion(languagePolicy.message(decision))
                )
            }
        }

        return when (val prepared = coordinator.prepare(trimmed)) {
            is PreparedRequest.Blocked -> withUser.copy(
                isLoading = false,
                messages = withUser.messages + companion(prepared.decision.blockReason ?: "This request cannot be answered here.")
            )
            is PreparedRequest.ConsentDenied -> withUser.copy(
                isLoading = false,
                messages = withUser.messages + companion(
                    "I cannot send that. Remote AI or the required data permission is off. You can change this in Settings."
                )
            )
            is PreparedRequest.Ready -> handleReady(withUser, prepared, onUpdate)
        }
    }

    suspend fun confirm(state: CompanionState): CompanionState {
        val pending = state.pendingConfirmation ?: return state
        if (state.isLoading) return state
        logSymptom(pending.userText)
        return state.copy(
            pendingConfirmation = null,
            messages = state.messages + companion("Symptom logged. This is not medical advice.")
        )
    }

    fun decline(state: CompanionState): CompanionState {
        if (state.pendingConfirmation == null) return state
        return state.copy(
            pendingConfirmation = null,
            messages = state.messages + companion("Nothing was saved.")
        )
    }

    fun cancel(state: CompanionState): CompanionState {
        if (!state.isLoading) return state
        val last = state.messages.lastOrNull()
        val messages = if (last?.author == MessageAuthor.COMPANION) {
            state.messages.dropLast(1) + last.copy(
                interrupted = true,
                text = last.text.ifBlank { "Stopped." }
            )
        } else {
            state.messages + companion("Stopped.", interrupted = true)
        }
        return state.copy(isLoading = false, messages = messages)
    }

    private suspend fun handleReady(
        state: CompanionState,
        prepared: PreparedRequest.Ready,
        onUpdate: suspend (CompanionState) -> Unit
    ): CompanionState {
        return when (prepared.decision.intent) {
            Intent.CYCLE_STATUS -> state.copy(
                isLoading = false,
                messages = state.messages + companion(cycleStatus())
            )
            Intent.LOG_SYMPTOM -> state.copy(
                isLoading = false,
                pendingConfirmation = PendingConfirmation(
                    userText = state.messages.last().text,
                    prompt = "Save this as a symptom entry? Nothing is written until you confirm."
                )
            )
            Intent.QURAN_LOOKUP, Intent.HADITH_LOOKUP, Intent.DUA_LOOKUP -> state.copy(
                isLoading = false,
                messages = state.messages + companion(lookup(prepared.decision.intent, state.messages.last().text))
            )
            Intent.RELIGIOUS_CONTENT -> state.copy(
                isLoading = false,
                messages = state.messages + companion(prepared.decision.blockReason ?: "Religious content is not generated here.")
            )
            Intent.GENERAL -> streamGeneral(state, prepared, onUpdate)
        }
    }

    private suspend fun streamGeneral(
        state: CompanionState,
        prepared: PreparedRequest.Ready,
        onUpdate: suspend (CompanionState) -> Unit
    ): CompanionState {
        val kinds = prepared.request.personalContext?.kinds.orEmpty()
        var ready = prepared
        if (kinds.isNotEmpty()) {
            if (!coordinator.stillAllowed(prepared.request)) return consentState(state)
            val facts = factsFor(kinds, state.messages.last { it.author == MessageAuthor.USER }.text)
            if (!coordinator.stillAllowed(prepared.request)) return consentState(state)
            ready = coordinator.withFacts(prepared, facts)
        }
        val id = ids.getAndIncrement()
        var current = state.copy(messages = state.messages + ConversationMessage(id, MessageAuthor.COMPANION, ""))
        onUpdate(current)
        var accumulated = ""
        coordinator.stream(ready) { event ->
            current = when (event) {
                is StreamEvent.Token -> {
                    accumulated += event.text
                    current.withText(id, accumulated)
                }
                is StreamEvent.Done -> {
                    if (accumulated.isBlank()) failureState(current, AiError.Provider("Empty response."))
                    else current.copy(isLoading = false).withText(id, accumulated + contextSuffix(kinds))
                }
                is StreamEvent.Error -> {
                    if (accumulated.isBlank()) failureState(current, event.error)
                    else current.copy(isLoading = false, error = event.error.message()).withText(id, accumulated, interrupted = true)
                }
            }
            onUpdate(current)
        }
        return current
    }

    private fun CompanionState.withText(id: Long, text: String, interrupted: Boolean = false) = copy(
        messages = messages.map { if (it.id == id) it.copy(text = text, interrupted = interrupted) else it }
    )

    private fun failureState(state: CompanionState, error: AiError): CompanionState {
        return when (error) {
            AiError.NotConfigured -> state.copy(
                isLoading = false,
                providerUnavailable = true,
                messages = dropBlankTail(state) + companion("The on-device model is not downloaded yet. Get it in Settings. Nothing was sent off this phone.")
            )
            AiError.ConsentRequired -> state.copy(
                isLoading = false,
                messages = dropBlankTail(state) + companion("Consent is required before any personal data can be sent.")
            )
            is AiError.Provider -> state.copy(
                isLoading = false,
                error = error.message,
                messages = dropBlankTail(state) + companion(error.message)
            )
            is AiError.Cancelled -> state.copy(
                isLoading = false,
                messages = dropBlankTail(state) + companion("Stopped.")
            )
        }
    }

    private fun dropBlankTail(state: CompanionState): List<ConversationMessage> {
        val last = state.messages.lastOrNull()
        return if (last?.author == MessageAuthor.COMPANION && last.text.isBlank()) state.messages.dropLast(1) else state.messages
    }

    private fun contextSuffix(kinds: Set<PersonalDataKind>): String {
        if (kinds.isEmpty()) return ""
        val names = kinds.joinToString { it.name.lowercase() }
        return "\n\nAllowed context was included: $names. Photos and notes were not sent."
    }

    private fun consentState(state: CompanionState): CompanionState {
        return state.copy(
            isLoading = false,
            messages = dropBlankTail(state) + companion("I cannot send that. Remote AI or the required data permission is off. You can change this in Settings.")
        )
    }

    private fun companion(text: String, interrupted: Boolean = false) =
        ConversationMessage(ids.getAndIncrement(), MessageAuthor.COMPANION, text, interrupted)
}
