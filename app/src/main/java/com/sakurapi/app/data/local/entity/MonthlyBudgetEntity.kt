package com.sakurapi.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_budgets")
data class MonthlyBudgetEntity(
    /** Format YYYY-MM, mis. "2026-12" */
    @PrimaryKey
    @ColumnInfo(name = "year_month")
    val yearMonth: String,
    /** Batas pengeluaran dalam Rupiah bulat */
    @ColumnInfo(name = "limit_amount")
    val limitAmount: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)
