package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AiModelEntry
import com.example.data.AiModelPurpose
import com.example.data.GeneratorCategory
import com.example.data.ImageSubTab
import com.example.data.StudioTab
import com.example.data.VideoSubTab
import com.example.ui.components.AiModelEditorDialog
import com.example.ui.components.RecoveryGalleryOverlay
import com.example.ui.components.StudioBottomNav
import com.example.ui.components.StudioTopBar
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageStudioScreen
import com.example.ui.screens.NotebookStorage
import com.example.ui.screens.SavedNotebooksScreen
import com.example.ui.screens.VideoStudioScreen
import com.example.ui.theme.MobileAIStudioTheme
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.viewmodel.StudioViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#090D16")),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#090D16"))
        )
        setContent {
            MobileAIStudioTheme {
                MobileAIStudioApp()
            }
        }
    }
}

@Composable
fun MobileAIStudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = state.currentTab != StudioTab.HOME && !state.isRecoveryOpen) {
        viewModel.selectTab(StudioTab.HOME)
    }

    fun copyToClipboard(label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        coroutineScope.launch {
            snackbarHostState.showSnackbar(toastMessage)
        }
    }

    fun handleCopyModelCode(model: AiModelEntry) {
        if (model.pythonCode.isBlank()) {
            viewModel.notifyMessage("هنوز کد پایتونی برای «${model.name}» ذخیره نشده است؛ با لانگ کلیک گزینه ویرایش را بزنید.")
        } else {
            copyToClipboard(
                label = model.name,
                text = model.pythonCode,
                toastMessage = "✅ کد پایتون «${model.name}» کپی شد."
            )
        }
    }

    val (activeTabLabel, activeTabStatus, activeUrlInput) = when (state.currentTab) {
        StudioTab.CHAT -> Triple("چت و وب", state.textConnectionStatus, state.textServerUrlInput)
        StudioTab.VIDEO -> Triple("ویدئو", state.videoConnectionStatus, state.videoServerUrlInput)
        else -> Triple("تصویر", state.imageConnectionStatus, state.imageServerUrlInput)
    }
    val onActiveUrlChanged: (String) -> Unit = when (state.currentTab) {
        StudioTab.CHAT -> viewModel::updateTextServerUrlInput
        StudioTab.VIDEO -> viewModel::updateVideoServerUrlInput
        else -> viewModel::updateImageServerUrlInput
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
        ) {
            Scaffold(
                containerColor = StudioBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    StudioTopBar(
                        subtitleGpu = state.healthInfo.gpuName,
                        activeTabLabel = activeTabLabel,
                        activeTabStatus = activeTabStatus,
                        connectionStatus = state.connectionStatus,
                        isDrawerOpen = state.isConnectionDrawerOpen,
                        activeUrlInput = activeUrlInput,
                        connectionMessage = state.connectionMessage,
                        onToggleDrawer = viewModel::toggleConnectionDrawer,
                        onActiveUrlChanged = onActiveUrlChanged,
                        onTestAndConnect = { viewModel.connectActiveTabServer() }
                    )
                },
                bottomBar = {
                    StudioBottomNav(
                        currentTab = state.currentTab,
                        onSelectTab = viewModel::selectTab
                    )
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = StudioSurfaceElevated,
                            contentColor = StudioTextPrimary,
                            actionColor = StudioBlue,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                ) {
                    Crossfade(
                        targetState = state.currentTab,
                        animationSpec = tween(durationMillis = 180),
                        label = "studio_tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            StudioTab.HOME -> HomeScreen(
                                healthInfo = state.healthInfo,
                                bridgeIdea = state.bridgePersianIdea,
                                modelsCount = state.aiModels.size,
                                onAddNewModel = { viewModel.openNewModelDialog(AiModelPurpose.IMAGE_GENERATE) },
                                onBridgeIdeaChange = viewModel::updateBridgeIdea,
                                onOpenChat = { viewModel.selectTab(StudioTab.CHAT) },
                                onOpenImage = { viewModel.selectTab(StudioTab.IMAGE) },
                                onOpenVideo = { viewModel.selectTab(StudioTab.VIDEO) },
                                onOpenRecovery = viewModel::openRecoveryGallery,
                                onSendBridgeToImage = viewModel::sendBridgeToImage,
                                onSendBridgeToVideo = viewModel::sendBridgeToVideo
                            )

                            StudioTab.CHAT -> ChatScreen(
                                availableTextServers = state.dynamicServers.filter { it.category == GeneratorCategory.TEXT },
                                selectedTextServerId = state.selectedTextServerId,
                                onSelectTextServer = viewModel::selectActiveServer,
                                geminiSettings = state.geminiSettings,
                                geminiUsageStats = state.geminiUsageStats,
                                isGeminiDialogOpen = state.isGeminiDialogOpen,
                                isFetchingGeminiModels = state.isFetchingGeminiModels,
                                isTestingGeminiConnection = state.isTestingGeminiConnection,
                                onSelectGeminiEngine = viewModel::selectGeminiDirectEngine,
                                onOpenGeminiSettings = viewModel::openGeminiSettings,
                                onCloseGeminiSettings = viewModel::closeGeminiSettings,
                                onSaveGeminiSettings = viewModel::saveGeminiSettings,
                                onFetchGeminiModels = viewModel::fetchGeminiModelsList,
                                onTestGeminiConnection = viewModel::testGeminiConnection,
                                onResetGeminiUsage = viewModel::resetGeminiUsageStats,
                                chatSessions = state.chatSessions,
                                activeChatSessionId = state.activeChatSessionId,
                                onCreateNewChat = viewModel::createNewChatSession,
                                onSelectChatSession = viewModel::selectChatSession,
                                onDeleteChatSession = viewModel::deleteChatSession,
                                onRenameChatSession = viewModel::renameChatSession,
                                categorizedMemory = state.categorizedMemory,
                                isMemoryDialogOpen = state.isMemoryDialogOpen,
                                onOpenMemoryDialog = viewModel::openMemoryDialog,
                                onCloseMemoryDialog = viewModel::closeMemoryDialog,
                                onSaveCategorizedMemory = viewModel::saveCategorizedMemory,
                                isChatSettingsOpen = state.isChatSettingsOpen,
                                onOpenChatSettings = viewModel::openChatSettings,
                                onCloseChatSettings = viewModel::closeChatSettings,
                                onSaveChatSettings = viewModel::updateActiveChatSettings,
                                appDefaultSettings = state.appDefaultSettings,
                                isAppSettingsOpen = state.isAppSettingsOpen,
                                onOpenAppSettings = viewModel::openAppSettings,
                                onCloseAppSettings = viewModel::closeAppSettings,
                                onSaveAppDefaultSettings = viewModel::saveAppDefaultSettings,
                                onClearAllChatSessions = viewModel::clearAllChatSessions,
                                webSearchEnabled = state.webSearchEnabled,
                                chatInput = state.chatInput,
                                messages = state.chatMessages,
                                isLoading = state.isChatLoading,
                                errorMessage = state.chatError,
                                onToggleWebSearch = viewModel::toggleWebSearch,
                                onChatInputChange = viewModel::updateChatInput,
                                onSend = viewModel::sendChatMessage,
                                onClearChat = viewModel::clearChat,
                                onCopyText = { txt ->
                                    copyToClipboard(
                                        label = "Chat Reply",
                                        text = txt,
                                        toastMessage = context.getString(R.string.chat_copied_msg)
                                    )
                                },
                                textModels = state.aiModels.filter { it.purpose == AiModelPurpose.TEXT },
                                selectedTextModelId = state.selectedTextModelId,
                                onSelectTextModel = viewModel::selectAiModel,
                                onEditModel = viewModel::openEditModelDialog,
                                onCopyModelCode = ::handleCopyModelCode,
                                onAddNewTextModel = { viewModel.openNewModelDialog(AiModelPurpose.TEXT) },
                                serverUrlInput = state.textServerUrlInput,
                                connectionStatus = state.textConnectionStatus,
                                onServerUrlChange = viewModel::updateTextServerUrlInput,
                                onConnectServer = { viewModel.connectTabServer(StudioTab.CHAT) }
                            )

                            StudioTab.IMAGE -> ImageStudioScreen(
                                subTab = state.imageSubTab,
                                persianPrompt = state.imagePersianPrompt,
                                englishPrompt = state.imageEnglishPrompt,
                                isTranslating = state.isImageTranslating,
                                referenceImage = state.editReferenceImage,
                                maxDim = state.imageMaxDim,
                                steps = state.imageSteps,
                                cfg = state.imageCfg,
                                jobState = state.imageJob,
                                errorMessage = state.imageError,
                                isBusyTransfer = state.isDownloadingMedia,
                                onSelectSubTab = viewModel::selectImageSubTab,
                                onPersianPromptChange = viewModel::updateImagePersianPrompt,
                                onEnglishPromptChange = viewModel::updateImageEnglishPrompt,
                                onTranslatePrompt = viewModel::translateImagePrompt,
                                onImagePicked = viewModel::onEditImagePicked,
                                onClearReferenceImage = viewModel::clearEditReferenceImage,
                                onMaxDimChange = viewModel::updateImageMaxDim,
                                onStepsChange = viewModel::updateImageSteps,
                                onCfgChange = viewModel::updateImageCfg,
                                onStartJob = viewModel::startImageJob,
                                onCancelJob = viewModel::cancelImagePolling,
                                onDownloadImage = { url, name ->
                                    viewModel.downloadMedia(url, name, isVideo = false)
                                },
                                onSendToEdit = viewModel::sendRemoteImageToEdit,
                                onSendToVideo = viewModel::sendRemoteImageToVideo,
                                aspectRatio = state.imageAspectRatio,
                                onAspectRatioChange = viewModel::updateImageAspectRatio,
                                onOpenSavedNotebook = { model ->
                                    val savedUrl = NotebookStorage.findUrlForModel(context, model.id)
                                    if (!savedUrl.isNullOrBlank()) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(savedUrl)))
                                        }.onFailure {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("آدرس نوت‌بوک معتبر نیست")
                                            }
                                        }
                                    } else {
                                        viewModel.selectTab(StudioTab.NOTEBOOKS)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("لینک نوت‌بوک ${model.name} هنوز ذخیره نشده است؛ اینجا اضافه کنید.")
                                        }
                                    }
                                },
                                imageModels = state.aiModels,
                                selectedModelId = if (state.imageSubTab == ImageSubTab.EDIT) {
                                    state.selectedImageEditModelId
                                } else {
                                    state.selectedImageGenerateModelId
                                },
                                onSelectModel = viewModel::selectAiModel,
                                onEditModel = viewModel::openEditModelDialog,
                                onCopyModelCode = ::handleCopyModelCode,
                                onAddNewModel = { purpose -> viewModel.openNewModelDialog(purpose) },
                                serverUrlInput = state.imageServerUrlInput,
                                connectionStatus = state.imageConnectionStatus,
                                onServerUrlChange = viewModel::updateImageServerUrlInput,
                                onConnectServer = { viewModel.connectTabServer(StudioTab.IMAGE) }
                            )

                            StudioTab.VIDEO -> VideoStudioScreen(
                                subTab = state.videoSubTab,
                                persianPrompt = state.videoPersianPrompt,
                                englishPrompt = state.videoEnglishPrompt,
                                isTranslating = state.isVideoTranslating,
                                startFrame = state.videoStartFrame,
                                durationSeconds = state.videoDurationSeconds,
                                aspectRatio = state.videoAspectRatio,
                                jobState = state.videoJob,
                                errorMessage = state.videoError,
                                isBusyTransfer = state.isDownloadingMedia,
                                onSelectSubTab = viewModel::selectVideoSubTab,
                                onPersianPromptChange = viewModel::updateVideoPersianPrompt,
                                onEnglishPromptChange = viewModel::updateVideoEnglishPrompt,
                                onTranslatePrompt = viewModel::translateVideoPrompt,
                                onFramePicked = viewModel::onVideoFramePicked,
                                onClearStartFrame = viewModel::clearVideoStartFrame,
                                onDurationChange = viewModel::updateVideoDuration,
                                onAspectRatioChange = viewModel::updateVideoAspectRatio,
                                onStartVideoJob = viewModel::startVideoJob,
                                onCancelJob = viewModel::cancelVideoPolling,
                                onDownloadMp4 = { url, name ->
                                    viewModel.downloadMedia(url, name, isVideo = true)
                                },
                                videoModels = state.aiModels,
                                selectedModelId = if (state.videoSubTab == VideoSubTab.IMAGE_TO_VIDEO) {
                                    state.selectedVideoI2vModelId
                                } else {
                                    state.selectedVideoT2vModelId
                                },
                                onSelectModel = viewModel::selectAiModel,
                                onEditModel = viewModel::openEditModelDialog,
                                onCopyModelCode = ::handleCopyModelCode,
                                onAddNewModel = { purpose -> viewModel.openNewModelDialog(purpose) },
                                serverUrlInput = state.videoServerUrlInput,
                                connectionStatus = state.videoConnectionStatus,
                                onServerUrlChange = viewModel::updateVideoServerUrlInput,
                                onConnectServer = { viewModel.connectTabServer(StudioTab.VIDEO) }
                            )

                            StudioTab.NOTEBOOKS -> SavedNotebooksScreen(
                                aiModels = state.aiModels,
                                onAddNewModel = { viewModel.openNewModelDialog(AiModelPurpose.IMAGE_GENERATE) }
                            )
                        }
                    }
                }
            }

            if (state.isRecoveryOpen) {
                RecoveryGalleryOverlay(
                    outputs = state.recoveryOutputs,
                    isLoading = state.isRecoveryLoading,
                    errorMessage = state.recoveryError,
                    isBusyTransfer = state.isDownloadingMedia,
                    onRefresh = viewModel::refreshRecoveryOutputs,
                    onClose = viewModel::closeRecoveryGallery,
                    onDownload = { item ->
                        viewModel.downloadMedia(item.url, item.fileName, isVideo = item.isVideo)
                    },
                    onSendImageToEdit = viewModel::sendRemoteImageToEdit,
                    onSendImageToVideo = viewModel::sendRemoteImageToVideo,
                    onOpenVideoInStudio = viewModel::openVideoOutputInStudio,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (state.isModelEditorOpen) {
                AiModelEditorDialog(
                    initialModel = state.editingModel,
                    defaultPurpose = state.defaultNewModelPurpose,
                    onDismiss = viewModel::closeModelEditorDialog,
                    onSave = viewModel::saveAiModel,
                    onDelete = viewModel::deleteAiModel
                )
            }
        }
    }
}
