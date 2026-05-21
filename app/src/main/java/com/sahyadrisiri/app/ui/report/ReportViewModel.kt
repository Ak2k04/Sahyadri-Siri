package com.sahyadrisiri.app.ui.report

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadrisiri.app.data.auth.AuthRepository
import com.sahyadrisiri.app.data.location.LocationHelper
import com.sahyadrisiri.app.data.remote.ReportRepository
import com.sahyadrisiri.app.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportFormState(
    val streamId: String = "",
    val streamName: String = "",
    val clarity: Int = 3,
    val flow: FlowLevel = FlowLevel.MEDIUM,
    val smell: SmellLevel = SmellLevel.NONE,
    val visiblePollution: Boolean = false,
    val pollutionNote: String = "",
    val photoUri: String? = null,
    val isAnonymous: Boolean = false,
    val isLocating: Boolean = false,
    val isSubmitting: Boolean = false,
    val locationLabel: String = "Tap to detect location",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val submitSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val locationHelper: LocationHelper,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(ReportFormState())
    val state: StateFlow<ReportFormState> = _state.asStateFlow()

    init {
        val streamId = savedStateHandle.get<String>("streamId") ?: ""
        val streamName = savedStateHandle.get<String>("streamName") ?: ""
        val latStr = savedStateHandle.get<String>("lat") ?: "0.0"
        val lngStr = savedStateHandle.get<String>("lng") ?: "0.0"
        val latVal = latStr.toDoubleOrNull() ?: 0.0
        val lngVal = lngStr.toDoubleOrNull() ?: 0.0

        _state.value = _state.value.copy(
            streamId = streamId,
            streamName = streamName,
            lat = latVal,
            lng = lngVal,
            locationLabel = if (latVal != 0.0) "Stream Location (Pre-filled)" else "Tap to detect location"
        )
    }

    fun onStreamNameChange(v: String) { _state.value = _state.value.copy(streamName = v) }
    
    fun onDefaultRiverSelected(river: DefaultRiver) {
        _state.value = _state.value.copy(
            streamId = river.name.lowercase().replace(" ", "-"),
            streamName = river.name,
            lat = river.lat,
            lng = river.lng,
            locationLabel = "Pre-filled (${river.name} Target)"
        )
    }
    fun onClarityChange(v: Int) { _state.value = _state.value.copy(clarity = v) }
    fun onFlowChange(v: FlowLevel) { _state.value = _state.value.copy(flow = v) }
    fun onSmellChange(v: SmellLevel) { _state.value = _state.value.copy(smell = v) }
    fun onPollutionToggle() { _state.value = _state.value.copy(visiblePollution = !_state.value.visiblePollution) }
    fun onPollutionNoteChange(v: String) { _state.value = _state.value.copy(pollutionNote = v) }
    fun onPhotoTaken(uri: String) { _state.value = _state.value.copy(photoUri = uri) }
    fun onAnonymousToggle() { _state.value = _state.value.copy(isAnonymous = !_state.value.isAnonymous) }

    fun fetchLocation() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLocating = true, locationLabel = "Detecting...")
            locationHelper.getCurrentLocation()
                .onSuccess { loc ->
                    _state.value = _state.value.copy(
                        lat = loc.lat, lng = loc.lng, isLocating = false,
                        locationLabel = "%.4f, %.4f".format(loc.lat, loc.lng)
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLocating = false,
                        locationLabel = "Location failed",
                        errorMessage = e.message
                    )
                }
        }
    }

    fun submitReport() {
        val s = _state.value
        if (s.streamName.isBlank()) {
            _state.value = s.copy(errorMessage = "Please enter the stream name")
            return
        }
        if (s.lat == 0.0) {
            _state.value = s.copy(errorMessage = "Please detect your location first")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isSubmitting = true)
            val report = WaterReport(
                streamId = s.streamId,
                streamName = s.streamName,
                clarity = s.clarity,
                flow = s.flow,
                smell = s.smell,
                visiblePollution = s.visiblePollution,
                pollutionNote = s.pollutionNote,
                photoUri = s.photoUri,
                latitude = s.lat,
                longitude = s.lng,
                isAnonymous = s.isAnonymous,
                reporterUid = authRepository.currentUid() ?: "anon"
            )
            reportRepository.submitReport(report)
            _state.value = _state.value.copy(isSubmitting = false, submitSuccess = true)
        }
    }

    fun clearError() { _state.value = _state.value.copy(errorMessage = null) }
    fun resetForm() { _state.value = ReportFormState() }
}