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

data class SavedServerUrls(
    val textUrl: String = "",
    val imageUrl: String = "",
    val videoUrl: String = ""
)

class StudioPreferences(private val context: Context) {

    private object Keys {
        val LEGACY_SERVER_URL = stringPreferencesKey("kaggle_tunnel_url")
        val TEXT_SERVER_URL = stringPreferencesKey("kaggle_text_tunnel_url")
        val IMAGE_SERVER_URL = stringPreferencesKey("kaggle_image_tunnel_url")
        val VIDEO_SERVER_URL = stringPreferencesKey("kaggle_video_tunnel_url")
        val WEB_SEARCH_ENABLED = booleanPreferencesKey("web_search_enabled")
    }

    val serverUrlsFlow: Flow<SavedServerUrls> = context.studioDataStore.data.map { prefs ->
        val legacy = prefs[Keys.LEGACY_SERVER_URL].orEmpty()
        SavedServerUrls(
            textUrl = prefs[Keys.TEXT_SERVER_URL]?.takeIf { it.isNotBlank() } ?: legacy,
            imageUrl = prefs[Keys.IMAGE_SERVER_URL].orEmpty(),
            videoUrl = prefs[Keys.VIDEO_SERVER_URL].orEmpty()
        )
    }

    val webSearchFlow: Flow<Boolean> = context.studioDataStore.data.map { prefs ->
        prefs[Keys.WEB_SEARCH_ENABLED] ?: true
    }

    suspend fun saveAllServerUrls(textUrl: String, imageUrl: String, videoUrl: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.TEXT_SERVER_URL] = textUrl.trim().trimEnd('/')
            prefs[Keys.IMAGE_SERVER_URL] = imageUrl.trim().trimEnd('/')
            prefs[Keys.VIDEO_SERVER_URL] = videoUrl.trim().trimEnd('/')
        }
    }

    suspend fun saveWebSearchEnabled(enabled: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.WEB_SEARCH_ENABLED] = enabled
        }
    }
}
