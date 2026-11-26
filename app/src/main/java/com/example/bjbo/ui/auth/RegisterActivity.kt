package com.example.bjbo.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.databinding.ActivityRegisterBinding
import com.example.bjbo.model.UiState
import com.example.bjbo.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        observeViewModel()
        setupListeners()
    }

    private fun setupListeners() {
        binding.registerButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showToast("Harap isi semua field.")
            } else {
                viewModel.register(name, email, password)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> binding.registerButton.isEnabled = false
                is UiState.Success -> {
                    binding.registerButton.isEnabled = true
                    showToast("Registrasi berhasil. Silakan login.")
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                is UiState.Error -> {
                    binding.registerButton.isEnabled = true
                    showToast("Gagal registrasi: ${state.message}")
                }
                UiState.Idle -> Unit
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
