package com.sakurapi.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.sakurapi.app.widget.SakuRapiWidgetTrigger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sakuRapiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sakurapi_preferences"
)

@Singleton
class ThemePreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    }

    val isDarkMode: Flow<Boolean> = context.sakuRapiDataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_MODE] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.sakuRapiDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_MODE] = enabled
        }
        SakuRapiWidgetTrigger.requestRefresh(context)
    }

    suspend fun toggleDarkMode() {
        context.sakuRapiDataStore.edit { prefs ->
            val current = prefs[Keys.IS_DARK_MODE] ?: false
            prefs[Keys.IS_DARK_MODE] = !current
        }
        SakuRapiWidgetTrigger.requestRefresh(context)
    }
}
