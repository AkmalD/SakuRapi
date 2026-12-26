package com.sakurapi.app.domain.usecase

import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.BudgetRepository
import com.sakurapi.app.domain.repository.TransactionRepository
import com.sakurapi.app.util.DateFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlin.math.roundToInt

data class TransactionDateGroup(
    val date: LocalDate,
    val headerLabel: String,
    val transactions: List<Transaction>,
)

data class BerandaSummary(
    val yearMonth: YearMonth,
    val monthLabel: String,
    val budgetLimit: Long,
    val hasBudgetSet: Boolean,
    val totalIncome: Long,
    val totalExpense: Long,
    val remainingBudget: Long,
    val usedPercentage: Int,
    val progressFraction: Float,
    val isOverBudget: Boolean,
    val topExpenseCategories: List<CategoryTotal>,
    val recentTransactionGroups: List<TransactionDateGroup>,
)

class GetBerandaSummaryUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
) {
    operator fun invoke(
        yearMonth: YearMonth = YearMonth.now(),
        today: LocalDate = LocalDate.now(),
        recentLimit: Int = 20,
    ): Flow<BerandaSummary> {
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()

        return combine(
            budgetRepository.observeEffectiveBudget(yearMonth),
            transactionRepository.observeTotalByTypeAndDateRange(TransactionType.INCOME, startDate, endDate),
            transactionRepository.observeTotalByTypeAndDateRange(TransactionType.EXPENSE, startDate, endDate),
            transactionRepository.observeTopCategoryTotals(TransactionType.EXPENSE, startDate, endDate, limit = 3),
            transactionRepository.observeRecentTransactions(limit = recentLimit),
        ) { budget, totalIncome, totalExpense, topCategories, recentTransactions ->
            val limit = budget?.limitAmount ?: 0L
            val hasBudgetSet = limit > 0L
            val remaining = limit - totalExpense
            val isOverBudget = hasBudgetSet && totalExpense > limit

            val usedPercentage = when {
                !hasBudgetSet -> if (totalExpense > 0L) 100 else 0
                else -> ((totalExpense.toDouble() / limit.toDouble()) * 100.0).roundToInt()
            }
            val progressFraction = when {
                !hasBudgetSet -> if (totalExpense > 0L) 1f else 0f
                else -> (totalExpense.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
            }

            val grouped = recentTransactions
                .groupBy { it.date }
                .entries
                .sortedByDescending { it.key }
                .map { (date, txs) ->
                    TransactionDateGroup(
                        date = date,
                        headerLabel = DateFormatter.formatGroupHeader(date, today),
                        transactions = txs,
                    )
                }

            BerandaSummary(
                yearMonth = yearMonth,
                monthLabel = DateFormatter.formatFullMonthYear(yearMonth),
                budgetLimit = limit,
                hasBudgetSet = hasBudgetSet,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                remainingBudget = remaining,
                usedPercentage = usedPercentage,
                progressFraction = progressFraction,
                isOverBudget = isOverBudget,
                topExpenseCategories = topCategories,
                recentTransactionGroups = grouped,
            )
        }
    }
}

class UpsertMonthlyBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(yearMonth: YearMonth, limitAmount: Long): Result<Unit> {
        if (limitAmount < 0L) {
            return Result.failure(IllegalArgumentException("Batas pengeluaran tidak boleh negatif."))
        }
        budgetRepository.upsertBudget(yearMonth, limitAmount)
        return Result.success(Unit)
    }
}
