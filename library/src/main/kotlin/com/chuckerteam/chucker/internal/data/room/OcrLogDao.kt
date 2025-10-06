package com.chuckerteam.chucker.internal.data.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrLogTuple

/**
 * Data Access Object for OCR logs.
 * Provides methods to query, insert, and delete OCR log entries from the database.
 */
@Dao
internal interface OcrLogDao {
    @Query(
        "SELECT id, sessionId, timestamp, logLevel, component, " +
            "SUBSTR(message, 1, 100) as messageSummary, documentType, hasError " +
            "FROM ocr_logs ORDER BY timestamp DESC",
    )
    fun getSortedTuples(): LiveData<List<OcrLogTuple>>

    @Query(
        "SELECT id, sessionId, timestamp, logLevel, component, " +
            "SUBSTR(message, 1, 100) as messageSummary, documentType, hasError " +
            "FROM ocr_logs WHERE " +
            "(logLevel LIKE :levelQuery) AND " +
            "(component LIKE :componentQuery OR message LIKE :messageQuery OR documentType LIKE :documentTypeQuery) " +
            "ORDER BY timestamp DESC",
    )
    fun getFilteredTuples(
        levelQuery: String,
        componentQuery: String,
        messageQuery: String,
        documentTypeQuery: String,
    ): LiveData<List<OcrLogTuple>>

    @Query("SELECT * FROM ocr_logs WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getLogsBySessionId(sessionId: String): LiveData<List<OcrLog>>

    @Query("SELECT * FROM ocr_logs WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getLogsBySessionIdSync(sessionId: String): List<OcrLog>

    @Query("DELETE FROM ocr_logs WHERE sessionId = :sessionId")
    suspend fun deleteBySessionId(sessionId: String): Int

    @Query("DELETE FROM ocr_logs WHERE sessionId IN (:sessionIds)")
    suspend fun deleteBySessionIds(sessionIds: List<String>): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ocrLog: OcrLog): Long?

    @Query("DELETE FROM ocr_logs")
    suspend fun deleteAll(): Int

    @Query("SELECT * FROM ocr_logs WHERE id = :id")
    fun getById(id: Long): LiveData<OcrLog?>

    @Query("DELETE FROM ocr_logs WHERE timestamp <= :threshold")
    suspend fun deleteBefore(threshold: Long): Int

    @Query("SELECT * FROM ocr_logs")
    suspend fun getAll(): List<OcrLog>

    @Query("SELECT * FROM ocr_logs WHERE timestamp >= :timestamp")
    fun getLogsInTimeRange(timestamp: Long): List<OcrLog>

    @Query("DELETE FROM ocr_logs WHERE id IN (:selectedLogs)")
    suspend fun deleteSelected(selectedLogs: List<Long>)

    @Query("SELECT * FROM ocr_logs WHERE id IN (:selectedLogs)")
    suspend fun getSelectedLogs(selectedLogs: List<Long>): List<OcrLog>
}

