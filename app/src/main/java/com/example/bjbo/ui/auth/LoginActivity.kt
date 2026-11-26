package com.example.bjbo.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.data.local.SharedPreferencesHelper
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ActivityMainBinding
import com.example.bjbo.model.UiState
import com.example.bjbo.ui.home.BerandaActivity
import com.example.bjbo.viewmodel.AuthViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (SharedPreferencesHelper.isUserLoggedIn(this)) {
            ApiClient.authToken = SharedPreferencesHelper.getAuthToken(this)
            navigateToHome()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        observeViewModel()
        setupListeners()
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Mohon isi email dan password.", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.login(email, password)
            }
        }

        binding.registerText.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> binding.loginButton.isEnabled = false
                is UiState.Success -> {
                    binding.loginButton.isEnabled = true
                    val user = state.data.data!!
                    val token = state.data.token.orEmpty()
                    SharedPreferencesHelper.saveUserPreferences(
                        context = this,
                        userId = user.id,
                        userName = user.name,
                        token = token
                    )
                    Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()
                    navigateToHome()
                }
                is UiState.Error -> {
                    binding.loginButton.isEnabled = true
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                UiState.Idle -> Unit
            }
        }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, BerandaActivity::class.java))
        finish()
    }
}
