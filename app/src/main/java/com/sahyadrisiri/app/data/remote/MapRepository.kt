package com.sahyadrisiri.app.data.remote

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.sahyadrisiri.app.domain.model.Stream
import com.sahyadrisiri.app.domain.model.StreamPoint
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MapRepository @Inject constructor() {

    private val firestore = Firebase.firestore

    fun observeAllStreams(): Flow<List<Stream>> = callbackFlow {
        val listener = firestore.collection("streams")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val streams = snapshot.documents.mapNotNull { doc ->
                    runCatching {
                        @Suppress("UNCHECKED_CAST")
                        val rawPolyline = doc.get("polyline") as? List<Map<String, Any>>
                            ?: emptyList()
                        val parsedPolyline = rawPolyline.map { pt ->
                            val latVal = (pt["lat"] as? Number)?.toDouble() ?: 0.0
                            val lngVal = (pt["lng"] as? Number)?.toDouble() ?: 0.0
                            StreamPoint(latVal, lngVal)
                        }
                        val fallbackLat = doc.getDouble("latitude") ?: doc.getDouble("lat") ?: 0.0
                        val fallbackLng = doc.getDouble("longitude") ?: doc.getDouble("lng") ?: 0.0
                        
                        Stream(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            district = doc.getString("district") ?: "",
                            polyline = if (parsedPolyline.isNotEmpty()) {
                                parsedPolyline
                            } else if (fallbackLat != 0.0) {
                                listOf(StreamPoint(fallbackLat, fallbackLng))
                            } else {
                                emptyList()
                            },
                            healthScore = (doc.getLong("healthScore") ?: 100L).toInt(),
                            scoreStatus = doc.getString("scoreStatus") ?: "CLEAN",
                            confidence = (doc.getDouble("confidence") ?: 1.0).toFloat(),
                            alertTriggered = doc.getBoolean("alertTriggered") ?: false,
                            alertReason = doc.getString("alertReason"),
                            summary = doc.getString("summary") ?: "",
                            kannadaSummary = doc.getString("kannadaSummary") ?: "",
                            lastScoredMs = doc.getLong("lastScoredMs") ?: 0L,
                            reportCount = (doc.getLong("reportCount") ?: 0L).toInt()
                        )
                    }.getOrNull()
                }
                trySend(streams)
            }
        awaitClose { listener.remove() }
    }
}
