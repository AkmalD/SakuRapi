package com.sakurapi.app.domain.usecase

import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.TransactionRepository
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

sealed interface SaveTransactionResult {
    data class Success(val transactionId: Long, val isUpdate: Boolean) : SaveTransactionResult
    data class ValidationError(val message: String) : SaveTransactionResult
}

data class SaveTransactionParams(
    val id: Long? = null,
    val type: TransactionType,
    val amount: Long,
    val categoryId: Long?,
    val note: String,
    val date: LocalDate,
    val time: LocalTime = LocalTime.now(),
)

class SaveTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(params: SaveTransactionParams): SaveTransactionResult {
        if (params.amount <= 0L) {
            return SaveTransactionResult.ValidationError("Nominal transaksi harus lebih dari Rp 0.")
        }
        val categoryId = params.categoryId
        if (categoryId == null || categoryId <= 0L) {
            val label = if (params.type == TransactionType.EXPENSE) "kategori pengeluaran" else "sumber pemasukan"
            return SaveTransactionResult.ValidationError("Pilih $label terlebih dahulu.")
        }
        val sanitizedNote = params.note.trim().take(MAX_NOTE_LENGTH)

        return if (params.id != null && params.id > 0L) {
            val existing = transactionRepository.getTransactionById(params.id)
            transactionRepository.updateTransaction(
                id = params.id,
                type = params.type,
                amount = params.amount,
                categoryId = categoryId,
                note = sanitizedNote,
                date = params.date,
                time = existing?.time ?: params.time,
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            )
            SaveTransactionResult.Success(transactionId = params.id, isUpdate = true)
        } else {
            val insertedId = transactionRepository.insertTransaction(
                type = params.type,
                amount = params.amount,
                categoryId = categoryId,
                note = sanitizedNote,
                date = params.date,
                time = params.time,
            )
            SaveTransactionResult.Success(transactionId = insertedId, isUpdate = false)
        }
    }

    companion object {
        const val MAX_NOTE_LENGTH = 120
    }
}

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transactionId: Long) {
        if (transactionId > 0L) {
            transactionRepository.deleteTransaction(transactionId)
        }
    }
}
