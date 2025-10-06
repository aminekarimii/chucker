package com.chuckerteam.chucker.internal.ui.ocr

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.databinding.ChuckerListItemOcrLogBinding
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.data.entity.OcrScanSessionTuple

/**
 * Adapter for displaying OCR scan sessions in a RecyclerView.
 * Supports single-tap and long-tap for selection.
 */
internal class OcrLogAdapter(
    context: Context,
    private val onSessionClick: (String) -> Unit,
    private val onSessionLongClick: (String) -> Unit,
) : ListAdapter<OcrScanSessionTuple, OcrLogAdapter.SessionViewHolder>(SessionDiffCallback) {
    private var isSelectionMode = false
    private val selectedItemIds = mutableSetOf<String>()

    private val colorCompleted = ContextCompat.getColor(context, R.color.chucker_status_complete)
    private val colorInProgress = ContextCompat.getColor(context, R.color.chucker_status_requested)
    private val colorFailed = ContextCompat.getColor(context, R.color.chucker_status_error)
    private val colorCancelled = ContextCompat.getColor(context, R.color.chucker_status_default)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): SessionViewHolder {
        val binding =
            ChuckerListItemOcrLogBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false,
            )
        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: SessionViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    fun setSelectionMode(enabled: Boolean) {
        if (!enabled) {
            selectedItemIds.clear()
        }
        isSelectionMode = enabled
        notifyDataSetChanged()
    }

    fun setSelectedSessionIds(ids: List<String>) {
        selectedItemIds.clear()
        selectedItemIds.addAll(ids)
        notifyDataSetChanged()
    }

    fun clearSelections() {
        selectedItemIds.clear()
        isSelectionMode = false
        notifyDataSetChanged()
    }

    private fun toggleSelection(id: String) {
        if (selectedItemIds.contains(id)) {
            selectedItemIds.remove(id)
        } else {
            selectedItemIds.add(id)
        }
        notifyDataSetChanged()
    }

    inner class SessionViewHolder(
        private val binding: ChuckerListItemOcrLogBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        private var sessionId: String? = null

        init {
            itemView.setOnClickListener {
                val id = sessionId ?: return@setOnClickListener
                if (isSelectionMode) {
                    onSessionLongClick(id)
                    toggleSelection(id)
                } else {
                    onSessionClick(id)
                }
            }

            itemView.setOnLongClickListener {
                val id = sessionId ?: return@setOnLongClickListener false
                onSessionLongClick(id)
                toggleSelection(id)
                true
            }
        }

        fun bind(session: OcrScanSessionTuple) {
            sessionId = session.sessionId

            updateSelectionState(session.sessionId)

            binding.apply {
                logLevel.text = session.status
                component.text = session.documentType
                message.text = "${session.logCount} logs • ${session.formattedDuration}"
                timestamp.text = session.formattedStartTime

                documentType.text = session.documentType

                val statusColor =
                    when (session.sessionStatus) {
                        OcrScanSession.Status.COMPLETED -> colorCompleted
                        OcrScanSession.Status.IN_PROGRESS -> colorInProgress
                        OcrScanSession.Status.FAILED -> colorFailed
                        OcrScanSession.Status.CANCELLED -> colorCancelled
                    }
                logLevel.setTextColor(statusColor)
            }
        }

        private fun updateSelectionState(id: String) {
            itemView.isActivated = selectedItemIds.contains(id)
        }
    }

    private object SessionDiffCallback : DiffUtil.ItemCallback<OcrScanSessionTuple>() {
        override fun areItemsTheSame(
            oldItem: OcrScanSessionTuple,
            newItem: OcrScanSessionTuple,
        ): Boolean = oldItem.sessionId == newItem.sessionId

        override fun areContentsTheSame(
            oldItem: OcrScanSessionTuple,
            newItem: OcrScanSessionTuple,
        ): Boolean = oldItem == newItem
    }
}

