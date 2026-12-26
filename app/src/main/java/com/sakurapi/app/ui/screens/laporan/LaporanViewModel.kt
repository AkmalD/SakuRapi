package com.sakurapi.app.ui.screens.laporan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.usecase.GetReportDataUseCase
import com.sakurapi.app.domain.usecase.PeriodFilter
import com.sakurapi.app.domain.usecase.ResolvedPeriod
import com.sakurapi.app.util.DateFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

enum class PeriodTab {
    HARIAN,
    BULANAN,
    TAHUNAN,
    KUSTOM,
}

enum class CustomFilterMode {
    DATE,
    RANGE,
}

enum class ReportTableView {
    PER_KATEGORI,
    KESELURUHAN,
}

enum class ActiveDatePickerTarget {
    CUSTOM_DATE,
    RANGE_START,
    RANGE_END,
}

data class LaporanUiState(
    val selectedPeriodTab: PeriodTab = PeriodTab.BULANAN,
    val customFilterMode: CustomFilterMode = CustomFilterMode.DATE,
    val customDate: LocalDate = LocalDate.now(),
    val customRangeStart: LocalDate = LocalDate.now().withDayOfMonth(1),
    val customRangeEnd: LocalDate = LocalDate.now(),
    val selectedTableView: ReportTableView = ReportTableView.KESELURUHAN,
    val activeDatePickerTarget: ActiveDatePickerTarget? = null,
    val periodSubtitle: String = "Bulanan • ${DateFormatter.formatShortMonthYear(YearMonth.now())}",
    val resolvedPeriod: ResolvedPeriod = GetReportDataUseCase.resolvePeriod(PeriodFilter.Monthly()),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val netBalance: Long = 0L,
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val isExporting: Boolean = false,
    val exportBannerMessage: String? = null,
    val isExportBannerError: Boolean = false,
)

private data class LaporanControlState(
    val selectedPeriodTab: PeriodTab = PeriodTab.BULANAN,
    val customFilterMode: CustomFilterMode = CustomFilterMode.DATE,
    val customDate: LocalDate = LocalDate.now(),
    val customRangeStart: LocalDate = LocalDate.now().withDayOfMonth(1),
    val customRangeEnd: LocalDate = LocalDate.now(),
    val selectedTableView: ReportTableView = ReportTableView.KESELURUHAN,
    val activeDatePickerTarget: ActiveDatePickerTarget? = null,
    val isExporting: Boolean = false,
    val exportBannerMessage: String? = null,
    val isExportBannerError: Boolean = false,
) {
    fun toPeriodFilter(): PeriodFilter = when (selectedPeriodTab) {
        PeriodTab.HARIAN -> PeriodFilter.Daily(LocalDate.now())
        PeriodTab.BULANAN -> PeriodFilter.Monthly(YearMonth.now())
        PeriodTab.TAHUNAN -> PeriodFilter.Yearly(LocalDate.now().year)
        PeriodTab.KUSTOM -> when (customFilterMode) {
            CustomFilterMode.DATE -> PeriodFilter.CustomDate(customDate)
            CustomFilterMode.RANGE -> PeriodFilter.CustomRange(customRangeStart, customRangeEnd)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LaporanViewModel @Inject constructor(
    private val getReportDataUseCase: GetReportDataUseCase,
) : ViewModel() {

    private val controlState = MutableStateFlow(LaporanControlState())

    private val reportDataFlow = controlState
        .flatMapLatest { ctrl ->
            getReportDataUseCase(ctrl.toPeriodFilter())
        }

    val uiState: StateFlow<LaporanUiState> = combine(
        controlState,
        reportDataFlow,
    ) { ctrl, report ->
        LaporanUiState(
            selectedPeriodTab = ctrl.selectedPeriodTab,
            customFilterMode = ctrl.customFilterMode,
            customDate = ctrl.customDate,
            customRangeStart = ctrl.customRangeStart,
            customRangeEnd = ctrl.customRangeEnd,
            selectedTableView = ctrl.selectedTableView,
            activeDatePickerTarget = ctrl.activeDatePickerTarget,
            periodSubtitle = report.period.subtitle,
            resolvedPeriod = report.period,
            totalIncome = report.totalIncome,
            totalExpense = report.totalExpense,
            netBalance = report.netBalance,
            categoryTotals = report.categoryTotals,
            transactions = report.transactions,
            isExporting = ctrl.isExporting,
            exportBannerMessage = ctrl.exportBannerMessage,
            isExportBannerError = ctrl.isExportBannerError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LaporanUiState(),
    )

    fun onSelectPeriodTab(tab: PeriodTab) {
        controlState.update {
            it.copy(
                selectedPeriodTab = tab,
                exportBannerMessage = null,
            )
        }
    }

    fun onSelectCustomFilterMode(mode: CustomFilterMode) {
        controlState.update {
            it.copy(
                customFilterMode = mode,
                exportBannerMessage = null,
            )
        }
    }

    fun onSelectTableView(view: ReportTableView) {
        controlState.update { it.copy(selectedTableView = view) }
    }

    fun openDatePicker(target: ActiveDatePickerTarget) {
        controlState.update { it.copy(activeDatePickerTarget = target) }
    }

    fun closeDatePicker() {
        controlState.update { it.copy(activeDatePickerTarget = null) }
    }

    fun onDatePicked(date: LocalDate) {
        controlState.update { state ->
            when (state.activeDatePickerTarget) {
                ActiveDatePickerTarget.CUSTOM_DATE -> state.copy(
                    customDate = date,
                    activeDatePickerTarget = null,
                    exportBannerMessage = null,
                )
                ActiveDatePickerTarget.RANGE_START -> {
                    val adjustedEnd = if (date.isAfter(state.customRangeEnd)) date else state.customRangeEnd
                    state.copy(
                        customRangeStart = date,
                        customRangeEnd = adjustedEnd,
                        activeDatePickerTarget = null,
                        exportBannerMessage = null,
                    )
                }
                ActiveDatePickerTarget.RANGE_END -> {
                    val adjustedStart = if (date.isBefore(state.customRangeStart)) date else state.customRangeStart
                    state.copy(
                        customRangeStart = adjustedStart,
                        customRangeEnd = date,
                        activeDatePickerTarget = null,
                        exportBannerMessage = null,
                    )
                }
                null -> state
            }
        }
    }

    fun onExportPlaceholder(format: String) {
        val current = uiState.value
        if (current.transactions.isEmpty()) {
            controlState.update {
                it.copy(
                    exportBannerMessage = "Tidak ada data transaksi pada periode ini untuk diekspor.",
                    isExportBannerError = true,
                )
            }
            return
        }
        controlState.update {
            it.copy(
                exportBannerMessage = "Laporan (${current.periodSubtitle}) siap diekspor ke $format.",
                isExportBannerError = false,
            )
        }
    }
}
