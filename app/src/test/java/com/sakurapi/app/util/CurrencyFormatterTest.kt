package com.sakurapi.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun formatRupiah_zeroAndPositiveValues() {
        assertEquals("Rp 0", CurrencyFormatter.formatRupiah(0L))
        assertEquals("Rp 500", CurrencyFormatter.formatRupiah(500L))
        assertEquals("Rp 45.000", CurrencyFormatter.formatRupiah(45_000L))
        assertEquals("Rp 3.150.000", CurrencyFormatter.formatRupiah(3_150_000L))
        assertEquals("Rp 12.500.000", CurrencyFormatter.formatRupiah(12_500_000L))
        assertEquals("Rp 1.250.000.000", CurrencyFormatter.formatRupiah(1_250_000_000L))
    }

    @Test
    fun formatRupiah_negativeValues() {
        assertEquals("-Rp 42.000", CurrencyFormatter.formatRupiah(-42_000L))
        assertEquals("-Rp 1.500.000", CurrencyFormatter.formatRupiah(-1_500_000L))
    }

    @Test
    fun formatSignedRupiah_positiveNegativeAndZero() {
        assertEquals("Rp 0", CurrencyFormatter.formatSignedRupiah(0L))
        assertEquals("+Rp 12.500.000", CurrencyFormatter.formatSignedRupiah(12_500_000L))
        assertEquals("-Rp 42.000", CurrencyFormatter.formatSignedRupiah(-42_000L))
    }

    @Test
    fun formatInputNumber_formatsWithoutPrefix() {
        assertEquals("0", CurrencyFormatter.formatInputNumber(0L))
        assertEquals("45.000", CurrencyFormatter.formatInputNumber(45_000L))
        assertEquals("7.500.000", CurrencyFormatter.formatInputNumber(7_500_000L))
    }

    @Test
    fun parseAmount_handlesFormattedAndRawInputs() {
        assertEquals(0L, CurrencyFormatter.parseAmount(""))
        assertEquals(0L, CurrencyFormatter.parseAmount("   "))
        assertEquals(0L, CurrencyFormatter.parseAmount("abc"))
        assertEquals(45_000L, CurrencyFormatter.parseAmount("45000"))
        assertEquals(45_000L, CurrencyFormatter.parseAmount("45.000"))
        assertEquals(7_500_000L, CurrencyFormatter.parseAmount("Rp 7.500.000"))
    }
}
