package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ActiveJobState
import com.example.data.ChatMessage
import com.example.data.ConnectionStatus
import com.example.data.ImageSubTab
import com.example.data.JobPhase
import com.example.data.KaggleApiClient
import com.example.data.MediaUtils
import com.example.data.ServerOutputItem
import com.example.data.StudioPreferences
import com.example.data.StudioTab
import com.example.data.StudioUiState
import com.example.data.VideoSubTab
import kotlinx.coroutines.Job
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

    init {
        viewModelScope.launch {
            val savedUrl = preferences.serverUrlFlow.first()
            val savedWebSearch = preferences.webSearchFlow.first()
            _uiState.update {
                it.copy(
                    serverUrlInput = savedUrl,
                    connectedBaseUrl = savedUrl,
                    webSearchEnabled = savedWebSearch
                )
            }
            if (savedUrl.isNotBlank()) {
                testAndConnect(silent = true)
            }
        }
    }

    private fun appString(resId: Int): String = getApplication<Application>().getString(resId)

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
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

    fun updateServerUrlInput(url: String) {
        _uiState.update { it.copy(serverUrlInput = url, connectionMessage = null) }
    }

    fun testAndConnect(silent: Boolean = false) {
        val normalized = apiClient.normalizeBaseUrl(_uiState.value.serverUrlInput)
        if (normalized == null) {
            val msg = appString(R.string.msg_connection_invalid_url)
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.DISCONNECTED,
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
                    connectionMessage = null
                )
            }
            preferences.saveServerUrl(normalized)
            val result = apiClient.checkHealth(normalized)
            result.onSuccess { health ->
                _uiState.update {
                    it.copy(
                        serverUrlInput = normalized,
                        connectedBaseUrl = normalized,
                        connectionStatus = ConnectionStatus.CONNECTED,
                        healthInfo = health,
                        connectionMessage = appString(R.string.msg_connection_success),
                        isConnectionDrawerOpen = if (silent) it.isConnectionDrawerOpen else false
                    )
                }
                if (!silent) emitMessage(appString(R.string.msg_connection_success))
            }.onFailure { err ->
                val msg = err.message ?: appString(R.string.msg_connection_failed)
                _uiState.update {
                    it.copy(
                        connectedBaseUrl = normalized,
                        connectionStatus = ConnectionStatus.DISCONNECTED,
                        connectionMessage = msg
                    )
                }
                if (!silent) emitMessage(msg)
            }
        }
    }

    private fun requireBaseUrl(): String? {
        val current = apiClient.normalizeBaseUrl(_uiState.value.connectedBaseUrl.ifBlank { _uiState.value.serverUrlInput })
        if (current == null) {
            val msg = appString(R.string.msg_server_required)
            _uiState.update { it.copy(isConnectionDrawerOpen = true) }
            emitMessage(msg)
            return null
        }
        return current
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
        val baseUrl = requireBaseUrl() ?: return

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

    fun updateImageSteps(steps: Int) {
        _uiState.update { it.copy(imageSteps = steps.coerceIn(4, 50)) }
    }

    fun updateImageCfg(cfg: Float) {
        val rounded = (cfg * 10f).toInt() / 10f
        _uiState.update { it.copy(imageCfg = rounded.coerceIn(1.0f, 12.0f)) }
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
        val baseUrl = requireBaseUrl() ?: return
        val target = if (_uiState.value.imageSubTab == ImageSubTab.EDIT) "flux_edit" else "flux_generate"

        viewModelScope.launch {
            _uiState.update { it.copy(isImageTranslating = true, imageError = null) }
            val result = apiClient.translatePrompt(baseUrl, persian, target)
            result.onSuccess { english ->
                _uiState.update {
                    it.copy(
                        imageEnglishPrompt = english,
                        isImageTranslating = false,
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
        val baseUrl = requireBaseUrl() ?: return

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
                baseUrl = baseUrl,
                mode = if (isEdit) "edit" else "generate",
                prompt = promptToUse,
                maxDim = state.imageMaxDim,
                steps = state.imageSteps,
                cfg = state.imageCfg,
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
                val poll = apiClient.getJobStatus(baseUrl, jobId, isVideoMode = false)
                poll.onSuccess { status ->
                    when (status.status) {
                        "completed", "done", "finished", "success" -> {
                            val finalUrl = status.resultUrl ?: "$baseUrl/image/$jobId"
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
                                statusText = "تلاش مجدد برای اتصال به سرور… (${err.message.orEmpty()})"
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
        val baseUrl = requireBaseUrl() ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isVideoTranslating = true, videoError = null) }
            val result = apiClient.translatePrompt(baseUrl, persian, "video")
            result.onSuccess { english ->
                _uiState.update {
                    it.copy(
                        videoEnglishPrompt = english,
                        isVideoTranslating = false,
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
        val baseUrl = requireBaseUrl() ?: return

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
                baseUrl = baseUrl,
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
                val poll = apiClient.getJobStatus(baseUrl, jobId, isVideoMode = true)
                poll.onSuccess { status ->
                    when (status.status) {
                        "completed", "done", "finished", "success" -> {
                            val finalUrl = status.resultUrl ?: "$baseUrl/video/$jobId"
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

    // --- Server Recovery & Output History ---

    fun openRecoveryGallery() {
        _uiState.update { it.copy(isRecoveryOpen = true) }
        refreshRecoveryOutputs()
    }

    fun closeRecoveryGallery() {
        _uiState.update { it.copy(isRecoveryOpen = false) }
    }

    fun refreshRecoveryOutputs() {
        val baseUrl = requireBaseUrl() ?: run {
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
            val result = apiClient.getOutputs(baseUrl)
            result.onSuccess { list ->
                _uiState.update {
                    it.copy(
                        isRecoveryLoading = false,
                        recoveryOutputs = list,
                        connectionStatus = ConnectionStatus.CONNECTED
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRecoveryLoading = false,
                        recoveryError = err.message ?: appString(R.string.msg_connection_failed)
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
