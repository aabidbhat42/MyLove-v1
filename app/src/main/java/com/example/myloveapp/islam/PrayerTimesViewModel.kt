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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class PrayerUiState(
    val settings: PrayerSettings = PrayerSettings(),
    val result: PrayerDayResult = PrayerDayResult.Unavailable("Enter a latitude and longitude, or turn on device location."),
    val notice: String? = null,
    val searching: Boolean = false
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
            preferences.prayerSettings.collectLatest { settings ->
                resolve(settings, _state.value.notice)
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

    fun refresh() {
        viewModelScope.launch { resolve(_state.value.settings, null) }
    }

    fun onLocationPermissionDenied() {
        _state.value = _state.value.copy(
            searching = false,
            notice = "Location permission was not granted. Save latitude and longitude instead."
        )
    }

    fun clearNotice() {
        _state.value = _state.value.copy(notice = null)
    }

    private suspend fun resolve(settings: PrayerSettings, notice: String?) {
        if (!settings.useDeviceLocation) {
            publish(settings, null, notice, searching = false)
            return
        }
        _state.value = _state.value.copy(settings = settings, searching = true, notice = notice)
        when (val read = locations.resolve()) {
            is LocationRead.Found -> publish(settings, read.point, notice, searching = false)
            LocationRead.PermissionDenied -> publish(
                settings,
                null,
                "Location permission is off. Allow approximate or precise location, or save coordinates below.",
                searching = false
            )
            LocationRead.ServicesDisabled -> publish(
                settings,
                null,
                "This phone's location services are off. Turn them on in system settings, or save coordinates below.",
                searching = false
            )
            LocationRead.Unavailable -> publish(
                settings,
                null,
                "No location fix yet. Move near a window and try again, or save coordinates below.",
                searching = false
            )
        }
    }

    private fun publish(settings: PrayerSettings, device: GeoPoint?, notice: String?, searching: Boolean) {
        val zone = ZoneId.systemDefault()
        val result = calculator.calculate(
            settings = settings,
            deviceLocation = device,
            date = LocalDate.now(zone),
            zone = zone,
            locale = Locale.getDefault()
        )
        _state.value = PrayerUiState(settings = settings, result = result, notice = notice, searching = searching)
    }
}
