package com.chuckerteam.chucker.sample

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.os.StrictMode
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.chuckerteam.chucker.api.Chucker
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ExportFormat
import com.chuckerteam.chucker.api.OcrLogger
import com.chuckerteam.chucker.sample.compose.ChuckerSampleMainScreen
import com.chuckerteam.chucker.sample.compose.theme.ChuckerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val interceptorTypeSelector = InterceptorTypeSelector()

class MainActivity : ComponentActivity() {
    private val client by lazy {
        createOkHttpClient(applicationContext, interceptorTypeSelector)
    }

    private val httpTasks by lazy {
        listOf(HttpBinHttpTask(client), DummyImageHttpTask(client), PostmanEchoHttpTask(client))
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        OcrLogger.initialize(applicationContext)
        simulateOCRLogs()

        setContent {
            ChuckerTheme {
                val windowSize = calculateWindowSizeClass(this)
                var selectedType by remember { mutableStateOf(interceptorTypeSelector.value) }
                ChuckerSampleMainScreen(
                    widthSizeClass = windowSize.widthSizeClass,
                    selectedInterceptorType = selectedType,
                    onInterceptorTypeChange = { newType ->
                        selectedType = newType
                        interceptorTypeSelector.value = newType
                    },
                    onInterceptorTypeLabelClick = ::openUrlInBrowser,
                    onDoHttp = {
                        for (task in httpTasks) {
                            task.run()
                        }
                    },
                    onDoGraphQL = {
                        GraphQlTask(client).run()
                    },
                    onLaunchChucker = {
                        launchChuckerDirectly()
                    },
                    onExportToLogFile = {
                        generateExportFile(ExportFormat.LOG)
                    },
                    onExportToHarFile = {
                        generateExportFile(ExportFormat.HAR)
                    },
                    isChuckerInOpMode = Chucker.isOp,
                )
            }
        }

        StrictMode.setVmPolicy(
            StrictMode.VmPolicy
                .Builder()
                .detectLeakedClosableObjects()
                .penaltyLog()
                .build(),
        )

        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy
                .Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .penaltyLog()
                //.penaltyDeath()
                .build(),
        )
    }

    private fun launchChuckerDirectly() {
        // Optionally launch Chucker directly from your own app UI
        startActivity(Chucker.getLaunchIntent(this))
    }

    private fun generateExportFile(exportFormat: ExportFormat) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                ChuckerCollector(this@MainActivity)
                    .writeTransactions(this@MainActivity, null, exportFormat)
            }
        }
    }

    private fun openUrlInBrowser() {
        val url = getString(R.string.interceptor_url)
        val intent =
            Intent(Intent.ACTION_VIEW, url.toUri()).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }

        try {
            startActivity(Intent.createChooser(intent, "Open with"))
        } catch (e: ActivityNotFoundException) {
            Log.e("openUrlInBrowser", "No application can handle this request: ${e.message}", e)
        }
    }

    private fun simulateOCRLogs() {
        OcrLogger.info("Sample app started", "SampleApp")

        simulateSuccessfulPassportScan()

        Thread.sleep(500)

        simulateFailedIdCardScan()
    }

    private fun simulateSuccessfulPassportScan() {
        val sessionId = OcrLogger.startScanSession("PASSPORT")

        OcrLogger.debug("Camera initialized successfully", "CameraManager", sessionId)
        OcrLogger.info("Initializing OCR scanner for PASSPORT", "OCRMasterScanner", sessionId)

        OcrLogger.logScannerInitialization(
            documentType = "PASSPORT",
            token = "sample_token_abc123xyz",
            sessionId = sessionId,
        )

        OcrLogger.logStrategySet("PassportScanStrategy", sessionId)

        OcrLogger.info("Camera preview started", "CameraManager", sessionId)
        OcrLogger.debug("Auto-focus enabled", "CameraManager", sessionId)

        OcrLogger.logDocumentAnalyzerLaunch(
            documentType = "PASSPORT",
            language = "en",
            country = "US",
            serviceId = "ocr-service-v2",
            sessionId = sessionId,
        )

        OcrLogger.info("Document detected in frame", "DocumentDetector", sessionId)
        OcrLogger.info("Document quality check: PASSED", "QualityAnalyzer", sessionId)
        OcrLogger.debug("Lighting conditions: GOOD", "QualityAnalyzer", sessionId)

        OcrLogger.info("Starting OCR processing", "OCRProcessor", sessionId)
        OcrLogger.debug("Processing MRZ zone", "OCRProcessor", sessionId)
        OcrLogger.debug("Extracting personal data", "OCRProcessor", sessionId)

        OcrLogger.logOCRResult(
            sessionId = sessionId,
            resultCode = 200,
            statusCode = "SUCCESS",
            statusLabel = "Scan completed successfully",
            documentType = "PASSPORT",
            hasRequestedInfo = true,
            hasRequestedFiles = true,
        )

        OcrLogger.logDataValidation(
            documentType = "PASSPORT",
            isValid = true,
            sessionId = sessionId,
        )

        OcrLogger.info("Scan completed successfully", "OCRMasterScanner", sessionId)

        OcrLogger.endScanSession(
            sessionId = sessionId,
            status = "COMPLETED",
            resultCode = 200,
            statusCode = "SUCCESS",
        )
    }

    private fun simulateFailedIdCardScan() {
        val sessionId = OcrLogger.startScanSession("ID_CARD")

        OcrLogger.debug("Camera initialized successfully", "CameraManager", sessionId)
        OcrLogger.info("Initializing OCR scanner for ID_CARD", "OCRMasterScanner", sessionId)

        OcrLogger.logScannerInitialization(
            documentType = "ID_CARD",
            token = "sample_token_def456uvw",
            sessionId = sessionId,
        )

        OcrLogger.logStrategySet("IdCardScanStrategy", sessionId)

        OcrLogger.info("Camera preview started", "CameraManager", sessionId)
        OcrLogger.warning("Low light conditions detected", "CameraManager", sessionId)

        OcrLogger.logDocumentAnalyzerLaunch(
            documentType = "ID_CARD",
            language = "en",
            country = "US",
            serviceId = "ocr-service-v2",
            sessionId = sessionId,
        )

        OcrLogger.info("Document detected in frame", "DocumentDetector", sessionId)
        OcrLogger.warning("Document quality check: MARGINAL", "QualityAnalyzer", sessionId)
        OcrLogger.warning("Lighting conditions: POOR", "QualityAnalyzer", sessionId)
        OcrLogger.warning("Image blur detected", "QualityAnalyzer", sessionId)

        OcrLogger.info("Starting OCR processing", "OCRProcessor", sessionId)
        OcrLogger.warning("Low confidence in text extraction", "OCRProcessor", sessionId)

        OcrLogger.logOCRError(
            sessionId = sessionId,
            resultCode = 400,
            statusCode = "ERROR_INVALID_DOCUMENT",
            errorMessage = "Document quality too low - insufficient lighting and image blur detected",
            documentType = "ID_CARD",
        )

        OcrLogger.logDataValidation(
            documentType = "ID_CARD",
            isValid = false,
            reason = "Extracted data failed validation checks",
            sessionId = sessionId,
        )

        OcrLogger.error(
            "Scan failed due to poor image quality",
            "OCRMasterScanner",
            sessionId = sessionId,
        )

        OcrLogger.endScanSession(
            sessionId = sessionId,
            status = "FAILED",
            resultCode = 400,
            statusCode = "ERROR_INVALID_DOCUMENT",
            errorMessage = "Document quality too low",
        )
    }
}


