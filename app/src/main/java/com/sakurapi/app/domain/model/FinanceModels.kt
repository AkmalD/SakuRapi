package com.sakurapi.app.domain.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

enum class TransactionType {
    EXPENSE,
    INCOME;

    companion object {
        fun fromString(value: String): TransactionType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: EXPENSE
    }
}

enum class CategoryColorRole {
    PRIMARY,
    SECONDARY,
    TERTIARY,
    SUCCESS;

    companion object {
        fun fromString(value: String): CategoryColorRole =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PRIMARY
    }
}

data class Category(
    val id: Long = 0L,
    val name: String,
    val type: TransactionType,
    val iconKey: String,
    val colorRole: CategoryColorRole,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0,
)

data class Transaction(
    val id: Long = 0L,
    val type: TransactionType,
    val amount: Long,
    val category: Category,
    val note: String,
    val date: LocalDate,
    val time: LocalTime,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class MonthlyBudget(
    val yearMonth: YearMonth,
    val limitAmount: Long,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class CategoryTotal(
    val categoryId: Long,
    val categoryName: String,
    val type: TransactionType,
    val iconKey: String,
    val colorRole: CategoryColorRole,
    val totalAmount: Long,
    val transactionCount: Int,
)
