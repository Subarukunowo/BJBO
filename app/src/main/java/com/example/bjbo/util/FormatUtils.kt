package com.example.bjbo.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Shared formatting helpers for currency and display strings.
 */
object FormatUtils {
    private val indonesiaLocale: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    fun formatRupiah(amount: Long): String = try {
        NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
            maximumFractionDigits = 0
        }.format(amount)
    } catch (_: Exception) {
        "Rp $amount"
    }

    fun formatRupiah(amount: Double): String = formatRupiah(amount.toLong())
}
