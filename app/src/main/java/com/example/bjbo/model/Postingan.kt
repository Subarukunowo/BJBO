package com.example.bjbo.model

data class PaginatedData<T>(
    val current_page: Int = 1,
    val data: List<T> = emptyList()
)

data class Postingan(
    val id: Int,
    val name: String,
    val price: Long,
    val category: String,
    val description: String,
    var image: String?,
    val lokasi: String,
    val user_id: Int,
    val username: String,
    val status: String,
    val created_at: String,
    val updated_at: String,
    val ulasan: List<Ulasan> = emptyList()
)
