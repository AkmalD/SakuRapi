package com.sakurapi.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sakurapi_widget_preferences"
)

data class WidgetDraftState(
    val selectedCategoryId: Long = -1L,
    val draftAmount: Long = 0L,
    val draftNote: String = "",
    val opacity: Float = WidgetPreferencesDataStore.DEFAULT_OPACITY,
    val savedFeedbackUntilMs: Long = 0L,
)

@Singleton
class WidgetPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val OPACITY = floatPreferencesKey("widget_opacity")
        val SELECTED_CATEGORY_ID = longPreferencesKey("widget_selected_category_id")
        val DRAFT_AMOUNT = longPreferencesKey("widget_draft_amount")
        val DRAFT_NOTE = stringPreferencesKey("widget_draft_note")
        val SAVED_FEEDBACK_UNTIL = longPreferencesKey("widget_saved_feedback_until")
    }

    val widgetState: Flow<WidgetDraftState> = context.widgetDataStore.data.map { prefs ->
        WidgetDraftState(
            selectedCategoryId = prefs[Keys.SELECTED_CATEGORY_ID] ?: -1L,
            draftAmount = prefs[Keys.DRAFT_AMOUNT] ?: 0L,
            draftNote = prefs[Keys.DRAFT_NOTE].orEmpty(),
            opacity = (prefs[Keys.OPACITY] ?: DEFAULT_OPACITY).coerceIn(MIN_OPACITY, MAX_OPACITY),
            savedFeedbackUntilMs = prefs[Keys.SAVED_FEEDBACK_UNTIL] ?: 0L,
        )
    }

    suspend fun getSnapshot(): WidgetDraftState = widgetState.first()

    suspend fun setOpacity(opacity: Float) {
        context.widgetDataStore.edit { prefs ->
            prefs[Keys.OPACITY] = opacity.coerceIn(MIN_OPACITY, MAX_OPACITY)
        }
    }

    suspend fun setSelectedCategoryId(categoryId: Long) {
        context.widgetDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CATEGORY_ID] = categoryId
        }
    }

    suspend fun addDraftAmount(increment: Long) {
        context.widgetDataStore.edit { prefs ->
            val current = prefs[Keys.DRAFT_AMOUNT] ?: 0L
            prefs[Keys.DRAFT_AMOUNT] = (current + increment).coerceIn(0L, 999_999_999_999L)
        }
    }

    suspend fun setDraftInput(categoryId: Long, amount: Long, note: String) {
        context.widgetDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CATEGORY_ID] = categoryId
            prefs[Keys.DRAFT_AMOUNT] = amount.coerceAtLeast(0L)
            prefs[Keys.DRAFT_NOTE] = note.trim()
        }
    }

    suspend fun clearDraftAndMarkSaved(feedbackDurationMs: Long = 1_600L) {
        context.widgetDataStore.edit { prefs ->
            prefs[Keys.DRAFT_AMOUNT] = 0L
            prefs[Keys.DRAFT_NOTE] = ""
            prefs[Keys.SAVED_FEEDBACK_UNTIL] = System.currentTimeMillis() + feedbackDurationMs
        }
    }

    companion object {
        const val MIN_OPACITY = 0.20f
        const val MAX_OPACITY = 1.00f
        const val DEFAULT_OPACITY = 0.95f
    }
}
