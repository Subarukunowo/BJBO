package com.example.bjbo.model

data class UlasanUser(
    val id: Int,
    val name: String,
    val email: String
)

data class Ulasan(
    val id: Int,
    val postingan_id: Int,
    val user_id: Int,
    val rating: Int,
    val komentar: String,
    val created_at: String?,
    val updated_at: String?,
    val user: User?,
    val postingan: UlasanPostinganSummary?
)

data class UlasanPostinganSummary(
    val id: Int,
    val name: String
)

data class UlasanRequest(
    val postingan_id: Int,
    val user_id: Int,
    val rating: Int,
    val komentar: String
)

data class ReviewListData(
    val reviews: List<Ulasan> = emptyList(),
    val average_rating: Double = 0.0,
    val total_reviews: Int = 0
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)
