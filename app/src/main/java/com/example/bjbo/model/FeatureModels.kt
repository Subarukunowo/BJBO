package com.example.bjbo.model

import com.google.gson.annotations.SerializedName

data class CourierOption(
    val code: String = "sedagho",
    val name: String = "Kurir Lokal Sedagho Bengkalis",
    val ongkir: Long = 10000L,
    val estimasi: String = "Hari Ini"
)

data class CheckoutRequest(
    val postingan_id: Int,
    val catatan: String? = null,
    val promo_code: String? = null,
    val metode_pembayaran: String = "transfer",
    val kurir_code: String = "sedagho"
)

data class PayOrderRequest(
    val payment_type: String = "midtrans_inapp",
    val transaction_id: String? = null
)

data class ChatConversation(
    @SerializedName("other_user", alternate = ["partner", "user"])
    val other_user: User? = null,
    val user_id: Int = 0,
    val name: String? = null,
    val last_message: String? = null,
    val updated_at: String? = null,
    val unread_count: Int = 0,
    val postingan_id: Int? = null
)

data class ChatMessage(
    val id: Int = 0,
    val sender_id: Int = 0,
    val receiver_id: Int = 0,
    val postingan_id: Int? = null,
    val message: String? = null,
    val decrypted_message: String? = null,
    val created_at: String? = null
) {
    fun readableMessage(): String = decrypted_message?.takeIf { it.isNotBlank() } ?: message.orEmpty()
}

data class ChatMessagesData(
    val other_user: User? = null,
    val messages: List<ChatMessage>? = null
)

data class SendChatRequest(
    val receiver_id: Int,
    val postingan_id: Int? = null,
    val message: String
)
