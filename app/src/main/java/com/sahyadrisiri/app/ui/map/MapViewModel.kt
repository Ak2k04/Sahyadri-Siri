package com.sahyadrisiri.app.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadrisiri.app.data.remote.MapRepository
import com.sahyadrisiri.app.domain.model.Stream
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class MapUiState(
    val streams: List<Stream> = emptyList(),
    val selectedStreamIds: Set<String> = emptySet(),
    val selectedStream: Stream? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init { observeStreams() }

    private fun observeStreams() {
        mapRepository.observeAllStreams()
            .onEach { streams ->
                _uiState.update { it.copy(streams = streams, isLoading = false) }
            }
            .catch { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
            .launchIn(viewModelScope)
    }

    fun toggleStreamVisibility(streamId: String) {
        _uiState.update { state ->
            val newSet = if (state.selectedStreamIds.contains(streamId)) {
                state.selectedStreamIds - streamId
            } else {
                state.selectedStreamIds + streamId
            }
            state.copy(selectedStreamIds = newSet)
        }
    }

    fun onStreamSelected(stream: Stream) {
        _uiState.update { it.copy(selectedStream = stream) }
    }

    fun onBottomSheetDismissed() {
        _uiState.update { it.copy(selectedStream = null) }
    }
}
