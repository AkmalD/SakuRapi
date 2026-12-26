package com.sakurapi.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["type", "sort_order"]),
    ],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    /** "EXPENSE" atau "INCOME" */
    val type: String,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    /** "PRIMARY", "SECONDARY", "TERTIARY", "SUCCESS" */
    @ColumnInfo(name = "color_role")
    val colorRole: String,
    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
)
