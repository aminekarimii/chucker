package com.chuckerteam.chucker.internal.ui.ocr

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DividerItemDecoration
import com.chuckerteam.chucker.databinding.ChuckerFragmentOcrLogListBinding

/**
 * Fragment that displays the list of OCR scan sessions.
 */
internal class OcrLogListFragment : Fragment() {
    private val viewModel: OcrLogViewModel by activityViewModels()
    private lateinit var ocrLogAdapter: OcrLogAdapter
    private var _binding: ChuckerFragmentOcrLogListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = ChuckerFragmentOcrLogListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        ocrLogAdapter =
            OcrLogAdapter(
                context = requireContext(),
                onSessionClick = { sessionId ->
                    if (viewModel.isItemSelected.value == true) {
                        viewModel.toggleSelection(sessionId)
                    } else {
                        OcrLogDetailActivity.start(requireContext(), sessionId)
                    }
                },
                onSessionLongClick = { sessionId ->
                    viewModel.startSelection(sessionId)
                },
            )

        binding.ocrLogsRecyclerView.apply {
            setHasFixedSize(true)
            addItemDecoration(
                DividerItemDecoration(
                    requireContext(),
                    DividerItemDecoration.VERTICAL,
                ),
            )
            adapter = ocrLogAdapter
        }

        viewModel.ocrSessions.observe(viewLifecycleOwner) { sessions ->
            ocrLogAdapter.submitList(sessions)
            binding.emptyGroup.isVisible = sessions.isEmpty()
            binding.ocrLogsRecyclerView.isVisible = sessions.isNotEmpty()
        }

        viewModel.isItemSelected.observe(viewLifecycleOwner) { isSelected ->
            ocrLogAdapter.setSelectionMode(isSelected)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = OcrLogListFragment()
    }
}

