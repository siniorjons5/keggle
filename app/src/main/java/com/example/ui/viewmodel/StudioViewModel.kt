package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ActiveJobState
import com.example.data.AiModelSpec
import com.example.data.ChatMessage
import com.example.data.ConnectionStatus
import com.example.data.GeneratorCategory
import com.example.data.HealthInfo
import com.example.data.ImageSubTab
import com.example.data.JobPhase
import com.example.data.KaggleApiClient
import com.example.data.KaggleServerTemplate
import com.example.data.MediaUtils
import com.example.data.ServerOutputItem
import com.example.data.StudioPreferences
import com.example.data.StudioTab
import com.example.data.StudioUiState
import com.example.data.VideoSubTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = StudioPreferences(application)
    private val apiClient = KaggleApiClient()

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var imagePollJob: Job? = null
    private var videoPollJob: Job? = null

    // مدیریت نشست‌های فعال ریموت برای هر دسته (TEXT, IMAGE, VIDEO)
    private val remoteSessionJobs = mutableMapOf<GeneratorCategory, Job>()
    private val activeRemoteSessionIds = mutableMapOf<GeneratorCategory, String>()

    init {
        viewModelScope.launch {
            val saved = preferences.serverUrlsFlow.first()
            val savedWebSearch = preferences.webSearchFlow.first()
            _uiState.update {
                it.copy(
                    textServerUrlInput = saved.textUrl,
                    imageServerUrlInput = saved.imageUrl,
                    videoServerUrlInput = saved.videoUrl,
                    textConnectedUrl = saved.textUrl,
                    imageConnectedUrl = saved.imageUrl,
                    videoConnectedUrl = saved.videoUrl,
                    webSearchEnabled = savedWebSearch
                )
            }
            if (saved.textUrl.isNotBlank() || saved.imageUrl.isNotBlank() || saved.videoUrl.isNotBlank()) {
                testAndConnect(silent = true)
            }
        }
    }

    private fun appString(resId: Int): String = getApplication<Application>().getString(resId)

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    // ==================== کنترل از راه دور سرورهای Kaggle (Zero-Touch) ====================

    fun launchRemoteModel(model: AiModelSpec, driveFolderId: String = "") {
        val category = model.category
        remoteSessionJobs[category]?.cancel()

        remoteSessionJobs[category] = viewModelScope.launch {
            // ۱. تنظیم وضعیت دسته روی در حال بررسی و پاک کردن آدرس قبلی برای جلوگیری از تداخل
            updateCategoryConnectionState(
                category = category,
                status = ConnectionStatus.CHECKING,
                url = "",
                message = "در حال ارسال دستور استارت ${model.name} به کگل..."
            )

            val pythonScript = KaggleServerTemplate.buildPythonScript(
                selectedModel = model,
                driveFolderId = driveFolderId
            )

            val launchResult = apiClient.launchRemoteSession(
                category = category.name.lowercase(),
                model = model,
                pythonCode = pythonScript
            )

            launchResult.onFailure { err ->
                val failMsg = err.message ?: "خطا در ارسال دستور به کگل"
                updateCategoryConnectionState(
                    category = category,
                    status = ConnectionStatus.DISCONNECTED,
                    url = "",
                    message = failMsg
                )
                emitMessage(failMsg)
                return@launch
            }

            val launched = launchResult.getOrThrow()
            activeRemoteSessionIds[category] = launched.sessionId
            val startMsg = "نوت‌بوک ${launched.slug} استارت شد؛ در انتظار آماده شدن GPU..."
            _uiState.update { it.copy(connectionMessage = startMsg) }
            emitMessage(startMsg)

            // ۲. بررسی دوره‌ای دیتابیس هاست (هر ۴ ثانیه) تا زمان آماده شدن تونل Cloudflare
            var attempts = 0
            val maxAttempts = 180 // حداکثر ۱۲ دقیقه انتظار برای صف و لود مدل

            while (isActive && attempts < maxAttempts) {
                delay(4000L)
                attempts++

                val pollRes = apiClient.pollRemoteSession(
                    sessionId = launched.sessionId,
                    modelId = model.id
                )

                pollRes.onSuccess { poll ->
                    if (poll.isReady && poll.serverUrl.isNotBlank()) {
                        val normalized = apiClient.normalizeBaseUrl(poll.serverUrl) ?: poll.serverUrl
                        updateCategoryConnectionState(
                            category = category,
                            status = ConnectionStatus.CONNECTED,
                            url = normalized,
                            message = "✅ سرور ${model.name} آنلاین شد!"
                        )
                        saveCurrentUrlsToPreferences()
                        emitMessage("✅ سرور ${model.name} آماده و متصل شد!")
                        return@launch
                    } else {
                        _uiState.update {
                            it.copy(connectionMessage = "${poll.message} (${attempts * 4} ثانیه)")
                        }
                    }
                }
            }

            if (isActive) {
                val timeoutMsg = "زمان انتظار برای آماده شدن ${model.name} به پایان رسید."
                updateCategoryConnectionState(
                    category = category,
                    status = ConnectionStatus.DISCONNECTED,
                    url = "",
                    message = timeoutMsg
                )
                emitMessage(timeoutMsg)
            }
        }
    }

    fun stopRemoteCategory(category: GeneratorCategory) {
        remoteSessionJobs[category]?.cancel()
        val sessionId = activeRemoteSessionIds.remove(category).orEmpty()

        viewModelScope.launch {
            _uiState.update {
                it.copy(connectionMessage = "در حال ارسال فرمان توقف سرور ${category.title}...")
            }

            val stopRes = apiClient.stopRemoteSession(
                category = category.name.lowercase(),
                sessionId = sessionId
            )

            updateCategoryConnectionState(
                category = category,
                status = ConnectionStatus.DISCONNECTED,
                url = "",
                message = stopRes.getOrElse { it.message ?: "سرور متوقف شد." }
            )
            saveCurrentUrlsToPreferences()
            emitMessage(stopRes.getOrElse { "سرور متوقف شد." })
        }
    }

    private fun updateCategoryConnectionState(
        category: GeneratorCategory,
        status: ConnectionStatus,
        url: String,
        message: String?
    ) {
        _uiState.update { s ->
            val updated = when (category) {
                GeneratorCategory.TEXT -> s.copy(
                    textServerUrlInput = url,
                    textConnectedUrl = url,
                    textConnectionStatus = status,
                    connectionMessage = message
                )
                GeneratorCategory.IMAGE -> s.copy(
                    imageServerUrlInput = url,
                    imageConnectedUrl = url,
                    imageConnectionStatus = status,
                    connectionMessage = message
                )
                GeneratorCategory.VIDEO -> s.copy(
                    videoServerUrlInput = url,
                    videoConnectedUrl = url,
                    videoConnectionStatus = status,
                    connectionMessage = message
                )
            }

            val anyConnected = listOf(
                updated.textConnectionStatus,
                updated.imageConnectionStatus,
                updated.videoConnectionStatus
            ).any { it == ConnectionStatus.CONNECTED }

            val anyChecking = listOf(
                updated.textConnectionStatus,
                updated.imageConnectionStatus,
                updated.videoConnectionStatus
            ).any { it == ConnectionStatus.CHECKING }

            val overallStatus = when {
                anyConnected -> ConnectionStatus.CONNECTED
                anyChecking -> ConnectionStatus.CHECKING
                else -> ConnectionStatus.DISCONNECTED
            }

            updated.copy(connectionStatus = overallStatus)
        }
    }

    private suspend fun saveCurrentUrlsToPreferences() {
        val s = _uiState.value
        preferences.saveAllServerUrls(
            textUrl = s.textConnectedUrl,
            imageUrl = s.imageConnectedUrl,
            videoUrl = s.videoConnectedUrl
        )
    }

    // --- Navigation & Shell ---

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun toggleConnectionDrawer() {
        _uiState.update { it.copy(isConnectionDrawerOpen = !it.isConnectionDrawerOpen) }
    }

    fun setConnectionDrawerOpen(open: Boolean) {
        _uiState.update { it.copy(isConnectionDrawerOpen = open) }
    }

    fun updateTextServerUrlInput(url: String) {
        _uiState.update { it.copy(textServerUrlInput = url, connectionMessage = null) }
    }

    fun updateImageServerUrlInput(url: String) {
        _uiState.update { it.copy(imageServerUrlInput = url, connectionMessage = null) }
    }

    fun updateVideoServerUrlInput(url: String) {
        _uiState.update { it.copy(videoServerUrlInput = url, connectionMessage = null) }
    }

    fun testAndConnect(silent: Boolean = false) {
        val state = _uiState.value
        val textNorm = apiClient.normalizeBaseUrl(state.textServerUrlInput)
        val imageNorm = apiClient.normalizeBaseUrl(state.imageServerUrlInput)
        val videoNorm = apiClient.normalizeBaseUrl(state.videoServerUrlInput)

        if (textNorm == null && imageNorm == null && videoNorm == null) {
            val msg = "حداقل یکی از آدرس‌های سرور Kaggle را وارد کنید."
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.DISCONNECTED,
                    textConnectionStatus = ConnectionStatus.DISCONNECTED,
                    imageConnectionStatus = ConnectionStatus.DISCONNECTED,
                    videoConnectionStatus = ConnectionStatus.DISCONNECTED,
                    connectionMessage = msg
                )
            }
            if (!silent) emitMessage(msg)
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.CHECKING,
                    textConnectionStatus = if (textNorm != null) ConnectionStatus.CHECKING else ConnectionStatus.DISCONNECTED,
                    imageConnectionStatus = if (imageNorm != null) ConnectionStatus.CHECKING else ConnectionStatus.DISCONNECTED,
                    videoConnectionStatus = if (videoNorm != null) ConnectionStatus.CHECKING else ConnectionStatus.DISCONNECTED,
                    connectionMessage = null
                )
            }

            preferences.saveAllServerUrls(
                textUrl = textNorm.orEmpty(),
                imageUrl = imageNorm.orEmpty(),
                videoUrl = videoNorm.orEmpty()
            )

            val textDeferred = async { textNorm?.let { apiClient.checkHealth(it) } }
            val imageDeferred = async { imageNorm?.let { apiClient.checkHealth(it) } }
            val videoDeferred = async { videoNorm?.let { apiClient.checkHealth(it) } }

            val textRes = textDeferred.await()
            val imageRes = imageDeferred.await()
            val videoRes = videoDeferred.await()

            val tStatus = when {
                textNorm == null -> ConnectionStatus.DISCONNECTED
                textRes?.isSuccess == true -> ConnectionStatus.CONNECTED
                else -> ConnectionStatus.DISCONNECTED
            }
            val iStatus = when {
                imageNorm == null -> ConnectionStatus.DISCONNECTED
                imageRes?.isSuccess == true -> ConnectionStatus.CONNECTED
                else -> ConnectionStatus.DISCONNECTED
            }
            val vStatus = when {
                videoNorm == null -> ConnectionStatus.DISCONNECTED
                videoRes?.isSuccess == true -> ConnectionStatus.CONNECTED
                else -> ConnectionStatus.DISCONNECTED
            }

            val anyConnected = listOf(tStatus, iStatus, vStatus).any { it == ConnectionStatus.CONNECTED }
            val activeNames = buildList {
                if (tStatus == ConnectionStatus.CONNECTED) add("متن")
                if (iStatus == ConnectionStatus.CONNECTED) add("عکس")
                if (vStatus == ConnectionStatus.CONNECTED) add("ویدئو")
            }

            val firstError = listOfNotNull(
                textRes?.exceptionOrNull()?.message?.let { "متن: $it" },
                imageRes?.exceptionOrNull()?.message?.let { "عکس: $it" },
                videoRes?.exceptionOrNull()?.message?.let { "ویدئو: $it" }
            ).firstOrNull()

            val summaryMsg = if (anyConnected) {
                "سرورهای متصل: ${activeNames.joinToString("، ")}"
            } else {
                firstError ?: appString(R.string.msg_connection_failed)
            }

            val mergedGpuSubtitle = if (activeNames.isNotEmpty()) {
                "متصل به: ${activeNames.joinToString(" + ")}"
            } else {
                "GPU T4 x2 (30GB VRAM)"
            }

            _uiState.update {
                it.copy(
                    textServerUrlInput = textNorm.orEmpty(),
                    imageServerUrlInput = imageNorm.orEmpty(),
                    videoServerUrlInput = videoNorm.orEmpty(),
                    textConnectedUrl = textNorm.orEmpty(),
                    imageConnectedUrl = imageNorm.orEmpty(),
                    videoConnectedUrl = videoNorm.orEmpty(),
                    textConnectionStatus = tStatus,
                    imageConnectionStatus = iStatus,
                    videoConnectionStatus = vStatus,
                    connectionStatus = if (anyConnected) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED,
                    healthInfo = HealthInfo(ok = anyConnected, gpuName = mergedGpuSubtitle),
                    connectionMessage = summaryMsg,
                    isConnectionDrawerOpen = if (silent || !anyConnected) it.isConnectionDrawerOpen else false
                )
            }
            if (!silent) emitMessage(summaryMsg)
        }
    }

    private fun resolveTextBaseUrl(): String? {
        val s = _uiState.value
        val candidate = apiClient.normalizeBaseUrl(s.textConnectedUrl.ifBlank { s.textServerUrlInput })
            ?: apiClient.normalizeBaseUrl(s.imageConnectedUrl.ifBlank { s.imageServerUrlInput })
            ?: apiClient.normalizeBaseUrl(s.videoConnectedUrl.ifBlank { s.videoServerUrlInput })
        if (candidate == null) {
            _uiState.update { it.copy(isConnectionDrawerOpen = true) }
            emitMessage("لطفاً آدرس سرور متن/پرامپت (LLM) را وارد کنید.")
        }
        return candidate
    }

    private fun resolveImageBaseUrl(): String? {
        val s = _uiState.value
        val candidate = apiClient.normalizeBaseUrl(s.imageConnectedUrl.ifBlank { s.imageServerUrlInput })
            ?: apiClient.normalizeBaseUrl(s.textConnectedUrl.ifBlank { s.textServerUrlInput })
        if (candidate == null) {
            _uiState.update { it.copy(isConnectionDrawerOpen = true) }
            emitMessage("لطفاً آدرس سرور استودیو عکس را در منوی اتصال بالا وارد کنید.")
        }
        return candidate
    }

    private fun resolveVideoBaseUrl(): String? {
        val s = _uiState.value
        val candidate = apiClient.normalizeBaseUrl(s.videoConnectedUrl.ifBlank { s.videoServerUrlInput })
            ?: apiClient.normalizeBaseUrl(s.imageConnectedUrl.ifBlank { s.imageServerUrlInput })
            ?: apiClient.normalizeBaseUrl(s.textConnectedUrl.ifBlank { s.textServerUrlInput })
        if (candidate == null) {
            _uiState.update { it.copy(isConnectionDrawerOpen = true) }
            emitMessage("لطفاً آدرس سرور استودیو ویدئو را در منوی اتصال بالا وارد کنید.")
        }
        return candidate
    }

    // --- Home Quick Persian Prompt Bridge ---

    fun updateBridgeIdea(text: String) {
        _uiState.update { it.copy(bridgePersianIdea = text) }
    }

    fun sendBridgeToImage() {
        val idea = _uiState.value.bridgePersianIdea.trim()
        if (idea.isBlank()) {
            emitMessage(appString(R.string.bridge_empty_error))
            return
        }
        _uiState.update {
            it.copy(
                currentTab = StudioTab.IMAGE,
                imageSubTab = ImageSubTab.GENERATE,
                imageCfg = 3.5f,
                imagePersianPrompt = idea,
                imageError = null
            )
        }
        translateImagePrompt()
    }

    fun sendBridgeToVideo() {
        val idea = _uiState.value.bridgePersianIdea.trim()
        if (idea.isBlank()) {
            emitMessage(appString(R.string.bridge_empty_error))
            return
        }
        _uiState.update {
            it.copy(
                currentTab = StudioTab.VIDEO,
                videoSubTab = VideoSubTab.TEXT_TO_VIDEO,
                videoPersianPrompt = idea,
                videoError = null
            )
        }
        translateVideoPrompt()
    }

    // --- Chat & Live Web Search ---

    fun toggleWebSearch(enabled: Boolean) {
        _uiState.update { it.copy(webSearchEnabled = enabled) }
        viewModelScope.launch {
            preferences.saveWebSearchEnabled(enabled)
        }
    }

    fun updateChatInput(text: String) {
        _uiState.update { it.copy(chatInput = text, chatError = null) }
    }

    fun clearChat() {
        _uiState.update { it.copy(chatMessages = emptyList(), chatError = null) }
    }

    fun sendChatMessage() {
        val text = _uiState.value.chatInput.trim()
        if (text.isBlank() || _uiState.value.isChatLoading) return
        val baseUrl = resolveTextBaseUrl() ?: return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = text,
            webSearchUsed = _uiState.value.webSearchEnabled
        )
        val priorHistory = _uiState.value.chatMessages

        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                chatInput = "",
                isChatLoading = true,
                chatError = null
            )
        }

        viewModelScope.launch {
            val result = apiClient.sendChat(
                baseUrl = baseUrl,
                message = text,
                webSearch = _uiState.value.webSearchEnabled,
                history = priorHistory
            )
            result.onSuccess { reply ->
                val aiMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply.reply,
                    webSearchUsed = reply.webSearchUsed,
                    sources = reply.sources
                )
                _uiState.update {
                    it.copy(
                        chatMessages = it.chatMessages + aiMsg,
                        isChatLoading = false,
                        textConnectionStatus = ConnectionStatus.CONNECTED,
                        connectionStatus = ConnectionStatus.CONNECTED
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isChatLoading = false,
                        chatError = err.message ?: appString(R.string.msg_connection_failed)
                    )
                }
            }
        }
    }

    // --- Image Studio ---

    fun selectImageSubTab(subTab: ImageSubTab) {
        val defaultCfg = if (subTab == ImageSubTab.EDIT) 2.5f else 3.5f
        _uiState.update {
            it.copy(
                imageSubTab = subTab,
                imageCfg = defaultCfg,
                imageError = null
            )
        }
    }

    fun updateImagePersianPrompt(text: String) {
        _uiState.update { it.copy(imagePersianPrompt = text, imageError = null) }
    }

    fun updateImageEnglishPrompt(text: String) {
        _uiState.update { it.copy(imageEnglishPrompt = text, imageError = null) }
    }

    fun updateImageMaxDim(dim: Int) {
        _uiState.update { it.copy(imageMaxDim = dim) }
    }

    fun updateImageAspectRatio(ratio: String) {
        _uiState.update { it.copy(imageAspectRatio = ratio) }
    }

    fun updateImageSteps(steps: Int) {
        _uiState.update { it.copy(imageSteps = steps.coerceIn(4, 50)) }
    }

    fun updateImageCfg(cfg: Float) {
        val rounded = (cfg * 10f).toInt() / 10f
        _uiState.update { it.copy(imageCfg = rounded.coerceIn(0.0f, 12.0f)) }
    }

    fun onEditImagePicked(uri: Uri) {
        viewModelScope.launch {
            val picked = MediaUtils.decodeAndResizeImage(getApplication(), uri, maxDimension = 1024)
            if (picked != null) {
                _uiState.update { it.copy(editReferenceImage = picked, imageError = null) }
            } else {
                emitMessage("خواندن تصویر انتخابی ناموفق بود.")
            }
        }
    }

    fun clearEditReferenceImage() {
        _uiState.update { it.copy(editReferenceImage = null) }
    }

    fun translateImagePrompt() {
        val persian = _uiState.value.imagePersianPrompt.trim()
        if (persian.isBlank()) {
            emitMessage(appString(R.string.bridge_empty_error))
            return
        }
        val textServerUrl = resolveTextBaseUrl() ?: return
        val target = if (_uiState.value.imageSubTab == ImageSubTab.EDIT) "flux_edit" else "flux_generate"

        viewModelScope.launch {
            _uiState.update { it.copy(isImageTranslating = true, imageError = null) }
            val result = apiClient.translatePrompt(textServerUrl, persian, target)
            result.onSuccess { english ->
                _uiState.update {
                    it.copy(
                        imageEnglishPrompt = english,
                        isImageTranslating = false,
                        textConnectionStatus = ConnectionStatus.CONNECTED,
                        connectionStatus = ConnectionStatus.CONNECTED
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isImageTranslating = false,
                        imageError = err.message ?: appString(R.string.msg_connection_failed)
                    )
                }
            }
        }
    }

    fun startImageJob() {
        val state = _uiState.value
        val promptToUse = state.imageEnglishPrompt.trim().ifBlank { state.imagePersianPrompt.trim() }
        if (promptToUse.isBlank()) {
            emitMessage(appString(R.string.msg_prompt_required))
            return
        }
        val isEdit = state.imageSubTab == ImageSubTab.EDIT
        if (isEdit && state.editReferenceImage == null) {
            emitMessage(appString(R.string.msg_image_missing_for_edit))
            return
        }
        val imageServerUrl = resolveImageBaseUrl() ?: return

        imagePollJob?.cancel()
        imagePollJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    imageError = null,
                    imageJob = ActiveJobState(
                        phase = JobPhase.SUBMITTING,
                        progress = 0.05f,
                        statusText = appString(R.string.job_submitting)
                    )
                )
            }

            val startResult = apiClient.startJob(
                baseUrl = imageServerUrl,
                mode = if (isEdit) "edit" else "generate",
                prompt = promptToUse,
                maxDim = state.imageMaxDim,
                steps = state.imageSteps,
                cfg = state.imageCfg,
                aspectRatio = state.imageAspectRatio,
                imageBytes = if (isEdit) state.editReferenceImage?.bytes else null,
                imageFileName = state.editReferenceImage?.fileName ?: "edit_input.jpg"
            )

            startResult.onFailure { err ->
                _uiState.update {
                    it.copy(
                        imageJob = ActiveJobState(
                            phase = JobPhase.FAILED,
                            errorText = err.message ?: appString(R.string.job_failed)
                        )
                    )
                }
                return@launch
            }

            val jobId = startResult.getOrThrow()
            _uiState.update {
                it.copy(
                    imageConnectionStatus = ConnectionStatus.CONNECTED,
                    connectionStatus = ConnectionStatus.CONNECTED,
                    imageJob = ActiveJobState(
                        jobId = jobId,
                        phase = JobPhase.RUNNING,
                        progress = 0.1f,
                        statusText = appString(R.string.job_processing)
                    )
                )
            }

            while (isActive) {
                delay(1500L)
                val poll = apiClient.getJobStatus(imageServerUrl, jobId, isVideoMode = false)
                poll.onSuccess { status ->
                    when (status.status) {
                        "completed", "done", "finished", "success" -> {
                            val finalUrl = status.resultUrl ?: "$imageServerUrl/image/$jobId"
                            _uiState.update {
                                it.copy(
                                    imageJob = ActiveJobState(
                                        jobId = jobId,
                                        phase = JobPhase.COMPLETED,
                                        progress = 1f,
                                        statusText = appString(R.string.job_completed),
                                        resultUrl = finalUrl
                                    )
                                )
                            }
                            return@launch
                        }
                        "failed", "error", "cancelled" -> {
                            _uiState.update {
                                it.copy(
                                    imageJob = ActiveJobState(
                                        jobId = jobId,
                                        phase = JobPhase.FAILED,
                                        errorText = status.error ?: appString(R.string.job_failed)
                                    )
                                )
                            }
                            return@launch
                        }
                        else -> {
                            _uiState.update {
                                it.copy(
                                    imageJob = it.imageJob.copy(
                                        phase = JobPhase.RUNNING,
                                        progress = status.progress.coerceAtLeast(it.imageJob.progress),
                                        statusText = status.message.ifBlank { appString(R.string.job_processing) }
                                    )
                                )
                            }
                        }
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            imageJob = it.imageJob.copy(
                                statusText = "تلاش مجدد برای اتصال به سرور عکس… (${err.message.orEmpty()})"
                            )
                        )
                    }
                }
            }
        }
    }

    fun cancelImagePolling() {
        imagePollJob?.cancel()
        _uiState.update { it.copy(imageJob = ActiveJobState()) }
    }

    // --- Video Studio ---

    fun selectVideoSubTab(subTab: VideoSubTab) {
        _uiState.update { it.copy(videoSubTab = subTab, videoError = null) }
    }

    fun updateVideoPersianPrompt(text: String) {
        _uiState.update { it.copy(videoPersianPrompt = text, videoError = null) }
    }

    fun updateVideoEnglishPrompt(text: String) {
        _uiState.update { it.copy(videoEnglishPrompt = text, videoError = null) }
    }

    fun updateVideoDuration(seconds: Int) {
        _uiState.update { it.copy(videoDurationSeconds = seconds) }
    }

    fun updateVideoAspectRatio(ratio: String) {
        _uiState.update { it.copy(videoAspectRatio = ratio) }
    }

    fun onVideoFramePicked(uri: Uri) {
        viewModelScope.launch {
            val picked = MediaUtils.decodeAndResizeImage(getApplication(), uri, maxDimension = 1024)
            if (picked != null) {
                _uiState.update { it.copy(videoStartFrame = picked, videoError = null) }
            } else {
                emitMessage("خواندن تصویر فریم اول ناموفق بود.")
            }
        }
    }

    fun clearVideoStartFrame() {
        _uiState.update { it.copy(videoStartFrame = null) }
    }

    fun translateVideoPrompt() {
        val persian = _uiState.value.videoPersianPrompt.trim()
        if (persian.isBlank()) {
            emitMessage(appString(R.string.bridge_empty_error))
            return
        }
        val textServerUrl = resolveTextBaseUrl() ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isVideoTranslating = true, videoError = null) }
            val result = apiClient.translatePrompt(textServerUrl, persian, "video")
            result.onSuccess { english ->
                _uiState.update {
                    it.copy(
                        videoEnglishPrompt = english,
                        isVideoTranslating = false,
                        textConnectionStatus = ConnectionStatus.CONNECTED,
                        connectionStatus = ConnectionStatus.CONNECTED
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isVideoTranslating = false,
                        videoError = err.message ?: appString(R.string.msg_connection_failed)
                    )
                }
            }
        }
    }

    fun startVideoJob() {
        val state = _uiState.value
        val promptToUse = state.videoEnglishPrompt.trim().ifBlank { state.videoPersianPrompt.trim() }
        if (promptToUse.isBlank()) {
            emitMessage(appString(R.string.msg_prompt_required))
            return
        }
        val isI2V = state.videoSubTab == VideoSubTab.IMAGE_TO_VIDEO
        if (isI2V && state.videoStartFrame == null) {
            emitMessage(appString(R.string.msg_video_frame_required))
            return
        }
        val videoServerUrl = resolveVideoBaseUrl() ?: return

        videoPollJob?.cancel()
        videoPollJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    videoError = null,
                    videoJob = ActiveJobState(
                        phase = JobPhase.SUBMITTING,
                        progress = 0.05f,
                        statusText = appString(R.string.job_submitting)
                    )
                )
            }

            val startResult = apiClient.startJob(
                baseUrl = videoServerUrl,
                mode = "video",
                prompt = promptToUse,
                duration = state.videoDurationSeconds,
                aspectRatio = state.videoAspectRatio,
                imageBytes = if (isI2V) state.videoStartFrame?.bytes else null,
                imageFileName = state.videoStartFrame?.fileName ?: "start_frame.jpg"
            )

            startResult.onFailure { err ->
                _uiState.update {
                    it.copy(
                        videoJob = ActiveJobState(
                            phase = JobPhase.FAILED,
                            errorText = err.message ?: appString(R.string.job_failed)
                        )
                    )
                }
                return@launch
            }

            val jobId = startResult.getOrThrow()
            _uiState.update {
                it.copy(
                    videoConnectionStatus = ConnectionStatus.CONNECTED,
                    connectionStatus = ConnectionStatus.CONNECTED,
                    videoJob = ActiveJobState(
                        jobId = jobId,
                        phase = JobPhase.RUNNING,
                        progress = 0.1f,
                        statusText = appString(R.string.job_processing)
                    )
                )
            }

            while (isActive) {
                delay(1500L)
                val poll = apiClient.getJobStatus(videoServerUrl, jobId, isVideoMode = true)
                poll.onSuccess { status ->
                    when (status.status) {
                        "completed", "done", "finished", "success" -> {
                            val finalUrl = status.resultUrl ?: "$videoServerUrl/video/$jobId"
                            _uiState.update {
                                it.copy(
                                    videoJob = ActiveJobState(
                                        jobId = jobId,
                                        phase = JobPhase.COMPLETED,
                                        progress = 1f,
                                        statusText = appString(R.string.job_completed),
                                        resultUrl = finalUrl
                                    )
                                )
                            }
                            return@launch
                        }
                        "failed", "error", "cancelled" -> {
                            _uiState.update {
                                it.copy(
                                    videoJob = ActiveJobState(
                                        jobId = jobId,
                                        phase = JobPhase.FAILED,
                                        errorText = status.error ?: appString(R.string.job_failed)
                                    )
                                )
                            }
                            return@launch
                        }
                        else -> {
                            _uiState.update {
                                it.copy(
                                    videoJob = it.videoJob.copy(
                                        phase = JobPhase.RUNNING,
                                        progress = status.progress.coerceAtLeast(it.videoJob.progress),
                                        statusText = status.message.ifBlank { appString(R.string.job_processing) }
                                    )
                                )
                            }
                        }
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            videoJob = it.videoJob.copy(
                                statusText = "تلاش مجدد برای دریافت وضعیت ویدئو… (${err.message.orEmpty()})"
                            )
                        )
                    }
                }
            }
        }
    }

    fun cancelVideoPolling() {
        videoPollJob?.cancel()
        _uiState.update { it.copy(videoJob = ActiveJobState()) }
    }

    // --- Cross-Studio Media Transfers & Download ---

    fun downloadMedia(url: String, fileName: String, isVideo: Boolean) {
        if (_uiState.value.isDownloadingMedia) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingMedia = true) }
            val result = apiClient.downloadBytes(url)
            result.onSuccess { bytes ->
                val saved = MediaUtils.saveMediaToDevice(
                    context = getApplication(),
                    bytes = bytes,
                    fileName = fileName,
                    isVideo = isVideo
                )
                emitMessage(
                    if (saved) appString(R.string.msg_download_success)
                    else appString(R.string.msg_download_failed)
                )
            }.onFailure { err ->
                emitMessage(err.message ?: appString(R.string.msg_download_failed))
            }
            _uiState.update { it.copy(isDownloadingMedia = false) }
        }
    }

    fun sendRemoteImageToEdit(imageUrl: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingMedia = true) }
            val result = apiClient.downloadBytes(imageUrl)
            result.onSuccess { bytes ->
                val picked = MediaUtils.resizeBytesToPickedImage(
                    bytes = bytes,
                    fileName = "edit_source_${System.currentTimeMillis()}.jpg",
                    maxDimension = 1024
                )
                if (picked != null) {
                    _uiState.update {
                        it.copy(
                            isRecoveryOpen = false,
                            currentTab = StudioTab.IMAGE,
                            imageSubTab = ImageSubTab.EDIT,
                            imageCfg = 2.5f,
                            editReferenceImage = picked
                        )
                    }
                    emitMessage(appString(R.string.msg_sent_to_edit))
                } else {
                    emitMessage("آماده‌سازی تصویر برای ویرایش ناموفق بود.")
                }
            }.onFailure { err ->
                emitMessage(err.message ?: appString(R.string.msg_download_failed))
            }
            _uiState.update { it.copy(isDownloadingMedia = false) }
        }
    }

    fun sendRemoteImageToVideo(imageUrl: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingMedia = true) }
            val result = apiClient.downloadBytes(imageUrl)
            result.onSuccess { bytes ->
                val picked = MediaUtils.resizeBytesToPickedImage(
                    bytes = bytes,
                    fileName = "video_frame_${System.currentTimeMillis()}.jpg",
                    maxDimension = 1024
                )
                if (picked != null) {
                    _uiState.update {
                        it.copy(
                            isRecoveryOpen = false,
                            currentTab = StudioTab.VIDEO,
                            videoSubTab = VideoSubTab.IMAGE_TO_VIDEO,
                            videoStartFrame = picked
                        )
                    }
                    emitMessage(appString(R.string.msg_sent_to_video))
                } else {
                    emitMessage("آماده‌سازی فریم برای ویدئو ناموفق بود.")
                }
            }.onFailure { err ->
                emitMessage(err.message ?: appString(R.string.msg_download_failed))
            }
            _uiState.update { it.copy(isDownloadingMedia = false) }
        }
    }

    // --- Server Recovery & Output History (Aggregates from all connected servers) ---

    fun openRecoveryGallery() {
        _uiState.update { it.copy(isRecoveryOpen = true) }
        refreshRecoveryOutputs()
    }

    fun closeRecoveryGallery() {
        _uiState.update { it.copy(isRecoveryOpen = false) }
    }

    fun refreshRecoveryOutputs() {
        val s = _uiState.value
        val urls = listOfNotNull(
            apiClient.normalizeBaseUrl(s.imageConnectedUrl.ifBlank { s.imageServerUrlInput }),
            apiClient.normalizeBaseUrl(s.videoConnectedUrl.ifBlank { s.videoServerUrlInput }),
            apiClient.normalizeBaseUrl(s.textConnectedUrl.ifBlank { s.textServerUrlInput })
        ).distinct()

        if (urls.isEmpty()) {
            _uiState.update {
                it.copy(
                    isRecoveryLoading = false,
                    recoveryError = appString(R.string.msg_server_required)
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isRecoveryLoading = true, recoveryError = null) }
            val combined = mutableListOf<ServerOutputItem>()
            var lastError: String? = null

            for (url in urls) {
                val res = apiClient.getOutputs(url)
                res.onSuccess { items ->
                    combined.addAll(items)
                }.onFailure { err ->
                    lastError = err.message
                }
            }

            if (combined.isNotEmpty() || lastError == null) {
                _uiState.update {
                    it.copy(
                        isRecoveryLoading = false,
                        recoveryOutputs = combined.distinctBy { item -> item.url },
                        connectionStatus = ConnectionStatus.CONNECTED
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isRecoveryLoading = false,
                        recoveryError = lastError
                    )
                }
            }
        }
    }

    fun onOutputDeletedOrDismissedError() {
        _uiState.update { it.copy(recoveryError = null) }
    }

    fun openVideoOutputInStudio(item: ServerOutputItem) {
        if (!item.isVideo) return
        _uiState.update {
            it.copy(
                isRecoveryOpen = false,
                currentTab = StudioTab.VIDEO,
                videoJob = ActiveJobState(
                    jobId = item.id,
                    phase = JobPhase.COMPLETED,
                    progress = 1f,
                    statusText = appString(R.string.job_completed),
                    resultUrl = item.url
                )
            )
        }
    }
}
