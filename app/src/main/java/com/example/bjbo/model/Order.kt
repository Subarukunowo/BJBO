package com.example.bjbo.model

import com.google.gson.annotations.SerializedName

data class Order(
    val id: Int = 0,
    val order_number: String? = null,
    val user_id: Int = 0,
    val postingan_id: Int = 0,
    val penjual_id: Int = 0,
    @SerializedName("final_price", alternate = ["total_harga"])
    val total_harga: Double = 0.0,
    val total_price: Long = 0L,
    val ongkir: Long = 0L,
    val diskon_ongkir: Long = 0L,
    val status: String = "pending",
    val shipping_status: String? = "menunggu_konfirmasi",
    val kurir_name: String? = null,
    val nomor_resi: String? = null,
    val metode_pembayaran: String? = null,
    val last_checkpoint: String? = null,
    val snap_token: String? = null,
    val redirect_url: String? = null,
    val postingan: Postingan? = null,
    val created_at: String? = null
)
