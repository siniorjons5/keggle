package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class SavedServerUrls(
    val textUrl: String = "",
    val imageUrl: String = "",
    val videoUrl: String = ""
)

class StudioPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("mobile_ai_studio_prefs", Context.MODE_PRIVATE)

    private val _serverUrlsFlow = MutableStateFlow(readServerUrls())
    val serverUrlsFlow: Flow<SavedServerUrls> = _serverUrlsFlow.asStateFlow()

    private val _webSearchFlow = MutableStateFlow(prefs.getBoolean("web_search_enabled", true))
    val webSearchFlow: Flow<Boolean> = _webSearchFlow.asStateFlow()

    private val _dynamicServersFlow = MutableStateFlow(readDynamicServers())
    val dynamicServersFlow: Flow<List<DynamicServer>> = _dynamicServersFlow.asStateFlow()

    private val _selectedServerIdsFlow = MutableStateFlow(readSelectedServerIds())
    val selectedServerIdsFlow: Flow<Triple<String?, String?, String?>> = _selectedServerIdsFlow.asStateFlow()

    private fun readServerUrls(): SavedServerUrls {
        return SavedServerUrls(
            textUrl = prefs.getString("text_server_url", "") ?: "",
            imageUrl = prefs.getString("image_server_url", "") ?: "",
            videoUrl = prefs.getString("video_server_url", "") ?: ""
        )
    }

    fun saveAllServerUrls(textUrl: String, imageUrl: String, videoUrl: String) {
        prefs.edit()
            .putString("text_server_url", textUrl)
            .putString("image_server_url", imageUrl)
            .putString("video_server_url", videoUrl)
            .apply()
        _serverUrlsFlow.value = SavedServerUrls(textUrl, imageUrl, videoUrl)
    }

    fun saveWebSearchEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("web_search_enabled", enabled).apply()
        _webSearchFlow.value = enabled
    }

    private fun readSelectedServerIds(): Triple<String?, String?, String?> {
        return Triple(
            prefs.getString("selected_text_server_id", null),
            prefs.getString("selected_image_server_id", null),
            prefs.getString("selected_video_server_id", null)
        )
    }

    private fun readDynamicServers(): List<DynamicServer> {
        val raw = prefs.getString("dynamic_servers_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<DynamicServer>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    DynamicServer(
                        id = o.getString("id"),
                        serverNumber = o.optInt("serverNumber", i + 1),
                        category = runCatching {
                            GeneratorCategory.valueOf(o.getString("category"))
                        }.getOrDefault(GeneratorCategory.TEXT),
                        modelId = o.optString("modelId", ""),
                        modelName = o.optString("modelName", "Server"),
                        useGpu = o.optBoolean("useGpu", false),
                        url = o.getString("url")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveDynamicServers(
        servers: List<DynamicServer>,
        selectedTextId: String?,
        selectedImageId: String?,
        selectedVideoId: String?
    ) {
        val arr = JSONArray()
        servers.forEach { s ->
            val o = JSONObject()
            o.put("id", s.id)
            o.put("serverNumber", s.serverNumber)
            o.put("category", s.category.name)
            o.put("modelId", s.modelId)
            o.put("modelName", s.modelName)
            o.put("useGpu", s.useGpu)
            o.put("url", s.url)
            arr.put(o)
        }
        prefs.edit()
            .putString("dynamic_servers_json", arr.toString())
            .putString("selected_text_server_id", selectedTextId)
            .putString("selected_image_server_id", selectedImageId)
            .putString("selected_video_server_id", selectedVideoId)
            .apply()
        _dynamicServersFlow.value = servers
        _selectedServerIdsFlow.value = Triple(selectedTextId, selectedImageId, selectedVideoId)
    }

    fun saveCategorizedMemory(memory: CategorizedMemory) {
        prefs.edit()
            .putString("mem_personal_info", memory.personalInfo)
            .putString("mem_skills_tools", memory.skillsAndTools)
            .putString("mem_response_rules", memory.responseRules)
            .putString("mem_active_projects", memory.activeProjects)
            .apply()
    }

    fun getCategorizedMemory(): CategorizedMemory {
        val legacy = prefs.getString("global_ai_memory", "") ?: ""
        val personal = prefs.getString("mem_personal_info", "") ?: ""
        val skills = prefs.getString("mem_skills_tools", "") ?: ""
        val rules = prefs.getString("mem_response_rules", null)
        val projects = prefs.getString("mem_active_projects", "") ?: ""

        // مهاجرت خودکار حافظه قدیمی در صورت وجود و خالی بودن کلیدهای جدید
        val resolvedRules = if (rules == null && legacy.isNotBlank()) {
            legacy
        } else {
            rules ?: ""
        }

        return CategorizedMemory(
            personalInfo = personal,
            skillsAndTools = skills,
            responseRules = resolvedRules,
            activeProjects = projects
        )
    }

    fun saveAppDefaultSettings(settings: AppDefaultSettings) {
        prefs.edit()
            .putString("app_default_tone", settings.defaultTone.name)
            .putInt("app_default_context", settings.defaultContextCount)
            .putBoolean("app_default_web_search", settings.defaultWebSearch)
            .putBoolean("app_default_disable_thinking", settings.defaultDisableThinking)
            .apply()
    }

    fun getAppDefaultSettings(): AppDefaultSettings {
        return AppDefaultSettings(
            defaultTone = runCatching {
                AiTone.valueOf(prefs.getString("app_default_tone", "DEFAULT") ?: "DEFAULT")
            }.getOrDefault(AiTone.DEFAULT),
            defaultContextCount = prefs.getInt("app_default_context", 8),
            defaultWebSearch = prefs.getBoolean("app_default_web_search", true),
            defaultDisableThinking = prefs.getBoolean("app_default_disable_thinking", false)
        )
    }

    fun saveChatSessions(sessions: List<ChatSession>, activeId: String?) {
        val arr = JSONArray()
        sessions.forEach { session ->
            val obj = JSONObject()
            obj.put("id", session.id)
            obj.put("title", session.title)
            obj.put("updatedAtMillis", session.updatedAtMillis)

            val sObj = JSONObject()
            sObj.put("customSystemPrompt", session.settings.customSystemPrompt)
            sObj.put("tone", session.settings.tone.name)
            sObj.put("contextMessagesCount", session.settings.contextMessagesCount)
            sObj.put("useGlobalMemory", session.settings.useGlobalMemory)
            sObj.put("temperature", session.settings.temperature.toDouble())
            sObj.put("topP", session.settings.topP.toDouble())
            sObj.put("maxTokens", session.settings.maxTokens)
            sObj.put("disableThinking", session.settings.disableThinking)
            obj.put("settings", sObj)

            val msgArr = JSONArray()
            session.messages.forEach { m ->
                val mObj = JSONObject()
                mObj.put("id", m.id)
                mObj.put("isUser", m.isUser)
                mObj.put("text", m.text)
                mObj.put("webSearchUsed", m.webSearchUsed)
                mObj.put("timestampMillis", m.timestampMillis)
                val srcArr = JSONArray()
                m.sources.forEach { srcArr.put(it) }
                mObj.put("sources", srcArr)
                msgArr.put(mObj)
            }
            obj.put("messages", msgArr)
            arr.put(obj)
        }
        prefs.edit()
            .putString("saved_chat_sessions_json", arr.toString())
            .putString("active_chat_session_id", activeId)
            .apply()
    }

    fun loadChatSessions(): Pair<List<ChatSession>, String?> {
        val raw = prefs.getString("saved_chat_sessions_json", null) ?: return Pair(emptyList(), null)
        val activeId = prefs.getString("active_chat_session_id", null)
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<ChatSession>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)

                val sObj = obj.optJSONObject("settings")
                val loadedSettings = if (sObj != null) {
                    ChatSettings(
                        customSystemPrompt = sObj.optString("customSystemPrompt", ""),
                        tone = runCatching { AiTone.valueOf(sObj.optString("tone", "DEFAULT")) }.getOrDefault(AiTone.DEFAULT),
                        contextMessagesCount = sObj.optInt("contextMessagesCount", 8),
                        useGlobalMemory = sObj.optBoolean("useGlobalMemory", true),
                        temperature = sObj.optDouble("temperature", 0.7).toFloat(),
                        topP = sObj.optDouble("topP", 0.9).toFloat(),
                        maxTokens = sObj.optInt("maxTokens", 750),
                        disableThinking = sObj.optBoolean("disableThinking", false)
                    )
                } else ChatSettings()

                val msgArr = obj.getJSONArray("messages")
                val msgs = mutableListOf<ChatMessage>()
                for (j in 0 until msgArr.length()) {
                    val mObj = msgArr.getJSONObject(j)
                    val srcArr = mObj.optJSONArray("sources")
                    val srcs = mutableListOf<String>()
                    if (srcArr != null) {
                        for (k in 0 until srcArr.length()) srcs.add(srcArr.getString(k))
                    }
                    msgs.add(
                        ChatMessage(
                            id = mObj.getString("id"),
                            isUser = mObj.getBoolean("isUser"),
                            text = mObj.getString("text"),
                            webSearchUsed = mObj.optBoolean("webSearchUsed", false),
                            sources = srcs,
                            timestampMillis = mObj.optLong("timestampMillis", System.currentTimeMillis())
                        )
                    )
                }
                list.add(
                    ChatSession(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        messages = msgs,
                        settings = loadedSettings,
                        updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis())
                    )
                )
            }
            Pair(list, activeId)
        } catch (_: Exception) {
            Pair(emptyList(), null)
        }
    }
}
