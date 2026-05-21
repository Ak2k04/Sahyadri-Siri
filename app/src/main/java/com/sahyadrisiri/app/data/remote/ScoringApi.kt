package com.sahyadrisiri.app.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class ReportItem(
    val clarity: Int,
    val flow: String,
    val smell: String,
    val visiblePollution: Boolean,
    val pollutionNote: String,
    val ageMinutes: Int
)

data class ScoreRequest(
    val stream_id: String,
    val stream_name: String,
    val previous_score: Float?,
    val reports: List<ReportItem>
)

data class ScoreResponse(
    val stream_id: String,
    val score: Int,
    val confidence: Float,
    val status: String,
    val alert_triggered: Boolean,
    val alert_reason: String?,
    val summary: String,
    val kannada_summary: String
)

interface ScoringApi {
    @POST("score")
    suspend fun computeScore(@Body request: ScoreRequest): ScoreResponse
}
