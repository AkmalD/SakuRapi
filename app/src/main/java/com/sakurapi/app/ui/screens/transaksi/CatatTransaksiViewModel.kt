package com.sakurapi.app.ui.screens.transaksi

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.CategoryRepository
import com.sakurapi.app.domain.repository.TransactionRepository
import com.sakurapi.app.domain.usecase.AddCategoryResult
import com.sakurapi.app.domain.usecase.AddCustomCategoryUseCase
import com.sakurapi.app.domain.usecase.DeleteTransactionUseCase
import com.sakurapi.app.domain.usecase.SaveTransactionParams
import com.sakurapi.app.domain.usecase.SaveTransactionResult
import com.sakurapi.app.domain.usecase.SaveTransactionUseCase
import com.sakurapi.app.ui.navigation.Screen
import com.sakurapi.app.util.CurrencyFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CatatTransaksiUiState(
    val editingTransactionId: Long? = null,
    val transactionType: TransactionType = TransactionType.EXPENSE,
    val amountDigits: String = "",
    val expenseCategories: List<Category> = emptyList(),
    val incomeCategories: List<Category> = emptyList(),
    val selectedExpenseCategoryId: Long? = null,
    val selectedIncomeCategoryId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val isAddCategoryExpanded: Boolean = false,
    val newCategoryName: String = "",
    val newCategoryError: String? = null,
    val isDatePickerOpen: Boolean = false,
    val isDeleteConfirmOpen: Boolean = false,
    val isSaving: Boolean = false,
    val bannerMessage: String? = null,
    val isBannerError: Boolean = false,
) {
    val isEditMode: Boolean get() = editingTransactionId != null
}

sealed interface CatatTransaksiEvent {
    data object NavigateBack : CatatTransaksiEvent
}

private data class FormDraftState(
    val editingTransactionId: Long? = null,
    val transactionType: TransactionType = TransactionType.EXPENSE,
    val amountDigits: String = "",
    val selectedExpenseCategoryId: Long? = null,
    val selectedIncomeCategoryId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val isAddCategoryExpanded: Boolean = false,
    val newCategoryName: String = "",
    val newCategoryError: String? = null,
    val isDatePickerOpen: Boolean = false,
    val isDeleteConfirmOpen: Boolean = false,
    val isSaving: Boolean = false,
    val bannerMessage: String? = null,
    val isBannerError: Boolean = false,
)

@HiltViewModel
class CatatTransaksiViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val saveTransactionUseCase: SaveTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val addCustomCategoryUseCase: AddCustomCategoryUseCase,
) : ViewModel() {

    private val initialTxId: Long? = savedStateHandle
        .get<Long>(Screen.CatatTransaksi.ARG_TX_ID)
        ?.takeIf { it > 0L }

    private val draftState = MutableStateFlow(
        FormDraftState(editingTransactionId = initialTxId)
    )

    private val _events = MutableSharedFlow<CatatTransaksiEvent>()
    val events: SharedFlow<CatatTransaksiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<CatatTransaksiUiState> = combine(
        draftState,
        categoryRepository.observeCategories(TransactionType.EXPENSE),
        categoryRepository.observeCategories(TransactionType.INCOME),
    ) { draft, expenseCats, incomeCats ->
        val effectiveExpenseId = draft.selectedExpenseCategoryId
            ?.takeIf { id -> expenseCats.any { it.id == id } }
            ?: expenseCats.firstOrNull()?.id
        val effectiveIncomeId = draft.selectedIncomeCategoryId
            ?.takeIf { id -> incomeCats.any { it.id == id } }
            ?: incomeCats.firstOrNull()?.id

        CatatTransaksiUiState(
            editingTransactionId = draft.editingTransactionId,
            transactionType = draft.transactionType,
            amountDigits = draft.amountDigits,
            expenseCategories = expenseCats,
            incomeCategories = incomeCats,
            selectedExpenseCategoryId = effectiveExpenseId,
            selectedIncomeCategoryId = effectiveIncomeId,
            date = draft.date,
            note = draft.note,
            isAddCategoryExpanded = draft.isAddCategoryExpanded,
            newCategoryName = draft.newCategoryName,
            newCategoryError = draft.newCategoryError,
            isDatePickerOpen = draft.isDatePickerOpen,
            isDeleteConfirmOpen = draft.isDeleteConfirmOpen,
            isSaving = draft.isSaving,
            bannerMessage = draft.bannerMessage,
            isBannerError = draft.isBannerError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CatatTransaksiUiState(editingTransactionId = initialTxId),
    )

    init {
        if (initialTxId != null) {
            loadTransactionForEdit(initialTxId)
        }
    }

    private fun loadTransactionForEdit(txId: Long) {
        viewModelScope.launch {
            val tx = transactionRepository.getTransactionById(txId) ?: return@launch
            draftState.update { state ->
                state.copy(
                    editingTransactionId = tx.id,
                    transactionType = tx.type,
                    amountDigits = tx.amount.toString(),
                    selectedExpenseCategoryId = if (tx.type == TransactionType.EXPENSE) tx.category.id else state.selectedExpenseCategoryId,
                    selectedIncomeCategoryId = if (tx.type == TransactionType.INCOME) tx.category.id else state.selectedIncomeCategoryId,
                    date = tx.date,
                    note = tx.note,
                )
            }
        }
    }

    fun onTransactionTypeChange(type: TransactionType) {
        draftState.update {
            it.copy(
                transactionType = type,
                isAddCategoryExpanded = false,
                bannerMessage = null,
            )
        }
    }

    fun onAmountChange(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(12)
        draftState.update { it.copy(amountDigits = digits, bannerMessage = null) }
    }

    fun onAddQuickAmount(increment: Long) {
        val current = CurrencyFormatter.parseAmount(draftState.value.amountDigits)
        val updated = (current + increment).coerceAtMost(999_999_999_999L)
        draftState.update { it.copy(amountDigits = updated.toString(), bannerMessage = null) }
    }

    fun onSelectExpenseCategory(categoryId: Long) {
        draftState.update { it.copy(selectedExpenseCategoryId = categoryId, bannerMessage = null) }
    }

    fun onSelectIncomeCategory(categoryId: Long) {
        draftState.update { it.copy(selectedIncomeCategoryId = categoryId, bannerMessage = null) }
    }

    fun toggleAddCategoryDrawer() {
        draftState.update {
            it.copy(
                isAddCategoryExpanded = !it.isAddCategoryExpanded,
                newCategoryError = null,
            )
        }
    }

    fun onNewCategoryNameChange(name: String) {
        draftState.update { it.copy(newCategoryName = name, newCategoryError = null) }
    }

    fun saveNewCategory() {
        val rawName = draftState.value.newCategoryName
        viewModelScope.launch {
            when (val result = addCustomCategoryUseCase(rawName, TransactionType.EXPENSE)) {
                is AddCategoryResult.Success -> {
                    draftState.update {
                        it.copy(
                            selectedExpenseCategoryId = result.categoryId,
                            newCategoryName = "",
                            newCategoryError = null,
                            isAddCategoryExpanded = false,
                        )
                    }
                }
                is AddCategoryResult.ValidationError -> {
                    draftState.update { it.copy(newCategoryError = result.message) }
                }
            }
        }
    }

    fun openDatePicker() {
        draftState.update { it.copy(isDatePickerOpen = true) }
    }

    fun closeDatePicker() {
        draftState.update { it.copy(isDatePickerOpen = false) }
    }

    fun onDateSelected(date: LocalDate) {
        draftState.update { it.copy(date = date, isDatePickerOpen = false) }
    }

    fun onNoteChange(note: String) {
        draftState.update { it.copy(note = note.take(SaveTransactionUseCase.MAX_NOTE_LENGTH)) }
    }

    fun saveTransaction() {
        val current = uiState.value
        if (current.isSaving) return

        val amount = CurrencyFormatter.parseAmount(current.amountDigits)
        val categoryId = if (current.transactionType == TransactionType.EXPENSE) {
            current.selectedExpenseCategoryId
        } else {
            current.selectedIncomeCategoryId
        }

        draftState.update { it.copy(isSaving = true, bannerMessage = null) }

        viewModelScope.launch {
            val result = saveTransactionUseCase(
                SaveTransactionParams(
                    id = current.editingTransactionId,
                    type = current.transactionType,
                    amount = amount,
                    categoryId = categoryId,
                    note = current.note,
                    date = current.date,
                )
            )
            when (result) {
                is SaveTransactionResult.Success -> {
                    val typeLabel = if (current.transactionType == TransactionType.INCOME) "Pemasukan" else "Pengeluaran"
                    val actionLabel = if (result.isUpdate) "diperbarui" else "tersimpan"
                    draftState.update {
                        it.copy(
                            isSaving = false,
                            bannerMessage = "$typeLabel ${CurrencyFormatter.formatRupiah(amount)} $actionLabel.",
                            isBannerError = false,
                        )
                    }
                    delay(500)
                    _events.emit(CatatTransaksiEvent.NavigateBack)
                }
                is SaveTransactionResult.ValidationError -> {
                    draftState.update {
                        it.copy(
                            isSaving = false,
                            bannerMessage = result.message,
                            isBannerError = true,
                        )
                    }
                }
            }
        }
    }

    fun openDeleteConfirm() {
        draftState.update { it.copy(isDeleteConfirmOpen = true) }
    }

    fun closeDeleteConfirm() {
        draftState.update { it.copy(isDeleteConfirmOpen = false) }
    }

    fun confirmDeleteTransaction() {
        val txId = uiState.value.editingTransactionId ?: return
        draftState.update { it.copy(isDeleteConfirmOpen = false, isSaving = true) }
        viewModelScope.launch {
            deleteTransactionUseCase(txId)
            _events.emit(CatatTransaksiEvent.NavigateBack)
        }
    }
}
