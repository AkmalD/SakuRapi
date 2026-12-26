package com.sakurapi.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.sakurapi.app.data.local.entity.CategoryTotalTuple
import com.sakurapi.app.data.local.entity.TransactionEntity
import com.sakurapi.app.data.local.entity.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getByIdWithCategory(id: Long): TransactionWithCategory?

    @Transaction
    @Query(
        """
        SELECT * FROM transactions
        WHERE transaction_date BETWEEN :startDate AND :endDate
        ORDER BY transaction_date DESC, transaction_time DESC, id DESC
        """
    )
    fun observeByDateRange(startDate: String, endDate: String): Flow<List<TransactionWithCategory>>

    @Transaction
    @Query(
        """
        SELECT * FROM transactions
        ORDER BY transaction_date DESC, transaction_time DESC, id DESC
        LIMIT :limit
        """
    )
    fun observeRecent(limit: Int): Flow<List<TransactionWithCategory>>

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = :type AND transaction_date BETWEEN :startDate AND :endDate
        """
    )
    fun observeTotalByTypeAndDateRange(
        type: String,
        startDate: String,
        endDate: String,
    ): Flow<Long>

    @Query(
        """
        SELECT
            c.id AS category_id,
            c.name AS category_name,
            c.type AS category_type,
            c.icon_key AS icon_key,
            c.color_role AS color_role,
            COALESCE(SUM(t.amount), 0) AS total_amount,
            COUNT(t.id) AS tx_count
        FROM transactions t
        INNER JOIN categories c ON t.category_id = c.id
        WHERE t.transaction_date BETWEEN :startDate AND :endDate
        GROUP BY c.id
        ORDER BY
            CASE WHEN c.type = 'INCOME' THEN 0 ELSE 1 END ASC,
            total_amount DESC,
            c.sort_order ASC
        """
    )
    fun observeCategoryTotalsByDateRange(
        startDate: String,
        endDate: String,
    ): Flow<List<CategoryTotalTuple>>

    @Query(
        """
        SELECT
            c.id AS category_id,
            c.name AS category_name,
            c.type AS category_type,
            c.icon_key AS icon_key,
            c.color_role AS color_role,
            COALESCE(SUM(t.amount), 0) AS total_amount,
            COUNT(t.id) AS tx_count
        FROM transactions t
        INNER JOIN categories c ON t.category_id = c.id
        WHERE t.type = :type AND t.transaction_date BETWEEN :startDate AND :endDate
        GROUP BY c.id
        ORDER BY total_amount DESC, c.sort_order ASC
        LIMIT :limit
        """
    )
    fun observeTopCategoryTotalsByTypeAndDateRange(
        type: String,
        startDate: String,
        endDate: String,
        limit: Int,
    ): Flow<List<CategoryTotalTuple>>
}
