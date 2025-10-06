package com.chuckerteam.chucker.api

import android.content.Context
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Collector responsible for persisting OCR logs and scan sessions to the Chucker database.
 * This class is used internally by [OcrLogger] to store logs for display in the Chucker UI.
 *
 * @param context An Android Context
 */
public class OcrLogCollector(
    context: Context,
) {
    private val scope = MainScope()

    init {
        RepositoryProvider.initialize(context)
    }

    /**
     * Starts a new OCR scan session.
     */
    internal fun startSession(
        sessionId: String,
        documentType: String,
    ) {
        scope.launch {
            val session =
                OcrScanSession(
                    sessionId = sessionId,
                    startTimestamp = System.currentTimeMillis(),
                    documentType = documentType,
                    status = OcrScanSession.Status.IN_PROGRESS.name,
                )

            withContext(Dispatchers.IO) {
                RepositoryProvider.ocrScanSession().insertSession(session)
            }
        }
    }

    /**
     * Ends an OCR scan session.
     */
    internal fun endSession(
        sessionId: String,
        status: String,
        resultCode: Int? = null,
        statusCode: String? = null,
        errorMessage: String? = null,
    ) {
        scope.launch {
            withContext(Dispatchers.IO) {
                RepositoryProvider.ocrScanSession().updateSessionEnd(
                    sessionId = sessionId,
                    endTimestamp = System.currentTimeMillis(),
                    status = status,
                    resultCode = resultCode,
                    statusCode = statusCode,
                    errorMessage = errorMessage,
                )
            }
        }
    }

    /**
     * Logs an OCR event to the Chucker database.
     */
    internal fun log(
        sessionId: String,
        logLevel: String,
        component: String,
        message: String,
        documentType: String? = null,
        statusCode: String? = null,
        resultCode: Int? = null,
    ) {
        scope.launch {
            val ocrLog =
                OcrLog(
                    sessionId = sessionId,
                    timestamp = System.currentTimeMillis(),
                    logLevel = logLevel,
                    component = component,
                    message = message,
                    documentType = documentType,
                    statusCode = statusCode,
                    resultCode = resultCode,
                    hasError = logLevel == "ERROR",
                )

            withContext(Dispatchers.IO) {
                RepositoryProvider.ocrLog().insertOcrLog(ocrLog)
                RepositoryProvider.ocrScanSession().incrementLogCount(sessionId)
            }
        }
    }

    /**
     * Clears all OCR logs and sessions from the database.
     */
    internal fun clearAllLogs() {
        scope.launch {
            withContext(Dispatchers.IO) {
                RepositoryProvider.ocrScanSession().deleteAllSessions()
            }
        }
    }

    /**
     * Gets the latest in-progress session ID.
     */
    internal suspend fun getLatestInProgressSessionId(): String? =
        withContext(Dispatchers.IO) {
            RepositoryProvider.ocrScanSession().getLatestInProgressSessionId()
        }
}

