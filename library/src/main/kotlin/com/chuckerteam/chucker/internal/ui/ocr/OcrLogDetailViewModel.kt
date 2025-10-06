package com.chuckerteam.chucker.internal.ui.ocr

import android.app.Activity
import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.map
import com.chuckerteam.chucker.internal.data.entity.OcrLog
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import com.chuckerteam.chucker.internal.support.OcrSessionSharable
import com.chuckerteam.chucker.internal.support.shareAsFile
import com.chuckerteam.chucker.internal.support.writeToFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel for the OCR scan session detail screen.
 * Provides access to a scan session and its logs.
 */
internal class OcrLogDetailViewModel(
    sessionId: String,
) : ViewModel() {
    val session: LiveData<OcrScanSession?> = RepositoryProvider.ocrScanSession().getSession(sessionId)

    val logs: LiveData<List<OcrLog>> = RepositoryProvider.ocrScanSession().getSessionLogs(sessionId)

    val title: LiveData<String> =
        session.map { session ->
            session?.documentType ?: "OCR Session"
        }

    suspend fun shareSession(activity: Activity): Intent? =
        withContext(Dispatchers.IO) {
            val currentSession = session.value ?: return@withContext null
            val currentLogs = logs.value ?: emptyList()

            val sharable = OcrSessionSharable(currentSession, currentLogs)
            val fileName = generateFileName(currentSession)

            sharable.shareAsFile(
                activity = activity,
                fileName = fileName,
                intentTitle = "Share OCR Session",
                intentSubject = "OCR Scan Session - ${currentSession.sessionId}",
                clipDataLabel = "ocr_session",
            )
        }

    suspend fun saveSession(activity: Activity): String? =
        withContext(Dispatchers.IO) {
            val currentSession = session.value ?: return@withContext null
            val currentLogs = logs.value ?: emptyList()

            val sharable = OcrSessionSharable(currentSession, currentLogs)
            val fileName = generateFileName(currentSession)

            val uri = sharable.writeToFile(activity, fileName) ?: return@withContext null
            uri.path
        }

    private fun generateFileName(session: OcrScanSession): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val timestamp = dateFormat.format(Date())
        return "ocr_session_${session.documentType}_$timestamp.txt"
    }
}

/**
 * Factory for creating [OcrLogDetailViewModel] instances.
 */
internal class OcrLogDetailViewModelFactory(
    private val sessionId: String,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == OcrLogDetailViewModel::class.java) {
            "Cannot create instance of $modelClass"
        }
        return OcrLogDetailViewModel(sessionId) as T
    }
}

