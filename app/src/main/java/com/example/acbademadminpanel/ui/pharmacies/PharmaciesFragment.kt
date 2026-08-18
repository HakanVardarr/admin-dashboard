package com.example.acbademadminpanel.ui.pharmacies

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.acbademadminpanel.data.repository.MockPharmacyRepository
import com.example.acbademadminpanel.databinding.FragmentPharmaciesBinding
import com.example.acbademadminpanel.ui.base.BaseFragment

class PharmaciesFragment :
    BaseFragment<FragmentPharmaciesBinding>(FragmentPharmaciesBinding::inflate) {

    private val viewModel: PharmaciesViewModel by viewModels {
        PharmaciesViewModelFactory(MockPharmacyRepository(requireContext().applicationContext))
    }

    private lateinit var adapter: UnmatchedPharmacyAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = UnmatchedPharmacyAdapter { pharmacy ->
            MatchResultsBottomSheet(pharmacy).show(parentFragmentManager, "match_results")
        }

        binding.rvUnmatchedPharmacies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@PharmaciesFragment.adapter
        }
    }

    private fun observeViewModel() {
        viewModel.unmatchedPharmacies.observe(viewLifecycleOwner) { state ->
            binding.progressBar.isVisible = state is UiState.Loading
            binding.rvUnmatchedPharmacies.isVisible = state is UiState.Success

            when (state) {
                is UiState.Success -> {
                    adapter.submitList(state.data)
                    binding.tvEmptyState.isVisible = state.data.isEmpty()
                }
                is UiState.Error -> {
                    binding.tvEmptyState.isVisible = true
                    binding.tvEmptyState.text = state.message
                }
                is UiState.Loading -> {
                    binding.tvEmptyState.isVisible = false
                }
            }
        }
    }
}