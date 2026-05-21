package com.sahyadrisiri.app.data.remote

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.sahyadrisiri.app.data.local.SahyadriDatabase
import com.sahyadrisiri.app.domain.model.SyncStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await

@HiltWorker
class ReportSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: SahyadriDatabase,
    private val scoringRepository: ScoringRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val dao = db.reportDao()
        val pending = dao.getPendingReports()
        if (pending.isEmpty()) return Result.success()

        val firestore = Firebase.firestore
        var anyFailed = false

        pending.forEach { entity ->
            runCatching {
                val data = mapOf(
                    "id" to entity.id,
                    "streamId" to entity.streamId,
                    "streamName" to entity.streamName,
                    "clarity" to entity.clarity,
                    "flow" to entity.flow,
                    "smell" to entity.smell,
                    "visiblePollution" to entity.visiblePollution,
                    "pollutionNote" to entity.pollutionNote,
                    "photoUri" to entity.photoUri,
                    "latitude" to entity.latitude,
                    "longitude" to entity.longitude,
                    "isAnonymous" to entity.isAnonymous,
                    "reporterUid" to if (entity.isAnonymous) "anonymous" else entity.reporterUid,
                    "timestampMs" to entity.timestampMs
                )
                firestore.collection("reports")
                    .document(entity.id)
                    .set(data)
                    .await()
                dao.updateSyncStatus(entity.id, SyncStatus.SYNCED.name)
                
                // Trigger Gemini to score the stream!
                scoringRepository.recomputeStreamScore(entity.streamId, entity.streamName)
            }.onFailure {
                dao.updateSyncStatus(entity.id, SyncStatus.FAILED.name)
                anyFailed = true
            }
        }
        return if (anyFailed) Result.retry() else Result.success()
    }
}
