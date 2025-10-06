package com.chuckerteam.chucker.internal.ui.transaction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DividerItemDecoration
import com.chuckerteam.chucker.databinding.ChuckerFragmentHttpTransactionListBinding
import com.chuckerteam.chucker.internal.ui.MainViewModel

/**
 * Fragment that displays the list of HTTP transactions.
 */
internal class HttpTransactionListFragment : Fragment() {
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var transactionsAdapter: TransactionAdapter
    private var _binding: ChuckerFragmentHttpTransactionListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = ChuckerFragmentHttpTransactionListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        transactionsAdapter =
            TransactionAdapter(
                context = requireContext(),
                onTransactionClick = { transactionId ->
                    if (viewModel.isItemSelected.value == true) {
                        viewModel.toggleSelection(transactionId)
                    } else {
                        TransactionActivity.start(requireContext(), transactionId)
                    }
                },
                onTransactionLongClick = { transactionId ->
                    viewModel.startSelection(transactionId)
                },
            )

        binding.transactionsRecyclerView.apply {
            setHasFixedSize(true)
            addItemDecoration(
                DividerItemDecoration(
                    requireContext(),
                    DividerItemDecoration.VERTICAL,
                ),
            )
            adapter = transactionsAdapter
        }

        viewModel.transactions.observe(viewLifecycleOwner) { transactionTuples ->
            transactionsAdapter.submitList(transactionTuples)
            binding.tutorialGroup.isVisible = transactionTuples.isEmpty()
            binding.transactionsRecyclerView.isVisible = transactionTuples.isNotEmpty()
        }

        viewModel.isItemSelected.observe(viewLifecycleOwner) { isSelected ->
            transactionsAdapter.setSelectionMode(isSelected)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = HttpTransactionListFragment()
    }
}

