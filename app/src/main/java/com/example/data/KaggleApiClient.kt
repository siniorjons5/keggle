package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.ProtocolException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class ChatReplyResult(
    val reply: String,
    val webSearchUsed: Boolean = false,
    val sources: List<String> = emptyList()
)

data class JobStatusResult(
    val status: String,
    val progress: Float = 0f,
    val message: String = "",
    val resultUrl: String? = null,
    val error: String? = null
)

class KaggleApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private fun isTransientSocketClose(err: Throwable): Boolean {
        val msg = err.message?.lowercase().orEmpty()
        return err is EOFException ||
            err is ProtocolException ||
            (err is IOException && (
                msg.contains("connection closed") ||
                    msg.contains("unexpected end of stream") ||
                    msg.contains("connection reset") ||
                    msg.contains("stream was reset")
                ))
    }

    private fun mapNetworkError(err: Throwable): Throwable {
        val msg = err.message?.lowercase().orEmpty()
        val friendly = when {
            isTransientSocketClose(err) || err is SocketException ->
                "اتصال به سرور Kaggle بسته شد. احتمالاً کرنل به دلیل پر شدن حافظه (RAM/VRAM) یا قطع تونل Cloudflare متوقف شده است؛ تب Kaggle را بررسی کرده و لینک جدید را وارد کنید."
            err is SocketTimeoutException ->
                "مهلت پاسخ‌دهی سرور به پایان رسید. اتصال اینترنت یا وضعیت کرنل Kaggle را بررسی کنید."
            err is UnknownHostException ->
                "آدرس تونل Cloudflare پیدا نشد یا منقضی شده است؛ لینک جدید را از Kaggle کپی کنید."
            err is ConnectException ->
                "امکان برقراری ارتباط با سرور نیست. مطمئن شوید سلول سرور در Kaggle در حال اجراست."
            msg.contains("connection closed") ->
                "اتصال به سرور Kaggle بسته شد. وضعیت کرنل را در Kaggle بررسی کرده و دوباره متصل شوید."
            else -> return err
        }
        return IOException(friendly, err)
    }

    private inline fun <T> executeGetWithRetry(req: Request, parser: (okhttp3.Response) -> T): T {
        var lastErr: IOException? = null
        for (attempt in 0..1) {
            try {
                client.newCall(req).execute().use { resp ->
                    return parser(resp)
                }
            } catch (e: IOException) {
                lastErr = e
                if (attempt == 0 && isTransientSocketClose(e)) {
                    continue
                }
                throw mapNetworkError(e)
            }
        }
        throw mapNetworkError(lastErr ?: IOException("connection closed"))
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun normalizeBaseUrl(raw: String): String? {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isBlank()) return null
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return if (withScheme.contains(".")) withScheme else null
    }

    suspend fun checkHealth(baseUrl: String): Result<HealthInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/health")
                .get()
                .build()
            executeGetWithRetry(req) { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
                val body = resp.body?.string().orEmpty()
                val json = JSONObject(body)
                HealthInfo(
                    ok = json.optString("status") == "ok",
                    gpuName = json.optString("gpu", "Kaggle Server"),
                    vramText = json.optString("vram", "30GB VRAM"),
                    ramText = json.optString("ram", "30GB RAM")
                )
            }
        }.recoverCatching { throw mapNetworkError(it) }
    }

    suspend fun sendChat(
        baseUrl: String,
        message: String,
        webSearch: Boolean,
        history: List<ChatMessage>,
        systemPrompt: String = "",
        temperature: Float = 0.7f,
        topP: Float = 0.9f,
        maxTokens: Int = 750,
        disableThinking: Boolean = false
    ): Result<ChatReplyResult> = withContext(Dispatchers.IO) {
        runCatching {
            val historyArr = JSONArray()
            history.forEach { msg ->
                historyArr.put(
                    JSONObject().apply {
                        put("isUser", msg.isUser)
                        put("text", msg.text)
                    }
                )
            }

            val payload = JSONObject().apply {
                put("message", message)
                put("web_search", webSearch)
                put("history", historyArr)
                put("system_prompt", systemPrompt)
                put("temperature", temperature.toDouble())
                put("top_p", topP.toDouble())
                put("max_tokens", maxTokens)
                put("disable_thinking", disableThinking)
            }

            val req = Request.Builder()
                .url("$baseUrl/chat")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("خطای سرور (${resp.code}):$body")
                }
                val json = JSONObject(body)
                val sourcesArr = json.optJSONArray("sources")
                val sources = buildList {
                    if (sourcesArr != null) {
                        for (i in 0 until sourcesArr.length()) {
                            val s = sourcesArr.optString(i)
                            if (s.isNotBlank()) add(s)
                        }
                    }
                }
                ChatReplyResult(
                    reply = json.optString("reply", ""),
                    webSearchUsed = json.optBoolean("web_search_used", false),
                    sources = sources
                )
            }
        }.recoverCatching { throw mapNetworkError(it) }
    }

    suspend fun extractAndOrganizeMemory(
        baseUrl: String,
        rawText: String
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("text", rawText)
            }
            val req = Request.Builder()
                .url("$baseUrl/extract-memory")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("خطای تحلیل حافظه (${resp.code}):$body")
                }
                val json = JSONObject(body)
                val category = json.optString("category", "rules").trim().lowercase()
                val editedFact = json.optString("edited_fact", rawText.trim()).trim()
                Pair(category, editedFact)
            }
        }.recoverCatching { throw mapNetworkError(it) }
    }

    suspend fun translatePrompt(
        baseUrl: String,
        prompt: String,
        target: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("prompt", prompt)
                put("target", target)
            }
            val req = Request.Builder()
                .url("$baseUrl/translate-prompt")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("خطای ترجمه (${resp.code})")
                }
                JSONObject(body).optString("prompt", prompt)
            }
        }.recoverCatching { throw mapNetworkError(it) }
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
            val builder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("mode", mode)
                .addFormDataPart("prompt", prompt)
                .addFormDataPart("max_dim", maxDim.toString())
                .addFormDataPart("steps", steps.toString())
                .addFormDataPart("cfg", cfg.toString())
                .addFormDataPart("duration", duration.toString())
                .addFormDataPart("aspect_ratio", aspectRatio)

            if (imageBytes != null) {
                builder.addFormDataPart(
                    "image",
                    imageFileName,
                    imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
                )
            }

            val req = Request.Builder()
                .url("$baseUrl/start")
                .post(builder.build())
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    if (resp.code == 404) {
                        throw IllegalStateException(
                            "مسیر /start روی این سرور پیدا نشد (404). احتمالاً لینک یک سرور متنی را در تب تصویر وارد کرده‌اید یا کد پایتون روی سرور شامل روت /start نیست."
                        )
                    }
                    throw IllegalStateException("خطای شروع پردازش (${resp.code}):$body")
                }
                JSONObject(body).getString("job_id")
            }
        }.recoverCatching { throw mapNetworkError(it) }
    }

    suspend fun getJobStatus(
        baseUrl: String,
        jobId: String,
        isVideoMode: Boolean
    ): Result<JobStatusResult> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/status/$jobId")
                .get()
                .build()

            executeGetWithRetry(req) { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
                val json = JSONObject(body)
                val rawResultUrl = json.optString("result_url", "")
                val resolvedUrl = when {
                    rawResultUrl.startsWith("http") -> rawResultUrl
                    rawResultUrl.isNotBlank() -> "$baseUrl$rawResultUrl"
                    else -> if (isVideoMode) "$baseUrl/video/$jobId" else "$baseUrl/image/$jobId"
                }
                JobStatusResult(
                    status = json.optString("status", "running"),
                    progress = (json.optDouble("progress", 0.0) / 100.0).toFloat().coerceIn(0f, 1f),
                    message = json.optString("message", ""),
                    resultUrl = resolvedUrl,
                    error = json.optString("error").takeIf { it.isNotBlank() }
                )
            }
        }.recoverCatching { throw mapNetworkError(it) }
    }

    suspend fun getOutputs(baseUrl: String): Result<List<ServerOutputItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/outputs")
                .get()
                .build()

            executeGetWithRetry(req) { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
                val arr = JSONObject(body).optJSONArray("outputs") ?: JSONArray()
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val relUrl = o.optString("url", "")
                        val fullUrl = if (relUrl.startsWith("http")) relUrl else "$baseUrl$relUrl"
                        add(
                            ServerOutputItem(
                                id = o.optString("id", i.toString()),
                                fileName = o.optString("filename", "output_$i"),
                                url = fullUrl,
                                isVideo = o.optString("type") == "video",
                                sizeLabel = "${o.optDouble("size_kb", 0.0)} KB"
                            )
                        )
                    }
                }
            }
        }.recoverCatching { throw mapNetworkError(it) }
    }

    suspend fun downloadBytes(url: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url).get().build()
            executeGetWithRetry(req) { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("دانلود ناموفق (${resp.code})")
                }
                resp.body?.bytes() ?: throw IllegalStateException("فایل خالی است")
            }
        }.recoverCatching { throw mapNetworkError(it) }
    }
}
