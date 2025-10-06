package com.chuckerteam.chucker.internal.ui.ocr

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.databinding.ChuckerActivityOcrLogDetailBinding
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.support.Logger
import com.chuckerteam.chucker.internal.ui.BaseChuckerActivity
import kotlinx.coroutines.launch

/**
 * Activity that displays the details of an OCR scan session with all its logs.
 */
internal class OcrLogDetailActivity : BaseChuckerActivity() {
    private val viewModel: OcrLogDetailViewModel by viewModels {
        OcrLogDetailViewModelFactory(intent.getStringExtra(EXTRA_SESSION_ID) ?: "")
    }

    private lateinit var binding: ChuckerActivityOcrLogDetailBinding
    private lateinit var logsAdapter: SessionLogsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ChuckerActivityOcrLogDetailBinding.inflate(layoutInflater)

        with(binding) {
            setContentView(root)
            applyInsets()
            setSupportActionBar(toolbar)
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupLogsRecyclerView()

        viewModel.title.observe(this) { title ->
            binding.toolbarTitle.text = title
        }

        viewModel.session.observe(this) { session ->
            session?.let { populateSessionInfo(it) }
        }

        viewModel.logs.observe(this) { logs ->
            logsAdapter.submitList(logs)
        }
    }

    private fun applyInsets() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.appBarLayout.updatePadding(top = insets.top)
            view.updatePadding(bottom = insets.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun setupLogsRecyclerView() {
        logsAdapter = SessionLogsAdapter(this)
        binding.logsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@OcrLogDetailActivity)
            adapter = logsAdapter
            addItemDecoration(
                DividerItemDecoration(
                    this@OcrLogDetailActivity,
                    DividerItemDecoration.VERTICAL,
                ),
            )
        }
    }

    private fun populateSessionInfo(session: OcrScanSession) {
        with(binding) {
            timestamp.text = session.formattedStartTime
            logLevel.text = session.status
            component.text = session.documentType
            message.text = "Session Duration: ${session.formattedDuration}\nTotal Logs: ${session.logCount}"

            val statusColor =
                when (session.sessionStatus) {
                    OcrScanSession.Status.COMPLETED -> ContextCompat.getColor(this@OcrLogDetailActivity, R.color.chucker_status_complete)
                    OcrScanSession.Status.IN_PROGRESS -> ContextCompat.getColor(this@OcrLogDetailActivity, R.color.chucker_status_requested)
                    OcrScanSession.Status.FAILED -> ContextCompat.getColor(this@OcrLogDetailActivity, R.color.chucker_status_error)
                    OcrScanSession.Status.CANCELLED -> ContextCompat.getColor(this@OcrLogDetailActivity, R.color.chucker_status_default)
                }
            logLevel.setTextColor(statusColor)

            documentTypeGroup.visibility = View.VISIBLE
            documentType.text = session.documentType

            if (session.statusCode != null) {
                statusCodeGroup.visibility = View.VISIBLE
                statusCode.text = session.statusCode
            } else {
                statusCodeGroup.visibility = View.GONE
            }

            if (session.resultCode != null) {
                resultCodeGroup.visibility = View.VISIBLE
                resultCode.text = session.resultCode.toString()
            } else {
                resultCodeGroup.visibility = View.GONE
            }

            if (session.errorMessage != null) {
                errorMessageGroup.visibility = View.VISIBLE
                errorMessage.text = session.errorMessage
            } else {
                errorMessageGroup.visibility = View.GONE
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.chucker_ocr_log_detail, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.save_session -> {
                saveSessionToFile()
                true
            }
            R.id.share_session -> {
                shareSession()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

    private fun saveSessionToFile() {
        lifecycleScope.launch {
            val filePath =
                runCatching {
                    viewModel.saveSession(this@OcrLogDetailActivity)
                }.getOrElse {
                    Logger.error("Failed to save OCR session to file", it)
                    null
                }

            if (filePath != null) {
                showToast("Session saved to: $filePath", Toast.LENGTH_LONG)
            } else {
                showToast("Failed to save session", Toast.LENGTH_SHORT)
            }
        }
    }

    private fun shareSession() {
        lifecycleScope.launch {
            val session = viewModel.session.value
            if (session == null) {
                showToast("Session not ready", Toast.LENGTH_SHORT)
                return@launch
            }

            val shareIntent =
                runCatching {
                    viewModel.shareSession(this@OcrLogDetailActivity)
                }.getOrElse {
                    Logger.error("Failed to share OCR session", it)
                    null
                }

            if (shareIntent != null) {
                startActivity(shareIntent)
            } else {
                showToast("Failed to share session", Toast.LENGTH_SHORT)
            }
        }
    }

    companion object {
        private const val EXTRA_SESSION_ID = "session_id"

        fun start(
            context: Context,
            sessionId: String,
        ) {
            val intent = Intent(context, OcrLogDetailActivity::class.java)
            intent.putExtra(EXTRA_SESSION_ID, sessionId)
            context.startActivity(intent)
        }
    }
}

