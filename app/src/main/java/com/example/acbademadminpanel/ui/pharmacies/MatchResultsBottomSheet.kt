package com.example.acbademadminpanel.ui.pharmacies

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.acbademadminpanel.R
import com.example.acbademadminpanel.data.model.UnmatchedPharmacy
import com.example.acbademadminpanel.data.repository.MockPharmacyRepository
import com.example.acbademadminpanel.databinding.BottomsheetMatchResultsBinding
import com.example.acbademadminpanel.data.model.MatchCandidate
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MatchResultsBottomSheet(
    private val unmatchedPharmacy: UnmatchedPharmacy,
    private val onMatched: (() -> Unit)? = null
) : BottomSheetDialogFragment() {

    private var _binding: BottomsheetMatchResultsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PharmaciesViewModel by viewModels {
        PharmaciesViewModelFactory(MockPharmacyRepository(requireContext().applicationContext))
    }

    private lateinit var adapter: MatchCandidateAdapter
    private var allCandidates: List<MatchCandidate> = emptyList()
    private var searchJob: kotlinx.coroutines.Job? = null

    override fun getTheme(): Int = R.style.RoundedBottomSheetDialog

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet
            )
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.isFitToContents = true
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
            }
        }

        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetMatchResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindQueryHeader()
        setupRecyclerView()
        setupSearch()
        observeMatchCandidates()
        observeMatchResult()

        viewModel.findMatches(unmatchedPharmacy)
    }

    private fun bindQueryHeader() {
        binding.tvQueryName.text = unmatchedPharmacy.scrapedName
        binding.tvQueryAddress.text = unmatchedPharmacy.scrapedAddress
        binding.tvQueryPhone.text = unmatchedPharmacy.scrapedPhoneNumber
    }

    private fun setupRecyclerView() {
        adapter = MatchCandidateAdapter { candidate ->
            showConfirmationDialog(candidate)
        }

        binding.rvMatches.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@MatchResultsBottomSheet.adapter
        }
    }

    private fun showConfirmationDialog(candidate: MatchCandidate) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eşleştirmeyi Onayla")
            .setMessage(
                "\"${unmatchedPharmacy.scrapedName}\" kaydını " +
                        "\"${candidate.pharmacy.name}\" ile eşleştirmek istediğine emin misin?"
            )
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Eşleştir") { _, _ ->
                viewModel.confirmMatch(unmatchedPharmacy.id, candidate.pharmacy.id)
            }
            .show()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(300)
                    filterCandidates(s?.toString().orEmpty())
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterCandidates(query: String) {
        val filtered = if (query.isBlank()) {
            allCandidates
        } else {
            allCandidates.filter {
                it.pharmacy.name.contains(query, ignoreCase = true) ||
                        it.pharmacy.address.contains(query, ignoreCase = true) ||
                        it.pharmacy.phoneNumber.contains(query)
            }
        }
        adapter.submitList(filtered)
    }

    private fun observeMatchCandidates() {
        viewModel.matchCandidates.observe(viewLifecycleOwner) { state ->
            binding.progressBar.isVisible = state is UiState.Loading
            binding.rvMatches.isVisible = state is UiState.Success

            if (state is UiState.Success) {
                allCandidates = state.data
                adapter.submitList(state.data)
                expandToFullScreen()
            }
        }
    }

    private fun observeMatchResult() {
        viewModel.matchResult.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.matchingOverlay.isVisible = true
                    setSheetInteractionLocked(true)
                }
                is UiState.Success -> {
                    binding.matchingOverlay.isVisible = false
                    setSheetInteractionLocked(false)

                    Snackbar.make(
                        binding.root,
                        "Eşleştirildi",
                        Snackbar.LENGTH_SHORT
                    ).show()

                    onMatched?.invoke()

                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(600.milliseconds)
                        dismiss()
                    }
                }
                is UiState.Error -> {
                    binding.matchingOverlay.isVisible = false
                    setSheetInteractionLocked(false)

                    Snackbar.make(
                        binding.root,
                        state.message,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
                else -> Unit
            }
        }
    }

    private fun setSheetInteractionLocked(locked: Boolean) {
        isCancelable = !locked

        (dialog as? BottomSheetDialog)?.let { d ->
            val bottomSheet = d.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet
            )
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.isDraggable = !locked
            }
        }
    }

    private fun expandToFullScreen() {
        (dialog as? BottomSheetDialog)?.let { d ->
            val bottomSheet = d.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet
            )
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.isFitToContents = false
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}