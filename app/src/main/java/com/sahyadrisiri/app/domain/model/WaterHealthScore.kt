package com.sahyadrisiri.app.domain.model

data class WaterHealthScore(
    val score: Int,
    val confidence: String, // e.g. "High", "Low (1 report)"
    val status: String, // CLEAN, WARNING, POLLUTED
    val alert_triggered: Boolean,
    val alert_reason: String?,
    val summary: String,
    val kannada_summary: String
)
