package com.sahyadrisiri.app.domain.model

/**
 * A single health score snapshot for trend visualization.
 * Stored in Firestore under streams/{streamId}/snapshots.
 */
data class ScoreSnapshot(
    val timestampMs: Long = 0L,
    val score: Int = 0
)
