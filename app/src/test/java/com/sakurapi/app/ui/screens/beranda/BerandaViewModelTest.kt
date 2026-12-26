package com.sakurapi.app.ui.screens.beranda

import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.MonthlyBudget
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.BudgetRepository
import com.sakurapi.app.domain.repository.TransactionRepository
import com.sakurapi.app.domain.usecase.GetBerandaSummaryUseCase
import com.sakurapi.app.domain.usecase.UpsertMonthlyBudgetUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class BerandaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun openEditAndSaveBudget_updatesUiStateAndClosesDialog() = runTest {
        val budgetRepo = StubBudgetRepository()
        val txRepo = StubTransactionRepository(totalExpense = 2_000_000L, totalIncome = 10_000_000L)

        val viewModel = BerandaViewModel(
            getBerandaSummary = GetBerandaSummaryUseCase(txRepo, budgetRepo),
            upsertMonthlyBudget = UpsertMonthlyBudgetUseCase(budgetRepo),
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.hasBudgetSet)

        viewModel.openBudgetDialog()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isBudgetDialogOpen)

        viewModel.onBudgetInputChange("Rp 5.000.000")
        advanceUntilIdle()
        assertEquals("5000000", viewModel.uiState.value.budgetInputDigits)

        viewModel.saveBudget()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isBudgetDialogOpen)
        assertTrue(state.hasBudgetSet)
        assertEquals(5_000_000L, state.budgetLimit)
        assertEquals(3_000_000L, state.remainingBudget)
        assertEquals(40, state.usedPercentage)

        collectJob.cancel()
    }
}

private class StubBudgetRepository : BudgetRepository {
    private val map = MutableStateFlow<Map<YearMonth, MonthlyBudget>>(emptyMap())

    override fun observeEffectiveBudget(yearMonth: YearMonth): Flow<MonthlyBudget?> =
        map.map { it.values.filter { b -> !b.yearMonth.isAfter(yearMonth) }.maxByOrNull { b -> b.yearMonth } }

    override suspend fun upsertBudget(yearMonth: YearMonth, limitAmount: Long) {
        map.value = map.value + (yearMonth to MonthlyBudget(yearMonth, limitAmount))
    }
}

private class StubTransactionRepository(
    private val totalIncome: Long = 0L,
    private val totalExpense: Long = 0L,
) : TransactionRepository {
    override suspend fun insertTransaction(type: TransactionType, amount: Long, categoryId: Long, note: String, date: LocalDate, time: LocalTime): Long = 1L
    override suspend fun updateTransaction(id: Long, type: TransactionType, amount: Long, categoryId: Long, note: String, date: LocalDate, time: LocalTime, createdAt: Long) {}
    override suspend fun deleteTransaction(id: Long) {}
    override suspend fun getTransactionById(id: Long): Transaction? = null
    override fun observeTransactionsByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Transaction>> = flowOf(emptyList())
    override fun observeRecentTransactions(limit: Int): Flow<List<Transaction>> = flowOf(emptyList())
    override fun observeTotalByTypeAndDateRange(type: TransactionType, startDate: LocalDate, endDate: LocalDate): Flow<Long> =
        flowOf(if (type == TransactionType.INCOME) totalIncome else totalExpense)
    override fun observeCategoryTotalsByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<CategoryTotal>> = flowOf(emptyList())
    override fun observeTopCategoryTotals(type: TransactionType, startDate: LocalDate, endDate: LocalDate, limit: Int): Flow<List<CategoryTotal>> = flowOf(emptyList())
}
