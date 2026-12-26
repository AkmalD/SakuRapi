package com.sakurapi.app.widget

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakurapi.app.R
import com.sakurapi.app.data.preferences.ThemePreferencesDataStore
import com.sakurapi.app.data.preferences.WidgetDraftState
import com.sakurapi.app.data.preferences.WidgetPreferencesDataStore
import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.CategoryRepository
import com.sakurapi.app.domain.usecase.SaveTransactionParams
import com.sakurapi.app.domain.usecase.SaveTransactionResult
import com.sakurapi.app.domain.usecase.SaveTransactionUseCase
import com.sakurapi.app.ui.components.ThousandSeparatorTransformation
import com.sakurapi.app.ui.components.resolveCategoryIcon
import com.sakurapi.app.ui.theme.SakuRapiTheme
import com.sakurapi.app.ui.theme.SakuRapiThemeTokens
import com.sakurapi.app.util.CurrencyFormatter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * Dialog mengambang ringan di atas Home Screen untuk mengetik Keterangan & Nominal
 * saat pengguna mengetuk kolom input pada Widget SakuRapi.
 */
@AndroidEntryPoint
class WidgetQuickInputActivity : ComponentActivity() {

    @Inject lateinit var themePreferences: ThemePreferencesDataStore
    @Inject lateinit var widgetPreferences: WidgetPreferencesDataStore
    @Inject lateinit var categoryRepository: CategoryRepository
    @Inject lateinit var saveTransactionUseCase: SaveTransactionUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val focusField = intent?.getStringExtra(EXTRA_FOCUS_FIELD) ?: FOCUS_AMOUNT

        setContent {
            val isDarkMode by themePreferences.isDarkMode.collectAsStateWithLifecycle(initialValue = false)
            val categories by categoryRepository
                .observeCategories(TransactionType.EXPENSE)
                .collectAsStateWithLifecycle(initialValue = emptyList())
            val draft by widgetPreferences.widgetState.collectAsStateWithLifecycle(initialValue = WidgetDraftState())

            var initialized by remember { mutableStateOf(false) }
            var selectedCategoryId by remember { mutableLongStateOf(-1L) }
            var note by remember { mutableStateOf("") }
            var amountDigits by remember { mutableStateOf("") }
            var errorText by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()

            LaunchedEffect(categories, draft) {
                if (!initialized && categories.isNotEmpty()) {
                    selectedCategoryId = draft.selectedCategoryId
                        .takeIf { id -> categories.any { it.id == id } }
                        ?: categories.first().id
                    note = draft.draftNote
                    amountDigits = if (draft.draftAmount > 0L) draft.draftAmount.toString() else ""
                    initialized = true
                }
            }

            SakuRapiTheme(darkTheme = isDarkMode) {
                WidgetQuickInputDialog(
                    categories = categories.take(3),
                    selectedCategoryId = selectedCategoryId,
                    note = note,
                    amountDigits = amountDigits,
                    errorText = errorText,
                    focusField = focusField,
                    onSelectCategory = { selectedCategoryId = it },
                    onNoteChange = {
                        note = it.take(SaveTransactionUseCase.MAX_NOTE_LENGTH)
                        errorText = null
                    },
                    onAmountChange = {
                        amountDigits = it.filter { ch -> ch.isDigit() }.take(12)
                        errorText = null
                    },
                    onAddQuickAmount = { inc ->
                        val cur = CurrencyFormatter.parseAmount(amountDigits)
                        amountDigits = (cur + inc).coerceAtMost(999_999_999_999L).toString()
                        errorText = null
                    },
                    onOpenOpacityConfig = {
                        startActivity(Intent(this@WidgetQuickInputActivity, WidgetConfigActivity::class.java))
                        finish()
                    },
                    onDismiss = {
                        scope.launch {
                            widgetPreferences.setDraftInput(
                                categoryId = selectedCategoryId,
                                amount = CurrencyFormatter.parseAmount(amountDigits),
                                note = note,
                            )
                            SakuRapiWidgetTrigger.requestRefresh(this@WidgetQuickInputActivity)
                            finish()
                        }
                    },
                    onSave = {
                        val parsedAmount = CurrencyFormatter.parseAmount(amountDigits)
                        scope.launch {
                            val result = saveTransactionUseCase(
                                SaveTransactionParams(
                                    type = TransactionType.EXPENSE,
                                    amount = parsedAmount,
                                    categoryId = selectedCategoryId.takeIf { it > 0L }
                                        ?: categories.firstOrNull()?.id,
                                    note = note,
                                    date = LocalDate.now(),
                                )
                            )
                            when (result) {
                                is SaveTransactionResult.Success -> {
                                    widgetPreferences.clearDraftAndMarkSaved(1_500L)
                                    SakuRapiWidgetTrigger.requestRefresh(this@WidgetQuickInputActivity)
                                    delay(100)
                                    finish()
                                }
                                is SaveTransactionResult.ValidationError -> {
                                    errorText = result.message
                                }
                            }
                        }
                    },
                )
            }
        }
    }

    companion object {
        const val EXTRA_FOCUS_FIELD = "extra_focus_field"
        const val FOCUS_NOTE = "note"
        const val FOCUS_AMOUNT = "amount"
    }
}

@Composable
private fun WidgetQuickInputDialog(
    categories: List<Category>,
    selectedCategoryId: Long,
    note: String,
    amountDigits: String,
    errorText: String?,
    focusField: String,
    onSelectCategory: (Long) -> Unit,
    onNoteChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onAddQuickAmount: (Long) -> Unit,
    onOpenOpacityConfig: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val extended = SakuRapiThemeTokens.extendedColors
    val mono = SakuRapiThemeTokens.monoTypography
    val transformation = remember { ThousandSeparatorTransformation() }
    val noteFocus = remember { FocusRequester() }
    val amountFocus = remember { FocusRequester() }

    LaunchedEffect(focusField) {
        delay(120)
        runCatching {
            if (focusField == WidgetQuickInputActivity.FOCUS_NOTE) {
                noteFocus.requestFocus()
            } else {
                amountFocus.requestFocus()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            )
            .imePadding()
            .padding(spacing.pageMargin),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                ),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.gutterLg),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Catat Pengeluaran Cepat",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Opasitas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable(onClick = onOpenOpacityConfig)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                        Surface(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_close),
                                    contentDescription = "Tutup",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                // Category chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    categories.forEach { cat ->
                        val selected = cat.id == selectedCategoryId
                        Surface(
                            onClick = { onSelectCategory(cat.id) },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) extended.primarySoft else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(id = resolveCategoryIcon(cat.iconKey)),
                                    contentDescription = null,
                                    tint = if (selected) extended.onPrimarySoft else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) extended.onPrimarySoft else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Keterangan
                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(noteFocus),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    placeholder = {
                        Text(
                            text = "Keterangan (mis. Kopi, Makan siang)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )

                // Nominal
                OutlinedTextField(
                    value = amountDigits,
                    onValueChange = onAmountChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(amountFocus),
                    singleLine = true,
                    textStyle = mono.monoLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    prefix = {
                        Text(
                            text = "Rp ",
                            style = mono.monoMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    placeholder = {
                        Text(
                            text = "0",
                            style = mono.monoLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                    },
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSave() }),
                    isError = errorText != null,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )

                // Quick amount chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    listOf("+25rb" to 25_000L, "+50rb" to 50_000L, "+100rb" to 100_000L).forEach { (label, inc) ->
                        Surface(
                            onClick = { onAddQuickAmount(inc) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = label,
                                style = mono.monoSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                // Simpan CTA
                Button(
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = "Simpan Pengeluaran",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}
