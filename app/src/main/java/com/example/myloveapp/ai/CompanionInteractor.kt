package com.example.myloveapp.ai

import java.util.concurrent.atomic.AtomicLong

enum class MessageAuthor { USER, COMPANION }

data class ConversationMessage(
    val id: Long,
    val author: MessageAuthor,
    val text: String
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
    val pendingConfirmation: PendingConfirmation? = null
)

/**
 * Conversation rules. Never invents a model answer.
 * Cycle status comes from the deterministic reader. Religious content is blocked.
 * Data changes wait for confirmation. Non-English and uncertain input never reach the provider.
 */
class CompanionInteractor(
    private val coordinator: AiCoordinator,
    private val cycleStatus: suspend () -> String,
    private val logSymptom: suspend (String) -> Unit,
    private val languagePolicy: LanguagePolicy,
    private val ids: AtomicLong = AtomicLong(1)
) {
    suspend fun send(state: CompanionState, text: String): CompanionState {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || state.isLoading) return state

        val withUser = state.copy(
            messages = state.messages + ConversationMessage(ids.getAndIncrement(), MessageAuthor.USER, trimmed),
            isLoading = true,
            error = null,
            providerUnavailable = false,
            pendingConfirmation = null
        )

        val decision = languagePolicy.decide(trimmed)
        if (decision != LanguageDecision.ALLOW) {
            return withUser.copy(
                isLoading = false,
                messages = withUser.messages + companion(languagePolicy.message(decision))
            )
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
            is PreparedRequest.Ready -> handleReady(withUser, prepared)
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
        return state.copy(
            isLoading = false,
            messages = state.messages + companion("Stopped.")
        )
    }

    private suspend fun handleReady(state: CompanionState, prepared: PreparedRequest.Ready): CompanionState {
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
            Intent.RELIGIOUS_CONTENT -> state.copy(
                isLoading = false,
                messages = state.messages + companion(prepared.decision.blockReason ?: "Religious content is not generated here.")
            )
            Intent.GENERAL -> when (val result = coordinator.execute(prepared)) {
                is AiResult.Success -> state.copy(
                    isLoading = false,
                    messages = state.messages + companion(result.content)
                )
                is AiResult.Failure -> failureState(state, result.error)
            }
        }
    }

    private fun failureState(state: CompanionState, error: AiError): CompanionState {
        return when (error) {
            AiError.NotConfigured -> state.copy(
                isLoading = false,
                providerUnavailable = true,
                messages = state.messages + companion(
                    "The companion model is not connected yet. No remote request was sent."
                )
            )
            AiError.ConsentRequired -> state.copy(
                isLoading = false,
                messages = state.messages + companion("Consent is required before any personal data can be sent.")
            )
            is AiError.Provider -> state.copy(
                isLoading = false,
                error = error.message,
                messages = state.messages + companion(error.message)
            )
            is AiError.Cancelled -> state.copy(
                isLoading = false,
                messages = state.messages + companion("Stopped.")
            )
        }
    }

    private fun companion(text: String) = ConversationMessage(ids.getAndIncrement(), MessageAuthor.COMPANION, text)
}
