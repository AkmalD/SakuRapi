package com.sakurapi.app.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {

    private val indonesiaLocale = Locale("id", "ID")

    private fun numberFormat(): NumberFormat =
        NumberFormat.getIntegerInstance(indonesiaLocale).apply {
            isGroupingUsed = true
        }

    /**
     * Memformat angka bulat Rupiah tanpa tanda plus.
     * Contoh: 3150000 -> "Rp 3.150.000", -42000 -> "-Rp 42.000", 0 -> "Rp 0"
     */
    fun formatRupiah(amount: Long): String {
        val formattedAbs = numberFormat().format(abs(amount))
        return if (amount < 0) "-Rp $formattedAbs" else "Rp $formattedAbs"
    }

    /**
     * Memformat angka bulat Rupiah dengan tanda eksplisit (+/-) untuk pemasukan/pengeluaran/selisih.
     * Contoh: 12500000 -> "+Rp 12.500.000", -42000 -> "-Rp 42.000", 0 -> "Rp 0"
     */
    fun formatSignedRupiah(amount: Long): String {
        if (amount == 0L) return "Rp 0"
        val formattedAbs = numberFormat().format(abs(amount))
        return if (amount > 0) "+Rp $formattedAbs" else "-Rp $formattedAbs"
    }

    /**
     * Memformat nominal angka tanpa prefix "Rp", cocok untuk text field input nominal.
     * Contoh: 45000 -> "45.000", 0 -> "0"
     */
    fun formatInputNumber(amount: Long): String {
        return numberFormat().format(abs(amount))
    }

    /**
     * Mengubah string input pengguna (mis. "Rp 45.000", "45.000", "45000", "") menjadi Long.
     * Karakter non-digit akan diabaikan; mengembalikan 0L jika kosong atau tidak valid.
     */
    fun parseAmount(rawInput: String): Long {
        val digitsOnly = rawInput.filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return 0L
        return digitsOnly.toLongOrNull() ?: 0L
    }
}
