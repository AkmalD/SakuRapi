package com.sakurapi.app.ui.screens.laporan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakurapi.app.R
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.export.ExportFormat
import com.sakurapi.app.ui.components.BottomNavTab
import com.sakurapi.app.ui.components.EmptyStateCard
import com.sakurapi.app.ui.components.SakuRapiBottomBar
import com.sakurapi.app.ui.components.SakuRapiTopBar
import com.sakurapi.app.ui.components.SegmentedTabBar
import com.sakurapi.app.ui.components.SegmentedTabOption
import com.sakurapi.app.ui.components.StatusToastBanner
import com.sakurapi.app.ui.components.resolveCategoryColors
import com.sakurapi.app.ui.theme.SakuRapiThemeTokens
import com.sakurapi.app.util.CurrencyFormatter
import com.sakurapi.app.util.DateFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun LaporanRoute(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateToTab: (BottomNavTab) -> Unit,
    onNavigateToCatat: (Long?) -> Unit,
    viewModel: LaporanViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.PDF.mimeType),
        onResult = viewModel::onDocumentDestinationSelected,
    )
    val createXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.XLSX.mimeType),
        onResult = viewModel::onDocumentDestinationSelected,
    )

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LaporanEvent.LaunchCreateDocument -> {
                    when (event.format) {
                        ExportFormat.PDF -> createPdfLauncher.launch(event.suggestedFileName)
                        ExportFormat.XLSX -> createXlsxLauncher.launch(event.suggestedFileName)
                    }
                }
            }
        }
    }

    LaporanScreen(
        uiState = uiState,
        isDarkMode = isDarkMode,
        onToggleTheme = onToggleTheme,
        onNavigateToTab = onNavigateToTab,
        onNavigateToCatat = onNavigateToCatat,
        onSelectPeriodTab = viewModel::onSelectPeriodTab,
        onSelectCustomFilterMode = viewModel::onSelectCustomFilterMode,
        onSelectTableView = viewModel::onSelectTableView,
        onOpenDatePicker = viewModel::openDatePicker,
        onCloseDatePicker = viewModel::closeDatePicker,
        onDatePicked = viewModel::onDatePicked,
        onExportPdfClick = { viewModel.requestExport(ExportFormat.PDF) },
        onExportXlsxClick = { viewModel.requestExport(ExportFormat.XLSX) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanScreen(
    uiState: LaporanUiState,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateToTab: (BottomNavTab) -> Unit,
    onNavigateToCatat: (Long?) -> Unit,
    onSelectPeriodTab: (PeriodTab) -> Unit,
    onSelectCustomFilterMode: (CustomFilterMode) -> Unit,
    onSelectTableView: (ReportTableView) -> Unit,
    onOpenDatePicker: (ActiveDatePickerTarget) -> Unit,
    onCloseDatePicker: () -> Unit,
    onDatePicked: (LocalDate) -> Unit,
    onExportPdfClick: () -> Unit,
    onExportXlsxClick: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val extended = SakuRapiThemeTokens.extendedColors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SakuRapiTopBar(
                title = "Laporan",
                subtitle = uiState.periodSubtitle,
                iconRes = R.drawable.ic_bar_chart,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
            )
        },
        bottomBar = {
            SakuRapiBottomBar(
                currentTab = BottomNavTab.LAPORAN,
                onSelectTab = onNavigateToTab,
                onCatatClick = { onNavigateToCatat(null) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = spacing.pageMargin,
                    end = spacing.pageMargin,
                    top = spacing.gutterXs,
                    bottom = spacing.gutterXl,
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterLg),
        ) {
            // 1. Filter Periode (4 opsi + Panel Kustom expandable)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                SegmentedTabBar(
                    options = listOf(
                        SegmentedTabOption("Harian"),
                        SegmentedTabOption("Bulanan"),
                        SegmentedTabOption("Tahunan"),
                        SegmentedTabOption("Kustom", iconRes = R.drawable.ic_calendar_month),
                    ),
                    selectedIndex = uiState.selectedPeriodTab.ordinal,
                    onSelect = { idx -> onSelectPeriodTab(PeriodTab.entries[idx]) },
                    textStyle = MaterialTheme.typography.labelMedium,
                )

                AnimatedVisibility(visible = uiState.selectedPeriodTab == PeriodTab.KUSTOM) {
                    CustomPeriodPanel(
                        mode = uiState.customFilterMode,
                        customDate = uiState.customDate,
                        rangeStart = uiState.customRangeStart,
                        rangeEnd = uiState.customRangeEnd,
                        onSelectMode = onSelectCustomFilterMode,
                        onPickCustomDate = { onOpenDatePicker(ActiveDatePickerTarget.CUSTOM_DATE) },
                        onPickRangeStart = { onOpenDatePicker(ActiveDatePickerTarget.RANGE_START) },
                        onPickRangeEnd = { onOpenDatePicker(ActiveDatePickerTarget.RANGE_END) },
                    )
                }
            }

            // 2. Kartu Ringkasan Periode
            PeriodSummaryCard(
                totalIncome = uiState.totalIncome,
                totalExpense = uiState.totalExpense,
                netBalance = uiState.netBalance,
            )

            // 3. Toggle Tampilan Tabel: Per Kategori / Keseluruhan
            SegmentedTabBar(
                options = listOf(
                    SegmentedTabOption("Per Kategori"),
                    SegmentedTabOption("Keseluruhan"),
                ),
                selectedIndex = uiState.selectedTableView.ordinal,
                onSelect = { idx -> onSelectTableView(ReportTableView.entries[idx]) },
                textStyle = MaterialTheme.typography.labelMedium,
            )

            // 4. Tabel Laporan (Per Kategori / Keseluruhan)
            if (uiState.selectedTableView == ReportTableView.PER_KATEGORI) {
                CategoryReportTable(categoryTotals = uiState.categoryTotals)
            } else {
                AllTransactionsReportTable(
                    transactions = uiState.transactions,
                    onTransactionClick = { txId -> onNavigateToCatat(txId) },
                )
            }

            // 5. Tombol Ekspor PDF & XLSX
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    Button(
                        onClick = onExportPdfClick,
                        enabled = !uiState.isExporting,
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        if (uiState.isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_picture_as_pdf),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.size(spacing.gutterSm))
                        Text(
                            text = "Ekspor PDF",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }

                    OutlinedButton(
                        onClick = onExportXlsxClick,
                        enabled = !uiState.isExporting,
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = extended.primarySoft,
                            contentColor = extended.onPrimarySoft,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_table_view),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(spacing.gutterSm))
                        Text(
                            text = "Ekspor XLSX",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }

                StatusToastBanner(
                    visible = uiState.exportBannerMessage != null,
                    message = uiState.exportBannerMessage.orEmpty(),
                    isError = uiState.isExportBannerError,
                    iconRes = if (uiState.isExportBannerError) R.drawable.ic_close else R.drawable.ic_download_done,
                )
            }
        }
    }

    val pickerTarget = uiState.activeDatePickerTarget
    if (pickerTarget != null) {
        val currentDate = when (pickerTarget) {
            ActiveDatePickerTarget.CUSTOM_DATE -> uiState.customDate
            ActiveDatePickerTarget.RANGE_START -> uiState.customRangeStart
            ActiveDatePickerTarget.RANGE_END -> uiState.customRangeEnd
        }
        val initialMillis = remember(currentDate) {
            currentDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = onCloseDatePicker,
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val selected = Instant.ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onDatePicked(selected)
                        } else {
                            onCloseDatePicker()
                        }
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = onCloseDatePicker) {
                    Text("Batal")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun CustomPeriodPanel(
    mode: CustomFilterMode,
    customDate: LocalDate,
    rangeStart: LocalDate,
    rangeEnd: LocalDate,
    onSelectMode: (CustomFilterMode) -> Unit,
    onPickCustomDate: () -> Unit,
    onPickRangeStart: () -> Unit,
    onPickRangeEnd: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.gutterMd),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            SegmentedTabBar(
                options = listOf(
                    SegmentedTabOption("Custom Date"),
                    SegmentedTabOption("Custom Range"),
                ),
                selectedIndex = mode.ordinal,
                onSelect = { idx -> onSelectMode(CustomFilterMode.entries[idx]) },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                textStyle = MaterialTheme.typography.labelSmall,
                verticalItemPadding = 6.dp,
            )

            if (mode == CustomFilterMode.DATE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Pilih tanggal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    DateChipButton(
                        date = customDate,
                        onClick = onPickCustomDate,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    ) {
                        Text(
                            text = "Dari tanggal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        DateChipButton(
                            date = rangeStart,
                            onClick = onPickRangeStart,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    ) {
                        Text(
                            text = "Sampai tanggal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        DateChipButton(
                            date = rangeEnd,
                            onClick = onPickRangeEnd,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateChipButton(
    date: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = SakuRapiThemeTokens.spacing

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.gutterMd, vertical = spacing.gutterSm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = DateFormatter.formatShortDate(date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.size(spacing.gutterSm))
            Icon(
                painter = painterResource(id = R.drawable.ic_calendar_month),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun PeriodSummaryCard(
    totalIncome: Long,
    totalExpense: Long,
    netBalance: Long,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography
    val extended = SakuRapiThemeTokens.extendedColors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.gutterLg),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                ) {
                    Text(
                        text = "Total Pemasukan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(totalIncome),
                        style = mono.monoLarge,
                        color = extended.success,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                ) {
                    Text(
                        text = "Total Pengeluaran",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(totalExpense),
                        style = mono.monoLarge,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Selisih Bersih",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = CurrencyFormatter.formatSignedRupiah(netBalance),
                    style = mono.monoMedium,
                    color = if (netBalance >= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryReportTable(
    categoryTotals: List<CategoryTotal>,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography
    val extended = SakuRapiThemeTokens.extendedColors

    if (categoryTotals.isEmpty()) {
        EmptyStateCard(
            title = "Belum ada data periode ini",
            subtitle = "Catat transaksi atau pilih rentang tanggal lain untuk melihat ringkasan per kategori.",
            iconRes = R.drawable.ic_bar_chart,
        )
        return
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp),
        ) {
            stickyHeader(key = "cat_table_header") {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.gutterMd, vertical = spacing.gutterMd),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Kategori",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            itemsIndexed(
                items = categoryTotals,
                key = { _, item -> "cat_row_${item.categoryId}" },
            ) { index, item ->
                val isIncome = item.type == TransactionType.INCOME
                val label = if (isIncome) "${item.categoryName} (Masuk)" else item.categoryName
                val amountText = if (isIncome) {
                    CurrencyFormatter.formatSignedRupiah(item.totalAmount)
                } else {
                    CurrencyFormatter.formatRupiah(item.totalAmount)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.gutterMd, vertical = spacing.gutterMd),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.size(spacing.gutterSm))
                    Text(
                        text = amountText,
                        style = mono.monoMedium,
                        color = if (isIncome) extended.success else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }

                if (index < categoryTotals.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AllTransactionsReportTable(
    transactions: List<Transaction>,
    onTransactionClick: (Long) -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography
    val extended = SakuRapiThemeTokens.extendedColors

    if (transactions.isEmpty()) {
        EmptyStateCard(
            title = "Belum ada transaksi",
            subtitle = "Tidak ditemukan transaksi pada periode yang dipilih.",
            iconRes = R.drawable.ic_bar_chart,
        )
        return
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp),
        ) {
            stickyHeader(key = "all_table_header") {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.gutterMd, vertical = spacing.gutterMd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Keterangan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.4f),
                        )
                        Text(
                            text = "Kategori",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.9f),
                        )
                        Text(
                            text = "Nominal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            itemsIndexed(
                items = transactions,
                key = { _, tx -> "all_row_${tx.id}" },
            ) { index, tx ->
                val isIncome = tx.type == TransactionType.INCOME
                val badgeColors = resolveCategoryColors(tx.category.colorRole)
                val title = tx.note.ifBlank { tx.category.name }
                val amountText = if (isIncome) {
                    CurrencyFormatter.formatSignedRupiah(tx.amount)
                } else {
                    CurrencyFormatter.formatSignedRupiah(-tx.amount)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTransactionClick(tx.id) }
                        .padding(horizontal = spacing.gutterMd, vertical = spacing.gutterMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.4f)
                            .padding(end = spacing.gutterXs),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = DateFormatter.formatShortDate(tx.date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }

                    Row(modifier = Modifier.weight(0.9f)) {
                        Surface(
                            shape = CircleShape,
                            color = badgeColors.container,
                            contentColor = badgeColors.onContainer,
                        ) {
                            Text(
                                text = tx.category.name,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(
                                    horizontal = spacing.gutterSm,
                                    vertical = spacing.gutterXs,
                                ),
                            )
                        }
                    }

                    Text(
                        text = amountText,
                        style = mono.monoSmall,
                        color = if (isIncome) extended.success else MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (index < transactions.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}
