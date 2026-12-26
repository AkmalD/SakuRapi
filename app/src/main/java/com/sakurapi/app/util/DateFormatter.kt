package com.sakurapi.app.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    private val indonesiaLocale = Locale("id", "ID")

    private val isoDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ISO_LOCAL_DATE // YYYY-MM-DD

    private val timeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", indonesiaLocale)

    private val fullMonthYearFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM yyyy", indonesiaLocale)

    private val shortMonthYearFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM yyyy", indonesiaLocale)

    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", indonesiaLocale)

    private val yearMonthKeyFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM", Locale.US)

    /** Contoh: "2026-12-24" */
    fun toIsoDate(date: LocalDate): String = date.format(isoDateFormatter)

    /** Parsing "2026-12-24" -> LocalDate */
    fun fromIsoDate(isoDate: String): LocalDate = LocalDate.parse(isoDate, isoDateFormatter)

    /** Contoh: "09:15" */
    fun toTimeString(time: LocalTime): String = time.format(timeFormatter)

    /** Contoh: "2026-12" */
    fun toYearMonthKey(yearMonth: YearMonth): String = yearMonth.format(yearMonthKeyFormatter)

    /** Contoh: "Desember 2026" */
    fun formatFullMonthYear(yearMonth: YearMonth): String =
        yearMonth.format(fullMonthYearFormatter).capitalizeFirst()

    /** Contoh: "Des 2026" */
    fun formatShortMonthYear(yearMonth: YearMonth): String =
        yearMonth.format(shortMonthYearFormatter).replace(".", "").capitalizeFirst()

    /** Contoh: "24 Des 2026" */
    fun formatShortDate(date: LocalDate): String =
        date.format(shortDateFormatter).replace(".", "")

    /**
     * Memformat label grup tanggal di daftar transaksi Beranda.
     * Contoh:
     * - Hari ini -> "Hari ini, 24 Des 2026"
     * - Kemarin -> "Kemarin, 23 Des 2026"
     * - Tanggal lain -> "20 Des 2026"
     */
    fun formatGroupHeader(date: LocalDate, today: LocalDate = LocalDate.now()): String {
        val shortDate = formatShortDate(date)
        return when (date) {
            today -> "Hari ini, $shortDate"
            today.minusDays(1) -> "Kemarin, $shortDate"
            else -> shortDate
        }
    }

    private fun String.capitalizeFirst(): String =
        replaceFirstChar { if (it.isLowerCase()) it.titlecase(indonesiaLocale) else it.toString() }
}
