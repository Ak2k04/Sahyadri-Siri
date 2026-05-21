package com.sahyadrisiri.app.data.remote

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.gson.Gson
import com.sahyadrisiri.app.BuildConfig
import com.sahyadrisiri.app.domain.model.WaterHealthScore
import com.sahyadrisiri.app.domain.model.WaterReport
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiAnalyzer @Inject constructor(
    private val gson: Gson
) {
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    private val systemPrompt = """
        You are an expert water quality analyst for the Western Ghats river system in India.
        You receive citizen observations of streams and springs and compute a Water Health Score.

        SCORING RULES:
        - Score range: 0 (severely polluted) to 100 (pristine)
        - Recency weight: reports from last 2 hours count 3x, last 6 hours count 2x, older count 1x
        - Clarity weight: 40% of score. Clarity 5=100pts, 4=80pts, 3=60pts, 2=30pts, 1=0pts
        - Flow weight: 20% of score. HIGH=100pts, MEDIUM=70pts, LOW=40pts
        - Smell weight: 30% of score. NONE=100pts, MILD=40pts, STRONG=0pts
        - Visible pollution: if ANY report has visiblePollution=true, cap the maximum score at 45
        - STRONG smell in ANY report in last 3 hours: this is a CRITICAL FLAG — cap score at 30
        - Minimum 2 reports required for a reliable score. With 1 report, add "(low confidence)" to alert_reason
        - If score drops more than 25 points compared to previous_score, set alert_triggered=true

        INPUT: You will receive a JSON object with:
        - stream_name: string
        - previous_score: number (last known score, null if first time)
        - reports: array of { clarity, flow, smell, visiblePollution, pollutionNote, ageMinutes }

        OUTPUT: Respond ONLY with valid JSON, no markdown, no explanation, exactly this shape:
        {
          "score": ,
          "confidence": ,
          "status": <"CLEAN" | "WARNING" | "POLLUTED">,
          "alert_triggered": ,
          "alert_reason": ,
          "summary": ,
          "kannada_summary": 
        }
    """.trimIndent()

    suspend fun analyzeStream(
        streamName: String,
        previousScore: Int?,
        reports: List<WaterReport>
    ): Result<WaterHealthScore> = runCatching {
        val currentTime = System.currentTimeMillis()
        val reportData = reports.map {
            mapOf(
                "clarity" to it.clarity,
                "flow" to it.flow.name,
                "smell" to it.smell.name,
                "visiblePollution" to it.visiblePollution,
                "pollutionNote" to it.pollutionNote,
                "ageMinutes" to (currentTime - it.timestampMs) / (1000 * 60)
            )
        }

        val inputJson = gson.toJson(
            mapOf(
                "stream_name" to streamName,
                "previous_score" to previousScore,
                "reports" to reportData
            )
        )

        val response = model.generateContent(
            content {
                text(systemPrompt)
                text("Analyze this data: $inputJson")
            }
        )

        val outputText = response.text ?: throw Exception("Gemini returned empty response")
        // Clean markdown if Gemini accidentally included it
        val cleanJson = outputText.removeSurrounding("```json", "```").trim()
        
        gson.fromJson(cleanJson, WaterHealthScore::class.java)
    }
}
