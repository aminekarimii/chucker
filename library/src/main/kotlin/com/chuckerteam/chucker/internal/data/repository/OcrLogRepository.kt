package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrLogTuple

/**
 * Repository interface for OCR log operations.
 * Defines all the operations needed to manage OCR logs in the Chucker library.
 */
internal interface OcrLogRepository {
    suspend fun insertOcrLog(ocrLog: OcrLog)

    suspend fun deleteOldOcrLogs(threshold: Long)

    suspend fun deleteAllOcrLogs()

    fun getSortedOcrLogTuples(): LiveData<List<OcrLogTuple>>

    fun getFilteredOcrLogTuples(
        level: String,
        searchQuery: String,
    ): LiveData<List<OcrLogTuple>>

    fun getOcrLog(ocrLogId: Long): LiveData<OcrLog?>

    suspend fun getAllOcrLogs(): List<OcrLog>

    fun getOcrLogsInTimeRange(minTimestamp: Long?): List<OcrLog>

    suspend fun deleteSelectedOcrLogs(selectedLogs: List<Long>)

    suspend fun getSelectedOcrLogs(selectedLogs: List<Long>): List<OcrLog>
}

