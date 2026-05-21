package com.sahyadrisiri.app.ui.trend

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadrisiri.app.data.remote.TrendRepository
import com.sahyadrisiri.app.domain.model.ScoreSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrendUiState(
    val snapshots: List<ScoreSnapshot> = emptyList(),
    val streamId: String = "",
    val streamName: String = "",
    val trendLabel: String = "Loading...",
    val trendSlope: Double = 0.0,
    val currentScore: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class TrendViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val trendRepository: TrendRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrendUiState())
    val uiState: StateFlow<TrendUiState> = _uiState.asStateFlow()

    init {
        val streamId = savedStateHandle.get<String>("streamId") ?: ""
        val streamName = savedStateHandle.get<String>("streamName") ?: ""
        _uiState.update { it.copy(streamId = streamId, streamName = streamName) }
        loadTrendData(streamId)
    }

    private fun loadTrendData(streamId: String) {
        viewModelScope.launch {
            try {
                val snapshots = trendRepository.getScoreHistory(streamId, 30)
                val slope = computeLinearRegressionSlope(snapshots.takeLast(7))
                val label = when {
                    slope > 0.5  -> "Improving ↗"
                    slope < -0.5 -> "Deteriorating ↘"
                    else         -> "Stable →"
                }
                val currentScore = snapshots.lastOrNull()?.score ?: 0

                _uiState.update {
                    it.copy(
                        snapshots = snapshots,
                        trendSlope = slope,
                        trendLabel = label,
                        currentScore = currentScore,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message)
                }
            }
        }
    }

    /**
     * Computes the slope of a simple linear regression on the score values.
     * Positive slope = improving, negative = deteriorating.
     * Uses the index as X (0, 1, 2, ...) and score as Y.
     */
    private fun computeLinearRegressionSlope(points: List<ScoreSnapshot>): Double {
        if (points.size < 2) return 0.0

        val n = points.size.toDouble()
        val xMean = (n - 1) / 2.0
        val yMean = points.map { it.score.toDouble() }.average()

        var numerator = 0.0
        var denominator = 0.0

        points.forEachIndexed { i, snapshot ->
            val xDiff = i - xMean
            val yDiff = snapshot.score - yMean
            numerator += xDiff * yDiff
            denominator += xDiff * xDiff
        }

        return if (denominator == 0.0) 0.0 else numerator / denominator
    }
}
