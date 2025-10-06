package com.chuckerteam.chucker.api

import android.content.Context

/**
 * No-op implementation of OcrLogCollector.
 * This version does nothing and has zero overhead for release builds.
 */
@Suppress("UnusedPrivateMember", "UNUSED_PARAMETER")
public class OcrLogCollector(
    context: Context,
) {
    internal fun startSession(
        sessionId: String,
        documentType: String,
    ) {
        // No-op
    }

    internal fun endSession(
        sessionId: String,
        status: String,
        resultCode: Int? = null,
        statusCode: String? = null,
        errorMessage: String? = null,
    ) {
        // No-op
    }

    internal fun log(
        sessionId: String,
        logLevel: String,
        component: String,
        message: String,
        documentType: String? = null,
        statusCode: String? = null,
        resultCode: Int? = null,
    ) {
        // No-op
    }

    internal fun clearAllLogs() {
        // No-op
    }

    internal suspend fun getLatestInProgressSessionId(): String? = null
}

