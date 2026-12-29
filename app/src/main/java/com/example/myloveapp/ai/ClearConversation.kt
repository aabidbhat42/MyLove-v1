package com.example.myloveapp.ai

import kotlinx.coroutines.CancellationException

/**
 * Deletes companion transcript rows only. Callers must not clear the screen
 * unless this returns an empty message list.
 */
suspend fun clearCompanionTranscript(
    store: ConversationStore,
    state: CompanionState,
    resetIds: () -> Unit
): CompanionState {
    return try {
        store.clear()
        resetIds()
        CompanionState(historyReady = true)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        state.copy(error = "The conversation could not be cleared.")
    }
}

suspend fun onClearDialogResult(
    confirmed: Boolean,
    store: ConversationStore,
    state: CompanionState,
    resetIds: () -> Unit
): CompanionState {
    if (!confirmed) return state
    return clearCompanionTranscript(store, state, resetIds)
}
