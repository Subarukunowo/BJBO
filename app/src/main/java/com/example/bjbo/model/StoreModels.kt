package com.example.bjbo.model

data class StoreInfo(
    val id: Int,
    val user_id: Int,
    val store_name: String,
    val store_type: String, // 'perorangan' or 'official'
    val description: String? = null,
    val phone_number: String? = null,
    val email: String? = null,
    val address: String? = null,
    val ktp_number: String? = null,
    val nib_number: String? = null,
    val npwp_company: String? = null,
    val is_verified: Boolean = false,
    val status: String? = "active",
    val created_at: String? = null
)

data class StoreRegisterRequest(
    val store_name: String,
    val store_type: String, // "perorangan" or "official"
    val phone_number: String,
    val email: String,
    val address: String,
    val description: String,
    val ktp_number: String? = null,
    val nib_number: String? = null,
    val npwp_company: String? = null
)
