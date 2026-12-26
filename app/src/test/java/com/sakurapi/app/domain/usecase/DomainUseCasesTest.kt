package com.sakurapi.app.domain.usecase

import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.MonthlyBudget
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.BudgetRepository
import com.sakurapi.app.domain.repository.CategoryRepository
import com.sakurapi.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class DomainUseCasesTest {

    private lateinit var categoryRepo: InMemoryCategoryRepository
    private lateinit var transactionRepo: InMemoryTransactionRepository
    private lateinit var budgetRepo: InMemoryBudgetRepository

    private lateinit var getBerandaSummary: GetBerandaSummaryUseCase
    private lateinit var upsertBudget: UpsertMonthlyBudgetUseCase
    private lateinit var saveTransaction: SaveTransactionUseCase
    private lateinit var deleteTransaction: DeleteTransactionUseCase
    private lateinit var addCustomCategory: AddCustomCategoryUseCase
    private lateinit var getReportData: GetReportDataUseCase

    @Before
    fun setUp() {
        categoryRepo = InMemoryCategoryRepository()
        transactionRepo = InMemoryTransactionRepository(categoryRepo)
        budgetRepo = InMemoryBudgetRepository()

        getBerandaSummary = GetBerandaSummaryUseCase(transactionRepo, budgetRepo)
        upsertBudget = UpsertMonthlyBudgetUseCase(budgetRepo)
        saveTransaction = SaveTransactionUseCase(transactionRepo)
        deleteTransaction = DeleteTransactionUseCase(transactionRepo)
        addCustomCategory = AddCustomCategoryUseCase(categoryRepo)
        getReportData = GetReportDataUseCase(transactionRepo)
    }

    @Test
    fun berandaSummary_calculatesPercentageRemainingOverBudgetAndGrouping() = runTest {
        val fnbId = categoryRepo.addCustomCategory("F&B", TransactionType.EXPENSE, "restaurant", CategoryColorRole.SECONDARY)
        val gajiId = categoryRepo.addCustomCategory("Gaji Bulanan", TransactionType.INCOME, "payments", CategoryColorRole.SUCCESS)

        upsertBudget(YearMonth.of(2026, 12), 7_500_000L)

        val today = LocalDate.of(2026, 12, 24)
        transactionRepo.insertTransaction(TransactionType.INCOME, 12_500_000L, gajiId, "Gaji", LocalDate.of(2026, 12, 1), LocalTime.of(8, 0))
        transactionRepo.insertTransaction(TransactionType.EXPENSE, 4_350_000L, fnbId, "Makan bulanan", today, LocalTime.of(12, 30))

        val summary = getBerandaSummary(YearMonth.of(2026, 12), today).first()
        assertEquals(7_500_000L, summary.budgetLimit)
        assertTrue(summary.hasBudgetSet)
        assertEquals(12_500_000L, summary.totalIncome)
        assertEquals(4_350_000L, summary.totalExpense)
        assertEquals(3_150_000L, summary.remainingBudget)
        assertEquals(58, summary.usedPercentage)
        assertFalse(summary.isOverBudget)
        assertEquals("Hari ini, 24 Des 2026", summary.recentTransactionGroups.first().headerLabel)

        // Trigger over-budget
        transactionRepo.insertTransaction(TransactionType.EXPENSE, 4_000_000L, fnbId, "Belanja besar", today.minusDays(1), LocalTime.of(15, 0))
        val overSummary = getBerandaSummary(YearMonth.of(2026, 12), today).first()
        assertTrue(overSummary.isOverBudget)
        assertEquals(-850_000L, overSummary.remainingBudget)
        assertEquals(1f, overSummary.progressFraction)
        assertTrue(overSummary.usedPercentage > 100)
    }

    @Test
    fun upsertMonthlyBudget_rejectsNegativeValues() = runTest {
        val result = upsertBudget(YearMonth.of(2026, 12), -100L)
        assertTrue(result.isFailure)
    }

    @Test
    fun saveTransaction_validatesAndHandlesInsertUpdateDelete() = runTest {
        val fnbId = categoryRepo.addCustomCategory("F&B", TransactionType.EXPENSE)

        val zeroResult = saveTransaction(
            SaveTransactionParams(type = TransactionType.EXPENSE, amount = 0L, categoryId = fnbId, note = "", date = LocalDate.of(2026, 12, 24))
        )
        assertTrue(zeroResult is SaveTransactionResult.ValidationError)

        val noCatResult = saveTransaction(
            SaveTransactionParams(type = TransactionType.EXPENSE, amount = 50_000L, categoryId = null, note = "", date = LocalDate.of(2026, 12, 24))
        )
        assertTrue(noCatResult is SaveTransactionResult.ValidationError)

        val insertResult = saveTransaction(
            SaveTransactionParams(
                type = TransactionType.EXPENSE,
                amount = 45_000L,
                categoryId = fnbId,
                note = "  Kopi pagi  ",
                date = LocalDate.of(2026, 12, 24),
                time = LocalTime.of(9, 15),
            )
        )
        assertTrue(insertResult is SaveTransactionResult.Success)
        val insertedId = (insertResult as SaveTransactionResult.Success).transactionId
        assertFalse(insertResult.isUpdate)

        val updateResult = saveTransaction(
            SaveTransactionParams(
                id = insertedId,
                type = TransactionType.EXPENSE,
                amount = 60_000L,
                categoryId = fnbId,
                note = "Kopi + Roti",
                date = LocalDate.of(2026, 12, 24),
            )
        )
        assertTrue(updateResult is SaveTransactionResult.Success && updateResult.isUpdate)
        assertEquals(60_000L, transactionRepo.getTransactionById(insertedId)?.amount)

        deleteTransaction(insertedId)
        assertEquals(null, transactionRepo.getTransactionById(insertedId))
    }

    @Test
    fun addCustomCategory_validatesEmptyLongAndDuplicate() = runTest {
        assertTrue(addCustomCategory("   ") is AddCategoryResult.ValidationError)
        assertTrue(addCustomCategory("A".repeat(25)) is AddCategoryResult.ValidationError)

        val first = addCustomCategory("Transportasi")
        assertTrue(first is AddCategoryResult.Success)

        val duplicate = addCustomCategory("  transportasi ")
        assertTrue(duplicate is AddCategoryResult.ValidationError)
    }

    @Test
    fun reportData_resolvesAllPeriodFiltersIncludingLeapYearAndReversedRange() = runTest {
        val leapMonth = GetReportDataUseCase.resolvePeriod(PeriodFilter.Monthly(YearMonth.of(2024, 2)))
        assertEquals(LocalDate.of(2024, 2, 1), leapMonth.startDate)
        assertEquals(LocalDate.of(2024, 2, 29), leapMonth.endDate)

        val reversed = GetReportDataUseCase.resolvePeriod(
            PeriodFilter.CustomRange(LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 1))
        )
        assertEquals(LocalDate.of(2026, 12, 1), reversed.startDate)
        assertEquals(LocalDate.of(2026, 12, 24), reversed.endDate)

        val yearly = GetReportDataUseCase.resolvePeriod(PeriodFilter.Yearly(2026))
        assertEquals("Tahunan • 2026", yearly.subtitle)

        val fnbId = categoryRepo.addCustomCategory("F&B", TransactionType.EXPENSE)
        val gajiId = categoryRepo.addCustomCategory("Gaji Bulanan", TransactionType.INCOME)
        transactionRepo.insertTransaction(TransactionType.INCOME, 10_000_000L, gajiId, "Gaji", LocalDate.of(2026, 12, 1), LocalTime.of(8, 0))
        transactionRepo.insertTransaction(TransactionType.EXPENSE, 1_500_000L, fnbId, "Makan", LocalDate.of(2026, 12, 15), LocalTime.of(12, 0))

        val report = getReportData(PeriodFilter.Monthly(YearMonth.of(2026, 12))).first()
        assertEquals(10_000_000L, report.totalIncome)
        assertEquals(1_500_000L, report.totalExpense)
        assertEquals(8_500_000L, report.netBalance)
        assertEquals(2, report.transactions.size)
        assertEquals(2, report.categoryTotals.size)
    }
}

private class InMemoryCategoryRepository : CategoryRepository {
    private var nextId = 1L
    private val items = MutableStateFlow<List<Category>>(emptyList())

    override fun observeCategories(type: TransactionType): Flow<List<Category>> =
        items.map { list -> list.filter { it.type == type } }

    override fun observeAllCategories(): Flow<List<Category>> = items

    override suspend fun getCategoryById(id: Long): Category? = items.value.find { it.id == id }

    override suspend fun existsByName(name: String, type: TransactionType): Boolean =
        items.value.any { it.type == type && it.name.trim().equals(name.trim(), ignoreCase = true) }

    override suspend fun addCustomCategory(
        name: String,
        type: TransactionType,
        iconKey: String,
        colorRole: CategoryColorRole,
    ): Long {
        val cat = Category(
            id = nextId++,
            name = name.trim(),
            type = type,
            iconKey = iconKey,
            colorRole = colorRole,
            isDefault = false,
            sortOrder = items.value.size + 1,
        )
        items.value = items.value + cat
        return cat.id
    }
}

private class InMemoryTransactionRepository(
    private val categoryRepository: InMemoryCategoryRepository,
) : TransactionRepository {
    private var nextId = 1L
    private val items = MutableStateFlow<List<Transaction>>(emptyList())

    override suspend fun insertTransaction(
        type: TransactionType,
        amount: Long,
        categoryId: Long,
        note: String,
        date: LocalDate,
        time: LocalTime,
    ): Long {
        val category = requireNotNull(categoryRepository.getCategoryById(categoryId))
        val tx = Transaction(
            id = nextId++,
            type = type,
            amount = amount,
            category = category,
            note = note.trim(),
            date = date,
            time = time,
        )
        items.value = items.value + tx
        return tx.id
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
        val category = requireNotNull(categoryRepository.getCategoryById(categoryId))
        items.value = items.value.map {
            if (it.id == id) {
                it.copy(
                    type = type,
                    amount = amount,
                    category = category,
                    note = note.trim(),
                    date = date,
                    time = time,
                    createdAt = createdAt,
                )
            } else {
                it
            }
        }
    }

    override suspend fun deleteTransaction(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun getTransactionById(id: Long): Transaction? =
        items.value.find { it.id == id }

    override fun observeTransactionsByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Transaction>> =
        items.map { list ->
            list.filter { !it.date.isBefore(startDate) && !it.date.isAfter(endDate) }
                .sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.time })
        }

    override fun observeRecentTransactions(limit: Int): Flow<List<Transaction>> =
        items.map { list ->
            list.sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.time })
                .take(limit)
        }

    override fun observeTotalByTypeAndDateRange(
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<Long> = observeTransactionsByDateRange(startDate, endDate).map { list ->
        list.filter { it.type == type }.sumOf { it.amount }
    }

    override fun observeCategoryTotalsByDateRange(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<CategoryTotal>> = observeTransactionsByDateRange(startDate, endDate).map { list ->
        list.groupBy { it.category.id }.map { (_, txs) ->
            val cat = txs.first().category
            CategoryTotal(
                categoryId = cat.id,
                categoryName = cat.name,
                type = cat.type,
                iconKey = cat.iconKey,
                colorRole = cat.colorRole,
                totalAmount = txs.sumOf { it.amount },
                transactionCount = txs.size,
            )
        }
    }

    override fun observeTopCategoryTotals(
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
        limit: Int,
    ): Flow<List<CategoryTotal>> = observeCategoryTotalsByDateRange(startDate, endDate).map { list ->
        list.filter { it.type == type }.sortedByDescending { it.totalAmount }.take(limit)
    }
}

private class InMemoryBudgetRepository : BudgetRepository {
    private val items = MutableStateFlow<Map<YearMonth, MonthlyBudget>>(emptyMap())

    override fun observeEffectiveBudget(yearMonth: YearMonth): Flow<MonthlyBudget?> =
        items.map { map ->
            map.values.filter { !it.yearMonth.isAfter(yearMonth) }.maxByOrNull { it.yearMonth }
        }

    override suspend fun upsertBudget(yearMonth: YearMonth, limitAmount: Long) {
        items.value = items.value + (yearMonth to MonthlyBudget(yearMonth, limitAmount.coerceAtLeast(0L)))
    }
}
