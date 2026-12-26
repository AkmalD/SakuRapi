package com.sakurapi.app.ui.screens.transaksi

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakurapi.app.R
import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.ui.components.ContextualTopBar
import com.sakurapi.app.ui.components.SegmentedTabBar
import com.sakurapi.app.ui.components.SegmentedTabOption
import com.sakurapi.app.ui.components.StatusToastBanner
import com.sakurapi.app.ui.components.ThousandSeparatorTransformation
import com.sakurapi.app.ui.components.resolveCategoryColors
import com.sakurapi.app.ui.components.resolveCategoryIcon
import com.sakurapi.app.ui.theme.SakuRapiThemeTokens
import com.sakurapi.app.util.DateFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun CatatTransaksiRoute(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: CatatTransaksiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                CatatTransaksiEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    CatatTransaksiScreen(
        uiState = uiState,
        isDarkMode = isDarkMode,
        onToggleTheme = onToggleTheme,
        onBackClick = onNavigateBack,
        onTransactionTypeChange = viewModel::onTransactionTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onAddQuickAmount = viewModel::onAddQuickAmount,
        onSelectExpenseCategory = viewModel::onSelectExpenseCategory,
        onSelectIncomeCategory = viewModel::onSelectIncomeCategory,
        onToggleAddCategory = viewModel::toggleAddCategoryDrawer,
        onNewCategoryNameChange = viewModel::onNewCategoryNameChange,
        onSaveNewCategory = viewModel::saveNewCategory,
        onOpenDatePicker = viewModel::openDatePicker,
        onCloseDatePicker = viewModel::closeDatePicker,
        onDateSelected = viewModel::onDateSelected,
        onNoteChange = viewModel::onNoteChange,
        onSaveClick = viewModel::saveTransaction,
        onDeleteClick = viewModel::openDeleteConfirm,
        onDismissDeleteConfirm = viewModel::closeDeleteConfirm,
        onConfirmDelete = viewModel::confirmDeleteTransaction,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CatatTransaksiScreen(
    uiState: CatatTransaksiUiState,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onBackClick: () -> Unit,
    onTransactionTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onAddQuickAmount: (Long) -> Unit,
    onSelectExpenseCategory: (Long) -> Unit,
    onSelectIncomeCategory: (Long) -> Unit,
    onToggleAddCategory: () -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onSaveNewCategory: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onCloseDatePicker: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDismissDeleteConfirm: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography
    val extended = SakuRapiThemeTokens.extendedColors
    val transformation = remember { ThousandSeparatorTransformation() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            ContextualTopBar(
                title = if (uiState.isEditMode) "Edit Transaksi" else "Catat Transaksi",
                isDarkMode = isDarkMode,
                onBackClick = onBackClick,
                onToggleTheme = onToggleTheme,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = spacing.pageMargin,
                    end = spacing.pageMargin,
                    top = spacing.gutterXs,
                    bottom = spacing.gutterXl,
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            // Segmented Switch: Pengeluaran / Pemasukan
            SegmentedTabBar(
                options = listOf(
                    SegmentedTabOption("Pengeluaran"),
                    SegmentedTabOption("Pemasukan"),
                ),
                selectedIndex = if (uiState.transactionType == TransactionType.EXPENSE) 0 else 1,
                onSelect = { idx ->
                    onTransactionTypeChange(
                        if (idx == 0) TransactionType.EXPENSE else TransactionType.INCOME
                    )
                },
            )

            // Nominal Input Card + Quick Amount Chips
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
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                        Text(
                            text = "Nominal transaksi",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = uiState.amountDigits,
                            onValueChange = onAmountChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = mono.displayMobile.copy(color = MaterialTheme.colorScheme.onSurface),
                            prefix = {
                                Text(
                                    text = "Rp ",
                                    style = mono.monoLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "0",
                                    style = mono.displayMobile,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                )
                            },
                            visualTransformation = transformation,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        val quickAmounts = listOf(
                            "+25rb" to 25_000L,
                            "+50rb" to 50_000L,
                            "+100rb" to 100_000L,
                            "+250rb" to 250_000L,
                        )
                        quickAmounts.forEach { (label, value) ->
                            Surface(
                                onClick = { onAddQuickAmount(value) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = label,
                                    style = mono.monoSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(
                                        horizontal = spacing.gutterMd,
                                        vertical = spacing.gutterXs + 2.dp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Kategori Pengeluaran OR Sumber Pemasukan
            if (uiState.transactionType == TransactionType.EXPENSE) {
                ExpenseCategoriesSection(
                    categories = uiState.expenseCategories,
                    selectedCategoryId = uiState.selectedExpenseCategoryId,
                    isAddExpanded = uiState.isAddCategoryExpanded,
                    newCategoryName = uiState.newCategoryName,
                    newCategoryError = uiState.newCategoryError,
                    onSelectCategory = onSelectExpenseCategory,
                    onToggleAdd = onToggleAddCategory,
                    onNewCategoryNameChange = onNewCategoryNameChange,
                    onSaveNewCategory = onSaveNewCategory,
                )
            } else {
                IncomeSourceSection(
                    sources = uiState.incomeCategories,
                    selectedSourceId = uiState.selectedIncomeCategoryId,
                    onSelectSource = onSelectIncomeCategory,
                )
            }

            // Tanggal & Catatan
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                    Text(
                        text = "Tanggal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        onClick = onOpenDatePicker,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd + 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = DateFormatter.formatShortDate(uiState.date),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.ic_calendar_month),
                                contentDescription = "Pilih tanggal",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                    Text(
                        text = "Catatan singkat",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = uiState.note,
                        onValueChange = onNoteChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        placeholder = {
                            Text(
                                text = "Contoh: Makan siang bersama rekan kerja",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onSaveClick() }),
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        ),
                    )
                    Text(
                        text = "Opsional, membantu identifikasi saat ekspor laporan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Submit CTA + Optional Delete + Toast Banner
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Button(
                    onClick = onSaveClick,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = if (uiState.isEditMode) "Perbarui Transaksi" else "Simpan Transaksi",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }

                if (uiState.isEditMode) {
                    OutlinedButton(
                        onClick = onDeleteClick,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delete),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(spacing.gutterSm))
                        Text(
                            text = "Hapus Transaksi",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }

                StatusToastBanner(
                    visible = uiState.bannerMessage != null,
                    message = uiState.bannerMessage.orEmpty(),
                    isError = uiState.isBannerError,
                    iconRes = if (uiState.isBannerError) R.drawable.ic_close else R.drawable.ic_check_circle,
                )
            }
        }
    }

    if (uiState.isDatePickerOpen) {
        val initialMillis = remember(uiState.date) {
            uiState.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = onCloseDatePicker,
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val selectedDate = Instant.ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onDateSelected(selectedDate)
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

    if (uiState.isDeleteConfirmOpen) {
        AlertDialog(
            onDismissRequest = onDismissDeleteConfirm,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = {
                Text(
                    text = "Hapus transaksi?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    text = "Transaksi yang dihapus tidak dapat dikembalikan dan ringkasan saldo akan langsung menyesuaikan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteConfirm) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun ExpenseCategoriesSection(
    categories: List<Category>,
    selectedCategoryId: Long?,
    isAddExpanded: Boolean,
    newCategoryName: String,
    newCategoryError: String?,
    onSelectCategory: (Long) -> Unit,
    onToggleAdd: () -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onSaveNewCategory: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val extended = SakuRapiThemeTokens.extendedColors

    // Representasi slot grid 4 kolom: semua kategori + tombol "+ Baru" di akhir
    val gridSlots: List<Category?> = categories + listOf(null)
    val rows = gridSlots.chunked(4)

    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
        Text(
            text = "Kategori pengeluaran",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    rowItems.forEach { category ->
                        if (category != null) {
                            val isSelected = category.id == selectedCategoryId
                            val badgeColors = resolveCategoryColors(category.colorRole)

                            Surface(
                                onClick = { onSelectCategory(category.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = MaterialTheme.shapes.large,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                },
                                contentColor = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                border = if (isSelected) {
                                    null
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                },
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = spacing.gutterSm,
                                        vertical = spacing.gutterMd,
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.CenterVertically),
                                ) {
                                    Icon(
                                        painter = painterResource(id = resolveCategoryIcon(category.iconKey)),
                                        contentDescription = null,
                                        tint = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            badgeColors.accent
                                        },
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        } else {
                            // Tombol "+ Baru"
                            Surface(
                                onClick = onToggleAdd,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = MaterialTheme.shapes.large,
                                color = extended.primarySoft,
                                contentColor = extended.onPrimarySoft,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = spacing.gutterSm,
                                        vertical = spacing.gutterMd,
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.CenterVertically),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_add),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Baru",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    // Spacer pengisi jika baris terakhir < 4 kolom
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        AnimatedVisibility(visible = isAddExpanded) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    Text(
                        text = "Nama kategori baru",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = onNewCategoryNameChange,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            isError = newCategoryError != null,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            placeholder = {
                                Text(
                                    text = "Contoh: Transportasi, Tagihan",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                )
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSaveNewCategory() }),
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        )
                        Button(
                            onClick = onSaveNewCategory,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Text(
                                text = "Simpan",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                    if (newCategoryError != null) {
                        Text(
                            text = newCategoryError,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        Text(
                            text = "Kategori baru akan tersimpan untuk pencatatan berikutnya.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomeSourceSection(
    sources: List<Category>,
    selectedSourceId: Long?,
    onSelectSource: (Long) -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val extended = SakuRapiThemeTokens.extendedColors

    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
        Text(
            text = "Sumber pemasukan",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        sources.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                rowItems.forEach { source ->
                    val isSelected = source.id == selectedSourceId
                    val badgeColors = resolveCategoryColors(source.colorRole)
                    val subtitle = when {
                        source.name.equals("Gaji Bulanan", ignoreCase = true) -> "Pemasukan utama"
                        source.name.equals("Bekal", ignoreCase = true) -> "Uang saku"
                        else -> "Sumber pemasukan"
                    }

                    Surface(
                        onClick = { onSelectSource(source.id) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = MaterialTheme.shapes.large,
                        color = if (isSelected) {
                            extended.primarySoft
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(spacing.gutterMd),
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(badgeColors.container),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(id = resolveCategoryIcon(source.iconKey)),
                                        contentDescription = null,
                                        tint = badgeColors.onContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }

                                Icon(
                                    painter = painterResource(
                                        id = if (isSelected) R.drawable.ic_check_circle else R.drawable.ic_radio_button_unchecked
                                    ),
                                    contentDescription = null,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Column {
                                Text(
                                    text = source.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                if (rowItems.size < 2) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
