package com.example.myloveapp.islam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PrayerUiState(
    val settings: PrayerSettings = PrayerSettings(),
    val result: PrayerDayResult = PrayerDayResult.Unavailable("Enter a latitude and longitude, or turn on device location."),
    val notice: String? = null
)

@HiltViewModel
class PrayerTimesViewModel @Inject constructor(
    private val preferences: UserPreferences,
    private val locations: DeviceLocationReader,
    private val calculator: PrayerCalculator
) : ViewModel() {
    private val _state = MutableStateFlow(PrayerUiState())
    val state: StateFlow<PrayerUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.prayerSettings.collect { settings ->
                publish(settings, _state.value.notice)
            }
        }
    }

    fun setMethod(method: PrayerCalculationMethod) {
        viewModelScope.launch { preferences.setPrayerMethod(method) }
    }

    fun setAsr(method: AsrJuristicMethod) {
        viewModelScope.launch { preferences.setAsrMethod(method) }
    }

    fun setUseDeviceLocation(enabled: Boolean) {
        viewModelScope.launch { preferences.setUseDeviceLocation(enabled) }
    }

    fun setManualCoordinates(latitude: String, longitude: String) {
        viewModelScope.launch { preferences.setManualCoordinates(latitude, longitude) }
    }

    fun onLocationPermissionDenied() {
        _state.value = _state.value.copy(
            notice = "Location permission was not granted. Enter latitude and longitude instead."
        )
    }

    fun clearNotice() {
        _state.value = _state.value.copy(notice = null)
    }

    private fun publish(settings: PrayerSettings, notice: String?) {
        val zone = ZoneId.systemDefault()
        val device = if (settings.useDeviceLocation) locations.lastKnown() else null
        val result = calculator.calculate(
            settings = settings,
            deviceLocation = device,
            date = LocalDate.now(zone),
            zone = zone,
            locale = Locale.getDefault()
        )
        _state.value = PrayerUiState(settings = settings, result = result, notice = notice)
    }
}
