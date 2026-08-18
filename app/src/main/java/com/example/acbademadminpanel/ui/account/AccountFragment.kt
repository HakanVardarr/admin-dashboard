package com.example.acbademadminpanel.ui.account

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.example.acbademadminpanel.databinding.FragmentAccountBinding
import com.example.acbademadminpanel.ui.base.BaseFragment
import com.example.acbademadminpanel.ui.login.LoginActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.orhanobut.hawk.Hawk

class AccountFragment : BaseFragment<FragmentAccountBinding>(FragmentAccountBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindAdminInfo()
        setupListeners()
    }

    private fun bindAdminInfo() {
        val email = "admin@acibadem.edu.tr"
        binding.tvAdminEmail.text = email
        binding.tvAvatarInitial.text = email.first().uppercase()
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Çıkış Yap")
            .setMessage("Hesabından çıkış yapmak istediğine emin misin?")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Çıkış Yap") { _, _ ->
                performLogout()
            }
            .show()
    }

    private fun performLogout() {
        Hawk.deleteAll()

        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}