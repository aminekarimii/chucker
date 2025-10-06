package com.chuckerteam.chucker.internal.data.repository

import android.content.Context
import androidx.annotation.VisibleForTesting
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider.initialize
import com.chuckerteam.chucker.internal.data.room.ChuckerDatabase

/**
 * A singleton to hold the repository instances.
 * Make sure you call [initialize] before accessing the stored instances.
 */
internal object RepositoryProvider {

    private var transactionRepository: HttpTransactionRepository? = null
    private var ocrLogRepository: OcrLogRepository? = null
    private var ocrScanSessionRepository: OcrScanSessionRepository? = null

    fun transaction(): HttpTransactionRepository {
        return checkNotNull(transactionRepository) {
            "You can't access the transaction repository if you don't initialize it!"
        }
    }

    fun ocrLog(): OcrLogRepository {
        return checkNotNull(ocrLogRepository) {
            "You can't access the OCR log repository if you don't initialize it!"
        }
    }

    fun ocrScanSession(): OcrScanSessionRepository {
        return checkNotNull(ocrScanSessionRepository) {
            "You can't access the OCR scan session repository if you don't initialize it!"
        }
    }

    /**
     * Idempotent method. Must be called before accessing the repositories.
     */
    fun initialize(applicationContext: Context) {
        if (transactionRepository == null) {
            val db = ChuckerDatabase.create(applicationContext)
            transactionRepository = HttpTransactionDatabaseRepository(db)
            ocrLogRepository = OcrLogDatabaseRepository(db)
            ocrScanSessionRepository = OcrScanSessionDatabaseRepository(db)
        }
    }

    /**
     * Cleanup stored singleton objects
     */
    @VisibleForTesting
    fun close() {
        transactionRepository = null
        ocrLogRepository = null
        ocrScanSessionRepository = null
    }
}
