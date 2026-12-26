package com.sakurapi.app.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class DateFormatterTest {

    @Test
    fun isoDate_roundTrip() {
        val date = LocalDate.of(2026, 12, 24)
        assertEquals("2026-12-24", DateFormatter.toIsoDate(date))
        assertEquals(date, DateFormatter.fromIsoDate("2026-12-24"))
    }

    @Test
    fun toTimeString_formats24Hour() {
        assertEquals("09:15", DateFormatter.toTimeString(LocalTime.of(9, 15)))
        assertEquals("23:59", DateFormatter.toTimeString(LocalTime.of(23, 59)))
    }

    @Test
    fun toYearMonthKey_formatsCorrectly() {
        assertEquals("2026-12", DateFormatter.toYearMonthKey(YearMonth.of(2026, 12)))
        assertEquals("2026-01", DateFormatter.toYearMonthKey(YearMonth.of(2026, 1)))
    }

    @Test
    fun formatFullAndShortMonthYear_indonesianLocale() {
        assertEquals("Desember 2026", DateFormatter.formatFullMonthYear(YearMonth.of(2026, 12)))
        assertEquals("Des 2026", DateFormatter.formatShortMonthYear(YearMonth.of(2026, 12)))
    }

    @Test
    fun formatShortDate_indonesianLocale() {
        assertEquals("24 Des 2026", DateFormatter.formatShortDate(LocalDate.of(2026, 12, 24)))
        assertEquals("1 Jan 2026", DateFormatter.formatShortDate(LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun formatGroupHeader_todayYesterdayAndOlder() {
        val today = LocalDate.of(2026, 12, 24)
        assertEquals("Hari ini, 24 Des 2026", DateFormatter.formatGroupHeader(today, today))
        assertEquals("Kemarin, 23 Des 2026", DateFormatter.formatGroupHeader(today.minusDays(1), today))
        assertEquals("20 Des 2026", DateFormatter.formatGroupHeader(LocalDate.of(2026, 12, 20), today))
    }
}
