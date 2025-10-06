package com.chuckerteam.chucker.internal.support

import android.content.Context
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import okio.Buffer
import okio.Source

internal class OcrSessionSharable(
    private val session: OcrScanSession,
    private val logs: List<OcrLog>,
) : Sharable {
    override fun toSharableContent(context: Context): Source =
        Buffer().apply {
            writeUtf8("=" .repeat(80))
            writeUtf8("\n")
            writeUtf8("OCR SCAN SESSION REPORT\n")
            writeUtf8("=" .repeat(80))
            writeUtf8("\n\n")

            writeUtf8("Session ID: ${session.sessionId}\n")
            writeUtf8("Document Type: ${session.documentType}\n")
            writeUtf8("Status: ${session.status}\n")
            writeUtf8("Start Time: ${session.formattedStartTime}\n")
            session.endTimestamp?.let {
                writeUtf8("End Time: ${session.formattedEndTime}\n")
                writeUtf8("Duration: ${session.formattedDuration}\n")
            }
            session.resultCode?.let { writeUtf8("Result Code: $it\n") }
            session.statusCode?.let { writeUtf8("Status Code: $it\n") }
            session.errorMessage?.let { writeUtf8("Error Message: $it\n") }
            writeUtf8("Total Logs: ${session.logCount}\n")
            writeUtf8("\n")

            writeUtf8("=" .repeat(80))
            writeUtf8("\n")
            writeUtf8("SESSION LOGS\n")
            writeUtf8("=" .repeat(80))
            writeUtf8("\n\n")

            logs.forEach { log ->
                writeUtf8("-" .repeat(80))
                writeUtf8("\n")
                writeUtf8("[${log.formattedTimestamp}] [${log.logLevel}] [${log.component}]\n")
                writeUtf8("${log.message}\n")
                log.documentType?.let { writeUtf8("Document Type: $it\n") }
                log.statusCode?.let { writeUtf8("Status Code: $it\n") }
                log.resultCode?.let { writeUtf8("Result Code: $it\n") }
                writeUtf8("\n")
            }

            writeUtf8("=" .repeat(80))
            writeUtf8("\n")
            writeUtf8("END OF REPORT\n")
            writeUtf8("=" .repeat(80))
            writeUtf8("\n")
        }
}

