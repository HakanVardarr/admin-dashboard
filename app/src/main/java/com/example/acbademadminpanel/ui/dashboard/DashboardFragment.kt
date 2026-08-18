package com.example.acbademadminpanel.ui.dashboard

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.example.acbademadminpanel.R
import com.example.acbademadminpanel.data.repository.MockPharmacyRepository
import com.example.acbademadminpanel.databinding.FragmentDashboardBinding
import com.example.acbademadminpanel.ui.base.BaseFragment
import com.example.acbademadminpanel.ui.main.MainActivity
import com.example.acbademadminpanel.ui.pharmacies.PharmaciesViewModel
import com.example.acbademadminpanel.ui.pharmacies.PharmaciesViewModelFactory
import com.example.acbademadminpanel.ui.pharmacies.UiState

class DashboardFragment : BaseFragment<FragmentDashboardBinding>(FragmentDashboardBinding::inflate) {

    private val viewModel: PharmaciesViewModel by viewModels {
        PharmaciesViewModelFactory(MockPharmacyRepository(requireContext().applicationContext))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeUnmatchedCount()
    }

    private fun setupListeners() {
        binding.cardMatchedPharmacies.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.pharmaciesFragment)
        }

        binding.cardCreateAdmin.setOnClickListener {
            CreateAdminBottomSheet(
                onAdminCreated = {
                }
            ).show(parentFragmentManager, "create_admin")
        }
    }

    private fun observeUnmatchedCount() {
        viewModel.unmatchedPharmacies.observe(viewLifecycleOwner) { state ->
            if (state is UiState.Success) {
                val count = state.data.size
                binding.tvUnmatchedCount.text = count.toString()
                binding.tvUnmatchedCount.isVisible = count > 0
            }
        }
    }
}