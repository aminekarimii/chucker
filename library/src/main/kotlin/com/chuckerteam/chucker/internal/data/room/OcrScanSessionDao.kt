package com.chuckerteam.chucker.internal.data.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.data.entity.OcrScanSessionTuple

/**
 * Data Access Object for OCR scan sessions.
 * Provides methods to query, insert, update, and delete scan sessions.
 */
@Dao
internal interface OcrScanSessionDao {
    @Query(
        "SELECT sessionId, startTimestamp, endTimestamp, documentType, status, logCount " +
            "FROM ocr_scan_sessions ORDER BY startTimestamp DESC",
    )
    fun getSortedTuples(): LiveData<List<OcrScanSessionTuple>>

    @Query(
        "SELECT sessionId, startTimestamp, endTimestamp, documentType, status, logCount " +
            "FROM ocr_scan_sessions WHERE " +
            "(status LIKE :statusQuery) AND " +
            "(documentType LIKE :documentTypeQuery OR sessionId LIKE :sessionIdQuery) " +
            "ORDER BY startTimestamp DESC",
    )
    fun getFilteredTuples(
        statusQuery: String,
        documentTypeQuery: String,
        sessionIdQuery: String,
    ): LiveData<List<OcrScanSessionTuple>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: OcrScanSession)

    @Query("UPDATE ocr_scan_sessions SET endTimestamp = :endTimestamp, status = :status, resultCode = :resultCode, statusCode = :statusCode, errorMessage = :errorMessage WHERE sessionId = :sessionId")
    suspend fun updateSessionEnd(
        sessionId: String,
        endTimestamp: Long,
        status: String,
        resultCode: Int?,
        statusCode: String?,
        errorMessage: String?,
    )

    @Query("UPDATE ocr_scan_sessions SET logCount = logCount + 1 WHERE sessionId = :sessionId")
    suspend fun incrementLogCount(sessionId: String)

    @Query("DELETE FROM ocr_scan_sessions")
    suspend fun deleteAll(): Int

    @Query("SELECT * FROM ocr_scan_sessions WHERE sessionId = :sessionId")
    fun getById(sessionId: String): LiveData<OcrScanSession?>

    @Query("DELETE FROM ocr_scan_sessions WHERE startTimestamp <= :threshold")
    suspend fun deleteBefore(threshold: Long): Int

    @Query("SELECT * FROM ocr_scan_sessions")
    suspend fun getAll(): List<OcrScanSession>

    @Query("SELECT * FROM ocr_scan_sessions WHERE startTimestamp >= :timestamp")
    fun getSessionsInTimeRange(timestamp: Long): List<OcrScanSession>

    @Query("DELETE FROM ocr_scan_sessions WHERE sessionId IN (:selectedSessions)")
    suspend fun deleteSelected(selectedSessions: List<String>)

    @Query("SELECT * FROM ocr_scan_sessions WHERE sessionId IN (:selectedSessions)")
    suspend fun getSelectedSessions(selectedSessions: List<String>): List<OcrScanSession>

    @Query("SELECT COUNT(*) FROM ocr_scan_sessions WHERE status = 'IN_PROGRESS'")
    suspend fun getInProgressCount(): Int

    @Query("SELECT sessionId FROM ocr_scan_sessions WHERE status = 'IN_PROGRESS' ORDER BY startTimestamp DESC LIMIT 1")
    suspend fun getLatestInProgressSessionId(): String?

    @Transaction
    @Query("SELECT * FROM ocr_scan_sessions WHERE sessionId = :sessionId")
    suspend fun getSessionWithLogs(sessionId: String): OcrScanSession?
}

