package com.sakurapi.app.data.repository

import com.sakurapi.app.data.local.dao.CategoryDao
import com.sakurapi.app.data.local.dao.MonthlyBudgetDao
import com.sakurapi.app.data.local.dao.TransactionDao
import com.sakurapi.app.data.local.entity.CategoryEntity
import com.sakurapi.app.data.local.entity.CategoryTotalTuple
import com.sakurapi.app.data.local.entity.MonthlyBudgetEntity
import com.sakurapi.app.data.local.entity.TransactionEntity
import com.sakurapi.app.data.local.entity.TransactionWithCategory
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class FinanceRepositoriesTest {

    private lateinit var fakeCategoryDao: FakeCategoryDao
    private lateinit var fakeTransactionDao: FakeTransactionDao
    private lateinit var fakeBudgetDao: FakeMonthlyBudgetDao

    private lateinit var categoryRepository: CategoryRepositoryImpl
    private lateinit var transactionRepository: TransactionRepositoryImpl
    private lateinit var budgetRepository: BudgetRepositoryImpl

    @Before
    fun setUp() {
        fakeCategoryDao = FakeCategoryDao()
        fakeTransactionDao = FakeTransactionDao(fakeCategoryDao)
        fakeBudgetDao = FakeMonthlyBudgetDao()

        categoryRepository = CategoryRepositoryImpl(fakeCategoryDao)
        transactionRepository = TransactionRepositoryImpl(fakeTransactionDao)
        budgetRepository = BudgetRepositoryImpl(fakeBudgetDao)
    }

    @Test
    fun categoryRepository_addsCustomCategoryAndDetectsDuplicatesCaseInsensitively() = runTest {
        val id = categoryRepository.addCustomCategory(
            name = "  Transportasi ",
            type = TransactionType.EXPENSE,
            iconKey = "label",
            colorRole = CategoryColorRole.PRIMARY,
        )

        val saved = categoryRepository.getCategoryById(id)
        assertNotNull(saved)
        assertEquals("Transportasi", saved?.name)
        assertTrue(categoryRepository.existsByName("transportasi", TransactionType.EXPENSE))
        assertFalse(categoryRepository.existsByName("transportasi", TransactionType.INCOME))
    }

    @Test
    fun transactionRepository_insertsUpdatesFiltersAndDeletes() = runTest {
        val fnbId = fakeCategoryDao.insert(
            CategoryEntity(name = "F&B", type = "EXPENSE", iconKey = "restaurant", colorRole = "SECONDARY")
        )

        val txId = transactionRepository.insertTransaction(
            type = TransactionType.EXPENSE,
            amount = 42_000L,
            categoryId = fnbId,
            note = "  Kopi Kenangan  ",
            date = LocalDate.of(2026, 12, 24),
            time = LocalTime.of(9, 15),
        )

        val inserted = transactionRepository.getTransactionById(txId)
        assertNotNull(inserted)
        assertEquals("Kopi Kenangan", inserted?.note)
        assertEquals(42_000L, inserted?.amount)
        assertEquals(LocalDate.of(2026, 12, 24), inserted?.date)

        transactionRepository.updateTransaction(
            id = txId,
            type = TransactionType.EXPENSE,
            amount = 55_000L,
            categoryId = fnbId,
            note = "Makan Siang",
            date = LocalDate.of(2026, 12, 24),
            time = LocalTime.of(12, 30),
            createdAt = inserted!!.createdAt,
        )

        val total = transactionRepository.observeTotalByTypeAndDateRange(
            type = TransactionType.EXPENSE,
            startDate = LocalDate.of(2026, 12, 1),
            endDate = LocalDate.of(2026, 12, 31),
        ).first()
        assertEquals(55_000L, total)

        transactionRepository.deleteTransaction(txId)
        assertNull(transactionRepository.getTransactionById(txId))
    }

    @Test
    fun budgetRepository_clampsNegativeAndResolvesFallback() = runTest {
        budgetRepository.upsertBudget(YearMonth.of(2026, 10), 7_500_000L)
        val decEffective = budgetRepository.observeEffectiveBudget(YearMonth.of(2026, 12)).first()
        assertEquals(7_500_000L, decEffective?.limitAmount)

        budgetRepository.upsertBudget(YearMonth.of(2026, 12), -500L)
        val clamped = budgetRepository.observeEffectiveBudget(YearMonth.of(2026, 12)).first()
        assertEquals(0L, clamped?.limitAmount)
    }
}

private class FakeCategoryDao : CategoryDao {
    private var nextId = 1L
    private val items = MutableStateFlow<List<CategoryEntity>>(emptyList())

    override fun observeByType(type: String): Flow<List<CategoryEntity>> =
        items.map { list -> list.filter { it.type == type }.sortedBy { it.sortOrder } }

    override fun observeAll(): Flow<List<CategoryEntity>> = items

    override suspend fun getById(id: Long): CategoryEntity? = items.value.find { it.id == id }

    override suspend fun countByNameAndType(name: String, type: String): Int =
        items.value.count { it.type == type && it.name.trim().equals(name.trim(), ignoreCase = true) }

    override suspend fun getMaxSortOrder(type: String): Int =
        items.value.filter { it.type == type }.maxOfOrNull { it.sortOrder } ?: 0

    override suspend fun insert(category: CategoryEntity): Long {
        val assigned = category.copy(id = nextId++)
        items.value = items.value + assigned
        return assigned.id
    }

    override suspend fun insertAll(categories: List<CategoryEntity>) {
        categories.forEach { insert(it) }
    }
}

private class FakeTransactionDao(
    private val categoryDao: FakeCategoryDao,
) : TransactionDao {
    private var nextId = 1L
    private val items = MutableStateFlow<List<TransactionEntity>>(emptyList())

    override suspend fun insert(transaction: TransactionEntity): Long {
        val assigned = transaction.copy(id = nextId++)
        items.value = items.value + assigned
        return assigned.id
    }

    override suspend fun update(transaction: TransactionEntity) {
        items.value = items.value.map { if (it.id == transaction.id) transaction else it }
    }

    override suspend fun deleteById(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun getByIdWithCategory(id: Long): TransactionWithCategory? {
        val tx = items.value.find { it.id == id } ?: return null
        val cat = categoryDao.getById(tx.categoryId) ?: return null
        return TransactionWithCategory(tx, cat)
    }

    override fun observeByDateRange(startDate: String, endDate: String): Flow<List<TransactionWithCategory>> =
        items.map { list ->
            list.filter { it.transactionDate in startDate..endDate }
                .mapNotNull { tx -> categoryDao.getById(tx.categoryId)?.let { TransactionWithCategory(tx, it) } }
        }

    override fun observeRecent(limit: Int): Flow<List<TransactionWithCategory>> =
        items.map { list ->
            list.takeLast(limit).reversed()
                .mapNotNull { tx -> categoryDao.getById(tx.categoryId)?.let { TransactionWithCategory(tx, it) } }
        }

    override fun observeTotalByTypeAndDateRange(type: String, startDate: String, endDate: String): Flow<Long> =
        items.map { list ->
            list.filter { it.type == type && it.transactionDate in startDate..endDate }.sumOf { it.amount }
        }

    override fun observeCategoryTotalsByDateRange(startDate: String, endDate: String): Flow<List<CategoryTotalTuple>> =
        items.map { list ->
            list.filter { it.transactionDate in startDate..endDate }
                .groupBy { it.categoryId }
                .mapNotNull { (catId, txs) ->
                    val cat = categoryDao.getById(catId) ?: return@mapNotNull null
                    CategoryTotalTuple(cat.id, cat.name, cat.type, cat.iconKey, cat.colorRole, txs.sumOf { it.amount }, txs.size)
                }
        }

    override fun observeTopCategoryTotalsByTypeAndDateRange(
        type: String,
        startDate: String,
        endDate: String,
        limit: Int,
    ): Flow<List<CategoryTotalTuple>> = observeCategoryTotalsByDateRange(startDate, endDate).map { list ->
        list.filter { it.categoryType == type }.sortedByDescending { it.totalAmount }.take(limit)
    }
}

private class FakeMonthlyBudgetDao : MonthlyBudgetDao {
    private val items = MutableStateFlow<Map<String, MonthlyBudgetEntity>>(emptyMap())

    override fun observeByYearMonth(yearMonth: String): Flow<MonthlyBudgetEntity?> =
        items.map { it[yearMonth] }

    override fun observeEffectiveBudget(yearMonth: String): Flow<MonthlyBudgetEntity?> =
        items.map { map ->
            map.values.filter { it.yearMonth <= yearMonth }.maxByOrNull { it.yearMonth }
        }

    override suspend fun upsert(budget: MonthlyBudgetEntity) {
        items.value = items.value + (budget.yearMonth to budget)
    }
}
