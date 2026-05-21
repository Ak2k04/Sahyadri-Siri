package com.sahyadrisiri.app.ui.reportslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.sahyadrisiri.app.data.local.ReportDao
import com.sahyadrisiri.app.domain.model.FlowLevel
import com.sahyadrisiri.app.domain.model.SmellLevel
import com.sahyadrisiri.app.domain.model.WaterReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ReportsListUiState(
    val reports: List<WaterReport> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class ReportsListViewModel @Inject constructor(
    private val reportDao: ReportDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsListUiState())
    val uiState: StateFlow<ReportsListUiState> = _uiState.asStateFlow()

    private val firestore = Firebase.firestore

    init {
        observeReports()
    }

    private fun observeReports() {
        val localReportsFlow = reportDao.getAllReports()
            .map { list -> list.map { it.toDomain() } }
            .catch { emit(emptyList()) }

        val remoteReportsFlow = callbackFlow {
            val subscription = firestore.collection("reports")
                .orderBy("timestampMs", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        // Don't close if local is still working, just send empty list
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val reports = snapshot.documents.mapNotNull { doc ->
                            runCatching {
                                WaterReport(
                                    id = doc.getString("id") ?: doc.id,
                                    streamId = doc.getString("streamId") ?: "",
                                    streamName = doc.getString("streamName") ?: "Unknown Stream",
                                    clarity = (doc.getLong("clarity") ?: 3L).toInt(),
                                    flow = FlowLevel.valueOf(doc.getString("flow") ?: "MEDIUM"),
                                    smell = SmellLevel.valueOf(doc.getString("smell") ?: "NONE"),
                                    visiblePollution = doc.getBoolean("visiblePollution") ?: false,
                                    pollutionNote = doc.getString("pollutionNote") ?: "",
                                    photoUri = doc.getString("photoUri"),
                                    latitude = doc.getDouble("latitude") ?: 0.0,
                                    longitude = doc.getDouble("longitude") ?: 0.0,
                                    isAnonymous = doc.getBoolean("isAnonymous") ?: false,
                                    reporterUid = doc.getString("reporterUid") ?: "anon",
                                    timestampMs = doc.getLong("timestampMs") ?: System.currentTimeMillis()
                                )
                            }.getOrNull()
                        }
                        trySend(reports)
                    }
                }
            awaitClose { subscription.remove() }
        }.catch { emit(emptyList()) }

        combine(localReportsFlow, remoteReportsFlow) { local, remote ->
            val merged = (local + remote).distinctBy { it.id }.sortedByDescending { it.timestampMs }
            merged
        }
        .onEach { reports ->
            _uiState.update { it.copy(reports = reports, isLoading = false) }
        }
        .catch { e ->
            _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
        }
        .launchIn(viewModelScope)
    }
}
