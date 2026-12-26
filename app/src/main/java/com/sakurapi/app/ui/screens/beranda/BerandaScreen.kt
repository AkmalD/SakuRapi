package com.sakurapi.app.ui.screens.beranda

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakurapi.app.R
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.ui.components.BottomNavTab
import com.sakurapi.app.ui.components.EmptyStateCard
import com.sakurapi.app.ui.components.SakuRapiBottomBar
import com.sakurapi.app.ui.components.SakuRapiTopBar
import com.sakurapi.app.ui.components.resolveCategoryColors
import com.sakurapi.app.ui.components.resolveCategoryIcon
import com.sakurapi.app.ui.theme.SakuRapiMotion
import com.sakurapi.app.ui.theme.SakuRapiThemeTokens
import com.sakurapi.app.util.CurrencyFormatter
import com.sakurapi.app.util.DateFormatter

@Composable
fun BerandaRoute(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateToTab: (BottomNavTab) -> Unit,
    onNavigateToCatat: (Long?) -> Unit,
    onNavigateToLaporan: () -> Unit,
    viewModel: BerandaViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BerandaScreen(
        uiState = uiState,
        isDarkMode = isDarkMode,
        onToggleTheme = onToggleTheme,
        onNavigateToTab = onNavigateToTab,
        onNavigateToCatat = onNavigateToCatat,
        onNavigateToLaporan = onNavigateToLaporan,
        onOpenBudgetDialog = viewModel::openBudgetDialog,
        onCloseBudgetDialog = viewModel::closeBudgetDialog,
        onBudgetInputChange = viewModel::onBudgetInputChange,
        onSaveBudget = viewModel::saveBudget,
    )
}

@Composable
fun BerandaScreen(
    uiState: BerandaUiState,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateToTab: (BottomNavTab) -> Unit,
    onNavigateToCatat: (Long?) -> Unit,
    onNavigateToLaporan: () -> Unit,
    onOpenBudgetDialog: () -> Unit,
    onCloseBudgetDialog: () -> Unit,
    onBudgetInputChange: (String) -> Unit,
    onSaveBudget: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SakuRapiTopBar(
                title = "SakuRapi",
                subtitle = uiState.monthLabel,
                iconRes = R.drawable.ic_savings,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
            )
        },
        bottomBar = {
            SakuRapiBottomBar(
                currentTab = BottomNavTab.BERANDA,
                onSelectTab = onNavigateToTab,
                onCatatClick = { onNavigateToCatat(null) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = spacing.pageMargin,
                end = spacing.pageMargin,
                top = spacing.gutterXs,
                bottom = spacing.gutterXl,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            item(key = "hero_budget") {
                BudgetHeroCard(
                    hasBudgetSet = uiState.hasBudgetSet,
                    budgetLimit = uiState.budgetLimit,
                    totalExpense = uiState.totalExpense,
                    remainingBudget = uiState.remainingBudget,
                    usedPercentage = uiState.usedPercentage,
                    progressFraction = uiState.progressFraction,
                    isOverBudget = uiState.isOverBudget,
                    onClick = onOpenBudgetDialog,
                )
            }

            item(key = "income_expense_summary") {
                IncomeExpenseSummaryRow(
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                )
            }

            item(key = "top_categories") {
                TopCategoriesSection(
                    categories = uiState.topExpenseCategories,
                    onSeeReportClick = onNavigateToLaporan,
                )
            }

            item(key = "recent_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Transaksi terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Semua",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable(onClick = onNavigateToLaporan)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }
            }

            if (uiState.recentTransactionGroups.isEmpty()) {
                item(key = "recent_empty") {
                    EmptyStateCard(
                        title = "Belum ada transaksi",
                        subtitle = "Tekan tombol + Catat di bawah untuk mulai mencatat pemasukan atau pengeluaranmu.",
                        iconRes = R.drawable.ic_savings,
                    )
                }
            } else {
                uiState.recentTransactionGroups.forEach { group ->
                    item(key = "group_header_${group.date}") {
                        Text(
                            text = group.headerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(
                        items = group.transactions,
                        key = { "tx_${it.id}" },
                    ) { transaction ->
                        TransactionListItemCard(
                            transaction = transaction,
                            onClick = { onNavigateToCatat(transaction.id) },
                        )
                    }
                }
            }
        }
    }

    if (uiState.isBudgetDialogOpen) {
        BudgetEditDialog(
            inputDigits = uiState.budgetInputDigits,
            errorMessage = uiState.budgetError,
            onInputChange = onBudgetInputChange,
            onDismiss = onCloseBudgetDialog,
            onSave = onSaveBudget,
        )
    }
}

@Composable
private fun BudgetHeroCard(
    hasBudgetSet: Boolean,
    budgetLimit: Long,
    totalExpense: Long,
    remainingBudget: Long,
    usedPercentage: Int,
    progressFraction: Float,
    isOverBudget: Boolean,
    onClick: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = SakuRapiMotion.SurfaceEnterDurationMs),
        label = "budget_progress",
    )

    val badgeContainerColor = if (isOverBudget) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val badgeContentColor = if (isOverBudget) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.gutterLg),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterLg),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                ) {
                    Text(
                        text = when {
                            !hasBudgetSet -> "Batas pengeluaran belum diatur"
                            isOverBudget -> "Melebihi batas bulanan"
                            else -> "Sisa saldo dapat digunakan"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                    )
                    Text(
                        text = if (hasBudgetSet) {
                            CurrencyFormatter.formatRupiah(remainingBudget)
                        } else {
                            "Atur batas"
                        },
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.size(spacing.gutterSm))

                Surface(
                    shape = CircleShape,
                    color = badgeContainerColor,
                    contentColor = badgeContentColor,
                ) {
                    Text(
                        text = if (hasBudgetSet) "$usedPercentage% terpakai" else "Belum diatur",
                        style = mono.monoSmall,
                        modifier = Modifier.padding(
                            horizontal = spacing.gutterSm,
                            vertical = spacing.gutterXs,
                        ),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.25f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(CircleShape)
                            .background(
                                if (isOverBudget) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                }
                            ),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Terpakai ${CurrencyFormatter.formatRupiah(totalExpense)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    Spacer(modifier = Modifier.size(spacing.gutterSm))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Batas ${CurrencyFormatter.formatRupiah(budgetLimit)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                            maxLines = 1,
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit),
                            contentDescription = "Ubah batas",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomeExpenseSummaryRow(
    totalIncome: Long,
    totalExpense: Long,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val extended = SakuRapiThemeTokens.extendedColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
    ) {
        SummaryMetricCard(
            label = "Pemasukan",
            amount = totalIncome,
            amountColor = extended.success,
            iconRes = R.drawable.ic_south_west,
            iconContainerColor = extended.successContainer,
            iconContentColor = extended.onSuccessContainer,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )

        SummaryMetricCard(
            label = "Pengeluaran",
            amount = totalExpense,
            amountColor = MaterialTheme.colorScheme.error,
            iconRes = R.drawable.ic_north_east,
            iconContainerColor = MaterialTheme.colorScheme.errorContainer,
            iconContentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    amount: Long,
    amountColor: Color,
    @DrawableRes iconRes: Int,
    iconContainerColor: Color,
    iconContentColor: Color,
    modifier: Modifier = Modifier,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(spacing.gutterMd),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = iconContentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.gutterSm))

            Text(
                text = CurrencyFormatter.formatRupiah(amount),
                style = mono.monoLarge,
                color = amountColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TopCategoriesSection(
    categories: List<CategoryTotal>,
    onSeeReportClick: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography

    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Kategori bulan ini",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Lihat laporan",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onSeeReportClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }

        if (categories.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Text(
                    text = "Belum ada pengeluaran tercatat bulan ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(spacing.gutterMd),
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                categories.take(3).forEach { cat ->
                    val badgeColors = resolveCategoryColors(cat.colorRole)
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(spacing.gutterMd),
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(id = resolveCategoryIcon(cat.iconKey)),
                                    contentDescription = null,
                                    tint = badgeColors.accent,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = cat.categoryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatRupiah(cat.totalAmount),
                                style = mono.monoSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionListItemCard(
    transaction: Transaction,
    onClick: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val mono = SakuRapiThemeTokens.monoTypography
    val extended = SakuRapiThemeTokens.extendedColors
    val badgeColors = resolveCategoryColors(transaction.category.colorRole)

    val title = transaction.note.ifBlank { transaction.category.name }
    val subtitle = "${transaction.category.name} • ${DateFormatter.toTimeString(transaction.time)}"
    val signedAmount = if (transaction.type == TransactionType.INCOME) {
        CurrencyFormatter.formatSignedRupiah(transaction.amount)
    } else {
        CurrencyFormatter.formatSignedRupiah(-transaction.amount)
    }
    val amountColor = if (transaction.type == TransactionType.INCOME) {
        extended.success
    } else {
        MaterialTheme.colorScheme.error
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.gutterMd),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(badgeColors.container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = resolveCategoryIcon(transaction.category.iconKey)),
                        contentDescription = null,
                        tint = badgeColors.onContainer,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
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
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.size(spacing.gutterSm))

            Text(
                text = signedAmount,
                style = mono.monoMedium,
                color = amountColor,
                maxLines = 1,
            )
        }
    }
}
