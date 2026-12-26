package com.sakurapi.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sakurapi.app.data.local.dao.CategoryDao
import com.sakurapi.app.data.local.dao.MonthlyBudgetDao
import com.sakurapi.app.data.local.dao.TransactionDao
import com.sakurapi.app.data.local.entity.CategoryEntity
import com.sakurapi.app.data.local.entity.MonthlyBudgetEntity
import com.sakurapi.app.data.local.entity.TransactionEntity

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        MonthlyBudgetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SakuRapiDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun monthlyBudgetDao(): MonthlyBudgetDao

    companion object {
        const val DATABASE_NAME = "sakurapi.db"

        fun seedCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val now = System.currentTimeMillis()
                db.execSQL(
                    """
                    INSERT INTO categories (name, type, icon_key, color_role, is_default, sort_order, created_at)
                    VALUES
                        ('F&B', 'EXPENSE', 'restaurant', 'SECONDARY', 1, 1, $now),
                        ('Shopping', 'EXPENSE', 'shopping_bag', 'PRIMARY', 1, 2, $now),
                        ('Healthy', 'EXPENSE', 'favorite', 'TERTIARY', 1, 3, $now),
                        ('Gaji Bulanan', 'INCOME', 'payments', 'SUCCESS', 1, 1, $now),
                        ('Bekal', 'INCOME', 'account_balance_wallet', 'SECONDARY', 1, 2, $now)
                    """.trimIndent()
                )
            }
        }
    }
}
