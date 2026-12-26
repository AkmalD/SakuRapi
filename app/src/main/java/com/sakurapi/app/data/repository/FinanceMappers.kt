package com.sakurapi.app.data.repository

import com.sakurapi.app.data.local.entity.CategoryEntity
import com.sakurapi.app.data.local.entity.CategoryTotalTuple
import com.sakurapi.app.data.local.entity.MonthlyBudgetEntity
import com.sakurapi.app.data.local.entity.TransactionWithCategory
import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.MonthlyBudget
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.util.DateFormatter
import java.time.LocalTime
import java.time.YearMonth

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    type = TransactionType.fromString(type),
    iconKey = iconKey,
    colorRole = CategoryColorRole.fromString(colorRole),
    isDefault = isDefault,
    sortOrder = sortOrder,
)

fun TransactionWithCategory.toDomain(): Transaction = Transaction(
    id = transaction.id,
    type = TransactionType.fromString(transaction.type),
    amount = transaction.amount,
    category = category.toDomain(),
    note = transaction.note,
    date = DateFormatter.fromIsoDate(transaction.transactionDate),
    time = runCatching { LocalTime.parse(transaction.transactionTime) }.getOrDefault(LocalTime.MIDNIGHT),
    createdAt = transaction.createdAt,
    updatedAt = transaction.updatedAt,
)

fun CategoryTotalTuple.toDomain(): CategoryTotal = CategoryTotal(
    categoryId = categoryId,
    categoryName = categoryName,
    type = TransactionType.fromString(categoryType),
    iconKey = iconKey,
    colorRole = CategoryColorRole.fromString(colorRole),
    totalAmount = totalAmount,
    transactionCount = txCount,
)

fun MonthlyBudgetEntity.toDomain(): MonthlyBudget = MonthlyBudget(
    yearMonth = YearMonth.parse(yearMonth),
    limitAmount = limitAmount,
    updatedAt = updatedAt,
)
