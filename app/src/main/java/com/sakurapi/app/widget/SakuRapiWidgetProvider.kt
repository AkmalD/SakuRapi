package com.sakurapi.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import com.sakurapi.app.MainActivity
import com.sakurapi.app.R
import com.sakurapi.app.data.preferences.ThemePreferencesDataStore
import com.sakurapi.app.data.preferences.WidgetDraftState
import com.sakurapi.app.data.preferences.WidgetPreferencesDataStore
import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.domain.repository.CategoryRepository
import com.sakurapi.app.domain.usecase.BerandaSummary
import com.sakurapi.app.domain.usecase.GetBerandaSummaryUseCase
import com.sakurapi.app.domain.usecase.SaveTransactionParams
import com.sakurapi.app.domain.usecase.SaveTransactionResult
import com.sakurapi.app.domain.usecase.SaveTransactionUseCase
import com.sakurapi.app.util.CurrencyFormatter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@AndroidEntryPoint
class SakuRapiWidgetProvider : AppWidgetProvider() {

    @Inject lateinit var themePreferences: ThemePreferencesDataStore
    @Inject lateinit var widgetPreferences: WidgetPreferencesDataStore
    @Inject lateinit var categoryRepository: CategoryRepository
    @Inject lateinit var getBerandaSummary: GetBerandaSummaryUseCase
    @Inject lateinit var saveTransactionUseCase: SaveTransactionUseCase

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action !in CUSTOM_ACTIONS) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(
                    ComponentName(context, SakuRapiWidgetProvider::class.java)
                )
                when (action) {
                    ACTION_SELECT_CATEGORY -> {
                        val catId = intent.getLongExtra(EXTRA_CATEGORY_ID, -1L)
                        if (catId > 0L) {
                            widgetPreferences.setSelectedCategoryId(catId)
                        }
                        updateWidgets(context, appWidgetManager, appWidgetIds)
                    }

                    ACTION_ADD_QUICK_AMOUNT -> {
                        val increment = intent.getLongExtra(EXTRA_AMOUNT_INCREMENT, 0L)
                        if (increment > 0L) {
                            widgetPreferences.addDraftAmount(increment)
                        }
                        updateWidgets(context, appWidgetManager, appWidgetIds)
                    }

                    ACTION_SAVE_DRAFT -> {
                        val draft = widgetPreferences.getSnapshot()
                        if (draft.draftAmount <= 0L) {
                            val quickIntent = Intent(context, WidgetQuickInputActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                putExtra(WidgetQuickInputActivity.EXTRA_FOCUS_FIELD, WidgetQuickInputActivity.FOCUS_AMOUNT)
                            }
                            context.startActivity(quickIntent)
                        } else {
                            val categories = categoryRepository.observeCategories(TransactionType.EXPENSE).first()
                            val selectedCatId = draft.selectedCategoryId
                                .takeIf { id -> categories.any { it.id == id } }
                                ?: categories.firstOrNull()?.id

                            val result = saveTransactionUseCase(
                                SaveTransactionParams(
                                    type = TransactionType.EXPENSE,
                                    amount = draft.draftAmount,
                                    categoryId = selectedCatId,
                                    note = draft.draftNote,
                                    date = LocalDate.now(),
                                )
                            )
                            if (result is SaveTransactionResult.Success) {
                                widgetPreferences.clearDraftAndMarkSaved(1_500L)
                                updateWidgets(context, appWidgetManager, appWidgetIds)
                                delay(1_600L)
                                updateWidgets(context, appWidgetManager, appWidgetIds)
                            }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun updateWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        if (appWidgetIds.isEmpty()) return

        val isDarkMode = themePreferences.isDarkMode.first()
        val draft = widgetPreferences.getSnapshot()
        val categories = categoryRepository.observeCategories(TransactionType.EXPENSE).first().take(3)
        val summary = getBerandaSummary(yearMonth = YearMonth.now(), recentLimit = 1).first()
        val latestTransaction = summary.recentTransactionGroups.firstOrNull()?.transactions?.firstOrNull()

        val palette = WidgetThemeHelper.paletteFor(isDarkMode)
        val selectedCategoryId = draft.selectedCategoryId
            .takeIf { id -> categories.any { it.id == id } }
            ?: categories.firstOrNull()?.id
            ?: -1L

        val data = WidgetRenderData(
            palette = palette,
            opacity = draft.opacity,
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            draftNote = draft.draftNote,
            draftAmount = draft.draftAmount,
            showSavedFeedback = System.currentTimeMillis() < draft.savedFeedbackUntilMs,
            summary = summary,
            latestTransaction = latestTransaction,
        )

        appWidgetIds.forEach { appWidgetId ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val smallViews = buildRemoteViews(context, WidgetSizeBucket.SMALL, data)
                val mediumViews = buildRemoteViews(context, WidgetSizeBucket.MEDIUM, data)
                val largeViews = buildRemoteViews(context, WidgetSizeBucket.LARGE, data)
                val responsiveViews = RemoteViews(
                    mapOf(
                        SizeF(110f, 40f) to smallViews,
                        SizeF(180f, 130f) to mediumViews,
                        SizeF(200f, 210f) to largeViews,
                    )
                )
                appWidgetManager.updateAppWidget(appWidgetId, responsiveViews)
            } else {
                val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
                val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160)
                val bucket = WidgetThemeHelper.resolveSizeBucket(minHeightDp)
                val views = buildRemoteViews(context, bucket, data)
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }

    private fun buildRemoteViews(
        context: Context,
        bucket: WidgetSizeBucket,
        data: WidgetRenderData,
    ): RemoteViews {
        val layoutRes = when (bucket) {
            WidgetSizeBucket.SMALL -> R.layout.widget_sakurapi_small
            WidgetSizeBucket.MEDIUM -> R.layout.widget_sakurapi_medium
            WidgetSizeBucket.LARGE -> R.layout.widget_sakurapi_large
        }
        val views = RemoteViews(context.packageName, layoutRes)
        val p = data.palette
        val cardAlpha = WidgetThemeHelper.opacityToAlpha(data.opacity)
        val innerAlpha = WidgetThemeHelper.innerSurfaceAlpha(data.opacity)

        // Root card background + opacity
        views.setInt(R.id.widget_card_bg_fill, "setColorFilter", p.surfaceContainerLowest)
        views.setInt(R.id.widget_card_bg_fill, "setImageAlpha", cardAlpha)
        views.setInt(R.id.widget_card_bg_stroke, "setColorFilter", p.outlineVariant)
        views.setInt(R.id.widget_card_bg_stroke, "setImageAlpha", innerAlpha)

        // Category slots (up to 3)
        val catSlots = listOf(
            CategorySlotIds(R.id.widget_cat_0, R.id.widget_cat_0_bg, R.id.widget_cat_0_stroke, R.id.widget_cat_0_icon, R.id.widget_cat_0_label),
            CategorySlotIds(R.id.widget_cat_1, R.id.widget_cat_1_bg, R.id.widget_cat_1_stroke, R.id.widget_cat_1_icon, R.id.widget_cat_1_label),
            CategorySlotIds(R.id.widget_cat_2, R.id.widget_cat_2_bg, R.id.widget_cat_2_stroke, R.id.widget_cat_2_icon, R.id.widget_cat_2_label),
        )
        catSlots.forEachIndexed { idx, slot ->
            val cat = data.categories.getOrNull(idx)
            if (cat != null) {
                val isSelected = cat.id == data.selectedCategoryId
                views.setTextViewText(slot.labelId, cat.name)
                views.setTextColor(slot.labelId, if (isSelected) p.onPrimarySoft else p.onSurfaceVariant)
                views.setInt(slot.bgId, "setColorFilter", if (isSelected) p.primarySoft else p.surfaceContainerLow)
                views.setInt(slot.bgId, "setImageAlpha", innerAlpha)
                views.setInt(slot.strokeId, "setColorFilter", if (isSelected) p.primary else p.outlineVariant)
                views.setInt(slot.strokeId, "setImageAlpha", 255)
                if (bucket != WidgetSizeBucket.SMALL) {
                    views.setImageViewResource(slot.iconId, resolveWidgetCategoryIcon(cat.iconKey))
                    views.setInt(slot.iconId, "setColorFilter", if (isSelected) p.onPrimarySoft else p.onSurfaceVariant)
                }
                views.setOnClickPendingIntent(
                    slot.containerId,
                    selectCategoryPendingIntent(context, cat.id, idx),
                )
            }
        }

        // Note field
        views.setInt(R.id.widget_note_bg, "setColorFilter", p.surfaceContainerLow)
        views.setInt(R.id.widget_note_bg, "setImageAlpha", innerAlpha)
        views.setInt(R.id.widget_note_stroke, "setColorFilter", p.outlineVariant)
        val notePlaceholder = when (bucket) {
            WidgetSizeBucket.SMALL -> "Keterangan (mis. Kopi)"
            WidgetSizeBucket.MEDIUM -> "Keterangan"
            WidgetSizeBucket.LARGE -> "Keterangan (mis. Makan siang)"
        }
        val hasNote = data.draftNote.isNotBlank()
        views.setTextViewText(R.id.widget_note_text, if (hasNote) data.draftNote else notePlaceholder)
        views.setTextColor(R.id.widget_note_text, if (hasNote) p.onSurface else p.onSurfaceVariant)
        views.setOnClickPendingIntent(
            R.id.widget_note_box,
            quickInputPendingIntent(context, WidgetQuickInputActivity.FOCUS_NOTE, 101),
        )

        // Amount field
        views.setInt(R.id.widget_amount_bg, "setColorFilter", p.surfaceContainerLow)
        views.setInt(R.id.widget_amount_bg, "setImageAlpha", innerAlpha)
        views.setInt(R.id.widget_amount_stroke, "setColorFilter", p.outlineVariant)
        views.setTextColor(R.id.widget_amount_prefix, p.onSurfaceVariant)
        val amountDisplay = if (data.draftAmount > 0L) {
            CurrencyFormatter.formatInputNumber(data.draftAmount)
        } else {
            "0"
        }
        views.setTextViewText(R.id.widget_amount_text, amountDisplay)
        views.setTextColor(R.id.widget_amount_text, if (data.draftAmount > 0L) p.onSurface else p.onSurfaceVariant)
        views.setOnClickPendingIntent(
            R.id.widget_amount_box,
            quickInputPendingIntent(context, WidgetQuickInputActivity.FOCUS_AMOUNT, 102),
        )

        // Save button
        val saveBgColor = if (data.showSavedFeedback) p.success else p.primary
        val saveLabel = when {
            data.showSavedFeedback && bucket == WidgetSizeBucket.MEDIUM -> "Oke ✓"
            data.showSavedFeedback -> "Tersimpan"
            else -> "Simpan"
        }
        views.setInt(R.id.widget_save_bg, "setColorFilter", saveBgColor)
        views.setTextViewText(R.id.widget_save_text, saveLabel)
        views.setTextColor(R.id.widget_save_text, p.onPrimary)
        views.setOnClickPendingIntent(R.id.widget_save_btn, saveDraftPendingIntent(context))

        // Medium header
        if (bucket == WidgetSizeBucket.MEDIUM) {
            views.setInt(R.id.widget_brand_icon_bg, "setColorFilter", p.primary)
            views.setInt(R.id.widget_brand_icon, "setColorFilter", p.onPrimary)
            views.setTextColor(R.id.widget_brand_title, p.onSurface)
            views.setInt(
                R.id.widget_balance_pill_bg,
                "setColorFilter",
                if (data.summary.isOverBudget) p.errorContainer else p.primarySoft,
            )
            views.setTextColor(
                R.id.widget_balance_pill_text,
                if (data.summary.isOverBudget) p.onErrorContainer else p.onPrimarySoft,
            )
            val balancePillLabel = if (data.summary.hasBudgetSet) {
                "Sisa ${CurrencyFormatter.formatRupiah(data.summary.remainingBudget)}"
            } else {
                "Atur batas"
            }
            views.setTextViewText(R.id.widget_balance_pill_text, balancePillLabel)
            views.setOnClickPendingIntent(R.id.widget_brand_row, openMainAppPendingIntent(context))
            views.setOnClickPendingIntent(R.id.widget_balance_pill, openMainAppPendingIntent(context))
        }

        // Large hero + quick chips + latest transaction
        if (bucket == WidgetSizeBucket.LARGE) {
            views.setInt(R.id.widget_hero_bg, "setColorFilter", p.primaryContainer)
            views.setInt(R.id.widget_hero_bg, "setImageAlpha", innerAlpha)
            views.setTextColor(R.id.widget_hero_subtitle, p.onPrimaryContainer)
            views.setTextViewText(
                R.id.widget_hero_subtitle,
                when {
                    !data.summary.hasBudgetSet -> "Batas bulan ini belum diatur"
                    data.summary.isOverBudget -> "Melebihi batas bulan ini"
                    else -> "Sisa batas bulan ini"
                }
            )
            views.setInt(
                R.id.widget_hero_pct_bg,
                "setColorFilter",
                if (data.summary.isOverBudget) p.errorContainer else p.surfaceContainerLowest,
            )
            views.setTextColor(
                R.id.widget_hero_pct_text,
                if (data.summary.isOverBudget) p.onErrorContainer else p.primary,
            )
            views.setTextViewText(
                R.id.widget_hero_pct_text,
                if (data.summary.hasBudgetSet) "${data.summary.usedPercentage}% terpakai" else "Belum diatur",
            )
            views.setTextColor(R.id.widget_hero_balance_text, p.onPrimaryContainer)
            views.setTextViewText(
                R.id.widget_hero_balance_text,
                if (data.summary.hasBudgetSet) {
                    CurrencyFormatter.formatRupiah(data.summary.remainingBudget)
                } else {
                    "Atur batas"
                },
            )
            views.setProgressBar(
                R.id.widget_hero_progress,
                100,
                (data.summary.progressFraction * 100f).toInt().coerceIn(0, 100),
                false,
            )
            views.setOnClickPendingIntent(R.id.widget_hero_box, openMainAppPendingIntent(context))

            // Quick amount chips
            val chips = listOf(
                Triple(R.id.widget_chip_25, R.id.widget_chip_25_bg to R.id.widget_chip_25_stroke, R.id.widget_chip_25_text to 25_000L),
                Triple(R.id.widget_chip_50, R.id.widget_chip_50_bg to R.id.widget_chip_50_stroke, R.id.widget_chip_50_text to 50_000L),
                Triple(R.id.widget_chip_100, R.id.widget_chip_100_bg to R.id.widget_chip_100_stroke, R.id.widget_chip_100_text to 100_000L),
            )
            chips.forEachIndexed { idx, (boxId, bgStroke, textAmount) ->
                views.setInt(bgStroke.first, "setColorFilter", p.surfaceContainerLow)
                views.setInt(bgStroke.first, "setImageAlpha", innerAlpha)
                views.setInt(bgStroke.second, "setColorFilter", p.outlineVariant)
                views.setTextColor(textAmount.first, p.onSurfaceVariant)
                views.setOnClickPendingIntent(
                    boxId,
                    addQuickAmountPendingIntent(context, textAmount.second, 200 + idx),
                )
            }

            // Recent transaction footer
            views.setInt(R.id.widget_recent_divider, "setColorFilter", p.outlineVariant)
            views.setTextColor(R.id.widget_recent_title, p.onSurfaceVariant)
            val tx = data.latestTransaction
            if (tx != null) {
                val noteLabel = tx.note.ifBlank { tx.category.name }
                views.setTextViewText(R.id.widget_recent_label, "$noteLabel • ${tx.category.name}")
                views.setTextColor(R.id.widget_recent_label, p.onSurface)
                val isIncome = tx.type == TransactionType.INCOME
                val amtStr = if (isIncome) {
                    CurrencyFormatter.formatSignedRupiah(tx.amount)
                } else {
                    CurrencyFormatter.formatSignedRupiah(-tx.amount)
                }
                views.setTextViewText(R.id.widget_recent_amount, amtStr)
                views.setTextColor(R.id.widget_recent_amount, if (isIncome) p.success else p.error)
            } else {
                views.setTextViewText(R.id.widget_recent_label, "Belum ada transaksi")
                views.setTextColor(R.id.widget_recent_label, p.onSurfaceVariant)
                views.setTextViewText(R.id.widget_recent_amount, "")
            }
        }

        return views
    }

    private fun resolveWidgetCategoryIcon(iconKey: String): Int = when (iconKey) {
        "restaurant" -> R.drawable.ic_restaurant
        "shopping_bag" -> R.drawable.ic_shopping_bag
        "favorite" -> R.drawable.ic_favorite
        "local_cafe" -> R.drawable.ic_local_cafe
        else -> R.drawable.ic_label
    }

    private fun selectCategoryPendingIntent(context: Context, categoryId: Long, requestCode: Int): PendingIntent {
        val intent = Intent(context, SakuRapiWidgetProvider::class.java).apply {
            action = ACTION_SELECT_CATEGORY
            putExtra(EXTRA_CATEGORY_ID, categoryId)
        }
        return PendingIntent.getBroadcast(
            context,
            300 + requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun addQuickAmountPendingIntent(context: Context, increment: Long, requestCode: Int): PendingIntent {
        val intent = Intent(context, SakuRapiWidgetProvider::class.java).apply {
            action = ACTION_ADD_QUICK_AMOUNT
            putExtra(EXTRA_AMOUNT_INCREMENT, increment)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun saveDraftPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, SakuRapiWidgetProvider::class.java).apply {
            action = ACTION_SAVE_DRAFT
        }
        return PendingIntent.getBroadcast(
            context,
            400,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun quickInputPendingIntent(context: Context, focusField: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, WidgetQuickInputActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(WidgetQuickInputActivity.EXTRA_FOCUS_FIELD, focusField)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun openMainAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context,
            500,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private data class CategorySlotIds(
        val containerId: Int,
        val bgId: Int,
        val strokeId: Int,
        val iconId: Int,
        val labelId: Int,
    )

    private data class WidgetRenderData(
        val palette: WidgetPalette,
        val opacity: Float,
        val categories: List<Category>,
        val selectedCategoryId: Long,
        val draftNote: String,
        val draftAmount: Long,
        val showSavedFeedback: Boolean,
        val summary: BerandaSummary,
        val latestTransaction: Transaction?,
    )

    companion object {
        const val ACTION_SELECT_CATEGORY = "com.sakurapi.app.widget.ACTION_SELECT_CATEGORY"
        const val ACTION_ADD_QUICK_AMOUNT = "com.sakurapi.app.widget.ACTION_ADD_QUICK_AMOUNT"
        const val ACTION_SAVE_DRAFT = "com.sakurapi.app.widget.ACTION_SAVE_DRAFT"
        const val EXTRA_CATEGORY_ID = "extra_category_id"
        const val EXTRA_AMOUNT_INCREMENT = "extra_amount_increment"

        private val CUSTOM_ACTIONS = setOf(
            ACTION_SELECT_CATEGORY,
            ACTION_ADD_QUICK_AMOUNT,
            ACTION_SAVE_DRAFT,
        )
    }
}
