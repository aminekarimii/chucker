package com.chuckerteam.chucker.internal.data.entity

import java.text.DateFormat
import java.util.concurrent.TimeUnit

/**
 * Lightweight tuple for displaying OCR scan sessions in a list.
 * Contains only the essential fields needed for list display to improve performance.
 */
internal data class OcrScanSessionTuple(
    val sessionId: String,
    val startTimestamp: Long,
    val endTimestamp: Long?,
    val documentType: String,
    val status: String,
    val logCount: Int,
) {
    val sessionStatus: OcrScanSession.Status
        get() =
            when (status) {
                "COMPLETED" -> OcrScanSession.Status.COMPLETED
                "FAILED" -> OcrScanSession.Status.FAILED
                "CANCELLED" -> OcrScanSession.Status.CANCELLED
                else -> OcrScanSession.Status.IN_PROGRESS
            }

    val formattedStartTime: String
        get() {
            val dateFormat = DateFormat.getTimeInstance(DateFormat.SHORT)
            return dateFormat.format(startTimestamp)
        }

    val formattedStartDate: String
        get() {
            val dateFormat = DateFormat.getDateInstance(DateFormat.SHORT)
            return dateFormat.format(startTimestamp)
        }

    val duration: Long?
        get() = endTimestamp?.let { it - startTimestamp }

    val formattedDuration: String
        get() {
            val durationMs = duration ?: return "In Progress"
            val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs)
            return when {
                minutes > 0 -> "${minutes}m ${seconds % 60}s"
                else -> "${seconds}s"
            }
        }

    val isInProgress: Boolean
        get() = sessionStatus == OcrScanSession.Status.IN_PROGRESS

    val isCompleted: Boolean
        get() = sessionStatus == OcrScanSession.Status.COMPLETED

    val isFailed: Boolean
        get() = sessionStatus == OcrScanSession.Status.FAILED
}

