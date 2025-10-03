package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrLogTuple
import com.chuckerteam.chucker.internal.data.room.ChuckerDatabase
import com.chuckerteam.chucker.internal.support.distinctUntilChanged

/**
 * Database implementation of [OcrLogRepository] using Room.
 * Handles all database operations for OCR logs.
 */
internal class OcrLogDatabaseRepository(
    private val database: ChuckerDatabase,
) : OcrLogRepository {
    private val ocrLogDao get() = database.ocrLogDao()

    override fun getFilteredOcrLogTuples(
        level: String,
        searchQuery: String,
    ): LiveData<List<OcrLogTuple>> {
        val levelQuery = if (level.isNotEmpty()) "$level%" else "%"
        val query = if (searchQuery.isNotEmpty()) "%$searchQuery%" else "%"
        return ocrLogDao.getFilteredTuples(
            levelQuery = levelQuery,
            componentQuery = query,
            messageQuery = query,
            documentTypeQuery = query,
        )
    }

    override fun getOcrLog(ocrLogId: Long): LiveData<OcrLog?> =
        ocrLogDao
            .getById(ocrLogId)
            .distinctUntilChanged { old, new -> old?.hasTheSameContent(new) != false }

    override fun getSortedOcrLogTuples(): LiveData<List<OcrLogTuple>> = ocrLogDao.getSortedTuples()

    override suspend fun deleteAllOcrLogs() {
        ocrLogDao.deleteAll()
    }

    override suspend fun insertOcrLog(ocrLog: OcrLog) {
        val id = ocrLogDao.insert(ocrLog)
        ocrLog.id = id ?: 0
    }

    override suspend fun deleteOldOcrLogs(threshold: Long) {
        ocrLogDao.deleteBefore(threshold)
    }

    override suspend fun getAllOcrLogs(): List<OcrLog> = ocrLogDao.getAll()

    override fun getOcrLogsInTimeRange(minTimestamp: Long?): List<OcrLog> {
        val timestamp = minTimestamp ?: 0L
        return ocrLogDao.getLogsInTimeRange(timestamp)
    }

    override suspend fun deleteSelectedOcrLogs(selectedLogs: List<Long>) {
        ocrLogDao.deleteSelected(selectedLogs)
    }

    override suspend fun getSelectedOcrLogs(selectedLogs: List<Long>): List<OcrLog> =
        ocrLogDao.getSelectedLogs(selectedLogs)
}

