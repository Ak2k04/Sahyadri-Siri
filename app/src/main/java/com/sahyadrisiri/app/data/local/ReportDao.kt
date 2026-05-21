package com.sahyadrisiri.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: ReportEntity)

    @Query("SELECT * FROM water_reports WHERE syncStatus = 'PENDING'")
    suspend fun getPendingReports(): List<ReportEntity>

    @Query("SELECT * FROM water_reports WHERE streamId = :streamId ORDER BY timestampMs DESC")
    fun getReportsForStream(streamId: String): Flow<List<ReportEntity>>

    @Query("UPDATE water_reports SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String)

    @Query("SELECT * FROM water_reports ORDER BY timestampMs DESC LIMIT 50")
    fun getAllReports(): Flow<List<ReportEntity>>
}
