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
    val sources: List<String> = emptyList()
)

class GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /** دریافت خودکار لیست مدل‌های فعال از سرور گوگل برای حل مشکل تغییر نام دوره‌ای مدل‌ها */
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

    /** تست اتصال و اعتبار کلید و نام مدل با یک درخواست سبک */
    suspend fun testConnection(apiKey: String, modelName: String): Result<Int> = withContext(Dispatchers.IO) {
        sendChat(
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

    /** ارسال مستقیم پیام به Gemini API همراه با تاریخچه، حافظه و جستجوی زنده گوگل */
    suspend fun sendChat(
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
                    val errMsg = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull() ?: "HTTP ${resp.code}"
                    throw IllegalStateException("خطای Gemini API: $errMsg")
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

                // استخراج لینک‌های جستجوی وب گوگل در صورت وجود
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
