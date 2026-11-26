package com.example.bjbo.model

data class LoginData(
    val user: User,
    val token: String,
    val token_type: String? = "Bearer"
)

data class UserRespons(
    val success: Boolean,
    val message: String,
    val data: User?,
    val token: String? = null
) {
    fun isSuccessful(): Boolean = success
}

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val alamat: String? = null,
    val nomor_hp: String? = null,
    val kelamin: String? = null,
    val profile_picture: String? = null,
    val saldo_bjpay: Long = 0L,
    val saldo_rekber: Long = 0L,
    val is_blocked: Boolean? = false,
    val created_at: String? = null,
    val updated_at: String? = null
) {
    val isBlocked: Boolean
        get() = is_blocked == true
}