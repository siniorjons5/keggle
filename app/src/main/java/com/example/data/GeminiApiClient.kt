package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GeminiChatResponse(
    val reply: String,
    val totalTokensUsed: Int,
    val webSearchUsed: Boolean,
    val sources: List<String> = emptyList(),
    val usedKeyIndex: Int = 0
)

class GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /** دریافت خودکار لیست مدل‌های فعال از سرور گوگل */
    suspend fun fetchAvailableModels(apiKey: String): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = apiKey.trim()
            if (cleanKey.isBlank()) throw IllegalArgumentException("کلید API گوگل وارد نشده است.")
            val req = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models?key=$cleanKey")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull() ?: "HTTP ${resp.code}"
                    throw IllegalStateException("خطای گوگل: $errMsg")
                }
                val modelsArr = JSONObject(body).optJSONArray("models") ?: JSONArray()
                buildList {
                    for (i in 0 until modelsArr.length()) {
                        val mObj = modelsArr.getJSONObject(i)
                        val methods = mObj.optJSONArray("supportedGenerationMethods") ?: JSONArray()
                        var supportsChat = false
                        for (j in 0 until methods.length()) {
                            if (methods.optString(j) == "generateContent") {
                                supportsChat = true
                                break
                            }
                        }
                        if (supportsChat) {
                            val rawName = mObj.optString("name", "").removePrefix("models/")
                            if (rawName.contains("gemini", ignoreCase = true)) {
                                add(rawName)
                            }
                        }
                    }
                }.sortedDescending()
            }
        }
    }

    /** تست اتصال و اعتبار یک کلید مشخص */
    suspend fun testConnection(apiKey: String, modelName: String): Result<Int> = withContext(Dispatchers.IO) {
        sendSingleKeyChat(
            apiKey = apiKey,
            modelName = modelName,
            message = "Reply with OK only.",
            history = emptyList(),
            systemPrompt = "",
            webSearch = false,
            temperature = 0.1f,
            topP = 0.9f,
            maxTokens = 16
        ).map { it.totalTokensUsed }
    }

    /**
     * ارسال پیام با چرخش خودکار روی لیست کلیدها (Multi-Key Rotation):
     * شروع از startIndex؛ اگر کلیدی سهمیه‌اش تمام شده یا نامعتبر باشد، سراغ کلید بعدی می‌رود.
     */
    suspend fun sendChatWithFallback(
        apiKeys: List<String>,
        startIndex: Int,
        modelName: String,
        message: String,
        history: List<ChatMessage>,
        systemPrompt: String,
        webSearch: Boolean,
        temperature: Float,
        topP: Float,
        maxTokens: Int
    ): Result<GeminiChatResponse> = withContext(Dispatchers.IO) {
        val validKeys = apiKeys.map { it.trim() }.filter { it.isNotBlank() }
        if (validKeys.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("هیچ کلید API گوگلی ثبت نشده است."))
        }

        val total = validKeys.size
        val safeStart = startIndex.coerceIn(0, total - 1)
        var lastError: Throwable? = null

        for (offset in 0 until total) {
            val currentIndex = (safeStart + offset) % total
            val currentKey = validKeys[currentIndex]

            val attempt = sendSingleKeyChat(
                apiKey = currentKey,
                modelName = modelName,
                message = message,
                history = history,
                systemPrompt = systemPrompt,
                webSearch = webSearch,
                temperature = temperature,
                topP = topP,
                maxTokens = maxTokens
            )

            if (attempt.isSuccess) {
                return@withContext attempt.map { it.copy(usedKeyIndex = currentIndex) }
            }

            val err = attempt.exceptionOrNull()
            lastError = err
            val msg = err?.message.orEmpty()

            // بررسی اینکه آیا خطا مربوط به اتمام سهمیه، محدودیت نرخ یا نامعتبر بودن کلید است تا سراغ کلید بعدی برویم
            val isSwitchableKeyError = msg.contains("429") ||
                msg.contains("quota", ignoreCase = true) ||
                msg.contains("rate", ignoreCase = true) ||
                msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true) ||
                msg.contains("API_KEY_INVALID", ignoreCase = true) ||
                msg.contains("API key not valid", ignoreCase = true) ||
                msg.contains("403") ||
                msg.contains("401")

            if (!isSwitchableKeyError) {
                return@withContext Result.failure(err ?: IllegalStateException("خطای نامشخص در Gemini API"))
            }
        }

        Result.failure(
            IllegalStateException(
                "تمام کلیدهای API ثبت‌شده ($total کلید) با خطای سهمیه یا عدم دسترسی مواجه شدند.\nآخرین خطا: ${lastError?.message}"
            )
        )
    }

    /** ارسال درخواست با یک کلید مشخص (همراه با Fallback خودکار در صورت عدم پشتیبانی از Google Search Grounding) */
    private suspend fun sendSingleKeyChat(
        apiKey: String,
        modelName: String,
        message: String,
        history: List<ChatMessage>,
        systemPrompt: String,
        webSearch: Boolean,
        temperature: Float,
        topP: Float,
        maxTokens: Int
    ): Result<GeminiChatResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = apiKey.trim()
            val cleanModel = modelName.trim().removePrefix("models/")
            if (cleanKey.isBlank()) throw IllegalArgumentException("کلید API گوگل تنظیم نشده است.")
            if (cleanModel.isBlank()) throw IllegalArgumentException("نام مدل گوگل مشخص نشده است.")

            val contentsArr = JSONArray()
            history.forEach { msg ->
                contentsArr.put(
                    JSONObject().apply {
                        put("role", if (msg.isUser) "user" else "model")
                        put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                    }
                )
            }
            contentsArr.put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", message)))
                }
            )

            val payload = JSONObject().apply {
                put("contents", contentsArr)
                if (systemPrompt.isNotBlank()) {
                    put(
                        "systemInstruction",
                        JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                    )
                }
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", temperature.toDouble())
                        put("topP", topP.toDouble())
                        put("maxOutputTokens", maxTokens)
                    }
                )
                if (webSearch) {
                    put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
                }
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=$cleanKey"
            val req = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    // اگر فقط ابزار جستجوی وب روی این پلن رایگان سهمیه ندارد، چت را بدون ابزار امتحان کن
                    if (webSearch && (body.contains("grounding", ignoreCase = true) || body.contains("search", ignoreCase = true))) {
                        return@withContext sendSingleKeyChat(
                            apiKey = apiKey,
                            modelName = modelName,
                            message = message,
                            history = history,
                            systemPrompt = systemPrompt,
                            webSearch = false,
                            temperature = temperature,
                            topP = topP,
                            maxTokens = maxTokens
                        )
                    }

                    val errMsg = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull() ?: "HTTP ${resp.code}"
                    throw IllegalStateException("خطای Gemini API (${resp.code}): $errMsg")
                }

                val json = JSONObject(body)
                val candidates = json.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val parts = firstCandidate?.optJSONObject("content")?.optJSONArray("parts")
                val replyText = buildString {
                    if (parts != null) {
                        for (i in 0 until parts.length()) {
                            append(parts.optJSONObject(i)?.optString("text", "").orEmpty())
                        }
                    }
                }.trim()

                val groundingChunks = firstCandidate
                    ?.optJSONObject("groundingMetadata")
                    ?.optJSONArray("groundingChunks")
                val sources = buildList {
                    if (groundingChunks != null) {
                        for (i in 0 until groundingChunks.length()) {
                            val uri = groundingChunks.optJSONObject(i)?.optJSONObject("web")?.optString("uri")
                            if (!uri.isNullOrBlank()) add(uri)
                        }
                    }
                }.distinct()

                val totalTokens = json.optJSONObject("usageMetadata")?.optInt("totalTokenCount", 0) ?: 0

                GeminiChatResponse(
                    reply = replyText.ifBlank { "پاسخی از مدل دریافت نشد." },
                    totalTokensUsed = totalTokens,
                    webSearchUsed = webSearch && sources.isNotEmpty(),
                    sources = sources
                )
            }
        }
    }
}
