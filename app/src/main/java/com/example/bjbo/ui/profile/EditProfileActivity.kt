package com.example.bjbo.ui.profile

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.data.local.SharedPreferencesHelper
import com.example.bjbo.databinding.ActivityEditProfileBinding
import com.example.bjbo.model.ProfileRequest
import com.example.bjbo.model.UserRespons
import com.example.bjbo.data.remote.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = SharedPreferencesHelper.getUserId(this)
        val name = SharedPreferencesHelper.getUserName(this)

        binding.etName.setText(name)

        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnSave.setOnClickListener {
            val updatedName = binding.etName.text.toString().trim()
            val updatedEmail = binding.etEmail.text.toString().trim()

            if (userId != -1 && updatedName.isNotEmpty() && updatedEmail.isNotEmpty()) {
                updateUserProfile(userId, updatedName, updatedEmail)
            } else {
                Toast.makeText(this, "Harap isi semua kolom dengan benar!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUserProfile(userId: Int, name: String, email: String) {
        val profileRequest = ProfileRequest(
            name = name,
            email = email,
            nomor_hp = "",
            alamat = "",
            kelamin = "",
            profile_picture = null
        )

        ApiClient.instance.updateUserProfile(userId, profileRequest).enqueue(object : Callback<UserRespons> {
            override fun onResponse(call: Call<UserRespons>, response: Response<UserRespons>) {
                if (response.isSuccessful && response.body()?.isSuccessful() == true) {
                    val token = SharedPreferencesHelper.getAuthToken(this@EditProfileActivity).orEmpty()
                    SharedPreferencesHelper.saveUserPreferences(this@EditProfileActivity, userId, name, token)
                    Toast.makeText(this@EditProfileActivity, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@EditProfileActivity,
                        response.body()?.message ?: "Gagal memperbarui profil.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<UserRespons>, t: Throwable) {
                Toast.makeText(this@EditProfileActivity, "Kesalahan jaringan: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
