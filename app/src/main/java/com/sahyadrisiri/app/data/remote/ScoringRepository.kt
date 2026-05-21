package com.sahyadrisiri.app.data.remote

import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.sahyadrisiri.app.domain.model.DefaultRivers
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScoringRepository @Inject constructor(
    private val scoringApi: ScoringApi
) {
    private val firestore = Firebase.firestore

    suspend fun recomputeStreamScore(streamId: String, streamName: String): Result<ScoreResponse> =
        runCatching {
            val sixHoursAgo = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(6)

            val snapshot = firestore.collection("reports")
                .whereEqualTo("streamId", streamId)
                .whereGreaterThan("timestampMs", sixHoursAgo)
                .orderBy("timestampMs")
                .get()
                .await()

            if (snapshot.isEmpty) throw Exception("No recent reports for this stream")

            val nowMs = System.currentTimeMillis()
            val reportItems = snapshot.documents.mapNotNull { doc ->
                val ts = doc.getLong("timestampMs") ?: return@mapNotNull null
                val ageMinutes = TimeUnit.MILLISECONDS.toMinutes(nowMs - ts).toInt()
                ReportItem(
                    clarity = (doc.getLong("clarity") ?: 3).toInt(),
                    flow = doc.getString("flow") ?: "MEDIUM",
                    smell = doc.getString("smell") ?: "NONE",
                    visiblePollution = doc.getBoolean("visiblePollution") ?: false,
                    pollutionNote = doc.getString("pollutionNote") ?: "",
                    ageMinutes = ageMinutes
                )
            }

            val previousScoreDoc = firestore.collection("streams")
                .document(streamId)
                .get()
                .await()

            val previousScore = if (previousScoreDoc.exists()) {
                previousScoreDoc.getDouble("healthScore")?.toFloat()
            } else {
                null
            }

            val request = ScoreRequest(
                stream_id = streamId,
                stream_name = streamName,
                previous_score = previousScore,
                reports = reportItems
            )

            val response = scoringApi.computeScore(request)

            val defaultRiver = DefaultRivers.list.find {
                it.name.lowercase().replace(" ", "-") == streamId ||
                it.name.lowercase().contains(streamName.lowercase()) ||
                streamName.lowercase().contains(it.name.lowercase())
            }

            val updateData = mutableMapOf<String, Any>(
                "healthScore" to response.score,
                "scoreStatus" to response.status,
                "confidence" to response.confidence,
                "alertTriggered" to response.alert_triggered,
                "alertReason" to (response.alert_reason ?: ""),
                "summary" to response.summary,
                "kannadaSummary" to response.kannada_summary,
                "lastScoredMs" to System.currentTimeMillis()
            )

            if (!previousScoreDoc.exists()) {
                updateData["name"] = streamName
                if (defaultRiver != null) {
                    updateData["district"] = defaultRiver.district
                    updateData["latitude"] = defaultRiver.lat
                    updateData["longitude"] = defaultRiver.lng
                    updateData["polyline"] = listOf(
                        mapOf("lat" to defaultRiver.lat, "lng" to defaultRiver.lng)
                    )
                } else {
                    updateData["district"] = "Western Ghats"
                    val firstReportDoc = snapshot.documents.firstOrNull()
                    if (firstReportDoc != null) {
                        val lat = firstReportDoc.getDouble("latitude") ?: 0.0
                        val lng = firstReportDoc.getDouble("longitude") ?: 0.0
                        updateData["latitude"] = lat
                        updateData["longitude"] = lng
                        updateData["polyline"] = listOf(
                            mapOf("lat" to lat, "lng" to lng)
                        )
                    }
                }
            }

            firestore.collection("streams")
                .document(streamId)
                .set(updateData, SetOptions.merge())
                .await()

            response
        }
}
