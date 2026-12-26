package com.sakurapi.app.data.repository

import com.sakurapi.app.data.local.dao.CategoryDao
import com.sakurapi.app.data.local.dao.MonthlyBudgetDao
import com.sakurapi.app.data.local.dao.TransactionDao
import com.sakurapi.app.data.local.entity.CategoryEntity
import com.sakurapi.app.data.local.entity.MonthlyBudgetEntity
import com.sakurapi.app.data.local.entity.TransactionEntity
import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.MonthlyBudget
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.BudgetRepository
import com.sakurapi.app.domain.repository.CategoryRepository
import com.sakurapi.app.domain.repository.TransactionRepository
import com.sakurapi.app.util.DateFormatter
import com.sakurapi.app.widget.WidgetRefresher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    override fun observeCategories(type: TransactionType): Flow<List<Category>> =
        categoryDao.observeByType(type.name).map { list -> list.map { it.toDomain() } }

    override fun observeAllCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getCategoryById(id: Long): Category? =
        categoryDao.getById(id)?.toDomain()

    override suspend fun existsByName(name: String, type: TransactionType): Boolean =
        categoryDao.countByNameAndType(name, type.name) > 0

    override suspend fun addCustomCategory(
        name: String,
        type: TransactionType,
        iconKey: String,
        colorRole: CategoryColorRole,
    ): Long {
        val nextSortOrder = categoryDao.getMaxSortOrder(type.name) + 1
        return categoryDao.insert(
            CategoryEntity(
                name = name.trim(),
                type = type.name,
                iconKey = iconKey,
                colorRole = colorRole.name,
                isDefault = false,
                sortOrder = nextSortOrder,
            )
        )
    }
}

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val widgetRefresher: WidgetRefresher,
) : TransactionRepository {

    constructor(transactionDao: TransactionDao) : this(transactionDao, WidgetRefresher.NoOp)

    override suspend fun insertTransaction(
        type: TransactionType,
        amount: Long,
        categoryId: Long,
        note: String,
        date: LocalDate,
        time: LocalTime,
    ): Long {
        val now = System.currentTimeMillis()
        val id = transactionDao.insert(
            TransactionEntity(
                type = type.name,
                amount = amount,
                categoryId = categoryId,
                note = note.trim(),
                transactionDate = DateFormatter.toIsoDate(date),
                transactionTime = DateFormatter.toTimeString(time),
                createdAt = now,
                updatedAt = now,
            )
        )
        widgetRefresher.refresh()
        return id
    }

    override suspend fun updateTransaction(
        id: Long,
        type: TransactionType,
        amount: Long,
        categoryId: Long,
        note: String,
        date: LocalDate,
        time: LocalTime,
        createdAt: Long,
    ) {
        transactionDao.update(
            TransactionEntity(
                id = id,
                type = type.name,
                amount = amount,
                categoryId = categoryId,
                note = note.trim(),
                transactionDate = DateFormatter.toIsoDate(date),
                transactionTime = DateFormatter.toTimeString(time),
                createdAt = createdAt,
                updatedAt = System.currentTimeMillis(),
            )
        )
        widgetRefresher.refresh()
    }

    override suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
        widgetRefresher.refresh()
    }

    override suspend fun getTransactionById(id: Long): Transaction? =
        transactionDao.getByIdWithCategory(id)?.toDomain()

    override fun observeTransactionsByDateRange(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<Transaction>> = transactionDao.observeByDateRange(
        startDate = DateFormatter.toIsoDate(startDate),
        endDate = DateFormatter.toIsoDate(endDate),
    ).map { list -> list.map { it.toDomain() } }

    override fun observeRecentTransactions(limit: Int): Flow<List<Transaction>> =
        transactionDao.observeRecent(limit).map { list -> list.map { it.toDomain() } }

    override fun observeTotalByTypeAndDateRange(
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<Long> = transactionDao.observeTotalByTypeAndDateRange(
        type = type.name,
        startDate = DateFormatter.toIsoDate(startDate),
        endDate = DateFormatter.toIsoDate(endDate),
    )

    override fun observeCategoryTotalsByDateRange(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<CategoryTotal>> = transactionDao.observeCategoryTotalsByDateRange(
        startDate = DateFormatter.toIsoDate(startDate),
        endDate = DateFormatter.toIsoDate(endDate),
    ).map { list -> list.map { it.toDomain() } }

    override fun observeTopCategoryTotals(
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
        limit: Int,
    ): Flow<List<CategoryTotal>> = transactionDao.observeTopCategoryTotalsByTypeAndDateRange(
        type = type.name,
        startDate = DateFormatter.toIsoDate(startDate),
        endDate = DateFormatter.toIsoDate(endDate),
        limit = limit,
    ).map { list -> list.map { it.toDomain() } }
}

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val monthlyBudgetDao: MonthlyBudgetDao,
    private val widgetRefresher: WidgetRefresher,
) : BudgetRepository {

    constructor(monthlyBudgetDao: MonthlyBudgetDao) : this(monthlyBudgetDao, WidgetRefresher.NoOp)

    override fun observeEffectiveBudget(yearMonth: YearMonth): Flow<MonthlyBudget?> =
        monthlyBudgetDao.observeEffectiveBudget(DateFormatter.toYearMonthKey(yearMonth))
            .map { it?.toDomain() }

    override suspend fun upsertBudget(yearMonth: YearMonth, limitAmount: Long) {
        monthlyBudgetDao.upsert(
            MonthlyBudgetEntity(
                yearMonth = DateFormatter.toYearMonthKey(yearMonth),
                limitAmount = limitAmount.coerceAtLeast(0L),
                updatedAt = System.currentTimeMillis(),
            )
        )
        widgetRefresher.refresh()
    }
}
