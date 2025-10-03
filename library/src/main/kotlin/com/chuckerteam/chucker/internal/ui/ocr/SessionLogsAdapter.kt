package com.chuckerteam.chucker.internal.ui.ocr

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.databinding.ChuckerListItemSessionLogBinding
import com.chuckerteam.chucker.internal.data.entity.OcrLog

/**
 * Adapter for displaying logs within a scan session.
 */
internal class SessionLogsAdapter(
    context: Context,
) : ListAdapter<OcrLog, SessionLogsAdapter.LogViewHolder>(LogDiffCallback) {
    private val colorDebug = ContextCompat.getColor(context, R.color.chucker_status_default)
    private val colorInfo = ContextCompat.getColor(context, R.color.chucker_status_requested)
    private val colorWarning = ContextCompat.getColor(context, android.R.color.holo_orange_dark)
    private val colorError = ContextCompat.getColor(context, R.color.chucker_status_error)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): LogViewHolder {
        val binding =
            ChuckerListItemSessionLogBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false,
            )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: LogViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    inner class LogViewHolder(
        private val binding: ChuckerListItemSessionLogBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(log: OcrLog) {
            binding.apply {
                timestamp.text = log.formattedTimestamp
                logLevel.text = log.logLevel
                component.text = log.component
                message.text = log.message

                val levelColor =
                    when (log.level) {
                        OcrLog.Level.DEBUG -> colorDebug
                        OcrLog.Level.INFO -> colorInfo
                        OcrLog.Level.WARNING -> colorWarning
                        OcrLog.Level.ERROR -> colorError
                    }
                logLevel.setTextColor(levelColor)
            }
        }
    }

    private object LogDiffCallback : DiffUtil.ItemCallback<OcrLog>() {
        override fun areItemsTheSame(
            oldItem: OcrLog,
            newItem: OcrLog,
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: OcrLog,
            newItem: OcrLog,
        ): Boolean = oldItem.hasTheSameContent(newItem)
    }
}

