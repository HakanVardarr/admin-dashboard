package com.example.acbademadminpanel.ui.login

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import com.example.acbademadminpanel.databinding.ActivityLoginBinding
import com.example.acbademadminpanel.ui.base.BaseActivity
import com.example.acbademadminpanel.ui.main.MainActivity
import com.orhanobut.hawk.Hawk

class LoginActivity : BaseActivity<ActivityLoginBinding>(ActivityLoginBinding::inflate) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            var isValid = true

            if (email.isEmpty()) {
                binding.tilEmail.error = "E-posta adresi boş bırakılamaz"
                isValid = false
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Geçerli bir e-posta adresi girin"
                isValid = false
            } else {
                binding.tilEmail.error = null
            }

            if (password.isEmpty()) {
                binding.tilPassword.error = "Şifre boş bırakılamaz"
                isValid = false
            } else {
                binding.tilPassword.error = null
            }

            if (!isValid) return@setOnClickListener

            simulateBackendLogin()
        }

        binding.etEmail.addTextChangedListener(clearErrorOnType(binding.tilEmail))
        binding.etPassword.addTextChangedListener(clearErrorOnType(binding.tilPassword))
    }

    private fun clearErrorOnType(
        til: com.google.android.material.textfield.TextInputLayout
    ) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            til.error = null
        }
        override fun afterTextChanged(s: Editable?) {}
    }

    private fun simulateBackendLogin() {
        val mockJwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxIiwiZW1haWwiOiJoYWthbkBhY2liYWRlbS5lZHUudHIiLCJqdGkiOiJiMWMyZDNlNC1mNWE2LTdiOGMtOWQwZS0xZjJhM2I0YzVkNmUiLCJyb2xlIjoiYWRtaW4iLCJleHAiOjE4OTM0NTYwMDB9.chw6f9H73vyKTD1i_8f8xLxCC7ckSQws8SQcDOLUfkQ"

        Hawk.put("jwt_token", mockJwtToken)
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }
}