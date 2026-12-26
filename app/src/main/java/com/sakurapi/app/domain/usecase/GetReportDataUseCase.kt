package com.sakurapi.app.domain.usecase

import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.TransactionRepository
import com.sakurapi.app.util.DateFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

sealed interface PeriodFilter {
    data class Daily(val date: LocalDate = LocalDate.now()) : PeriodFilter
    data class Monthly(val yearMonth: YearMonth = YearMonth.now()) : PeriodFilter
    data class Yearly(val year: Int = LocalDate.now().year) : PeriodFilter
    data class CustomDate(val date: LocalDate = LocalDate.now()) : PeriodFilter
    data class CustomRange(val startDate: LocalDate, val endDate: LocalDate) : PeriodFilter
}

data class ResolvedPeriod(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val subtitle: String,
    val fileSlug: String,
)

data class ReportData(
    val period: ResolvedPeriod,
    val totalIncome: Long,
    val totalExpense: Long,
    val netBalance: Long,
    val categoryTotals: List<CategoryTotal>,
    val transactions: List<Transaction>,
)

class GetReportDataUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(filter: PeriodFilter): Flow<ReportData> {
        val resolved = resolvePeriod(filter)

        return combine(
            transactionRepository.observeTotalByTypeAndDateRange(
                TransactionType.INCOME,
                resolved.startDate,
                resolved.endDate,
            ),
            transactionRepository.observeTotalByTypeAndDateRange(
                TransactionType.EXPENSE,
                resolved.startDate,
                resolved.endDate,
            ),
            transactionRepository.observeCategoryTotalsByDateRange(
                resolved.startDate,
                resolved.endDate,
            ),
            transactionRepository.observeTransactionsByDateRange(
                resolved.startDate,
                resolved.endDate,
            ),
        ) { totalIncome, totalExpense, categoryTotals, transactions ->
            ReportData(
                period = resolved,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                netBalance = totalIncome - totalExpense,
                categoryTotals = categoryTotals,
                transactions = transactions,
            )
        }
    }

    companion object {
        fun resolvePeriod(filter: PeriodFilter): ResolvedPeriod = when (filter) {
            is PeriodFilter.Daily -> ResolvedPeriod(
                startDate = filter.date,
                endDate = filter.date,
                subtitle = "Harian • ${DateFormatter.formatShortDate(filter.date)}",
                fileSlug = "Harian_${DateFormatter.toIsoDate(filter.date)}",
            )

            is PeriodFilter.Monthly -> ResolvedPeriod(
                startDate = filter.yearMonth.atDay(1),
                endDate = filter.yearMonth.atEndOfMonth(),
                subtitle = "Bulanan • ${DateFormatter.formatShortMonthYear(filter.yearMonth)}",
                fileSlug = "Bulanan_${DateFormatter.toYearMonthKey(filter.yearMonth)}",
            )

            is PeriodFilter.Yearly -> ResolvedPeriod(
                startDate = LocalDate.of(filter.year, 1, 1),
                endDate = LocalDate.of(filter.year, 12, 31),
                subtitle = "Tahunan • ${filter.year}",
                fileSlug = "Tahunan_${filter.year}",
            )

            is PeriodFilter.CustomDate -> ResolvedPeriod(
                startDate = filter.date,
                endDate = filter.date,
                subtitle = "Tanggal Kustom • ${DateFormatter.formatShortDate(filter.date)}",
                fileSlug = "Tanggal_${DateFormatter.toIsoDate(filter.date)}",
            )

            is PeriodFilter.CustomRange -> {
                val (start, end) = if (filter.startDate <= filter.endDate) {
                    filter.startDate to filter.endDate
                } else {
                    filter.endDate to filter.startDate
                }
                ResolvedPeriod(
                    startDate = start,
                    endDate = end,
                    subtitle = "${DateFormatter.formatShortDate(start)} – ${DateFormatter.formatShortDate(end)}",
                    fileSlug = "Rentang_${DateFormatter.toIsoDate(start)}_sd_${DateFormatter.toIsoDate(end)}",
                )
            }
        }
    }
}
