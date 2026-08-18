package com.example.acbademadminpanel.ui.dashboard

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.acbademadminpanel.R
import com.example.acbademadminpanel.data.repository.MockAdminRepository
import com.example.acbademadminpanel.databinding.BottomsheetCreateAdminBinding
import com.example.acbademadminpanel.ui.pharmacies.UiState
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class CreateAdminBottomSheet(
    private val onAdminCreated: (() -> Unit)? = null
) : BottomSheetDialogFragment() {

    private var _binding: BottomsheetCreateAdminBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateAdminViewModel by viewModels {
        CreateAdminViewModelFactory(MockAdminRepository())
    }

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
        _binding = BottomsheetCreateAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeResult()
    }

    private fun setupListeners() {
        binding.btnCreate.setOnClickListener {
            attemptCreate()
        }

        val clearErrorOnType = { til: com.google.android.material.textfield.TextInputLayout ->
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    til.error = null
                }
                override fun afterTextChanged(s: Editable?) {}
            }
        }

        binding.etEmail.addTextChangedListener(clearErrorOnType(binding.tilEmail))
        binding.etPassword.addTextChangedListener(clearErrorOnType(binding.tilPassword))
        binding.etPasswordConfirm.addTextChangedListener(clearErrorOnType(binding.tilPasswordConfirm))
    }

    private fun attemptCreate() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val passwordConfirm = binding.etPasswordConfirm.text.toString()

        var isValid = true

        when {
            email.isEmpty() -> {
                binding.tilEmail.error = "E-posta adresi boş bırakılamaz"
                isValid = false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = "Geçerli bir e-posta adresi girin"
                isValid = false
            }
            else -> binding.tilEmail.error = null
        }

        when {
            password.isEmpty() -> {
                binding.tilPassword.error = "Şifre boş bırakılamaz"
                isValid = false
            }
            password.length < 6 -> {
                binding.tilPassword.error = "Şifre en az 6 karakter olmalı"
                isValid = false
            }
            else -> binding.tilPassword.error = null
        }

        when {
            passwordConfirm.isEmpty() -> {
                binding.tilPasswordConfirm.error = "Şifre tekrarını gir"
                isValid = false
            }
            password != passwordConfirm -> {
                binding.tilPasswordConfirm.error = "Şifreler eşleşmiyor"
                isValid = false
            }
            else -> binding.tilPasswordConfirm.error = null
        }

        if (!isValid) return

        viewModel.createAdmin(email, password)
    }

    private fun observeResult() {
        viewModel.createResult.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.loadingOverlay.isVisible = true
                    setInteractionLocked(true)
                }
                is UiState.Success -> {
                    binding.loadingOverlay.isVisible = false
                    setInteractionLocked(false)

                    Snackbar.make(binding.root, "Admin hesabı oluşturuldu", Snackbar.LENGTH_SHORT).show()
                    onAdminCreated?.invoke()

                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(600.milliseconds)
                        dismiss()
                    }
                }
                is UiState.Error -> {
                    binding.loadingOverlay.isVisible = false
                    setInteractionLocked(false)

                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
                else -> Unit
            }
        }
    }

    private fun setInteractionLocked(locked: Boolean) {
        isCancelable = !locked

        (dialog as? BottomSheetDialog)?.let { d ->
            val bottomSheet = d.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet
            )
            bottomSheet?.let {
                BottomSheetBehavior.from(it).isDraggable = !locked
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}