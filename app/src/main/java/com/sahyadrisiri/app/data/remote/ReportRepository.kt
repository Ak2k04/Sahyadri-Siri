package com.sahyadrisiri.app.data.remote

import android.content.Context
import androidx.work.*
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.sahyadrisiri.app.data.local.ReportDao
import com.sahyadrisiri.app.data.local.toEntity
import com.sahyadrisiri.app.domain.model.SyncStatus
import com.sahyadrisiri.app.domain.model.WaterReport
import com.sahyadrisiri.app.domain.privacy.AnonymousReportSanitizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import java.util.concurrent.TimeUnit

@Singleton
class ReportRepository @Inject constructor(
    private val reportDao: ReportDao,
    @ApplicationContext private val context: Context
) {
    private val firestore = Firebase.firestore

    suspend fun submitReport(report: WaterReport) {
        // Apply privacy sanitization for anonymous reports
        val finalReport = if (report.isAnonymous) {
            AnonymousReportSanitizer.sanitize(report)
        } else {
            report
        }
        reportDao.insert(finalReport.toEntity())
        enqueueSyncWork()
    }

    private fun enqueueSyncWork() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val syncRequest = OneTimeWorkRequestBuilder<ReportSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30_000, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("report_sync", ExistingWorkPolicy.APPEND_OR_REPLACE, syncRequest)
    }
}
