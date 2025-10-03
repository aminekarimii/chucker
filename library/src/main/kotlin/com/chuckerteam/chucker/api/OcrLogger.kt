package com.chuckerteam.chucker.api

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * OCR Logger that writes logs to both file and Chucker database.
 * Supports session-based logging to group related OCR operations.
 *
 * Usage:
 * ```
 * OcrLogger.initialize(context)
 * val sessionId = OcrLogger.startScanSession("PASSPORT")
 * OcrLogger.info("OCR scan started", "OCRScanner", sessionId)
 * OcrLogger.logOCRResult(sessionId, resultCode, statusCode, statusLabel, documentType, hasInfo, hasFiles)
 * OcrLogger.endScanSession(sessionId, "COMPLETED")
 * ```
 */
public object OcrLogger {
    private const val TAG = "OcrLogger"
    private const val LOG_FILE_NAME = "ocr_logs.txt"
    private const val MAX_LOG_FILE_SIZE = 5 * 1024 * 1024
    private const val BACKUP_LOG_FILE_NAME = "ocr_logs_backup.txt"

    private val logScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())

    private var logFile: File? = null
    private var isInitialized = false
    private var ocrLogCollector: OcrLogCollector? = null
    private var currentSessionId: String? = null

    public fun initialize(context: Context) {
        if (isInitialized) return

        try {
            val logDir = File(context.filesDir, "ocr_logs")
            if (!logDir.exists()) {
                logDir.mkdirs()
            }

            logFile = File(logDir, LOG_FILE_NAME)
            ocrLogCollector = OcrLogCollector(context)
            isInitialized = true

            info("OCR Logger initialized", "Logger")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize OCR Logger", e)
        }
    }

    public fun startScanSession(documentType: String): String {
        val sessionId = UUID.randomUUID().toString()
        currentSessionId = sessionId

        ocrLogCollector?.startSession(sessionId, documentType)

        logScope.launch {
            val timestamp = dateFormat.format(Date())
            val logEntry = "[$timestamp] [SESSION_START] [Session: $sessionId] DocumentType: $documentType\n"
            Log.i("OcrSession", "Session started: $sessionId for $documentType")
            writeToFile(logEntry)
        }

        return sessionId
    }

    public fun endScanSession(
        sessionId: String,
        status: String,
        resultCode: Int? = null,
        statusCode: String? = null,
        errorMessage: String? = null,
    ) {
        ocrLogCollector?.endSession(sessionId, status, resultCode, statusCode, errorMessage)

        if (currentSessionId == sessionId) {
            currentSessionId = null
        }

        logScope.launch {
            val timestamp = dateFormat.format(Date())
            val logEntry = "[$timestamp] [SESSION_END] [Session: $sessionId] Status: $status\n"
            Log.i("OcrSession", "Session ended: $sessionId with status $status")
            writeToFile(logEntry)
        }
    }

    public fun debug(
        message: String,
        component: String = "OCR",
        sessionId: String? = null,
    ) {
        log(LogLevel.DEBUG, message, component, sessionId)
    }

    public fun info(
        message: String,
        component: String = "OCR",
        sessionId: String? = null,
    ) {
        log(LogLevel.INFO, message, component, sessionId)
    }

    public fun warning(
        message: String,
        component: String = "OCR",
        sessionId: String? = null,
    ) {
        log(LogLevel.WARNING, message, component, sessionId)
    }

    public fun error(
        message: String,
        component: String = "OCR",
        throwable: Throwable? = null,
        sessionId: String? = null,
    ) {
        val fullMessage =
            if (throwable != null) {
                "$message | Exception: ${throwable.message}\n${throwable.stackTraceToString()}"
            } else {
                message
            }
        log(LogLevel.ERROR, fullMessage, component, sessionId)
    }

    public fun logScannerInitialization(
        documentType: String,
        token: String,
        sessionId: String? = null,
    ) {
        info(
            "Scanner initialized | DocumentType: $documentType | Token: ${token.take(10)}...",
            "OCRMasterScanner",
            sessionId,
        )
    }

    public fun logStrategySet(
        strategyName: String,
        sessionId: String? = null,
    ) {
        info("Strategy set: $strategyName", "OCRMasterScanner", sessionId)
    }

    public fun logDocumentAnalyzerLaunch(
        documentType: String,
        language: String,
        country: String,
        serviceId: String,
        sessionId: String? = null,
    ) {
        info(
            "Launching DocumentAnalyzer | DocumentType: $documentType | ServiceID: $serviceId | Language: $language | Country: $country",
            "OCRScannerStrategy",
            sessionId,
        )
    }

    public fun logOCRResult(
        sessionId: String,
        resultCode: Int,
        statusCode: String?,
        statusLabel: String?,
        documentType: String,
        hasRequestedInfo: Boolean,
        hasRequestedFiles: Boolean,
    ) {
        val message =
            "OCR Result received | ResultCode: $resultCode | StatusCode: $statusCode | " +
                "StatusLabel: $statusLabel | DocumentType: $documentType | " +
                "HasInfo: $hasRequestedInfo | HasFiles: $hasRequestedFiles"

        logScope.launch {
            val timestamp = dateFormat.format(Date())
            val logEntry = "[$timestamp] [INFO] [OCRResult] [Session: $sessionId] $message\n"

            Log.i("OCRResult", message)
            writeToFile(logEntry)

            ocrLogCollector?.log(
                sessionId = sessionId,
                logLevel = "INFO",
                component = "OCRResult",
                message = message,
                documentType = documentType,
                statusCode = statusCode,
                resultCode = resultCode,
            )
        }
    }

    public fun logOCRError(
        sessionId: String,
        resultCode: Int,
        statusCode: String?,
        errorMessage: String,
        documentType: String,
    ) {
        error(
            "OCR Error | ResultCode: $resultCode | StatusCode: $statusCode | Error: $errorMessage | DocumentType: $documentType",
            "OCRResult",
            sessionId = sessionId,
        )
    }

    public fun logStatusCodeHandling(
        statusCode: String,
        action: String,
        sessionId: String? = null,
    ) {
        info("Status code handling | StatusCode: $statusCode | Action: $action", "StatusHandler", sessionId)
    }

    public fun logDataValidation(
        documentType: String,
        isValid: Boolean,
        reason: String = "",
        sessionId: String? = null,
    ) {
        val message =
            if (isValid) {
                "Data validation passed | DocumentType: $documentType"
            } else {
                "Data validation failed | DocumentType: $documentType | Reason: $reason"
            }
        info(message, "DataValidation", sessionId)
    }

    public fun logMockScan(
        documentType: String,
        subFeature: String,
        sessionId: String? = null,
    ) {
        info(
            "Mock scan triggered | DocumentType: $documentType | SubFeature: $subFeature",
            "MockOCR",
            sessionId,
        )
    }

    public fun logConfigurationApplied(
        config: Map<String, Any>,
        sessionId: String? = null,
    ) {
        val configString = config.entries.joinToString(", ") { "${it.key}: ${it.value}" }
        debug("Configuration applied | $configString", "OCRConfig", sessionId)
    }

    private fun log(
        level: LogLevel,
        message: String,
        component: String,
        sessionId: String?,
    ) {
        if (!isInitialized) {
            Log.w(TAG, "Logger not initialized. Call initialize() first.")
            return
        }

        val effectiveSessionId = sessionId ?: currentSessionId ?: runBlocking {
            ocrLogCollector?.getLatestInProgressSessionId() ?: "legacy"
        }

        logScope.launch {
            try {
                val timestamp = dateFormat.format(Date())
                val logEntry = "[$timestamp] [${level.name}] [$component] [Session: $effectiveSessionId] $message\n"

                Log.println(level.androidLogLevel, component, message)
                writeToFile(logEntry)

                ocrLogCollector?.log(
                    sessionId = effectiveSessionId,
                    logLevel = level.name,
                    component = component,
                    message = message,
                    documentType = extractDocumentType(message),
                    statusCode = extractStatusCode(message),
                    resultCode = extractResultCode(message),
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to write log", e)
            }
        }
    }

    private fun extractDocumentType(message: String): String? = Regex("DocumentType: ([^|\\s]+)").find(message)?.groupValues?.get(1)

    private fun extractStatusCode(message: String): String? = Regex("StatusCode: ([^|\\s]+)").find(message)?.groupValues?.get(1)

    private fun extractResultCode(message: String): Int? = Regex("ResultCode: (\\d+)").find(message)?.groupValues?.get(1)?.toIntOrNull()

    private fun writeToFile(logEntry: String) {
        val file = logFile ?: return

        try {
            if (file.length() > MAX_LOG_FILE_SIZE) {
                rotateLogFile()
            }

            FileWriter(file, true).use { writer ->
                writer.append(logEntry)
                writer.flush()
            }
        } catch (e: IOException) {
            Log.e(TAG, "Failed to write to log file", e)
        }
    }

    private fun rotateLogFile() {
        val file = logFile ?: return
        val backupFile = File(file.parent, BACKUP_LOG_FILE_NAME)

        try {
            if (backupFile.exists()) {
                backupFile.delete()
            }

            file.renameTo(backupFile)
            file.createNewFile()

            info("Log file rotated", "Logger")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to rotate log file", e)
        }
    }

    public fun getLogFile(): File? = logFile

    public fun clearLogs() {
        logScope.launch {
            try {
                logFile?.writeText("")
                File(logFile?.parent, BACKUP_LOG_FILE_NAME).delete()
                ocrLogCollector?.clearAllLogs()
                info("Logs cleared", "Logger")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to clear logs", e)
            }
        }
    }

    private enum class LogLevel(
        val androidLogLevel: Int,
    ) {
        DEBUG(Log.DEBUG),
        INFO(Log.INFO),
        WARNING(Log.WARN),
        ERROR(Log.ERROR),
    }
}

