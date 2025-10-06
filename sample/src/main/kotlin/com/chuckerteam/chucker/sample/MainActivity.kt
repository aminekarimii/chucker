package com.chuckerteam.chucker.sample

import android.os.Bundle
import android.os.StrictMode
import android.text.method.LinkMovementMethod
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.chuckerteam.chucker.api.Chucker
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ExportFormat
import com.chuckerteam.chucker.api.OcrLogger
import com.chuckerteam.chucker.sample.databinding.ActivityMainSampleBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val interceptorTypeSelector = InterceptorTypeSelector()

class MainActivity : AppCompatActivity() {

    private lateinit var mainBinding: ActivityMainSampleBinding

    private val client by lazy {
        createOkHttpClient(applicationContext, interceptorTypeSelector)
    }

    private val httpTasks by lazy {
        listOf(HttpBinHttpTask(client), DummyImageHttpTask(client), PostmanEchoHttpTask(client))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mainBinding = ActivityMainSampleBinding.inflate(layoutInflater)

        with(mainBinding) {
            setContentView(root)
            doHttp.setOnClickListener {
                for (task in httpTasks) {
                    task.run()
                }
            }
            doGraphql.setOnClickListener {
                GraphQlTask(client).run()
            }

            launchChuckerDirectly.visibility = if (Chucker.isOp) View.VISIBLE else View.GONE
            launchChuckerDirectly.setOnClickListener { launchChuckerDirectly() }

            exportToFile.visibility = if (Chucker.isOp) View.VISIBLE else View.GONE
            exportToFile.setOnClickListener {
                generateExportFile(ExportFormat.LOG)
            }

            exportToFileHar.visibility = if (Chucker.isOp) View.VISIBLE else View.GONE
            exportToFileHar.setOnClickListener {
                generateExportFile(ExportFormat.HAR)
            }

            interceptorTypeLabel.movementMethod = LinkMovementMethod.getInstance()
            useApplicationInterceptor.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    interceptorTypeSelector.value = InterceptorType.APPLICATION
                }
            }
            useNetworkInterceptor.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    interceptorTypeSelector.value = InterceptorType.NETWORK
                }
            }
        }

        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .penaltyLog()
                .build()
        )

        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .penaltyLog()
                .penaltyDeath()
                .build()
        )

        // Simulate OCR logs for demo
        simulateOCRLogs()
    }

    private fun launchChuckerDirectly() {
        // Optionally launch Chucker directly from your own app UI
        startActivity(Chucker.getLaunchIntent(this))
    }

    private fun generateExportFile(exportFormat: ExportFormat) {
        lifecycleScope.launch {
            val uri = withContext(Dispatchers.IO) {
                ChuckerCollector(this@MainActivity)
                    .writeTransactions(this@MainActivity, null, exportFormat)
            }
            if (uri == null) {
                Toast.makeText(applicationContext, R.string.export_to_file_failure, Toast.LENGTH_SHORT).show()
            } else {
                val successMessage = applicationContext.getString(R.string.export_to_file_success, uri.path)
                Toast.makeText(applicationContext, successMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun simulateOCRLogs() {
        lifecycleScope.launch(Dispatchers.IO) {
            // Initial app startup log
            OcrLogger.info("Application", "OCR Scanner initialized")

            delay(500)

            // Session 1: Successful PASSPORT scan
            val session1 = OcrLogger.startScanSession("PASSPORT")
            OcrLogger.info("Camera", "Camera initialized successfully", sessionId = session1)
            OcrLogger.debug("Scanner", "Scanner initialized with token: ABC123", sessionId = session1)
            OcrLogger.info("Strategy", "Selected strategy: MRZ_DETECTION", sessionId = session1)
            delay(100)
            OcrLogger.info("Camera", "Camera preview started", sessionId = session1)
            OcrLogger.debug("Camera", "Auto-focus enabled", sessionId = session1)
            delay(200)
            OcrLogger.info("Analyzer", "Document analyzer launched", sessionId = session1)
            OcrLogger.info("Detection", "Document detected in frame", sessionId = session1)
            OcrLogger.debug("Quality", "Quality check: PASSED", sessionId = session1)
            OcrLogger.debug("Lighting", "Lighting conditions: GOOD", sessionId = session1)
            delay(300)
            OcrLogger.info("OCR", "OCR processing started", sessionId = session1)
            OcrLogger.debug("MRZ", "MRZ zone processing...", sessionId = session1)
            OcrLogger.info("Extraction", "Data extraction completed", sessionId = session1)
            OcrLogger.logOcrResult(
                sessionId = session1,
                documentType = "PASSPORT",
                resultCode = 200,
                statusCode = "SUCCESS",
                statusLabel = "Scan completed successfully"
            )
            OcrLogger.endScanSession(session1, "COMPLETED", 200, "SUCCESS")

            delay(500)

            // Session 2: Failed ID_CARD scan
            val session2 = OcrLogger.startScanSession("ID_CARD")
            OcrLogger.info("Camera", "Camera initialized successfully", sessionId = session2)
            OcrLogger.debug("Scanner", "Scanner initialized with token: XYZ789", sessionId = session2)
            OcrLogger.info("Strategy", "Selected strategy: ID_CARD_DETECTION", sessionId = session2)
            delay(100)
            OcrLogger.info("Camera", "Camera preview started", sessionId = session2)
            OcrLogger.warning("Camera", "Low light conditions detected", sessionId = session2)
            delay(200)
            OcrLogger.info("Analyzer", "Document analyzer launched", sessionId = session2)
            OcrLogger.warning("Detection", "Document partially visible", sessionId = session2)
            OcrLogger.warning("Quality", "Quality check: FAILED - Blurry image", sessionId = session2)
            delay(300)
            OcrLogger.error("OCR", "OCR processing failed", sessionId = session2)
            OcrLogger.error("Extraction", "Unable to extract data from document", sessionId = session2)
            OcrLogger.logOcrResult(
                sessionId = session2,
                documentType = "ID_CARD",
                resultCode = 400,
                statusCode = "QUALITY_CHECK_FAILED",
                statusLabel = "Image quality too low"
            )
            OcrLogger.endScanSession(session2, "FAILED", 400, "QUALITY_CHECK_FAILED", "Image quality too low")
        }
    }
}
