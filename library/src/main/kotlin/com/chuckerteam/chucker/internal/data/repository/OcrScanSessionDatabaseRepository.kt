package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.data.entity.OcrScanSessionTuple
import com.chuckerteam.chucker.internal.data.room.ChuckerDatabase
import com.chuckerteam.chucker.internal.support.distinctUntilChanged

/**
 * Database implementation of [OcrScanSessionRepository] using Room.
 * Handles all database operations for OCR scan sessions.
 */
internal class OcrScanSessionDatabaseRepository(
    private val database: ChuckerDatabase,
) : OcrScanSessionRepository {
    private val sessionDao get() = database.ocrScanSessionDao()
    private val logDao get() = database.ocrLogDao()

    override fun getFilteredSessionTuples(
        status: String,
        searchQuery: String,
    ): LiveData<List<OcrScanSessionTuple>> {
        val statusQuery = if (status.isNotEmpty()) "$status%" else "%"
        val query = if (searchQuery.isNotEmpty()) "%$searchQuery%" else "%"
        return sessionDao.getFilteredTuples(
            statusQuery = statusQuery,
            documentTypeQuery = query,
            sessionIdQuery = query,
        )
    }

    override fun getSession(sessionId: String): LiveData<OcrScanSession?> =
        sessionDao
            .getById(sessionId)
            .distinctUntilChanged { old, new -> old?.hasTheSameContent(new) != false }

    override fun getSortedSessionTuples(): LiveData<List<OcrScanSessionTuple>> = sessionDao.getSortedTuples()

    override suspend fun deleteAllSessions() {
        sessionDao.deleteAll()
        logDao.deleteAll()
    }

    override suspend fun insertSession(session: OcrScanSession) {
        sessionDao.insert(session)
    }

    override suspend fun updateSessionEnd(
        sessionId: String,
        endTimestamp: Long,
        status: String,
        resultCode: Int?,
        statusCode: String?,
        errorMessage: String?,
    ) {
        sessionDao.updateSessionEnd(sessionId, endTimestamp, status, resultCode, statusCode, errorMessage)
    }

    override suspend fun incrementLogCount(sessionId: String) {
        sessionDao.incrementLogCount(sessionId)
    }

    override suspend fun deleteOldSessions(threshold: Long) {
        sessionDao.deleteBefore(threshold)
        logDao.deleteBefore(threshold)
    }

    override suspend fun getAllSessions(): List<OcrScanSession> = sessionDao.getAll()

    override fun getSessionsInTimeRange(minTimestamp: Long?): List<OcrScanSession> {
        val timestamp = minTimestamp ?: 0L
        return sessionDao.getSessionsInTimeRange(timestamp)
    }

    override suspend fun deleteSelectedSessions(selectedSessions: List<String>) {
        sessionDao.deleteSelected(selectedSessions)
        logDao.deleteBySessionIds(selectedSessions)
    }

    override suspend fun getSelectedSessions(selectedSessions: List<String>): List<OcrScanSession> =
        sessionDao.getSelectedSessions(selectedSessions)

    override suspend fun getInProgressCount(): Int = sessionDao.getInProgressCount()

    override suspend fun getLatestInProgressSessionId(): String? = sessionDao.getLatestInProgressSessionId()

    override fun getSessionLogs(sessionId: String): LiveData<List<OcrLog>> = logDao.getLogsBySessionId(sessionId)

    override suspend fun getSessionLogsSync(sessionId: String): List<OcrLog> = logDao.getLogsBySessionIdSync(sessionId)
}

