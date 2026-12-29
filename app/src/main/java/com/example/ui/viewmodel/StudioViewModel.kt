package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ActiveJobState
import com.example.data.AiModelEntry
import com.example.data.AiModelPurpose
import com.example.data.AiModelSpec
import com.example.data.AppDefaultSettings
import com.example.data.CategorizedMemory
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.ChatSettings
import com.example.data.ConnectionStatus
import com.example.data.DynamicServer
import com.example.data.GEMINI_DIRECT_SERVER_ID
import com.example.data.GeminiApiClient
import com.example.data.GeminiSettings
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
    private val geminiClient = GeminiApiClient()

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

            val loadedDefaults = preferences.getAppDefaultSettings()
            val loadedGemini = preferences.getGeminiSettings()
            val loadedGeminiUsage = preferences.getNormalizedGeminiUsage()
            val (loadedSessions, loadedActiveId) = preferences.loadChatSessions()
            val loadedMemory = preferences.getCategorizedMemory()

            val initialSessions = loadedSessions.ifEmpty {
                listOf(
                    ChatSession(
                        id = UUID.randomUUID().toString(),
                        title = "گفتگوی جدید ۱",
                        settings = ChatSettings(
                            tone = loadedDefaults.defaultTone,
                            contextMessagesCount = loadedDefaults.defaultContextCount,
                            disableThinking = loadedDefaults.defaultDisableThinking
                        )
                    )
                )
            }
            val activeSession = initialSessions.find { it.id == loadedActiveId } ?: initialSessions.first()

            val resolvedTextServerId = selTextId
                ?: if (loadedGemini.enabled && loadedGemini.resolvedKeys().isNotEmpty()) {
                    GEMINI_DIRECT_SERVER_ID
                } else {
                    savedDynamicServers.lastOrNull { s -> s.category == GeneratorCategory.TEXT }?.id
                }

            val resolvedImageServerId = selImageId
                ?: savedDynamicServers.lastOrNull { s -> s.category == GeneratorCategory.IMAGE }?.id
            val activeImageModelId = savedDynamicServers.find { it.id == resolvedImageServerId }?.modelId

            val loadedModels = preferences.loadAiModels()
            val selTextModel = preferences.loadSelectedModelId(AiModelPurpose.TEXT)
                ?.takeIf { id -> loadedModels.any { it.id == id } }
                ?: loadedModels.firstOrNull { it.purpose == AiModelPurpose.TEXT }?.id
            val selImgGenModel = preferences.loadSelectedModelId(AiModelPurpose.IMAGE_GENERATE)
                ?.takeIf { id -> loadedModels.any { it.id == id } }
                ?: loadedModels.firstOrNull { it.purpose == AiModelPurpose.IMAGE_GENERATE }?.id
            val selImgEditModel = preferences.loadSelectedModelId(AiModelPurpose.IMAGE_EDIT)
                ?.takeIf { id -> loadedModels.any { it.id == id } }
                ?: loadedModels.firstOrNull { it.purpose == AiModelPurpose.IMAGE_EDIT }?.id
            val selVidT2vModel = preferences.loadSelectedModelId(AiModelPurpose.VIDEO_T2V)
                ?.takeIf { id -> loadedModels.any { it.id == id } }
                ?: loadedModels.firstOrNull { it.purpose == AiModelPurpose.VIDEO_T2V }?.id
            val selVidI2vModel = preferences.loadSelectedModelId(AiModelPurpose.VIDEO_I2V)
                ?.takeIf { id -> loadedModels.any { it.id == id } }
                ?: loadedModels.firstOrNull { it.purpose == AiModelPurpose.VIDEO_I2V }?.id

            val selectedImgEntry = loadedModels.find { it.id == selImgGenModel }
            val (initImgSteps, initImgCfg) = if (selectedImgEntry != null) {
                selectedImgEntry.defaultSteps to selectedImgEntry.defaultCfg
            } else {
                defaultImageParamsForModel(activeImageModelId, isEdit = false)
            }

            _uiState.update {
                it.copy(
                    dynamicServers = savedDynamicServers,
                    selectedTextServerId = resolvedTextServerId,
                    selectedImageServerId = resolvedImageServerId,
                    selectedVideoServerId = selVideoId ?: savedDynamicServers.lastOrNull { s -> s.category == GeneratorCategory.VIDEO }?.id,
                    aiModels = loadedModels,
                    selectedTextModelId = selTextModel,
                    selectedImageGenerateModelId = selImgGenModel,
                    selectedImageEditModelId = selImgEditModel,
                    selectedVideoT2vModelId = selVidT2vModel,
                    selectedVideoI2vModelId = selVidI2vModel,
                    textServerUrlInput = saved.textUrl,
                    imageServerUrlInput = saved.imageUrl,
                    videoServerUrlInput = saved.videoUrl,
                    textConnectedUrl = saved.textUrl,
                    imageConnectedUrl = saved.imageUrl,
                    videoConnectedUrl = saved.videoUrl,
                    imageSteps = initImgSteps,
                    imageCfg = initImgCfg,
                    appDefaultSettings = loadedDefaults,
                    geminiSettings = loadedGemini,
                    geminiUsageStats = loadedGeminiUsage,
                    webSearchEnabled = savedWebSearch,
                    chatSessions = initialSessions,
                    activeChatSessionId = activeSession.id,
                    chatMessages = activeSession.messages,
                    categorizedMemory = loadedMemory
                )
            }
            if (saved.textUrl.isBlank() && saved.imageUrl.isBlank() && saved.videoUrl.isBlank() && savedDynamicServers.isNotEmpty()) {
                syncDynamicServersToCategoryUrls()
            }
            if (savedDynamicServers.isNotEmpty() || saved.textUrl.isNotBlank() || saved.imageUrl.isNotBlank() || saved.videoUrl.isNotBlank()) {
                testAndConnect(silent = true)
            }
        }
    }

    fun selectAiModel(model: AiModelEntry) {
        preferences.saveSelectedModelId(model.purpose, model.id)
        _uiState.update { s ->
            when (model.purpose) {
                AiModelPurpose.TEXT -> s.copy(
                    selectedTextModelId = model.id,
                    selectedTextServerId = if (s.selectedTextServerId == GEMINI_DIRECT_SERVER_ID) null else s.selectedTextServerId
                )
                AiModelPurpose.IMAGE_GENERATE -> s.copy(
                    selectedImageGenerateModelId = model.id,
                    imageSteps = model.defaultSteps,
                    imageCfg = model.defaultCfg
                )
                AiModelPurpose.IMAGE_EDIT -> s.copy(
                    selectedImageEditModelId = model.id,
                    imageSteps = model.defaultSteps,
                    imageCfg = model.defaultCfg
                )
                AiModelPurpose.VIDEO_T2V -> s.copy(selectedVideoT2vModelId = model.id)
                AiModelPurpose.VIDEO_I2V -> s.copy(selectedVideoI2vModelId = model.id)
            }
        }
    }

    fun openNewModelDialog(defaultPurpose: AiModelPurpose) {
        _uiState.update {
            it.copy(
                isModelEditorOpen = true,
                editingModel = null,
                defaultNewModelPurpose = defaultPurpose
            )
        }
    }

    fun openEditModelDialog(model: AiModelEntry) {
        _uiState.update {
            it.copy(
                isModelEditorOpen = true,
                editingModel = model,
                defaultNewModelPurpose = model.purpose
            )
        }
    }

    fun closeModelEditorDialog() {
        _uiState.update { it.copy(isModelEditorOpen = false, editingModel = null) }
    }

    fun saveAiModel(existingId: String?, name: String, purpose: AiModelPurpose, pythonCode: String) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            emitMessage("نام هوش مصنوعی را وارد کنید.")
            return
        }
        val current = _uiState.value.aiModels
        val updatedEntry: AiModelEntry
        val updatedList = if (existingId != null) {
            val prev = current.find { it.id == existingId }
            updatedEntry = prev?.copy(
                name = cleanName,
                purpose = purpose,
                pythonCode = pythonCode
            ) ?: AiModelEntry(
                id = existingId,
                name = cleanName,
                purpose = purpose,
                pythonCode = pythonCode,
                isCustom = true
            )
            current.map { if (it.id == existingId) updatedEntry else it }
        } else {
            updatedEntry = AiModelEntry(
                id = "custom_${UUID.randomUUID()}",
                name = cleanName,
                purpose = purpose,
                pythonCode = pythonCode,
                isCustom = true
            )
            current + updatedEntry
        }
        preferences.saveAiModels(updatedList)
        preferences.saveSelectedModelId(purpose, updatedEntry.id)
        _uiState.update { s ->
            val base = s.copy(
                aiModels = updatedList,
                isModelEditorOpen = false,
                editingModel = null
            )
            when (purpose) {
                AiModelPurpose.TEXT -> base.copy(selectedTextModelId = updatedEntry.id)
                AiModelPurpose.IMAGE_GENERATE -> base.copy(selectedImageGenerateModelId = updatedEntry.id)
                AiModelPurpose.IMAGE_EDIT -> base.copy(selectedImageEditModelId = updatedEntry.id)
                AiModelPurpose.VIDEO_T2V -> base.copy(selectedVideoT2vModelId = updatedEntry.id)
                AiModelPurpose.VIDEO_I2V -> base.copy(selectedVideoI2vModelId = updatedEntry.id)
            }
        }
        emitMessage(if (existingId != null) "✅ تغییرات «$cleanName» ذخیره شد." else "✅ مدل جدید «$cleanName» اضافه شد.")
    }

    fun deleteAiModel(modelId: String) {
        val current = _uiState.value.aiModels
        val updated = current.filterNot { it.id == modelId }
        preferences.saveAiModels(updated)
        _uiState.update { s ->
            s.copy(
                aiModels = updated,
                selectedTextModelId = s.selectedTextModelId.takeUnless { it == modelId } ?: updated.firstOrNull { it.purpose == AiModelPurpose.TEXT }?.id,
                selectedImageGenerateModelId = s.selectedImageGenerateModelId.takeUnless { it == modelId } ?: updated.firstOrNull { it.purpose == AiModelPurpose.IMAGE_GENERATE }?.id,
                selectedImageEditModelId = s.selectedImageEditModelId.takeUnless { it == modelId } ?: updated.firstOrNull { it.purpose == AiModelPurpose.IMAGE_EDIT }?.id,
                selectedVideoT2vModelId = s.selectedVideoT2vModelId.takeUnless { it == modelId } ?: updated.firstOrNull { it.purpose == AiModelPurpose.VIDEO_T2V }?.id,
                selectedVideoI2vModelId = s.selectedVideoI2vModelId.takeUnless { it == modelId } ?: updated.firstOrNull { it.purpose == AiModelPurpose.VIDEO_I2V }?.id,
                isModelEditorOpen = false,
                editingModel = null
            )
        }
        emitMessage("مدل حذف شد.")
    }

    fun notifyMessage(message: String) {
        emitMessage(message)
    }

    fun connectActiveTabServer() {
        connectTabServer(_uiState.value.currentTab)
    }

    fun connectTabServer(tab: StudioTab) {
        val state = _uiState.value
        val rawUrl = when (tab) {
            StudioTab.CHAT -> state.textServerUrlInput
            StudioTab.VIDEO -> state.videoServerUrlInput
            else -> state.imageServerUrlInput
        }
        val norm = apiClient.normalizeBaseUrl(rawUrl)
        if (norm == null) {
            val msg = appString(R.string.msg_connection_invalid_url)
            _uiState.update {
                when (tab) {
                    StudioTab.CHAT -> it.copy(textConnectionStatus = ConnectionStatus.DISCONNECTED, connectionMessage = msg)
                    StudioTab.VIDEO -> it.copy(videoConnectionStatus = ConnectionStatus.DISCONNECTED, connectionMessage = msg)
                    else -> it.copy(imageConnectionStatus = ConnectionStatus.DISCONNECTED, connectionMessage = msg)
                }
            }
            emitMessage(msg)
            return
        }

        viewModelScope.launch {
            _uiState.update {
                val updated = when (tab) {
                    StudioTab.CHAT -> it.copy(textServerUrlInput = norm, textConnectionStatus = ConnectionStatus.CHECKING)
                    StudioTab.VIDEO -> it.copy(videoServerUrlInput = norm, videoConnectionStatus = ConnectionStatus.CHECKING)
                    else -> it.copy(imageServerUrlInput = norm, imageConnectionStatus = ConnectionStatus.CHECKING)
                }
                updated.copy(connectionStatus = ConnectionStatus.CHECKING, connectionMessage = null)
            }

            val sNow = _uiState.value
            preferences.saveAllServerUrls(
                textUrl = sNow.textServerUrlInput.trim(),
                imageUrl = sNow.imageServerUrlInput.trim(),
                videoUrl = sNow.videoServerUrlInput.trim()
            )

            val res = apiClient.checkHealth(norm)
            val isOk = res.isSuccess

            _uiState.update { cur ->
                val next = when (tab) {
                    StudioTab.CHAT -> cur.copy(
                        textServerUrlInput = norm,
                        textConnectedUrl = if (isOk) norm else cur.textConnectedUrl,
                        textConnectionStatus = if (isOk) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED
                    )
                    StudioTab.VIDEO -> cur.copy(
                        videoServerUrlInput = norm,
                        videoConnectedUrl = if (isOk) norm else cur.videoConnectedUrl,
                        videoConnectionStatus = if (isOk) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED
                    )
                    else -> cur.copy(
                        imageServerUrlInput = norm,
                        imageConnectedUrl = if (isOk) norm else cur.imageConnectedUrl,
                        imageConnectionStatus = if (isOk) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED
                    )
                }
                val activeNames = buildList {
                    if (next.textConnectionStatus == ConnectionStatus.CONNECTED) add("متن")
                    if (next.imageConnectionStatus == ConnectionStatus.CONNECTED) add("عکس")
                    if (next.videoConnectionStatus == ConnectionStatus.CONNECTED) add("ویدئو")
                }
                val anyConn = activeNames.isNotEmpty()
                val msg = if (isOk) {
                    "✅ سرور متصل شد."
                } else {
                    res.exceptionOrNull()?.message ?: appString(R.string.msg_connection_failed)
                }
                val gpuLabel = res.getOrNull()?.gpuName?.takeIf { it.isNotBlank() }
                    ?: if (activeNames.isNotEmpty()) "متصل به: ${activeNames.joinToString(" + ")}" else "GPU T4 x2 (30GB VRAM)"

                next.copy(
                    connectionStatus = if (anyConn) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED,
                    healthInfo = HealthInfo(ok = anyConn, gpuName = gpuLabel),
                    connectionMessage = msg,
                    isConnectionDrawerOpen = if (isOk) false else cur.isConnectionDrawerOpen
                )
            }

            val finalMsg = _uiState.value.connectionMessage
            if (!finalMsg.isNullOrBlank()) emitMessage(finalMsg)
        }
    }

    private fun appString(resId: Int): String = getApplication<Application>().getString(resId)

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private fun defaultImageParamsForModel(modelId: String?, isEdit: Boolean): Pair<Int, Float> {
        return when (modelId) {
            "realvis_xl_v5" -> 30 to 4.5f
            "juggernaut_xl_v9" -> 26 to 5.0f
            "epicrealism_xl" -> 25 to 4.5f
            "proteus_v04" -> 35 to 5.0f
            "kolors_new" -> 28 to 5.0f
            "omnigen_edit_new" -> 32 to 2.5f
            "flux1_kontext_edit" -> 28 to 2.5f
            "flux1_dev_full" -> 25 to 3.5f
            "flux1_dev_lora_patched" -> 28 to 4.0f
            "sdxl_lightning_new" -> 4 to 0.0f
            "playground_v25_new" -> 28 to 3.0f
            else -> if (isEdit) (28 to 2.5f) else (25 to 3.5f)
        }
    }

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
                    GeneratorCategory.IMAGE -> StudioTab.IMAGE
                    GeneratorCategory.VIDEO -> StudioTab.VIDEO
                }

                val isEditModel = model.id == "omnigen_edit_new" || model.id == "flux1_kontext_edit"
                val nextImageSubTab = if (model.category == GeneratorCategory.IMAGE && isEditModel) {
                    ImageSubTab.EDIT
                } else {
                    _uiState.value.imageSubTab
                }
                val (nextSteps, nextCfg) = if (model.category == GeneratorCategory.IMAGE) {
                    defaultImageParamsForModel(model.id, nextImageSubTab == ImageSubTab.EDIT)
                } else {
                    _uiState.value.imageSteps to _uiState.value.imageCfg
                }

                _uiState.update {
                    it.copy(
                        isVerifyingServerUrl = false,
                        pendingServerUrlInput = "",
                        dynamicServers = updatedList,
                        selectedTextServerId = newSelText,
                        selectedImageServerId = newSelImage,
                        selectedVideoServerId = newSelVideo,
                        currentTab = targetTab,
                        imageSubTab = nextImageSubTab,
                        imageSteps = nextSteps,
                        imageCfg = nextCfg,
                        connectionMessage = "✅ ${newServer.getBadgeTitle()} متصل شد!"
                    )
                }
                preferences.saveDynamicServers(updatedList, newSelText, newSelImage, newSelVideo)
                syncDynamicServersToCategoryUrls()
                emitMessage("✅ ${newServer.getBadgeTitle()} فعال شد!")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isVerifyingServerUrl = false,
                        connectionMessage = "اتصال به آدرس واردشده برقرار نشد: ${err.message}"
                    )
                }
                emitMessage("سرور در دسترس نیست؛ مطمئن شوید کد در کگل یا کولب اجرا شده و لینک سبز ظاهر شده است.")
            }
        }
    }

    fun selectActiveServer(server: DynamicServer) {
        viewModelScope.launch {
            val s = _uiState.value
            val newSelText = if (server.category == GeneratorCategory.TEXT) server.id else s.selectedTextServerId
            val newSelImage = if (server.category == GeneratorCategory.IMAGE) server.id else s.selectedImageServerId
            val newSelVideo = if (server.category == GeneratorCategory.VIDEO) server.id else s.selectedVideoServerId

            val isEditModel = server.modelId == "omnigen_edit_new" || server.modelId == "flux1_kontext_edit"
            val nextSubTab = if (server.category == GeneratorCategory.IMAGE && isEditModel) {
                ImageSubTab.EDIT
            } else {
                s.imageSubTab
            }
            val (nextSteps, nextCfg) = if (server.category == GeneratorCategory.IMAGE) {
                defaultImageParamsForModel(server.modelId, nextSubTab == ImageSubTab.EDIT)
            } else {
                s.imageSteps to s.imageCfg
            }

            _uiState.update {
                it.copy(
                    selectedTextServerId = newSelText,
                    selectedImageServerId = newSelImage,
                    selectedVideoServerId = newSelVideo,
                    imageSubTab = nextSubTab,
                    imageSteps = nextSteps,
                    imageCfg = nextCfg
                )
            }
            preferences.saveDynamicServers(s.dynamicServers, newSelText, newSelImage, newSelVideo)
            syncDynamicServersToCategoryUrls()
            emitMessage("سرور فعال تغییر کرد به: ${server.getBadgeTitle()}")
        }
    }

    fun removeDynamicServer(serverId: String) {
        viewModelScope.launch {
            val s = _uiState.value
            val updatedList = s.dynamicServers.filterNot { it.id == serverId }
            val newSelText = if (s.selectedTextServerId == serverId) {
                updatedList.lastOrNull { it.category == GeneratorCategory.TEXT }?.id
            } else s.selectedTextServerId
            val newSelImage = if (s.selectedImageServerId == serverId) {
                updatedList.lastOrNull { it.category == GeneratorCategory.IMAGE }?.id
            } else s.selectedImageServerId
            val newSelVideo = if (s.selectedVideoServerId == serverId) {
                updatedList.lastOrNull { it.category == GeneratorCategory.VIDEO }?.id
            } else s.selectedVideoServerId

            _uiState.update {
                it.copy(
                    dynamicServers = updatedList,
                    selectedTextServerId = newSelText,
                    selectedImageServerId = newSelImage,
                    selectedVideoServerId = newSelVideo
                )
            }
            preferences.saveDynamicServers(updatedList, newSelText, newSelImage, newSelVideo)
            syncDynamicServersToCategoryUrls()
            emitMessage("سرور از لیست حذف شد.")
        }
    }

    private suspend fun syncDynamicServersToCategoryUrls() {
        val s = _uiState.value
        val activeText = s.dynamicServers.find { it.id == s.selectedTextServerId }
            ?: s.dynamicServers.lastOrNull { it.category == GeneratorCategory.TEXT }
        val activeImage = s.dynamicServers.find { it.id == s.selectedImageServerId }
            ?: s.dynamicServers.lastOrNull { it.category == GeneratorCategory.IMAGE }
        val activeVideo = s.dynamicServers.find { it.id == s.selectedVideoServerId }
            ?: s.dynamicServers.lastOrNull { it.category == GeneratorCategory.VIDEO }

        val tUrl = activeText?.url ?: s.textConnectedUrl
        val iUrl = activeImage?.url ?: s.imageConnectedUrl
        val vUrl = activeVideo?.url ?: s.videoConnectedUrl

        val tStat = if (tUrl.isNotBlank()) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED
        val iStat = if (iUrl.isNotBlank()) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED
        val vStat = if (vUrl.isNotBlank()) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED
        val anyConn = listOf(tStat, iStat, vStat).any { it == ConnectionStatus.CONNECTED }

        val subtitle = activeText?.getBadgeTitle()
            ?: activeImage?.getBadgeTitle()
            ?: activeVideo?.getBadgeTitle()
            ?: "GPU T4 x2 (30GB VRAM)"

        _uiState.update {
            it.copy(
                textServerUrlInput = tUrl,
                imageServerUrlInput = iUrl,
                videoServerUrlInput = vUrl,
                textConnectedUrl = tUrl,
                imageConnectedUrl = iUrl,
                videoConnectedUrl = vUrl,
                textConnectionStatus = tStat,
                imageConnectionStatus = iStat,
                videoConnectionStatus = vStat,
                connectionStatus = if (anyConn) ConnectionStatus.CONNECTED else ConnectionStatus.DISCONNECTED,
                healthInfo = it.healthInfo.copy(ok = anyConn, gpuName = subtitle)
            )
        }
        preferences.saveAllServerUrls(tUrl, iUrl, vUrl)
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun toggleConnectionDrawer() {
        _uiState.update { it.copy(isConnectionDrawerOpen = !it.isConnectionDrawerOpen) }
    }

    fun updateTextServerUrlInput(url: String) {
        _uiState.update {
            it.copy(
                textServerUrlInput = url,
                textConnectedUrl = url.trim(),
                textConnectionStatus = if (url.isBlank()) ConnectionStatus.DISCONNECTED else it.textConnectionStatus,
                connectionMessage = null
            )
        }
        val s = _uiState.value
        preferences.saveAllServerUrls(url.trim(), s.imageServerUrlInput.trim(), s.videoServerUrlInput.trim())
    }

    fun updateImageServerUrlInput(url: String) {
        _uiState.update {
            it.copy(
                imageServerUrlInput = url,
                imageConnectedUrl = url.trim(),
                imageConnectionStatus = if (url.isBlank()) ConnectionStatus.DISCONNECTED else it.imageConnectionStatus,
                connectionMessage = null
            )
        }
        val s = _uiState.value
        preferences.saveAllServerUrls(s.textServerUrlInput.trim(), url.trim(), s.videoServerUrlInput.trim())
    }

    fun updateVideoServerUrlInput(url: String) {
        _uiState.update {
            it.copy(
                videoServerUrlInput = url,
                videoConnectedUrl = url.trim(),
                videoConnectionStatus = if (url.isBlank()) ConnectionStatus.DISCONNECTED else it.videoConnectionStatus,
                connectionMessage = null
            )
        }
        val s = _uiState.value
        preferences.saveAllServerUrls(s.textServerUrlInput.trim(), s.imageServerUrlInput.trim(), url.trim())
    }

    fun testAndConnect(silent: Boolean = false) {
        val state = _uiState.value
        val textNorm = apiClient.normalizeBaseUrl(state.textServerUrlInput)
        val imageNorm = apiClient.normalizeBaseUrl(state.imageServerUrlInput)
        val videoNorm = apiClient.normalizeBaseUrl(state.videoServerUrlInput)

        if (textNorm == null && imageNorm == null && videoNorm == null) {
            val msg = "حداقل یکی از آدرس‌های سرور Kaggle یا Colab را وارد کنید."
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
        val candidate = apiClient.normalizeBaseUrl(s.textServerUrlInput.ifBlank { s.textConnectedUrl })
        if (candidate == null) {
            emitMessage("ابتدا آدرس سرور Kaggle را در کادر بالای تب «چت و وب» وارد کنید (یا Gemini API را انتخاب کنید).")
        }
        return candidate
    }

    private fun resolveImageBaseUrl(): String? {
        val s = _uiState.value
        val candidate = apiClient.normalizeBaseUrl(s.imageServerUrlInput.ifBlank { s.imageConnectedUrl })
        if (candidate == null) {
            emitMessage("ابتدا آدرس سرور Kaggle را در کادر بالای تب «تصویر» وارد کنید.")
        }
        return candidate
    }

    private fun resolveVideoBaseUrl(): String? {
        val s = _uiState.value
        val candidate = apiClient.normalizeBaseUrl(s.videoServerUrlInput.ifBlank { s.videoConnectedUrl })
        if (candidate == null) {
            emitMessage("ابتدا آدرس سرور Kaggle را در کادر بالای تب «ویدئو» وارد کنید.")
        }
        return candidate
    }

    fun updateBridgeIdea(text: String) {
        _uiState.update { it.copy(bridgePersianIdea = text) }
    }

    fun sendBridgeToImage() {
        val idea = _uiState.value.bridgePersianIdea.trim()
        if (idea.isBlank()) {
            emitMessage(appString(R.string.bridge_empty_error))
            return
        }
        val activeImageModelId = _uiState.value.dynamicServers
            .find { it.id == _uiState.value.selectedImageServerId }?.modelId
        val (steps, cfg) = defaultImageParamsForModel(activeImageModelId, isEdit = false)

        _uiState.update {
            it.copy(
                currentTab = StudioTab.IMAGE,
                imageSubTab = ImageSubTab.GENERATE,
                imageSteps = steps,
                imageCfg = cfg,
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

    // ==================== مدیریت مستقیم Google Gemini API (چند کلید پشتیبان) ====================

    fun openGeminiSettings() {
        _uiState.update {
            it.copy(
                isGeminiDialogOpen = true,
                geminiUsageStats = preferences.getNormalizedGeminiUsage()
            )
        }
    }

    fun closeGeminiSettings() {
        _uiState.update { it.copy(isGeminiDialogOpen = false) }
    }

    fun saveGeminiSettings(newSettings: GeminiSettings) {
        val keys = newSettings.resolvedKeys()
        val safeIdx = if (keys.isEmpty()) 0 else newSettings.activeKeyIndex.coerceIn(0, keys.lastIndex)
        val normalized = newSettings.copy(
            apiKeys = keys,
            activeKeyIndex = safeIdx,
            apiKey = keys.getOrElse(safeIdx) { "" }
        )
        preferences.saveGeminiSettings(normalized)

        val nextSelectedId = if (normalized.enabled && keys.isNotEmpty()) {
            GEMINI_DIRECT_SERVER_ID
        } else if (_uiState.value.selectedTextServerId == GEMINI_DIRECT_SERVER_ID) {
            _uiState.value.dynamicServers.lastOrNull { it.category == GeneratorCategory.TEXT }?.id
        } else {
            _uiState.value.selectedTextServerId
        }

        _uiState.update {
            it.copy(
                geminiSettings = normalized,
                selectedTextServerId = nextSelectedId
            )
        }
        emitMessage("✅ تنظیمات Google Gemini (${keys.size} کلید) ذخیره شد.")
    }

    fun selectGeminiDirectEngine() {
        val g = _uiState.value.geminiSettings
        val keys = g.resolvedKeys()
        if (keys.isEmpty()) {
            openGeminiSettings()
            emitMessage("ابتدا حداقل یک کلید API گوگل را وارد کنید.")
            return
        }
        val updated = g.copy(enabled = true)
        preferences.saveGeminiSettings(updated)
        _uiState.update {
            it.copy(
                geminiSettings = updated,
                selectedTextServerId = GEMINI_DIRECT_SERVER_ID
            )
        }
        val keyNum = updated.activeKeyIndex.coerceIn(0, keys.lastIndex) + 1
        emitMessage("✨ موتور چت روی Google Gemini (کلید $keyNum از ${keys.size}) قرار گرفت.")
    }

    fun fetchGeminiModelsList(apiKeyInput: String) {
        val keyToUse = apiKeyInput.trim().ifBlank { _uiState.value.geminiSettings.currentActiveKey() }
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingGeminiModels = true) }
            geminiClient.fetchAvailableModels(keyToUse).onSuccess { models ->
                val updated = _uiState.value.geminiSettings.copy(fetchedModels = models)
                preferences.saveGeminiSettings(updated)
                _uiState.update {
                    it.copy(
                        isFetchingGeminiModels = false,
                        geminiSettings = updated
                    )
                }
                emitMessage("✅ ${models.size} مدل فعال از گوگل دریافت شد.")
            }.onFailure { err ->
                _uiState.update { it.copy(isFetchingGeminiModels = false) }
                emitMessage(err.message ?: "خطا در دریافت لیست مدل‌های گوگل")
            }
        }
    }

    fun testGeminiConnection(apiKeyInput: String, modelInput: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingGeminiConnection = true) }
            geminiClient.testConnection(apiKeyInput, modelInput).onSuccess { tokens ->
                val newUsage = preferences.recordGeminiUsage(tokens)
                _uiState.update {
                    it.copy(
                        isTestingGeminiConnection = false,
                        geminiUsageStats = newUsage
                    )
                }
                emitMessage("✅ اتصال با این کلید برقرار است! ($tokens توکن مصرف شد)")
            }.onFailure { err ->
                _uiState.update { it.copy(isTestingGeminiConnection = false) }
                emitMessage(err.message ?: "اتصال به Gemini ناموفق بود.")
            }
        }
    }

    fun resetGeminiUsageStats() {
        val fresh = preferences.resetGeminiUsage()
        _uiState.update { it.copy(geminiUsageStats = fresh) }
        emitMessage("🔄 آمار مصرف توکن گوگل ریست شد.")
    }

    // ==================== مدیریت جلسات چت، حافظه و تنظیمات ====================

    fun createNewChatSession() {
        val current = _uiState.value.chatSessions
        val defaults = _uiState.value.appDefaultSettings
        val newSession = ChatSession(
            id = UUID.randomUUID().toString(),
            title = "گفتگوی جدید ${current.size + 1}",
            settings = ChatSettings(
                tone = defaults.defaultTone,
                contextMessagesCount = defaults.defaultContextCount,
                disableThinking = defaults.defaultDisableThinking
            )
        )
        val updated = listOf(newSession) + current
        _uiState.update {
            it.copy(
                chatSessions = updated,
                activeChatSessionId = newSession.id,
                chatMessages = emptyList(),
                chatError = null
            )
        }
        preferences.saveChatSessions(updated, newSession.id)
    }

    fun selectChatSession(sessionId: String) {
        val target = _uiState.value.chatSessions.find { it.id == sessionId } ?: return
        _uiState.update {
            it.copy(
                activeChatSessionId = target.id,
                chatMessages = target.messages,
                chatError = null
            )
        }
        preferences.saveChatSessions(_uiState.value.chatSessions, target.id)
    }

    fun deleteChatSession(sessionId: String) {
        val remaining = _uiState.value.chatSessions.filterNot { it.id == sessionId }
        if (remaining.isEmpty()) {
            createNewChatSession()
            return
        }
        val nextActive = if (_uiState.value.activeChatSessionId == sessionId) {
            remaining.first()
        } else {
            remaining.find { it.id == _uiState.value.activeChatSessionId } ?: remaining.first()
        }
        _uiState.update {
            it.copy(
                chatSessions = remaining,
                activeChatSessionId = nextActive.id,
                chatMessages = nextActive.messages
            )
        }
        preferences.saveChatSessions(remaining, nextActive.id)
    }

    fun renameChatSession(sessionId: String, newTitle: String) {
        val cleanTitle = newTitle.trim()
        if (cleanTitle.isBlank()) return
        val updated = _uiState.value.chatSessions.map {
            if (it.id == sessionId) it.copy(title = cleanTitle) else it
        }
        _uiState.update { it.copy(chatSessions = updated) }
        preferences.saveChatSessions(updated, _uiState.value.activeChatSessionId)
    }

    fun openAppSettings() {
        _uiState.update { it.copy(isAppSettingsOpen = true) }
    }

    fun closeAppSettings() {
        _uiState.update { it.copy(isAppSettingsOpen = false) }
    }

    fun saveAppDefaultSettings(newDefaults: AppDefaultSettings) {
        preferences.saveAppDefaultSettings(newDefaults)
        preferences.saveWebSearchEnabled(newDefaults.defaultWebSearch)
        _uiState.update {
            it.copy(
                appDefaultSettings = newDefaults,
                webSearchEnabled = newDefaults.defaultWebSearch,
                isAppSettingsOpen = false
            )
        }
        emitMessage("✅ تنظیمات پیش‌فرض برنامه ذخیره شد.")
    }

    fun clearAllChatSessions() {
        val defaults = _uiState.value.appDefaultSettings
        val fresh = ChatSession(
            id = UUID.randomUUID().toString(),
            title = "گفتگوی جدید ۱",
            settings = ChatSettings(
                tone = defaults.defaultTone,
                contextMessagesCount = defaults.defaultContextCount,
                disableThinking = defaults.defaultDisableThinking
            )
        )
        _uiState.update {
            it.copy(
                chatSessions = listOf(fresh),
                activeChatSessionId = fresh.id,
                chatMessages = emptyList(),
                isAppSettingsOpen = false
            )
        }
        preferences.saveChatSessions(listOf(fresh), fresh.id)
        emitMessage("🗑 تمام گفتگوها پاک شدند.")
    }

    fun openMemoryDialog() {
        _uiState.update { it.copy(isMemoryDialogOpen = true) }
    }

    fun closeMemoryDialog() {
        _uiState.update { it.copy(isMemoryDialogOpen = false) }
    }

    fun saveCategorizedMemory(newMemory: CategorizedMemory) {
        val trimmed = CategorizedMemory(
            personalInfo = newMemory.personalInfo.trim(),
            skillsAndTools = newMemory.skillsAndTools.trim(),
            responseRules = newMemory.responseRules.trim(),
            activeProjects = newMemory.activeProjects.trim()
        )
        preferences.saveCategorizedMemory(trimmed)
        _uiState.update {
            it.copy(
                categorizedMemory = trimmed,
                isMemoryDialogOpen = false
            )
        }
        emitMessage("✅ حافظه بخش‌بندی‌شده هوش مصنوعی ذخیره شد.")
    }

    fun openChatSettings() {
        _uiState.update { it.copy(isChatSettingsOpen = true) }
    }

    fun closeChatSettings() {
        _uiState.update { it.copy(isChatSettingsOpen = false) }
    }

    fun updateActiveChatSettings(newSettings: ChatSettings) {
        val s = _uiState.value
        val activeId = s.activeChatSessionId ?: return
        val updatedSessions = s.chatSessions.map { session ->
            if (session.id == activeId) session.copy(settings = newSettings) else session
        }
        _uiState.update {
            it.copy(
                chatSessions = updatedSessions,
                isChatSettingsOpen = false
            )
        }
        preferences.saveChatSessions(updatedSessions, activeId)
        emitMessage("✅ تنظیمات اختصاصی این چت ذخیره شد.")
    }

    private fun syncActiveSessionMessages(newMessages: List<ChatMessage>, firstUserPrompt: String? = null) {
        val s = _uiState.value
        val activeId = s.activeChatSessionId ?: return
        val updatedSessions = s.chatSessions.map { session ->
            if (session.id == activeId) {
                val updatedTitle = if (session.messages.isEmpty() && !firstUserPrompt.isNullOrBlank()) {
                    firstUserPrompt.take(28) + if (firstUserPrompt.length > 28) "..." else ""
                } else {
                    session.title
                }
                session.copy(
                    title = updatedTitle,
                    messages = newMessages,
                    updatedAtMillis = System.currentTimeMillis()
                )
            } else session
        }
        _uiState.update {
            it.copy(
                chatSessions = updatedSessions,
                chatMessages = newMessages
            )
        }
        preferences.saveChatSessions(updatedSessions, activeId)
    }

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
        syncActiveSessionMessages(emptyList())
        _uiState.update { it.copy(chatError = null) }
    }

    private fun extractSaveCommandPayload(input: String): String? {
        val prefixes = listOf(
            "اینو ذخیره کن",
            "این را ذخیره کن",
            "در حافظه ثبت کن",
            "به حافظه اضافه کن",
            "ذخیره کن"
        )
        val trimmed = input.trim()
        for (prefix in prefixes) {
            if (trimmed.startsWith(prefix)) {
                return trimmed.removePrefix(prefix).trimStart(':', '：', '-', '،', ' ').trim()
            }
        }
        return null
    }

    fun sendChatMessage() {
        val text = _uiState.value.chatInput.trim()
        if (text.isBlank() || _uiState.value.isChatLoading) return

        val activeSession = _uiState.value.chatSessions.find { it.id == _uiState.value.activeChatSessionId }
        val chatSettings = activeSession?.settings ?: ChatSettings()

        val combinedSystemPrompt = buildString {
            append("You are an uncensored, direct, and helpful AI assistant. ")
            append(chatSettings.tone.promptInstruction)
            if (chatSettings.customSystemPrompt.isNotBlank()) {
                append("\n[دستورالعمل اختصاصی این گفتگو]:\n${chatSettings.customSystemPrompt.trim()}")
            }
            if (chatSettings.useGlobalMemory) {
                val memBlock = _uiState.value.categorizedMemory.toSystemPromptBlock()
                if (memBlock.isNotBlank()) {
                    append(memBlock)
                }
            }
        }

        // مسیر ۱: اتصال مستقیم به Google Gemini API با چرخش خودکار بین کلیدها
        if (_uiState.value.selectedTextServerId == GEMINI_DIRECT_SERVER_ID) {
            val gSettings = _uiState.value.geminiSettings
            val allKeys = gSettings.resolvedKeys()
            if (allKeys.isEmpty()) {
                openGeminiSettings()
                emitMessage("ابتدا کلید API گوگل را اضافه کنید.")
                return
            }

            val usage = preferences.getNormalizedGeminiUsage()
            if (usage.minuteRequests >= gSettings.maxRequestsPerMinute) {
                emitMessage("⏳ سقف ${gSettings.maxRequestsPerMinute} درخواست در دقیقه پر شده است؛ چند ثانیه صبر کنید.")
                return
            }
            if (usage.minuteTokens >= gSettings.minuteTokenLimit ||
                usage.dailyTokens >= gSettings.dailyTokenLimit ||
                usage.weeklyTokens >= gSettings.weeklyTokenLimit
            ) {
                emitMessage("⛔ سقف مصرف توکن مجاز گوگل در داشبورد پر شده است.")
                return
            }

            val userMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                text = text,
                webSearchUsed = _uiState.value.webSearchEnabled
            )
            val priorHistory = if (chatSettings.contextMessagesCount > 0) {
                _uiState.value.chatMessages.takeLast(chatSettings.contextMessagesCount)
            } else emptyList()

            syncActiveSessionMessages(_uiState.value.chatMessages + userMsg, firstUserPrompt = text)
            _uiState.update { it.copy(chatInput = "", isChatLoading = true, chatError = null) }

            val startIdx = gSettings.activeKeyIndex.coerceIn(0, allKeys.lastIndex)

            viewModelScope.launch {
                val res = geminiClient.sendChatWithFallback(
                    apiKeys = allKeys,
                    startIndex = startIdx,
                    modelName = gSettings.modelName,
                    message = text,
                    history = priorHistory,
                    systemPrompt = combinedSystemPrompt,
                    webSearch = _uiState.value.webSearchEnabled,
                    temperature = chatSettings.temperature,
                    topP = chatSettings.topP,
                    maxTokens = chatSettings.maxTokens
                )
                res.onSuccess { gReply ->
                    val updatedUsage = preferences.recordGeminiUsage(gReply.totalTokensUsed)
                    val switched = gReply.usedKeyIndex != startIdx
                    val updatedSettings = if (switched) {
                        val s = gSettings.copy(
                            activeKeyIndex = gReply.usedKeyIndex,
                            apiKey = allKeys[gReply.usedKeyIndex]
                        )
                        preferences.saveGeminiSettings(s)
                        s
                    } else {
                        gSettings
                    }

                    val aiMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = gReply.reply,
                        webSearchUsed = gReply.webSearchUsed,
                        sources = gReply.sources
                    )
                    syncActiveSessionMessages(_uiState.value.chatMessages + aiMsg)
                    _uiState.update {
                        it.copy(
                            isChatLoading = false,
                            geminiSettings = updatedSettings,
                            geminiUsageStats = updatedUsage
                        )
                    }

                    if (switched) {
                        emitMessage("🔄 سهمیه کلید ${startIdx + 1} پر شد؛ ادامه گفتگو با کلید ${gReply.usedKeyIndex + 1} انجام شد.")
                    }

                    val minPct = if (updatedSettings.minuteTokenLimit > 0) (updatedUsage.minuteTokens * 100) / updatedSettings.minuteTokenLimit else 0
                    val dayPct = if (updatedSettings.dailyTokenLimit > 0) (updatedUsage.dailyTokens * 100) / updatedSettings.dailyTokenLimit else 0
                    val weekPct = if (updatedSettings.weeklyTokenLimit > 0) (updatedUsage.weeklyTokens * 100) / updatedSettings.weeklyTokenLimit else 0
                    if (minPct >= updatedSettings.minuteAlertPercent || dayPct >= updatedSettings.dailyAlertPercent || weekPct >= updatedSettings.weeklyAlertPercent) {
                        emitMessage("⚠️ هشدار: مصرف توکن Gemini به آستانه هشدار رسید!")
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isChatLoading = false,
                            chatError = err.message ?: "خطا در ارتباط با Google Gemini"
                        )
                    }
                }
            }
            return
        }

        // مسیر ۲: اتصال به سرورهای Kaggle / Colab
        val baseUrl = resolveTextBaseUrl() ?: return

        val memoryPayload = extractSaveCommandPayload(text)
        if (memoryPayload != null) {
            val userMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                text = text,
                webSearchUsed = false
            )
            val withUserMsgs = _uiState.value.chatMessages + userMsg
            syncActiveSessionMessages(withUserMsgs, firstUserPrompt = text)
            _uiState.update {
                it.copy(
                    chatInput = "",
                    isChatLoading = true,
                    chatError = null
                )
            }

            if (memoryPayload.isBlank()) {
                val warnMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = "⚠️ لطفاً بعد از دستور ذخیره، مطلب مورد نظرتان را بنویسید (مثلاً: «اینو ذخیره کن: من برنامه‌نویس کاتلین هستم»)."
                )
                syncActiveSessionMessages(_uiState.value.chatMessages + warnMsg)
                _uiState.update { it.copy(isChatLoading = false) }
                return
            }

            viewModelScope.launch {
                val res = apiClient.extractAndOrganizeMemory(baseUrl, memoryPayload)
                res.onSuccess { (category, editedFact) ->
                    val currentMem = _uiState.value.categorizedMemory
                    fun appendBullet(existing: String, item: String): String {
                        val bullet = "• $item"
                        return if (existing.isBlank()) bullet else "${existing.trim()}\n$bullet"
                    }

                    val (updatedMem, categoryFaLabel) = when (category) {
                        "personal" -> currentMem.copy(
                            personalInfo = appendBullet(currentMem.personalInfo, editedFact)
                        ) to "مشخصات فردی کاربر"
                        "skills" -> currentMem.copy(
                            skillsAndTools = appendBullet(currentMem.skillsAndTools, editedFact)
                        ) to "مهارت‌ها و ابزارها"
                        "projects" -> currentMem.copy(
                            activeProjects = appendBullet(currentMem.activeProjects, editedFact)
                        ) to "پروژه‌ها و کارهای جاری"
                        else -> currentMem.copy(
                            responseRules = appendBullet(currentMem.responseRules, editedFact)
                        ) to "قوانین پاسخ‌گویی"
                    }

                    preferences.saveCategorizedMemory(updatedMem)
                    val confirmReply = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = "✅ در حافظه دائمی ذخیره شد:\n• بخش: $categoryFaLabel\n• متن ثبت‌شده: «$editedFact»"
                    )
                    syncActiveSessionMessages(_uiState.value.chatMessages + confirmReply)
                    _uiState.update {
                        it.copy(
                            categorizedMemory = updatedMem,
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
            return
        }

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = text,
            webSearchUsed = _uiState.value.webSearchEnabled
        )
        val priorHistory = if (chatSettings.contextMessagesCount > 0) {
            _uiState.value.chatMessages.takeLast(chatSettings.contextMessagesCount)
        } else {
            emptyList()
        }
        val withUserMsgs = _uiState.value.chatMessages + userMsg

        syncActiveSessionMessages(withUserMsgs, firstUserPrompt = text)
        _uiState.update {
            it.copy(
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
                history = priorHistory,
                systemPrompt = combinedSystemPrompt,
                temperature = chatSettings.temperature,
                topP = chatSettings.topP,
                maxTokens = chatSettings.maxTokens,
                disableThinking = chatSettings.disableThinking
            )
            result.onSuccess { reply ->
                val aiMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply.reply,
                    webSearchUsed = reply.webSearchUsed,
                    sources = reply.sources
                )
                val finalMsgs = _uiState.value.chatMessages + aiMsg
                syncActiveSessionMessages(finalMsgs)
                _uiState.update {
                    it.copy(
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

    fun selectImageSubTab(subTab: ImageSubTab) {
        val activeImageModelId = _uiState.value.dynamicServers
            .find { it.id == _uiState.value.selectedImageServerId }?.modelId
        val (defaultSteps, defaultCfg) = defaultImageParamsForModel(
            modelId = activeImageModelId,
            isEdit = (subTab == ImageSubTab.EDIT)
        )
        _uiState.update {
            it.copy(
                imageSubTab = subTab,
                imageSteps = defaultSteps,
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
        val target = if (_uiState.value.imageSubTab == ImageSubTab.EDIT) "flux_edit" else "flux_generate"

        if (_uiState.value.selectedTextServerId == GEMINI_DIRECT_SERVER_ID) {
            val gSettings = _uiState.value.geminiSettings
            val allKeys = gSettings.resolvedKeys()
            if (allKeys.isEmpty()) {
                openGeminiSettings()
                emitMessage("ابتدا کلید API گوگل را اضافه کنید.")
                return
            }
            val sysHint = if (target == "flux_edit") {
                "Convert this Persian image-editing instruction into a precise English editing command. Output ONLY the English command with no extra text."
            } else {
                "You are an expert Persian-to-English photographic prompt engineer. Convert the Persian description into a rich, ultra-detailed English image prompt. Output ONLY the final English prompt with no explanation."
            }
            val startIdx = gSettings.activeKeyIndex.coerceIn(0, allKeys.lastIndex)
            viewModelScope.launch {
                _uiState.update { it.copy(isImageTranslating = true, imageError = null) }
                val res = geminiClient.sendChatWithFallback(
                    apiKeys = allKeys,
                    startIndex = startIdx,
                    modelName = gSettings.modelName,
                    message = persian,
                    history = emptyList(),
                    systemPrompt = sysHint,
                    webSearch = false,
                    temperature = 0.5f,
                    topP = 0.9f,
                    maxTokens = 350
                )
                res.onSuccess { gReply ->
                    val updatedUsage = preferences.recordGeminiUsage(gReply.totalTokensUsed)
                    _uiState.update {
                        it.copy(
                            imageEnglishPrompt = gReply.reply.trim(),
                            isImageTranslating = false,
                            geminiUsageStats = updatedUsage
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isImageTranslating = false,
                            imageError = err.message ?: "خطا در ترجمه پرامپت با Gemini"
                        )
                    }
                }
            }
            return
        }

        val textServerUrl = resolveTextBaseUrl() ?: return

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

        if (_uiState.value.selectedTextServerId == GEMINI_DIRECT_SERVER_ID) {
            val gSettings = _uiState.value.geminiSettings
            val allKeys = gSettings.resolvedKeys()
            if (allKeys.isEmpty()) {
                openGeminiSettings()
                emitMessage("ابتدا کلید API گوگل را اضافه کنید.")
                return
            }
            val startIdx = gSettings.activeKeyIndex.coerceIn(0, allKeys.lastIndex)
            viewModelScope.launch {
                _uiState.update { it.copy(isVideoTranslating = true, videoError = null) }
                val res = geminiClient.sendChatWithFallback(
                    apiKeys = allKeys,
                    startIndex = startIdx,
                    modelName = gSettings.modelName,
                    message = persian,
                    history = emptyList(),
                    systemPrompt = "Convert this Persian description into a dynamic, cinematic English video prompt describing motion and camera movement. Output ONLY the final English prompt with no explanation.",
                    webSearch = false,
                    temperature = 0.5f,
                    topP = 0.9f,
                    maxTokens = 350
                )
                res.onSuccess { gReply ->
                    val updatedUsage = preferences.recordGeminiUsage(gReply.totalTokensUsed)
                    _uiState.update {
                        it.copy(
                            videoEnglishPrompt = gReply.reply.trim(),
                            isVideoTranslating = false,
                            geminiUsageStats = updatedUsage
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isVideoTranslating = false,
                            videoError = err.message ?: "خطا در ترجمه پرامپت ویدئو با Gemini"
                        )
                    }
                }
            }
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
                    val activeImageModelId = _uiState.value.dynamicServers
                        .find { it.id == _uiState.value.selectedImageServerId }?.modelId
                    val (editSteps, editCfg) = defaultImageParamsForModel(activeImageModelId, isEdit = true)
                    _uiState.update {
                        it.copy(
                            isRecoveryOpen = false,
                            currentTab = StudioTab.IMAGE,
                            imageSubTab = ImageSubTab.EDIT,
                            imageSteps = editSteps,
                            imageCfg = editCfg,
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
            apiClient.normalizeBaseUrl(s.imageServerUrlInput.ifBlank { s.imageConnectedUrl }),
            apiClient.normalizeBaseUrl(s.videoServerUrlInput.ifBlank { s.videoConnectedUrl }),
            apiClient.normalizeBaseUrl(s.textServerUrlInput.ifBlank { s.textConnectedUrl })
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
