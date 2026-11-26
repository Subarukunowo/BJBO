package com.example.bjbo.model

import com.google.gson.annotations.SerializedName

data class BjpayWalletData(
    @SerializedName("saldo", alternate = ["balance"])
    val balance: Long = 0L,
    val formatted_saldo: String? = null,
    @SerializedName("history", alternate = ["transactions"])
    val transactions: List<BjpayTransaction>? = null
)

data class BjpayTransaction(
    val id: Int = 0,
    val type: String? = "payment", // 'topup', 'payment', 'refund'
    @SerializedName("amount", alternate = ["total_amount"])
    val amount: Long = 0L,
    @SerializedName("description", alternate = ["invoice_number"])
    val description: String? = null,
    val created_at: String? = null
)

data class TopupRequest(
    val nominal: Long
)

data class RekberWalletData(
    @SerializedName("saldo_rekber", alternate = ["balance"])
    val balance: Long = 0L,
    val bank_accounts: List<BankAccount>? = null,
    val withdrawals: PaginatedData<PencairanRekber>? = null
)

data class BankAccount(
    val id: Int,
    val bank_name: String,
    val account_number: String,
    val account_name: String
)

data class BankAccountRequest(
    val bank_name: String,
    val account_number: String,
    val account_name: String
)

data class WithdrawRequest(
    val amount: Long,
    val bank_account_id: Int? = null
)

data class PencairanRekber(
    val id: Int,
    val amount: Long,
    val status: String, // 'pending', 'diproses', 'selesai', 'ditolak'
    val created_at: String
)
