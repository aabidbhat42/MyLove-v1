package com.example.myloveapp.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Source of the current AI consent. Implementations must default every flag to false.
 * Readers must use the latest value so a settings change applies without restart.
 */
interface AiConsentStore {
    val consent: Flow<AiConsent>
    suspend fun current(): AiConsent
    suspend fun setRemoteCallsAllowed(enabled: Boolean)
    suspend fun setCycleDataAllowed(enabled: Boolean)
    suspend fun setMoodDataAllowed(enabled: Boolean)
    suspend fun setSleepDataAllowed(enabled: Boolean)
    suspend fun setMemoryDataAllowed(enabled: Boolean)
}

/**
 * In-memory store used by unit tests and as the contract for DataStore defaults.
 */
class InMemoryAiConsentStore(
    initial: AiConsent = AiConsent()
) : AiConsentStore {
    private val state = MutableStateFlow(initial)
    override val consent: Flow<AiConsent> = state.asStateFlow()
    override suspend fun current(): AiConsent = state.value

    override suspend fun setRemoteCallsAllowed(enabled: Boolean) {
        state.value = state.value.copy(remoteCallsAllowed = enabled)
    }

    override suspend fun setCycleDataAllowed(enabled: Boolean) {
        state.value = state.value.copy(cycleDataAllowed = enabled)
    }

    override suspend fun setMoodDataAllowed(enabled: Boolean) {
        state.value = state.value.copy(moodDataAllowed = enabled)
    }

    override suspend fun setSleepDataAllowed(enabled: Boolean) {
        state.value = state.value.copy(sleepDataAllowed = enabled)
    }

    override suspend fun setMemoryDataAllowed(enabled: Boolean) {
        state.value = state.value.copy(memoryDataAllowed = enabled)
    }
}

object AiConsentMapper {
    fun from(
        remote: Boolean?,
        cycle: Boolean?,
        mood: Boolean?,
        sleep: Boolean?,
        memory: Boolean?
    ): AiConsent = AiConsent(
        remoteCallsAllowed = remote ?: false,
        cycleDataAllowed = cycle ?: false,
        moodDataAllowed = mood ?: false,
        sleepDataAllowed = sleep ?: false,
        memoryDataAllowed = memory ?: false
    )
}
