package com.sahyadrisiri.app.domain.model

data class StreamPoint(val lat: Double, val lng: Double)

data class Stream(
    val id: String = "",
    val name: String = "",
    val district: String = "",
    val polyline: List<StreamPoint> = emptyList(),
    val healthScore: Int = 100,
    val scoreStatus: String = "CLEAN",
    val confidence: Float = 0f,
    val alertTriggered: Boolean = false,
    val alertReason: String? = null,
    val summary: String = "",
    val kannadaSummary: String = "",
    val lastScoredMs: Long = 0L,
    val reportCount: Int = 0
) {
    fun polylineColor(): Long = when {
        healthScore >= 80 -> 0xFF1565C0
        healthScore >= 50 -> 0xFFF57C00
        else              -> 0xFF5D4037
    }

    fun statusLabel(): String = when (scoreStatus) {
        "CLEAN"    -> "Clean"
        "WARNING"  -> "Warning"
        "POLLUTED" -> "Polluted"
        else       -> "Unknown"
    }
}
