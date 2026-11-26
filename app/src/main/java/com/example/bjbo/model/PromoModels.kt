package com.example.bjbo.model

import com.google.gson.annotations.SerializedName

data class PromoBanner(
    val id: Int = 0,
    val title: String = "",
    val slug: String? = null,
    val type: String? = "banner_iklan",
    val code: String? = null,
    val discount_percentage: Int = 0,
    val discount_amount: Long = 0L,
    @SerializedName("banner_image", alternate = ["image"])
    val image: String? = null,
    val description: String? = null,
    val end_date: String? = null,
    val link_url: String? = null
)

data class PromoVoucher(
    val id: Int,
    val code: String,
    val title: String,
    val description: String? = null,
    val type: String, // 'percent', 'nominal'
    val discount_percent: Int? = null,
    val discount_amount: Long? = null,
    val min_spend: Long = 0L
)

data class ValidatePromoRequest(
    val code: String,
    val total_price: Long
)

data class ValidatePromoResponse(
    val code: String,
    val discount_amount: Long,
    val final_price: Long,
    val message: String? = null
)
