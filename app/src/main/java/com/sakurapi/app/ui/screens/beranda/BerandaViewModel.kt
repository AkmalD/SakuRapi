package com.sakurapi.app.ui.screens.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.usecase.GetBerandaSummaryUseCase
import com.sakurapi.app.domain.usecase.TransactionDateGroup
import com.sakurapi.app.domain.usecase.UpsertMonthlyBudgetUseCase
import com.sakurapi.app.util.CurrencyFormatter
import com.sakurapi.app.util.DateFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

data class BerandaUiState(
    val monthLabel: String = DateFormatter.formatFullMonthYear(YearMonth.now()),
    val budgetLimit: Long = 0L,
    val hasBudgetSet: Boolean = false,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val remainingBudget: Long = 0L,
    val usedPercentage: Int = 0,
    val progressFraction: Float = 0f,
    val isOverBudget: Boolean = false,
    val topExpenseCategories: List<CategoryTotal> = emptyList(),
    val recentTransactionGroups: List<TransactionDateGroup> = emptyList(),
    val isBudgetDialogOpen: Boolean = false,
    val budgetInputDigits: String = "",
    val budgetError: String? = null,
)

private data class BudgetDialogState(
    val isOpen: Boolean = false,
    val inputDigits: String = "",
    val error: String? = null,
)

@HiltViewModel
class BerandaViewModel @Inject constructor(
    getBerandaSummary: GetBerandaSummaryUseCase,
    private val upsertMonthlyBudget: UpsertMonthlyBudgetUseCase,
) : ViewModel() {

    private val currentYearMonth: YearMonth = YearMonth.now()
    private val dialogState = MutableStateFlow(BudgetDialogState())

    val uiState: StateFlow<BerandaUiState> = combine(
        getBerandaSummary(yearMonth = currentYearMonth),
        dialogState,
    ) { summary, dialog ->
        BerandaUiState(
            monthLabel = summary.monthLabel,
            budgetLimit = summary.budgetLimit,
            hasBudgetSet = summary.hasBudgetSet,
            totalIncome = summary.totalIncome,
            totalExpense = summary.totalExpense,
            remainingBudget = summary.remainingBudget,
            usedPercentage = summary.usedPercentage,
            progressFraction = summary.progressFraction,
            isOverBudget = summary.isOverBudget,
            topExpenseCategories = summary.topExpenseCategories,
            recentTransactionGroups = summary.recentTransactionGroups,
            isBudgetDialogOpen = dialog.isOpen,
            budgetInputDigits = dialog.inputDigits,
            budgetError = dialog.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BerandaUiState(),
    )

    fun openBudgetDialog() {
        val currentLimit = uiState.value.budgetLimit
        dialogState.value = BudgetDialogState(
            isOpen = true,
            inputDigits = if (currentLimit > 0L) currentLimit.toString() else "",
            error = null,
        )
    }

    fun closeBudgetDialog() {
        dialogState.value = BudgetDialogState(isOpen = false)
    }

    fun onBudgetInputChange(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(12)
        dialogState.value = dialogState.value.copy(
            inputDigits = digitsOnly,
            error = null,
        )
    }

    fun saveBudget() {
        val parsed = CurrencyFormatter.parseAmount(dialogState.value.inputDigits)
        viewModelScope.launch {
            val result = upsertMonthlyBudget(currentYearMonth, parsed)
            if (result.isSuccess) {
                dialogState.value = BudgetDialogState(isOpen = false)
            } else {
                dialogState.value = dialogState.value.copy(
                    error = result.exceptionOrNull()?.message ?: "Gagal menyimpan batas pengeluaran.",
                )
            }
        }
    }
}
