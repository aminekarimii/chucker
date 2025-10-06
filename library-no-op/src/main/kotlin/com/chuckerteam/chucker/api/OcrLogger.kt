package com.chuckerteam.chucker.api

import android.content.Context
import java.io.File

/**
 * No-op implementation of OcrLogger.
 * This version does nothing and has zero overhead for release builds.
 */
@Suppress("UnusedPrivateMember", "UNUSED_PARAMETER")
public object OcrLogger {
    public fun initialize(context: Context) {
        // No-op
    }

    public fun startScanSession(documentType: String): String = ""

    public fun endScanSession(
        sessionId: String,
        status: String,
        resultCode: Int? = null,
        statusCode: String? = null,
        errorMessage: String? = null,
    ) {
        // No-op
    }

    public fun debug(
        message: String,
        component: String = "OCR",
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun info(
        message: String,
        component: String = "OCR",
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun warning(
        message: String,
        component: String = "OCR",
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun error(
        message: String,
        component: String = "OCR",
        throwable: Throwable? = null,
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun logScannerInitialization(
        documentType: String,
        token: String,
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun logStrategySet(
        strategyName: String,
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun logDocumentAnalyzerLaunch(
        documentType: String,
        language: String,
        country: String,
        serviceId: String,
        sessionId: String? = null,
    ) {
        // No-op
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
        // No-op
    }

    public fun logOCRError(
        sessionId: String,
        resultCode: Int,
        statusCode: String?,
        errorMessage: String,
        documentType: String,
    ) {
        // No-op
    }

    public fun logStatusCodeHandling(
        statusCode: String,
        action: String,
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun logDataValidation(
        documentType: String,
        isValid: Boolean,
        reason: String = "",
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun logMockScan(
        documentType: String,
        subFeature: String,
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun logConfigurationApplied(
        config: Map<String, Any>,
        sessionId: String? = null,
    ) {
        // No-op
    }

    public fun getLogFile(): File? = null

    public fun clearLogs() {
        // No-op
    }
}

