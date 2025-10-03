package com.chuckerteam.chucker.internal.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import java.text.DateFormat
import java.util.concurrent.TimeUnit

/**
 * Represents a complete OCR scan session.
 * A session groups multiple OCR log entries that belong to the same scan operation.
 */
@Entity(tableName = "ocr_scan_sessions")
internal class OcrScanSession(
    @PrimaryKey
    @ColumnInfo(name = "sessionId")
    var sessionId: String,
    @ColumnInfo(name = "startTimestamp") var startTimestamp: Long,
    @ColumnInfo(name = "endTimestamp") var endTimestamp: Long? = null,
    @ColumnInfo(name = "documentType") var documentType: String,
    @ColumnInfo(name = "status") var status: String,
    @ColumnInfo(name = "resultCode") var resultCode: Int? = null,
    @ColumnInfo(name = "statusCode") var statusCode: String? = null,
    @ColumnInfo(name = "errorMessage") var errorMessage: String? = null,
    @ColumnInfo(name = "logCount") var logCount: Int = 0,
) {
    @Ignore
    constructor() : this(
        sessionId = "",
        startTimestamp = 0L,
        documentType = "",
        status = Status.IN_PROGRESS.name,
    )

    enum class Status {
        IN_PROGRESS,
        COMPLETED,
        FAILED,
        CANCELLED,
    }

    val sessionStatus: Status
        get() =
            when (status) {
                "COMPLETED" -> Status.COMPLETED
                "FAILED" -> Status.FAILED
                "CANCELLED" -> Status.CANCELLED
                else -> Status.IN_PROGRESS
            }

    val formattedStartTime: String
        get() = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(startTimestamp)

    val formattedEndTime: String?
        get() = endTimestamp?.let { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(it) }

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
        get() = sessionStatus == Status.IN_PROGRESS

    val isCompleted: Boolean
        get() = sessionStatus == Status.COMPLETED

    val isFailed: Boolean
        get() = sessionStatus == Status.FAILED

    fun hasTheSameContent(other: OcrScanSession?): Boolean {
        if (other == null) return false
        return sessionId == other.sessionId &&
            startTimestamp == other.startTimestamp &&
            endTimestamp == other.endTimestamp &&
            documentType == other.documentType &&
            status == other.status &&
            resultCode == other.resultCode &&
            statusCode == other.statusCode &&
            errorMessage == other.errorMessage &&
            logCount == other.logCount
    }
}

