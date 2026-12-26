package com.sakurapi.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sakurapi.app.data.local.db.SakuRapiDatabase
import com.sakurapi.app.data.local.entity.MonthlyBudgetEntity
import com.sakurapi.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SakuRapiDatabaseTest {

    private lateinit var database: SakuRapiDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SakuRapiDatabase::class.java)
            .addCallback(SakuRapiDatabase.seedCallback())
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun seedCallback_insertsDefaultCategories() = runTest {
        val expenseCategories = database.categoryDao().observeByType("EXPENSE").first()
        val incomeCategories = database.categoryDao().observeByType("INCOME").first()

        assertEquals(listOf("F&B", "Shopping", "Healthy"), expenseCategories.map { it.name })
        assertEquals(listOf("Gaji Bulanan", "Bekal"), incomeCategories.map { it.name })
    }

    @Test
    fun transactionDao_crudDateFilterAndAggregation() = runTest {
        val fnbId = database.categoryDao().observeByType("EXPENSE").first().first { it.name == "F&B" }.id
        val gajiId = database.categoryDao().observeByType("INCOME").first().first { it.name == "Gaji Bulanan" }.id

        val tx1Id = database.transactionDao().insert(
            TransactionEntity(
                type = "EXPENSE",
                amount = 42_000L,
                categoryId = fnbId,
                note = "Kopi Kenangan",
                transactionDate = "2026-12-24",
                transactionTime = "09:15",
            )
        )
        database.transactionDao().insert(
            TransactionEntity(
                type = "INCOME",
                amount = 12_500_000L,
                categoryId = gajiId,
                note = "Gaji Desember",
                transactionDate = "2026-12-01",
                transactionTime = "08:00",
            )
        )

        val fetched = database.transactionDao().getByIdWithCategory(tx1Id)
        assertNotNull(fetched)
        assertEquals("F&B", fetched?.category?.name)

        val totalExpense = database.transactionDao()
            .observeTotalByTypeAndDateRange("EXPENSE", "2026-12-01", "2026-12-31")
            .first()
        assertEquals(42_000L, totalExpense)

        val totals = database.transactionDao()
            .observeCategoryTotalsByDateRange("2026-12-01", "2026-12-31")
            .first()
        assertEquals(2, totals.size)
        assertEquals("Gaji Bulanan", totals.first().categoryName)

        database.transactionDao().deleteById(tx1Id)
        assertNull(database.transactionDao().getByIdWithCategory(tx1Id))
    }

    @Test
    fun monthlyBudgetDao_fallbackToLatestPreviousMonth() = runTest {
        database.monthlyBudgetDao().upsert(
            MonthlyBudgetEntity(yearMonth = "2026-10", limitAmount = 7_500_000L)
        )

        val decBudget = database.monthlyBudgetDao().observeEffectiveBudget("2026-12").first()
        assertNotNull(decBudget)
        assertEquals(7_500_000L, decBudget?.limitAmount)

        database.monthlyBudgetDao().upsert(
            MonthlyBudgetEntity(yearMonth = "2026-12", limitAmount = 8_000_000L)
        )
        val updatedDecBudget = database.monthlyBudgetDao().observeEffectiveBudget("2026-12").first()
        assertEquals(8_000_000L, updatedDecBudget?.limitAmount)
    }
}
