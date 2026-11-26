package com.example.bjbo.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.data.local.SharedPreferencesHelper
import com.example.bjbo.data.remote.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LogoutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        performLogout()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun performLogout() {
        val token = SharedPreferencesHelper.getAuthToken(this)
        if (!token.isNullOrEmpty()) {
            ApiClient.instance.logoutV1()
                .enqueue(object : Callback<com.example.bjbo.model.ApiResponse<Any>> {
                    override fun onResponse(
                        call: Call<com.example.bjbo.model.ApiResponse<Any>>,
                        response: Response<com.example.bjbo.model.ApiResponse<Any>>
                    ) {
                        completeLocalLogout("Logout berhasil!")
                    }

                    override fun onFailure(
                        call: Call<com.example.bjbo.model.ApiResponse<Any>>,
                        t: Throwable
                    ) {
                        completeLocalLogout("Sesi lokal dibersihkan.")
                    }
                })
        } else {
            completeLocalLogout("Logout berhasil!")
        }
    }

    private fun completeLocalLogout(message: String) {
        SharedPreferencesHelper.clearUserPreferences(this)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        navigateToLogin()
    }
}
