package com.sahyadrisiri.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sahyadrisiri.app.domain.model.FlowLevel
import com.sahyadrisiri.app.domain.model.SmellLevel
import com.sahyadrisiri.app.domain.model.SyncStatus
import com.sahyadrisiri.app.domain.model.WaterReport

@Entity(tableName = "water_reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val streamId: String,
    val streamName: String,
    val clarity: Int,
    val flow: String,
    val smell: String,
    val visiblePollution: Boolean,
    val pollutionNote: String,
    val photoUri: String?,
    val latitude: Double,
    val longitude: Double,
    val isAnonymous: Boolean,
    val reporterUid: String,
    val timestampMs: Long,
    val syncStatus: String
) {
    fun toDomain() = WaterReport(
        id = id, streamId = streamId, streamName = streamName,
        clarity = clarity, flow = FlowLevel.valueOf(flow),
        smell = SmellLevel.valueOf(smell),
        visiblePollution = visiblePollution, pollutionNote = pollutionNote,
        photoUri = photoUri, latitude = latitude, longitude = longitude,
        isAnonymous = isAnonymous, reporterUid = reporterUid,
        timestampMs = timestampMs, syncStatus = SyncStatus.valueOf(syncStatus)
    )
}

fun WaterReport.toEntity() = ReportEntity(
    id = id, streamId = streamId, streamName = streamName,
    clarity = clarity, flow = flow.name, smell = smell.name,
    visiblePollution = visiblePollution, pollutionNote = pollutionNote,
    photoUri = photoUri, latitude = latitude, longitude = longitude,
    isAnonymous = isAnonymous, reporterUid = reporterUid,
    timestampMs = timestampMs, syncStatus = syncStatus.name
)
