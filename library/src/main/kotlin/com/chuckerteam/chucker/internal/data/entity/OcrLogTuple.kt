package com.chuckerteam.chucker.internal.data.entity

import androidx.room.ColumnInfo
import java.text.DateFormat

/**
 * A lightweight subset of [OcrLog] for faster read operations in list views.
 * This tuple contains only the essential fields needed for displaying OCR logs in a list.
 */
internal data class OcrLogTuple(
    @ColumnInfo(name = "id") var id: Long,
    @ColumnInfo(name = "sessionId") var sessionId: String,
    @ColumnInfo(name = "timestamp") var timestamp: Long,
    @ColumnInfo(name = "logLevel") var logLevel: String,
    @ColumnInfo(name = "component") var component: String,
    @ColumnInfo(name = "messageSummary") var messageSummary: String,
    @ColumnInfo(name = "documentType") var documentType: String?,
    @ColumnInfo(name = "hasError") var hasError: Boolean,
) {
    val level: OcrLog.Level
        get() =
            when (logLevel) {
                "DEBUG" -> OcrLog.Level.DEBUG
                "INFO" -> OcrLog.Level.INFO
                "WARNING" -> OcrLog.Level.WARNING
                "ERROR" -> OcrLog.Level.ERROR
                else -> OcrLog.Level.INFO
            }

    val formattedTime: String
        get() = DateFormat.getTimeInstance(DateFormat.MEDIUM).format(timestamp)

    val formattedDate: String
        get() = DateFormat.getDateInstance(DateFormat.SHORT).format(timestamp)
}

