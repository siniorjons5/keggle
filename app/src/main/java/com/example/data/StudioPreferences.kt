package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mobile_ai_studio_prefs"
)

class StudioPreferences(private val context: Context) {

    private object Keys {
        val SERVER_URL = stringPreferencesKey("kaggle_tunnel_url")
        val WEB_SEARCH_ENABLED = booleanPreferencesKey("web_search_enabled")
    }

    val serverUrlFlow: Flow<String> = context.studioDataStore.data.map { prefs ->
        prefs[Keys.SERVER_URL].orEmpty()
    }

    val webSearchFlow: Flow<Boolean> = context.studioDataStore.data.map { prefs ->
        prefs[Keys.WEB_SEARCH_ENABLED] ?: true
    }

    suspend fun saveServerUrl(url: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SERVER_URL] = url.trim().trimEnd('/')
        }
    }

    suspend fun saveWebSearchEnabled(enabled: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.WEB_SEARCH_ENABLED] = enabled
        }
    }
}
