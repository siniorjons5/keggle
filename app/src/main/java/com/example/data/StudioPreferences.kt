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
import org.json.JSONArray
import org.json.JSONObject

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
        val DYNAMIC_SERVERS_JSON = stringPreferencesKey("dynamic_servers_json")
        val SELECTED_TEXT_SRV_ID = stringPreferencesKey("selected_text_srv_id")
        val SELECTED_IMAGE_SRV_ID = stringPreferencesKey("selected_image_srv_id")
        val SELECTED_VIDEO_SRV_ID = stringPreferencesKey("selected_video_srv_id")
    }

    val dynamicServersFlow: Flow<List<DynamicServer>> = context.studioDataStore.data.map { prefs ->
        val raw = prefs[Keys.DYNAMIC_SERVERS_JSON].orEmpty()
        if (raw.isBlank()) return@map emptyList()
        runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val cat = runCatching {
                        GeneratorCategory.valueOf(obj.getString("category"))
                    }.getOrDefault(GeneratorCategory.TEXT)
                    add(
                        DynamicServer(
                            id = obj.getString("id"),
                            serverNumber = obj.getInt("serverNumber"),
                            category = cat,
                            modelId = obj.getString("modelId"),
                            modelName = obj.getString("modelName"),
                            useGpu = obj.getBoolean("useGpu"),
                            url = obj.getString("url")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    val selectedServerIdsFlow: Flow<Triple<String?, String?, String?>> = context.studioDataStore.data.map { prefs ->
        Triple(
            prefs[Keys.SELECTED_TEXT_SRV_ID],
            prefs[Keys.SELECTED_IMAGE_SRV_ID],
            prefs[Keys.SELECTED_VIDEO_SRV_ID]
        )
    }

    suspend fun saveDynamicServers(
        servers: List<DynamicServer>,
        selectedTextId: String?,
        selectedImageId: String?,
        selectedVideoId: String?
    ) {
        val arr = JSONArray()
        servers.forEach { srv ->
            arr.put(
                JSONObject().apply {
                    put("id", srv.id)
                    put("serverNumber", srv.serverNumber)
                    put("category", srv.category.name)
                    put("modelId", srv.modelId)
                    put("modelName", srv.modelName)
                    put("useGpu", srv.useGpu)
                    put("url", srv.url)
                }
            )
        }
        context.studioDataStore.edit { prefs ->
            prefs[Keys.DYNAMIC_SERVERS_JSON] = arr.toString()
            if (selectedTextId != null) prefs[Keys.SELECTED_TEXT_SRV_ID] = selectedTextId else prefs.remove(Keys.SELECTED_TEXT_SRV_ID)
            if (selectedImageId != null) prefs[Keys.SELECTED_IMAGE_SRV_ID] = selectedImageId else prefs.remove(Keys.SELECTED_IMAGE_SRV_ID)
            if (selectedVideoId != null) prefs[Keys.SELECTED_VIDEO_SRV_ID] = selectedVideoId else prefs.remove(Keys.SELECTED_VIDEO_SRV_ID)
        }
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
