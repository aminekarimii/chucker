package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.data.entity.OcrScanSessionTuple

/**
 * Repository interface for OCR scan session operations.
 * Defines all the operations needed to manage scan sessions in the Chucker library.
 */
internal interface OcrScanSessionRepository {
    suspend fun insertSession(session: OcrScanSession)

    suspend fun updateSessionEnd(
        sessionId: String,
        endTimestamp: Long,
        status: String,
        resultCode: Int?,
        statusCode: String?,
        errorMessage: String?,
    )

    suspend fun incrementLogCount(sessionId: String)

    suspend fun deleteOldSessions(threshold: Long)

    suspend fun deleteAllSessions()

    fun getSortedSessionTuples(): LiveData<List<OcrScanSessionTuple>>

    fun getFilteredSessionTuples(
        status: String,
        searchQuery: String,
    ): LiveData<List<OcrScanSessionTuple>>

    fun getSession(sessionId: String): LiveData<OcrScanSession?>

    suspend fun getAllSessions(): List<OcrScanSession>

    fun getSessionsInTimeRange(minTimestamp: Long?): List<OcrScanSession>

    suspend fun deleteSelectedSessions(selectedSessions: List<String>)

    suspend fun getSelectedSessions(selectedSessions: List<String>): List<OcrScanSession>

    suspend fun getInProgressCount(): Int

    suspend fun getLatestInProgressSessionId(): String?

    fun getSessionLogs(sessionId: String): LiveData<List<OcrLog>>

    suspend fun getSessionLogsSync(sessionId: String): List<OcrLog>
}

