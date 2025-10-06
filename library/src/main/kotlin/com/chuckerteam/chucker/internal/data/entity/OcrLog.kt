package com.chuckerteam.chucker.internal.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import java.text.DateFormat

/**
 * Represents a single OCR log entry captured by the OCRLogger.
 * This entity is stored in the Room database and displayed in the Chucker UI.
 * Logs are grouped by sessionId to represent complete scan sessions.
 */
@Entity(tableName = "ocr_logs")
internal class OcrLog(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Long = 0,
    @ColumnInfo(name = "sessionId") var sessionId: String,
    @ColumnInfo(name = "timestamp") var timestamp: Long,
    @ColumnInfo(name = "logLevel") var logLevel: String,
    @ColumnInfo(name = "component") var component: String,
    @ColumnInfo(name = "message") var message: String,
    @ColumnInfo(name = "documentType") var documentType: String? = null,
    @ColumnInfo(name = "statusCode") var statusCode: String? = null,
    @ColumnInfo(name = "resultCode") var resultCode: Int? = null,
    @ColumnInfo(name = "hasError") var hasError: Boolean = false,
) {
    @Ignore
    constructor() : this(
        sessionId = "",
        timestamp = 0L,
        logLevel = "",
        component = "",
        message = "",
    )

    enum class Level {
        DEBUG,
        INFO,
        WARNING,
        ERROR,
    }

    val level: Level
        get() =
            when (logLevel) {
                "DEBUG" -> Level.DEBUG
                "INFO" -> Level.INFO
                "WARNING" -> Level.WARNING
                "ERROR" -> Level.ERROR
                else -> Level.INFO
            }

    val formattedTimestamp: String
        get() = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(timestamp)

    val messageSummary: String
        get() = if (message.length > 100) "${message.take(100)}..." else message

    fun hasTheSameContent(other: OcrLog?): Boolean {
        if (other == null) return false
        return sessionId == other.sessionId &&
            timestamp == other.timestamp &&
            logLevel == other.logLevel &&
            component == other.component &&
            message == other.message &&
            documentType == other.documentType &&
            statusCode == other.statusCode &&
            resultCode == other.resultCode &&
            hasError == other.hasError
    }
}

