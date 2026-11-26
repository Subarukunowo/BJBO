package com.example.bjbo.model

data class CartItem(
    val id: Int,
    val user_id: Int,
    val postingan_id: Int,
    var quantity: Int,
    val postingan: Postingan? = null,
    val created_at: String? = null,
    val updated_at: String? = null
)

data class CartData(
    val items: List<CartItem> = emptyList(),
    val total_quantity: Int = 0,
    val subtotal: Long = 0L,
    val total_price: Long = 0L
)

data class AddCartRequest(
    val postingan_id: Int,
    val quantity: Int = 1
)

data class UpdateCartRequest(
    val quantity: Int
)
