package com.sakurapi.app.domain.usecase

import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.CategoryRepository
import javax.inject.Inject

sealed interface AddCategoryResult {
    data class Success(val categoryId: Long, val name: String) : AddCategoryResult
    data class ValidationError(val message: String) : AddCategoryResult
}

class AddCustomCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(
        rawName: String,
        type: TransactionType = TransactionType.EXPENSE,
        iconKey: String = "label",
        colorRole: CategoryColorRole = CategoryColorRole.PRIMARY,
    ): AddCategoryResult {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) {
            return AddCategoryResult.ValidationError("Nama kategori tidak boleh kosong.")
        }
        if (trimmed.length > MAX_CATEGORY_NAME_LENGTH) {
            return AddCategoryResult.ValidationError(
                "Nama kategori maksimal $MAX_CATEGORY_NAME_LENGTH karakter."
            )
        }
        if (categoryRepository.existsByName(trimmed, type)) {
            return AddCategoryResult.ValidationError("Kategori \"$trimmed\" sudah ada.")
        }

        val id = categoryRepository.addCustomCategory(
            name = trimmed,
            type = type,
            iconKey = iconKey,
            colorRole = colorRole,
        )
        return AddCategoryResult.Success(categoryId = id, name = trimmed)
    }

    companion object {
        const val MAX_CATEGORY_NAME_LENGTH = 24
    }
}
