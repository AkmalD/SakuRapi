package com.sakurapi.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["transaction_date"]),
        Index(value = ["category_id"]),
        Index(value = ["type", "transaction_date"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    /** "EXPENSE" atau "INCOME" */
    val type: String,
    /** Nominal bulat dalam Rupiah (selalu positif > 0) */
    val amount: Long,
    @ColumnInfo(name = "category_id")
    val categoryId: Long,
    val note: String = "",
    /** ISO YYYY-MM-DD, mis. "2026-12-24" */
    @ColumnInfo(name = "transaction_date")
    val transactionDate: String,
    /** Format HH:mm, mis. "09:15" */
    @ColumnInfo(name = "transaction_time")
    val transactionTime: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)

data class TransactionWithCategory(
    @Embedded
    val transaction: TransactionEntity,
    @Relation(
        parentColumn = "category_id",
        entityColumn = "id",
    )
    val category: CategoryEntity,
)

data class CategoryTotalTuple(
    @ColumnInfo(name = "category_id")
    val categoryId: Long,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "category_type")
    val categoryType: String,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "color_role")
    val colorRole: String,
    @ColumnInfo(name = "total_amount")
    val totalAmount: Long,
    @ColumnInfo(name = "tx_count")
    val txCount: Int,
)
