package com.example.myloveapp.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.ai.AiConsent
import com.example.myloveapp.ai.AiConsentStore
import com.example.myloveapp.ai.AiTokenStore
import com.example.myloveapp.ai.ConsentPolicy
import com.example.myloveapp.ai.PersonalDataKind
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val consentStore: AiConsentStore,
    private val tokenStore: AiTokenStore
) : ViewModel() {

    val consent = consentStore.consent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AiConsent())

    val hasToken = tokenStore.hasToken
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setRemoteCallsAllowed(enabled: Boolean) {
        viewModelScope.launch { consentStore.setRemoteCallsAllowed(enabled) }
    }

    fun setCycleDataAllowed(enabled: Boolean) {
        viewModelScope.launch { consentStore.setCycleDataAllowed(enabled) }
    }

    fun setMoodDataAllowed(enabled: Boolean) {
        viewModelScope.launch { consentStore.setMoodDataAllowed(enabled) }
    }

    fun setSleepDataAllowed(enabled: Boolean) {
        viewModelScope.launch { consentStore.setSleepDataAllowed(enabled) }
    }

    fun setMemoryDataAllowed(enabled: Boolean) {
        viewModelScope.launch { consentStore.setMemoryDataAllowed(enabled) }
    }

    fun disablePersonalSharing() {
        viewModelScope.launch {
            consentStore.setCycleDataAllowed(false)
            consentStore.setMoodDataAllowed(false)
            consentStore.setSleepDataAllowed(false)
            consentStore.setMemoryDataAllowed(false)
        }
    }

    fun saveToken(token: String) {
        viewModelScope.launch { tokenStore.setToken(token) }
    }

    fun clearToken() {
        viewModelScope.launch { tokenStore.setToken(null) }
    }

    fun disclosure(kind: PersonalDataKind): String = ConsentPolicy.disclosure(kind)
}
