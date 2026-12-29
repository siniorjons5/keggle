package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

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

    fun saveGeminiSettings(s: GeminiSettings) {
        val cleanedKeys = s.resolvedKeys()
        val safeIndex = if (cleanedKeys.isEmpty()) 0 else s.activeKeyIndex.coerceIn(0, cleanedKeys.lastIndex)
        val activeKey = cleanedKeys.getOrElse(safeIndex) { "" }

        prefs.edit()
            .putBoolean("gemini_enabled", s.enabled)
            .putString("gemini_api_key", activeKey)
            .putString("gemini_api_keys_list", JSONArray(cleanedKeys).toString())
            .putInt("gemini_active_key_index", safeIndex)
            .putString("gemini_model_name", s.modelName)
            .putString("gemini_fetched_models", JSONArray(s.fetchedModels).toString())
            .putInt("gemini_rpm_limit", s.maxRequestsPerMinute)
            .putInt("gemini_min_limit", s.minuteTokenLimit)
            .putInt("gemini_min_alert", s.minuteAlertPercent)
            .putInt("gemini_day_limit", s.dailyTokenLimit)
            .putInt("gemini_day_alert", s.dailyAlertPercent)
            .putInt("gemini_week_limit", s.weeklyTokenLimit)
            .putInt("gemini_week_alert", s.weeklyAlertPercent)
            .apply()
    }

    fun getGeminiSettings(): GeminiSettings {
        val rawList = prefs.getString("gemini_fetched_models", "[]") ?: "[]"
        val models = runCatching {
            val arr = JSONArray(rawList)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())

        val legacySingleKey = (prefs.getString("gemini_api_key", "") ?: "").trim()
        val rawKeysList = prefs.getString("gemini_api_keys_list", null)
        val parsedKeys = if (rawKeysList != null) {
            runCatching {
                val arr = JSONArray(rawKeysList)
                List(arr.length()) { arr.getString(it).trim() }.filter { it.isNotBlank() }.distinct()
            }.getOrDefault(emptyList())
        } else {
            if (legacySingleKey.isNotBlank()) listOf(legacySingleKey) else emptyList()
        }

        val savedIdx = prefs.getInt("gemini_active_key_index", 0)
        val safeIdx = if (parsedKeys.isEmpty()) 0 else savedIdx.coerceIn(0, parsedKeys.lastIndex)
        val currentKey = parsedKeys.getOrElse(safeIdx) { legacySingleKey }

        return GeminiSettings(
            enabled = prefs.getBoolean("gemini_enabled", false),
            apiKey = currentKey,
            apiKeys = parsedKeys,
            activeKeyIndex = safeIdx,
            modelName = prefs.getString("gemini_model_name", "gemini-3.5-flash-lite") ?: "gemini-3.5-flash-lite",
            fetchedModels = models,
            maxRequestsPerMinute = prefs.getInt("gemini_rpm_limit", 10),
            minuteTokenLimit = prefs.getInt("gemini_min_limit", 2500),
            minuteAlertPercent = prefs.getInt("gemini_min_alert", 90),
            dailyTokenLimit = prefs.getInt("gemini_day_limit", 5000),
            dailyAlertPercent = prefs.getInt("gemini_day_alert", 90),
            weeklyTokenLimit = prefs.getInt("gemini_week_limit", 10000),
            weeklyAlertPercent = prefs.getInt("gemini_week_alert", 90)
        )
    }

    fun getNormalizedGeminiUsage(): GeminiUsageStats {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val currentDayKey = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        val currentWeekKey = cal.get(Calendar.YEAR) * 100 + cal.get(Calendar.WEEK_OF_YEAR)

        val savedMinStart = prefs.getLong("gemini_usage_min_start", now)
        val isSameMinute = (now - savedMinStart) < 60_000L
        val savedDayKey = prefs.getInt("gemini_usage_day_key", currentDayKey)
        val savedWeekKey = prefs.getInt("gemini_usage_week_key", currentWeekKey)

        return GeminiUsageStats(
            minuteTokens = if (isSameMinute) prefs.getInt("gemini_usage_min_tokens", 0) else 0,
            minuteRequests = if (isSameMinute) prefs.getInt("gemini_usage_min_reqs", 0) else 0,
            minuteWindowStartMillis = if (isSameMinute) savedMinStart else now,
            dailyTokens = if (savedDayKey == currentDayKey) prefs.getInt("gemini_usage_day_tokens", 0) else 0,
            dailyRequests = if (savedDayKey == currentDayKey) prefs.getInt("gemini_usage_day_reqs", 0) else 0,
            dayKey = currentDayKey,
            weeklyTokens = if (savedWeekKey == currentWeekKey) prefs.getInt("gemini_usage_week_tokens", 0) else 0,
            weeklyRequests = if (savedWeekKey == currentWeekKey) prefs.getInt("gemini_usage_week_reqs", 0) else 0,
            weekKey = currentWeekKey
        )
    }

    fun recordGeminiUsage(tokensUsed: Int): GeminiUsageStats {
        val current = getNormalizedGeminiUsage()
        val updated = current.copy(
            minuteTokens = current.minuteTokens + tokensUsed,
            minuteRequests = current.minuteRequests + 1,
            dailyTokens = current.dailyTokens + tokensUsed,
            dailyRequests = current.dailyRequests + 1,
            weeklyTokens = current.weeklyTokens + tokensUsed,
            weeklyRequests = current.weeklyRequests + 1
        )
        prefs.edit()
            .putInt("gemini_usage_min_tokens", updated.minuteTokens)
            .putInt("gemini_usage_min_reqs", updated.minuteRequests)
            .putLong("gemini_usage_min_start", updated.minuteWindowStartMillis)
            .putInt("gemini_usage_day_tokens", updated.dailyTokens)
            .putInt("gemini_usage_day_reqs", updated.dailyRequests)
            .putInt("gemini_usage_day_key", updated.dayKey)
            .putInt("gemini_usage_week_tokens", updated.weeklyTokens)
            .putInt("gemini_usage_week_reqs", updated.weeklyRequests)
            .putInt("gemini_usage_week_key", updated.weekKey)
            .apply()
        return updated
    }

    fun resetGeminiUsage(): GeminiUsageStats {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val dayKey = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        val weekKey = cal.get(Calendar.YEAR) * 100 + cal.get(Calendar.WEEK_OF_YEAR)
        prefs.edit()
            .putInt("gemini_usage_min_tokens", 0)
            .putInt("gemini_usage_min_reqs", 0)
            .putLong("gemini_usage_min_start", now)
            .putInt("gemini_usage_day_tokens", 0)
            .putInt("gemini_usage_day_reqs", 0)
            .putInt("gemini_usage_day_key", dayKey)
            .putInt("gemini_usage_week_tokens", 0)
            .putInt("gemini_usage_week_reqs", 0)
            .putInt("gemini_usage_week_key", weekKey)
            .apply()
        return GeminiUsageStats(minuteWindowStartMillis = now, dayKey = dayKey, weekKey = weekKey)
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

    fun saveAiModels(models: List<AiModelEntry>) {
        val arr = JSONArray()
        models.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("purpose", m.purpose.name)
                    put("pythonCode", m.pythonCode)
                    put("description", m.description)
                    put("defaultSteps", m.defaultSteps)
                    put("defaultCfg", m.defaultCfg.toDouble())
                    put("isCustom", m.isCustom)
                }
            )
        }
        prefs.edit().putString("custom_ai_models_json", arr.toString()).apply()
    }

    fun loadAiModels(): List<AiModelEntry> {
        val raw = prefs.getString("custom_ai_models_json", null)
        if (raw == null) {
            val seeded = buildInitialSeedModels()
            saveAiModels(seeded)
            return seeded
        }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<AiModelEntry>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val purpose = runCatching {
                    AiModelPurpose.valueOf(o.optString("purpose", AiModelPurpose.IMAGE_GENERATE.name))
                }.getOrDefault(AiModelPurpose.IMAGE_GENERATE)
                list.add(
                    AiModelEntry(
                        id = o.getString("id"),
                        name = o.optString("name", "مدل هوش مصنوعی"),
                        purpose = purpose,
                        pythonCode = o.optString("pythonCode", ""),
                        description = o.optString("description", ""),
                        defaultSteps = o.optInt("defaultSteps", 28),
                        defaultCfg = o.optDouble("defaultCfg", 4.0).toFloat(),
                        isCustom = o.optBoolean("isCustom", false)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun buildInitialSeedModels(): List<AiModelEntry> {
        return KaggleServerTemplate.ALL_MODELS.map { spec ->
            val purpose = when (spec.category) {
                GeneratorCategory.TEXT -> AiModelPurpose.TEXT
                GeneratorCategory.IMAGE -> when (spec.pipelineKey) {
                    "omnigen_edit_new", "flux1_kontext_edit" -> AiModelPurpose.IMAGE_EDIT
                    else -> AiModelPurpose.IMAGE_GENERATE
                }
                GeneratorCategory.VIDEO -> when (spec.pipelineKey) {
                    "cogvideox_15_i2v" -> AiModelPurpose.VIDEO_I2V
                    else -> AiModelPurpose.VIDEO_T2V
                }
            }
            val (steps, cfg) = when (spec.pipelineKey) {
                "flux1_dev_lora_patched" -> 28 to 4.0f
                "flux1_dev_full" -> 25 to 3.5f
                "realvis_xl_v5" -> 30 to 4.5f
                "juggernaut_xl_v9" -> 26 to 5.0f
                "epicrealism_xl" -> 25 to 4.5f
                "proteus_v04" -> 35 to 5.0f
                "kolors_new" -> 28 to 5.0f
                "omnigen_edit_new" -> 32 to 2.5f
                "flux1_kontext_edit" -> 28 to 2.5f
                "sdxl_lightning_new" -> 4 to 0.0f
                "playground_v25_new" -> 28 to 3.0f
                else -> 28 to 4.0f
            }
            val initialCode = if (spec.pipelineKey == "flux1_dev_lora_patched") {
                KaggleServerTemplate.buildPythonScript(spec)
            } else {
                ""
            }
            AiModelEntry(
                id = spec.id,
                name = spec.name,
                purpose = purpose,
                pythonCode = initialCode,
                description = spec.bestFor,
                defaultSteps = steps,
                defaultCfg = cfg,
                isCustom = false
            )
        }
    }

    fun saveSelectedModelId(purpose: AiModelPurpose, modelId: String?) {
        prefs.edit().putString("selected_model_id_${purpose.name}", modelId).apply()
    }

    fun loadSelectedModelId(purpose: AiModelPurpose): String? {
        return prefs.getString("selected_model_id_${purpose.name}", null)
    }
}
