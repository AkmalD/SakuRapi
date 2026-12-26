package com.sakurapi.app.ui.screens.transaksi

import androidx.lifecycle.SavedStateHandle
import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.CategoryRepository
import com.sakurapi.app.domain.repository.TransactionRepository
import com.sakurapi.app.domain.usecase.AddCustomCategoryUseCase
import com.sakurapi.app.domain.usecase.DeleteTransactionUseCase
import com.sakurapi.app.domain.usecase.SaveTransactionUseCase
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class CatatTransaksiViewModelTest {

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
    fun quickAmountAddCategoryAndSaveTransaction_worksEndToEnd() = runTest {
        val catRepo = FakeFormCategoryRepository()
        val txRepo = FakeFormTransactionRepository()

        val viewModel = CatatTransaksiViewModel(
            savedStateHandle = SavedStateHandle(),
            categoryRepository = catRepo,
            transactionRepository = txRepo,
            saveTransactionUseCase = SaveTransactionUseCase(txRepo),
            deleteTransactionUseCase = DeleteTransactionUseCase(txRepo),
            addCustomCategoryUseCase = AddCustomCategoryUseCase(catRepo),
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        // Validasi jika nominal 0
        viewModel.saveTransaction()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isBannerError)
        assertNotNull(viewModel.uiState.value.bannerMessage)

        // Tambah nominal cepat +25rb + 250rb = 275.000
        viewModel.onAddQuickAmount(25_000L)
        viewModel.onAddQuickAmount(250_000L)
        advanceUntilIdle()
        assertEquals("275000", viewModel.uiState.value.amountDigits)

        // Tambah kategori baru
        viewModel.toggleAddCategoryDrawer()
        viewModel.onNewCategoryNameChange("Transportasi")
        viewModel.saveNewCategory()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isAddCategoryExpanded)
        assertTrue(viewModel.uiState.value.expenseCategories.any { it.name == "Transportasi" })

        // Simpan transaksi
        viewModel.onNoteChange("Ojek Online")
        viewModel.saveTransaction()
        advanceUntilIdle()
        assertEquals(1, txRepo.insertedCount)
        assertFalse(viewModel.uiState.value.isBannerError)

        collectJob.cancel()
    }
}

private class FakeFormCategoryRepository : CategoryRepository {
    private var nextId = 2L
    private val items = MutableStateFlow(
        listOf(
            Category(1L, "F&B", TransactionType.EXPENSE, "restaurant", CategoryColorRole.SECONDARY, isDefault = true, sortOrder = 1),
        )
    )

    override fun observeCategories(type: TransactionType): Flow<List<Category>> =
        items.map { list -> list.filter { it.type == type } }

    override fun observeAllCategories(): Flow<List<Category>> = items
    override suspend fun getCategoryById(id: Long): Category? = items.value.find { it.id == id }
    override suspend fun existsByName(name: String, type: TransactionType): Boolean =
        items.value.any { it.type == type && it.name.equals(name.trim(), ignoreCase = true) }

    override suspend fun addCustomCategory(name: String, type: TransactionType, iconKey: String, colorRole: CategoryColorRole): Long {
        val cat = Category(nextId++, name.trim(), type, iconKey, colorRole)
        items.value = items.value + cat
        return cat.id
    }
}

private class FakeFormTransactionRepository : TransactionRepository {
    var insertedCount = 0
    override suspend fun insertTransaction(type: TransactionType, amount: Long, categoryId: Long, note: String, date: LocalDate, time: LocalTime): Long {
        insertedCount++
        return insertedCount.toLong()
    }
    override suspend fun updateTransaction(id: Long, type: TransactionType, amount: Long, categoryId: Long, note: String, date: LocalDate, time: LocalTime, createdAt: Long) {}
    override suspend fun deleteTransaction(id: Long) {}
    override suspend fun getTransactionById(id: Long): Transaction? = null
    override fun observeTransactionsByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Transaction>> = flowOf(emptyList())
    override fun observeRecentTransactions(limit: Int): Flow<List<Transaction>> = flowOf(emptyList())
    override fun observeTotalByTypeAndDateRange(type: TransactionType, startDate: LocalDate, endDate: LocalDate): Flow<Long> = flowOf(0L)
    override fun observeCategoryTotalsByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<CategoryTotal>> = flowOf(emptyList())
    override fun observeTopCategoryTotals(type: TransactionType, startDate: LocalDate, endDate: LocalDate, limit: Int): Flow<List<CategoryTotal>> = flowOf(emptyList())
}
