package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class ChatApiResult(
    val reply: String,
    val webSearchUsed: Boolean,
    val sources: List<String>
)

data class JobStatusApiResult(
    val jobId: String,
    val status: String,
    val progress: Float,
    val message: String,
    val resultUrl: String?,
    val error: String?
)

data class RemoteLaunchResult(
    val sessionId: String,
    val category: String,
    val modelId: String,
    val modelName: String,
    val slug: String,
    val message: String
)

data class RemotePollResult(
    val isReady: Boolean,
    val sessionId: String = "",
    val modelId: String = "",
    val modelName: String = "",
    val serverUrl: String = "",
    val message: String = ""
)

class KaggleApiClient {

    companion object {
        const val BRIDGE_ENDPOINT = "https://nooreshab.ir/keggle/api/studio_bridge.php"
        const val HOST_SECRET_KEY = "HamedStudio2026_SecretKey"
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val imageMediaType = "image/jpeg".toMediaType()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    // ==================== پل ارتباطی خودکار با هاست و کگل ====================

    suspend fun launchRemoteSession(
        category: String,
        model: AiModelSpec,
        pythonCode: String
    ): Result<RemoteLaunchResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("action", "launch")
                put("key", HOST_SECRET_KEY)
                put("category", category.lowercase())
                put("model_id", model.id)
                put("model_name", model.name)
                put("python_code", pythonCode)
            }

            val request = Request.Builder()
                .url(BRIDGE_ENDPOINT)
                .addHeader("X-Studio-Key", HOST_SECRET_KEY)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(bodyStr) }.getOrNull()
                if (!response.isSuccessful || json?.optString("status") != "launched") {
                    val msg = json?.optString("message").orEmpty().ifBlank { "خطا در استارت کگل (کد ${response.code})" }
                    throw IOException(msg)
                }
                RemoteLaunchResult(
                    sessionId = json.optString("session_id"),
                    category = json.optString("category", category),
                    modelId = json.optString("model_id", model.id),
                    modelName = json.optString("model_name", model.name),
                    slug = json.optString("slug"),
                    message = json.optString("message", "نوت‌بوک در صف اجرا قرار گرفت.")
                )
            }
        }.mapFailureToPersian()
    }

    suspend fun pollRemoteSession(
        sessionId: String,
        modelId: String
    ): Result<RemotePollResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("action", "poll")
                put("key", HOST_SECRET_KEY)
                put("session_id", sessionId)
                put("model_id", modelId)
            }

            val request = Request.Builder()
                .url(BRIDGE_ENDPOINT)
                .addHeader("X-Studio-Key", HOST_SECRET_KEY)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("خطا در بررسی وضعیت سرور (${response.code})")
                }
                val json = JSONObject(bodyStr)
                val status = json.optString("status")
                if (status == "ready") {
                    RemotePollResult(
                        isReady = true,
                        sessionId = json.optString("session_id"),
                        modelId = json.optString("model_id"),
                        modelName = json.optString("model_name"),
                        serverUrl = json.optString("server_url"),
                        message = "سرور آماده شد!"
                    )
                } else {
                    RemotePollResult(
                        isReady = false,
                        message = json.optString("message", "در انتظار آماده شدن GPU...")
                    )
                }
            }
        }.mapFailureToPersian()
    }

    suspend fun stopRemoteSession(
        category: String,
        sessionId: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("action", "stop")
                put("key", HOST_SECRET_KEY)
                put("category", category.lowercase())
                if (sessionId.isNotBlank()) put("session_id", sessionId)
            }

            val request = Request.Builder()
                .url(BRIDGE_ENDPOINT)
                .addHeader("X-Studio-Key", HOST_SECRET_KEY)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(bodyStr) }.getOrNull()
                if (!response.isSuccessful) {
                    throw IOException(json?.optString("message").orEmpty().ifBlank { "خطا در توقف سرور" })
                }
                json?.optString("message", "سرور با موفقیت متوقف شد.") ?: "سرور متوقف شد."
            }
        }.mapFailureToPersian()
    }

    // ==================== متدهای استاندارد سرور FastAPI ====================

    fun normalizeBaseUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim().trimEnd('/')
        if (trimmed.isBlank()) return null
        val lower = trimmed.lowercase()
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) {
            return null
        }
        return trimmed
    }

    private fun resolveUrl(baseUrl: String, pathOrUrl: String?): String? {
        if (pathOrUrl.isNullOrBlank()) return null
        val trimmed = pathOrUrl.trim()
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else if (trimmed.startsWith("/")) {
            "$baseUrl$trimmed"
        } else {
            "$baseUrl/$trimmed"
        }
    }

    suspend fun checkHealth(baseUrl: String): Result<HealthInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$baseUrl/health")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("کد خطای سرور: ${response.code}")
                }
                if (bodyStr.isBlank()) {
                    return@use HealthInfo(ok = true)
                }
                val json = runCatching { JSONObject(bodyStr) }.getOrNull()
                if (json == null) {
                    HealthInfo(ok = true)
                } else {
                    HealthInfo(
                        ok = true,
                        gpuName = json.optString("gpu", "GPU T4 x2").ifBlank { "GPU T4 x2" },
                        vramText = json.optString("vram", "30GB VRAM").ifBlank { "30GB VRAM" },
                        ramText = json.optString("ram", "30GB RAM").ifBlank { "30GB RAM" },
                        message = json.optString("status", "ok")
                    )
                }
            }
        }.mapFailureToPersian()
    }

    suspend fun sendChat(
        baseUrl: String,
        message: String,
        webSearch: Boolean,
        history: List<ChatMessage>
    ): Result<ChatApiResult> = withContext(Dispatchers.IO) {
        runCatching {
            val historyArray = JSONArray()
            history.takeLast(10).forEach { msg ->
                historyArray.put(
                    JSONObject().apply {
                        put("role", if (msg.isUser) "user" else "assistant")
                        put("content", msg.text)
                    }
                )
            }
            val payload = JSONObject().apply {
                put("message", message)
                put("prompt", message)
                put("web_search", webSearch)
                put("history", historyArray)
            }

            val request = Request.Builder()
                .url("$baseUrl/chat")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(extractServerError(bodyStr, response.code))
                }
                val json = JSONObject(bodyStr)
                val reply = listOf("reply", "response", "answer", "content", "text", "message")
                    .firstNotNullOfOrNull { key ->
                        json.optString(key, "").takeIf { it.isNotBlank() }
                    }
                    ?: throw IOException("پاسخ معتبری از مدل دریافت نشد.")

                val sourcesList = mutableListOf<String>()
                val sourcesJson = json.optJSONArray("sources")
                if (sourcesJson != null) {
                    for (i in 0 until sourcesJson.length()) {
                        val item = sourcesJson.opt(i)
                        when (item) {
                            is String -> if (item.isNotBlank()) sourcesList.add(item)
                            is JSONObject -> {
                                val url = item.optString("url", item.optString("href", item.optString("title", "")))
                                if (url.isNotBlank()) sourcesList.add(url)
                            }
                        }
                    }
                }
                val usedWeb = json.optBoolean("web_search_used", webSearch)
                ChatApiResult(
                    reply = reply,
                    webSearchUsed = usedWeb,
                    sources = sourcesList
                )
            }
        }.mapFailureToPersian()
    }

    suspend fun translatePrompt(
        baseUrl: String,
        persianText: String,
        target: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("prompt", persianText)
                put("text", persianText)
                put("persian_prompt", persianText)
                put("target", target)
            }
            val request = Request.Builder()
                .url("$baseUrl/translate-prompt")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(extractServerError(bodyStr, response.code))
                }
                val json = JSONObject(bodyStr)
                val translated = listOf("prompt", "english_prompt", "translated_prompt", "translated", "result", "text")
                    .firstNotNullOfOrNull { key ->
                        json.optString(key, "").takeIf { it.isNotBlank() }
                    }
                    ?: throw IOException("پرامپت انگلیسی در پاسخ سرور یافت نشد.")
                translated.trim()
            }
        }.mapFailureToPersian()
    }

    suspend fun startJob(
        baseUrl: String,
        mode: String,
        prompt: String,
        maxDim: Int = 1024,
        steps: Int = 20,
        cfg: Float = 3.5f,
        duration: Int = 5,
        aspectRatio: String = "9:16",
        imageBytes: ByteArray? = null,
        imageFileName: String = "input.jpg"
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val formBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("mode", mode)
                .addFormDataPart("prompt", prompt)
                .addFormDataPart("max_dim", maxDim.toString())
                .addFormDataPart("steps", steps.toString())
                .addFormDataPart("cfg", cfg.toString())
                .addFormDataPart("duration", duration.toString())
                .addFormDataPart("aspect_ratio", aspectRatio)

            if (imageBytes != null && imageBytes.isNotEmpty()) {
                formBuilder.addFormDataPart(
                    "image",
                    imageFileName,
                    imageBytes.toRequestBody(imageMediaType)
                )
            }

            val request = Request.Builder()
                .url("$baseUrl/start")
                .post(formBuilder.build())
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(extractServerError(bodyStr, response.code))
                }
                val json = JSONObject(bodyStr)
                val jobId = json.optString("job_id", json.optString("id", ""))
                if (jobId.isBlank()) {
                    throw IOException("شناسه پردازش (job_id) از سرور دریافت نشد.")
                }
                jobId
            }
        }.mapFailureToPersian()
    }

    suspend fun getJobStatus(
        baseUrl: String,
        jobId: String,
        isVideoMode: Boolean
    ): Result<JobStatusApiResult> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$baseUrl/status/$jobId")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(extractServerError(bodyStr, response.code))
                }
                val json = JSONObject(bodyStr)
                val rawStatus = json.optString("status", json.optString("state", "running")).lowercase()
                val rawProgress = json.optDouble("progress", -1.0)
                val normalizedProgress = when {
                    rawProgress < 0.0 -> if (rawStatus in setOf("done", "completed", "finished", "success")) 1f else 0.15f
                    rawProgress <= 1.0 -> rawProgress.toFloat().coerceIn(0f, 1f)
                    else -> (rawProgress / 100.0).toFloat().coerceIn(0f, 1f)
                }

                val message = json.optString("message", json.optString("stage", ""))
                val explicitUrl = listOf("result_url", "output_url", "video_url", "image_url", "url")
                    .firstNotNullOfOrNull { key ->
                        json.optString(key, "").takeIf { it.isNotBlank() }
                    }

                val resolvedResultUrl = if (explicitUrl != null) {
                    resolveUrl(baseUrl, explicitUrl)
                } else {
                    if (isVideoMode) "$baseUrl/video/$jobId" else "$baseUrl/image/$jobId"
                }

                val errorMsg = json.optString("error", json.optString("detail", "")).takeIf { it.isNotBlank() }

                JobStatusApiResult(
                    jobId = jobId,
                    status = rawStatus,
                    progress = normalizedProgress,
                    message = message,
                    resultUrl = resolvedResultUrl,
                    error = errorMsg
                )
            }
        }.mapFailureToPersian()
    }

    suspend fun getOutputs(baseUrl: String): Result<List<ServerOutputItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$baseUrl/outputs")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(extractServerError(bodyStr, response.code))
                }
                val trimmed = bodyStr.trim()
                val array: JSONArray = when {
                    trimmed.startsWith("[") -> JSONArray(trimmed)
                    trimmed.startsWith("{") -> {
                        val obj = JSONObject(trimmed)
                        obj.optJSONArray("outputs")
                            ?: obj.optJSONArray("files")
                            ?: obj.optJSONArray("items")
                            ?: JSONArray()
                    }
                    else -> JSONArray()
                }

                val items = mutableListOf<ServerOutputItem>()
                for (i in 0 until array.length()) {
                    val element = array.opt(i)
                    if (element is String) {
                        val fileName = element.substringAfterLast('/')
                        val lower = fileName.lowercase()
                        val isVid = lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mov")
                        val fullUrl = resolveUrl(baseUrl, element) ?: continue
                        items.add(
                            ServerOutputItem(
                                id = "${i}_$fileName",
                                fileName = fileName,
                                url = fullUrl,
                                isVideo = isVid
                            )
                        )
                    } else if (element is JSONObject) {
                        val fileName = element.optString(
                            "filename",
                            element.optString("name", element.optString("file", "output_$i"))
                        )
                        val typeField = element.optString("type", element.optString("media_type", "")).lowercase()
                        val lowerName = fileName.lowercase()
                        val isVid = typeField.contains("video") ||
                            lowerName.endsWith(".mp4") ||
                            lowerName.endsWith(".webm") ||
                            lowerName.endsWith(".mov")

                        val rawPath = element.optString("url", element.optString("path", ""))
                        val idField = element.optString("id", element.optString("job_id", fileName.substringBeforeLast('.')))
                        val fullUrl = resolveUrl(baseUrl, rawPath)
                            ?: if (isVid) "$baseUrl/video/$idField" else "$baseUrl/image/$idField"

                        val sizeKb = element.optDouble("size_kb", -1.0)
                        val sizeBytes = element.optLong("size", -1L)
                        val sizeLabel = when {
                            sizeKb >= 1024.0 -> String.format("%.1f MB", sizeKb / 1024.0)
                            sizeKb > 0.0 -> String.format("%.0f KB", sizeKb)
                            sizeBytes >= 1024 * 1024 -> String.format("%.1f MB", sizeBytes / (1024.0 * 1024.0))
                            sizeBytes > 0L -> "${sizeBytes / 1024} KB"
                            else -> ""
                        }

                        items.add(
                            ServerOutputItem(
                                id = idField.ifBlank { "${i}_$fileName" },
                                fileName = fileName,
                                url = fullUrl,
                                isVideo = isVid,
                                sizeLabel = sizeLabel
                            )
                        )
                    }
                }
                items
            }
        }.mapFailureToPersian()
    }

    suspend fun downloadBytes(url: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("دانلود فایل ناموفق بود (کد ${response.code})")
                }
                response.body?.bytes() ?: throw IOException("فایل دریافتی خالی است.")
            }
        }.mapFailureToPersian()
    }

    private fun extractServerError(body: String, code: Int): String {
        val detail = runCatching {
            val json = JSONObject(body)
            json.optString("detail", json.optString("error", json.optString("message", "")))
        }.getOrNull().orEmpty()
        return if (detail.isNotBlank()) {
            "خطای سرور ($code): $detail"
        } else {
            "پاسخ ناموفق از سرور (کد $code)"
        }
    }

    private fun <T> Result<T>.mapFailureToPersian(): Result<T> {
        val ex = exceptionOrNull() ?: return this
        val friendlyMessage = when (ex) {
            is UnknownHostException -> "آدرس سرور پیدا نشد. اینترنت دستگاه و آدرس تانل Cloudflare را بررسی کنید."
            is SocketTimeoutException -> "زمان انتظار پاسخ سرور به پایان رسید. احتمالاً مدل در حال بارگذاری روی GPU است."
            is IOException -> ex.message ?: "خطا در برقراری ارتباط با سرور Kaggle."
            else -> ex.message ?: "خطای غیرمنتظره رخ داد."
        }
        return Result.failure(IOException(friendlyMessage, ex))
    }
}
