package com.example.bjbo.model

import com.google.gson.annotations.SerializedName

data class OrderTrackingData(
    val order_id: Int = 0,
    val order_number: String? = null,
    val kurir_name: String? = null,
    val nomor_resi: String? = null,
    @SerializedName("shipping_status", alternate = ["status"])
    val status: String? = null,
    val last_checkpoint: String? = null,
    val origin: LocationPoint? = null,
    val destination: LocationPoint? = null,
    @SerializedName("current", alternate = ["current_location"])
    val current_location: LocationPoint? = null,
    val delivered_at: String? = null
)

data class LocationPoint(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val address: String? = null
)

data class InvoiceData(
    val invoice_number: String? = null,
    val verification_token: String? = null,
    val order_id: Int = 0,
    val total_amount: Long = 0L,
    val discount_amount: Long = 0L,
    val shipping_fee: Long = 0L,
    val payment_method: String? = null,
    val status: String? = null,
    val created_at: String? = null
)

data class OrderActionRequest(
    val action: String, // 'accept' or 'reject'
    val alasan_penolakan: String? = null
)

data class ShipOrderRequest(
    val kurir_name: String,
    val nomor_resi: String
)
