package com.example.bjbo.data.repository

import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.LoginData
import com.example.bjbo.model.LoginRequest
import com.example.bjbo.model.RegisterRequest
import com.example.bjbo.model.User
import com.example.bjbo.model.UserRespons
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AuthRepository {

    fun login(
        email: String,
        password: String,
        onResult: (Result<UserRespons>) -> Unit
    ) {
        ApiClient.instance.loginV1(LoginRequest(email, password))
            .enqueue(object : Callback<ApiResponse<LoginData>> {
                override fun onResponse(
                    call: Call<ApiResponse<LoginData>>,
                    response: Response<ApiResponse<LoginData>>
                ) {
                    val body = response.body()
                    val loginData = body?.data
                    if (response.isSuccessful && body != null && body.success && loginData != null) {
                        onResult(
                            Result.success(
                                UserRespons(
                                    success = true,
                                    message = body.message ?: "Login berhasil.",
                                    data = loginData.user,
                                    token = loginData.token
                                )
                            )
                        )
                    } else {
                        val msg = body?.message ?: "Login gagal (${response.code()})"
                        onResult(Result.failure(Exception(msg)))
                    }
                }

                override fun onFailure(call: Call<ApiResponse<LoginData>>, t: Throwable) {
                    onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
                }
            })
    }

    fun register(
        name: String,
        email: String,
        password: String,
        onResult: (Result<User>) -> Unit
    ) {
        ApiClient.instance.registerUser(RegisterRequest(name = name, email = email, password = password))
            .enqueue(object : Callback<User> {
                override fun onResponse(call: Call<User>, response: Response<User>) {
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        onResult(Result.success(body))
                    } else {
                        val msg = response.errorBody()?.string() ?: "Gagal registrasi (${response.code()})"
                        onResult(Result.failure(Exception(msg)))
                    }
                }

                override fun onFailure(call: Call<User>, t: Throwable) {
                    onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
                }
            })
    }
}
