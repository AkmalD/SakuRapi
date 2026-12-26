package com.sakurapi.app.domain.repository

import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.MonthlyBudget
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

interface CategoryRepository {
    fun observeCategories(type: TransactionType): Flow<List<Category>>
    fun observeAllCategories(): Flow<List<Category>>
    suspend fun getCategoryById(id: Long): Category?
    suspend fun existsByName(name: String, type: TransactionType): Boolean
    suspend fun addCustomCategory(
        name: String,
        type: TransactionType,
        iconKey: String = "label",
        colorRole: CategoryColorRole = CategoryColorRole.PRIMARY,
    ): Long
}

interface TransactionRepository {
    suspend fun insertTransaction(
        type: TransactionType,
        amount: Long,
        categoryId: Long,
        note: String,
        date: LocalDate,
        time: LocalTime,
    ): Long

    suspend fun updateTransaction(
        id: Long,
        type: TransactionType,
        amount: Long,
        categoryId: Long,
        note: String,
        date: LocalDate,
        time: LocalTime,
        createdAt: Long,
    )

    suspend fun deleteTransaction(id: Long)
    suspend fun getTransactionById(id: Long): Transaction?
    fun observeTransactionsByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Transaction>>
    fun observeRecentTransactions(limit: Int = 20): Flow<List<Transaction>>
    fun observeTotalByTypeAndDateRange(
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<Long>

    fun observeCategoryTotalsByDateRange(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<CategoryTotal>>

    fun observeTopCategoryTotals(
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
        limit: Int = 3,
    ): Flow<List<CategoryTotal>>
}

interface BudgetRepository {
    fun observeEffectiveBudget(yearMonth: YearMonth): Flow<MonthlyBudget?>
    suspend fun upsertBudget(yearMonth: YearMonth, limitAmount: Long)
}
