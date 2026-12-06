package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ActiveJobState
import com.example.data.AiModelSpec
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.ChatSettings
import com.example.data.ConnectionStatus
import com.example.data.DynamicServer
import com.example.data.GeneratorCategory
import com.example.data.HealthInfo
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

    init {
        viewModelScope.launch {
            val saved = preferences.serverUrlsFlow.first()
            val savedWebSearch = preferences.webSearchFlow.first()
            val savedDynamicServers = preferences.dynamicServersFlow.first()
            val (selTextId, selImageId, selVideoId) = preferences.selectedServerIdsFlow.first()

            val (loadedSessions, loadedActiveId) = preferences.loadChatSessions()
            val loadedMemory = preferences.getGlobalMemory()
            val initialSessions = loadedSessions.ifEmpty {
                listOf(ChatSession(id = UUID.randomUUID().toString(), title = "گفتگوی جدید ۱"))
            }
            val activeSession = initialSessions.find { it.id == loadedActiveId } ?: initialSessions.first()

            _uiState.update {
                it.copy(
                    dynamicServers = savedDynamicServers,
                    selectedTextServerId = selTextId ?: savedDynamicServers.lastOrNull { s -> s.category == GeneratorCategory.TEXT }?.id,
                    selectedImageServerId = selImageId ?: savedDynamicServers.lastOrNull { s -> s.category == GeneratorCategory.IMAGE }?.id,
                    selectedVideoServerId = selVideoId ?: savedDynamicServers.lastOrNull { s -> s.category == GeneratorCategory.VIDEO }?.id,
                    textServerUrlInput = saved.textUrl,
                    imageServerUrlInput = saved.imageUrl,
                    videoServerUrlInput = saved.videoUrl,
                    textConnectedUrl = saved.textUrl,
                    imageConnectedUrl = saved.imageUrl,
                    videoConnectedUrl = saved.videoUrl,
                    webSearchEnabled = savedWebSearch,
                    chatSessions = initialSessions,
                    activeChatSessionId = activeSession.id,
                    chatMessages = activeSession.messages,
                    globalAiMemory = loadedMemory
                )
            }
            syncDynamicServersToCategoryUrls()
            if (savedDynamicServers.isNotEmpty() || saved.textUrl.isNotBlank() || saved.imageUrl.isNotBlank() || saved.videoUrl.isNotBlank()) {
                testAndConnect(silent = true)
            }
        }
    }

    private fun appString(resId: Int): String = getApplication<Application>().getString(resId)

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    // ==================== مدیریت سرورهای داینامیک ====================

    fun updatePendingServerUrlInput(url: String) {
        _uiState.update { it.copy(pendingServerUrlInput = url) }
    }

    fun registerDynamicServer(
        model: AiModelSpec,
        useGpu: Boolean,
        rawUrl: String,
        customModelLabel: String = ""
    ) {
        val normalized = apiClient.normalizeBaseUrl(rawUrl)
        if (normalized == null) {
            emitMessage("لطفاً آدرس معتبر https://....trycloudflare.com را وارد کنید.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingServerUrl = true) }
            val healthRes = apiClient.checkHealth(normalized)
            healthRes.onSuccess {
                val currentList = _uiState.value.dynamicServers
                val nextNum = (currentList.maxOfOrNull { s -> s.serverNumber } ?: 0) + 1
                val finalModelName = customModelLabel.trim().ifBlank { model.name }

                val newServer = DynamicServer(
                    id = UUID.randomUUID().toString(),
                    serverNumber = nextNum,
                    category = model.category,
                    modelId = model.id,
                    modelName = finalModelName,
                    useGpu = useGpu,
                    url = normalized
                )
                val updatedList = currentList + newServer
                val newSelText = if (model.category == GeneratorCategory.TEXT) newServer.id else _uiState.value.selectedTextServerId
                val newSelImage = if (model.category == GeneratorCategory.IMAGE) newServer.id else _uiState.value.selectedImageServerId
                val newSelVideo = if (model.category == GeneratorCategory.VIDEO) newServer.id else _uiState.value.selectedVideoServerId

                val targetTab = when (model.category) {
                    GeneratorCategory.TEXT -> StudioTab.CHAT
                    GeneratorCategory.IMAGE -> StudioTab
