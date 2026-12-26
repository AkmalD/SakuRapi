package com.sakurapi.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sakurapi.app.data.local.entity.MonthlyBudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MonthlyBudgetDao {

    @Query("SELECT * FROM monthly_budgets WHERE year_month = :yearMonth LIMIT 1")
    fun observeByYearMonth(yearMonth: String): Flow<MonthlyBudgetEntity?>

    /**
     * Mengambil batas pengeluaran untuk bulan aktif, atau fallback ke bulan terakhir
     * sebelumnya yang pernah diatur oleh pengguna.
     */
    @Query(
        """
        SELECT * FROM monthly_budgets
        WHERE year_month <= :yearMonth
        ORDER BY year_month DESC
        LIMIT 1
        """
    )
    fun observeEffectiveBudget(yearMonth: String): Flow<MonthlyBudgetEntity?>

    @Upsert
    suspend fun upsert(budget: MonthlyBudgetEntity)
}
