package com.sahyadrisiri.app.domain.model

import java.util.UUID

enum class FlowLevel { HIGH, MEDIUM, LOW }
enum class SmellLevel { NONE, MILD, STRONG }
enum class SyncStatus { PENDING, SYNCED, FAILED }

data class WaterReport(
    val id: String = UUID.randomUUID().toString(),
    val streamId: String = "",
    val streamName: String = "",
    val clarity: Int = 3,
    val flow: FlowLevel = FlowLevel.MEDIUM,
    val smell: SmellLevel = SmellLevel.NONE,
    val visiblePollution: Boolean = false,
    val pollutionNote: String = "",
    val photoUri: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isAnonymous: Boolean = false,
    val reporterUid: String = "",
    val timestampMs: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING
)