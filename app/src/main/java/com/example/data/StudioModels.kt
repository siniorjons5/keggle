package com.example.data

const val GEMINI_DIRECT_SERVER_ID = "google_gemini_direct_api"

enum class StudioTab {
    HOME,
    CHAT,
    IMAGE,
    VIDEO,
    NOTEBOOKS
}

enum class ConnectionStatus {
    DISCONNECTED,
    CHECKING,
    CONNECTED
}

enum class ModelLoadSource {
    HUGGINGFACE_DOWNLOAD,
    KAGGLE_PRIVATE
}

enum class AiModelPurpose(val label: String, val category: GeneratorCategory) {
    TEXT("متن و چت", GeneratorCategory.TEXT),
    IMAGE_GENERATE("تولید عکس", GeneratorCategory.IMAGE),
    IMAGE_EDIT("ویرایش عکس", GeneratorCategory.IMAGE),
    VIDEO_T2V("ویدئو از متن", GeneratorCategory.VIDEO),
    VIDEO_I2V("ویدئو از تصویر", GeneratorCategory.VIDEO)
}

data class AiModelEntry(
    val id: String,
    val name: String,
    val purpose: AiModelPurpose,
    val pythonCode: String = "",
    val description: String = "",
    val defaultSteps: Int = 28,
    val defaultCfg: Float = 4.0f,
    val isCustom: Boolean = false
)

enum class ImageSubTab {
    GENERATE,
    EDIT
}

enum class VideoSubTab {
    TEXT_TO_VIDEO,
    IMAGE_TO_VIDEO
}

enum class JobPhase {
    IDLE,
    SUBMITTING,
    RUNNING,
    COMPLETED,
    FAILED
}

enum class AiTone(val label: String, val promptInstruction: String) {
    DEFAULT("عادی و متعادل", "Respond clearly, directly, and naturally in the user's language."),
    PROFESSIONAL("رسمی و تخصصی", "Use a formal, academic, and technically precise tone."),
    FRIENDLY("صمیمی و محاوره‌ای", "Use a warm, friendly, and conversational Persian tone."),
    CONCISE("کوتاه و خلاصه", "Be extremely concise, direct, and to the point without extra filler.")
}

data class CategorizedMemory(
    val personalInfo: String = "",
    val skillsAndTools: String = "",
    val responseRules: String = "",
    val activeProjects: String = ""
) {
    fun isNotEmpty(): Boolean {
        return personalInfo.isNotBlank() ||
            skillsAndTools.isNotBlank() ||
            responseRules.isNotBlank() ||
            activeProjects.isNotBlank()
    }

    fun toSystemPromptBlock(): String {
        if (!isNotEmpty()) return ""
        return buildString {
            append("\n[حافظه دائمی و پروفایل کاربر - در موقعیت‌های مناسب مانند احوال‌پرسی با نام کاربر یا ارائه راهکارهای فنی از این اطلاعات به صورت کاملاً طبیعی و بدون تکرار ماشینی استفاده کن]:\n")
            if (personalInfo.isNotBlank()) {
                append("- مشخصات فردی کاربر:\n${personalInfo.trim()}\n")
            }
            if (skillsAndTools.isNotBlank()) {
                append("- مهارت‌ها، زبان‌ها و ابزارها:\n${skillsAndTools.trim()}\n")
            }
            if (responseRules.isNotBlank()) {
                append("- قوانین و ترجیحات پاسخ‌گویی:\n${responseRules.trim()}\n")
            }
            if (activeProjects.isNotBlank()) {
                append("- پروژه‌ها و کارهای جاری:\n${activeProjects.trim()}\n")
            }
        }.trimEnd()
    }
}

data class GeminiSettings(
    val enabled: Boolean = false,
    val apiKey: String = "",
    val apiKeys: List<String> = emptyList(),
    val activeKeyIndex: Int = 0,
    val modelName: String = "gemini-3.5-flash-lite",
    val fetchedModels: List<String> = emptyList(),
    val maxRequestsPerMinute: Int = 10,
    val minuteTokenLimit: Int = 2500,
    val minuteAlertPercent: Int = 90,
    val dailyTokenLimit: Int = 5000,
    val dailyAlertPercent: Int = 90,
    val weeklyTokenLimit: Int = 10000,
    val weeklyAlertPercent: Int = 90
) {
    fun resolvedKeys(): List<String> {
        val cleaned = apiKeys.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (cleaned.isNotEmpty()) return cleaned
        val single = apiKey.trim()
        return if (single.isNotBlank()) listOf(single) else emptyList()
    }

    fun currentActiveKey(): String {
        val list = resolvedKeys()
        if (list.isEmpty()) return ""
        val safeIdx = activeKeyIndex.coerceIn(0, list.lastIndex)
        return list[safeIdx]
    }
}

data class GeminiUsageStats(
    val minuteTokens: Int = 0,
    val minuteRequests: Int = 0,
    val minuteWindowStartMillis: Long = System.currentTimeMillis(),
    val dailyTokens: Int = 0,
    val dailyRequests: Int = 0,
    val dayKey: Int = 0,
    val weeklyTokens: Int = 0,
    val weeklyRequests: Int = 0,
    val weekKey: Int = 0
)

data class ChatSettings(
    val customSystemPrompt: String = "",
    val tone: AiTone = AiTone.DEFAULT,
    val contextMessagesCount: Int = 8,
    val useGlobalMemory: Boolean = true,
    val temperature: Float = 0.7f,
    val topP: Float = 0.9f,
    val maxTokens: Int = 750,
    val disableThinking: Boolean = false
)

data class AppDefaultSettings(
    val defaultTone: AiTone = AiTone.DEFAULT,
    val defaultContextCount: Int = 8,
    val defaultWebSearch: Boolean = true,
    val defaultDisableThinking: Boolean = false
)

data class ChatSession(
    val id: String,
    val title: String,
    val messages: List<ChatMessage> = emptyList(),
    val settings: ChatSettings = ChatSettings(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class DynamicServer(
    val id: String,
    val serverNumber: Int,
    val category: GeneratorCategory,
    val modelId: String,
    val modelName: String,
    val useGpu: Boolean,
    val url: String
) {
    fun getBadgeTitle(): String {
        val hw = if (useGpu) "GPU" else "CPU"
        val shortName = modelName.substringAfter("|").substringBefore("(").trim()
        return "$shortName +$hw"
    }
}

data class HealthInfo(
    val ok: Boolean = true,
    val gpuName: String = "GPU T4 x2",
    val vramText: String = "30GB VRAM",
    val ramText: String = "30GB RAM",
    val message: String = ""
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val webSearchUsed: Boolean = false,
    val sources: List<String> = emptyList(),
    val timestampMillis: Long = System.currentTimeMillis()
)

data class PickedImage(
    val bytes: ByteArray,
    val fileName: String,
    val width: Int,
    val height: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickedImage) return false
        return fileName == other.fileName && width == other.width && height == other.height && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + fileName.hashCode()
        result = 31 * result + height
        return result
    }
}

data class ActiveJobState(
    val jobId: String? = null,
    val phase: JobPhase = JobPhase.IDLE,
    val progress: Float = 0f,
    val statusText: String = "",
    val resultUrl: String? = null,
    val errorText: String? = null
)

data class ServerOutputItem(
    val id: String,
    val fileName: String,
    val url: String,
    val isVideo: Boolean,
    val sizeLabel: String = "",
    val createdAtLabel: String = ""
)

data class StudioUiState(
    val currentTab: StudioTab = StudioTab.HOME,

    val dynamicServers: List<DynamicServer> = emptyList(),
    val selectedTextServerId: String? = null,
    val selectedImageServerId: String? = null,
    val selectedVideoServerId: String? = null,

    val aiModels: List<AiModelEntry> = emptyList(),
    val selectedTextModelId: String? = null,
    val selectedImageGenerateModelId: String? = null,
    val selectedImageEditModelId: String? = null,
    val selectedVideoT2vModelId: String? = null,
    val selectedVideoI2vModelId: String? = null,
    val isModelEditorOpen: Boolean = false,
    val editingModel: AiModelEntry? = null,
    val defaultNewModelPurpose: AiModelPurpose = AiModelPurpose.IMAGE_GENERATE,

    val pendingServerUrlInput: String = "",
    val isVerifyingServerUrl: Boolean = false,

    val textServerUrlInput: String = "",
    val imageServerUrlInput: String = "",
    val videoServerUrlInput: String = "",
    val textConnectedUrl: String = "",
    val imageConnectedUrl: String = "",
    val videoConnectedUrl: String = "",

    val textConnectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val imageConnectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val videoConnectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,

    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val isConnectionDrawerOpen: Boolean = false,
    val connectionMessage: String? = null,
    val healthInfo: HealthInfo = HealthInfo(),

    val bridgePersianIdea: String = "",

    val chatSessions: List<ChatSession> = emptyList(),
    val activeChatSessionId: String? = null,
    val categorizedMemory: CategorizedMemory = CategorizedMemory(),
    val isMemoryDialogOpen: Boolean = false,
    val isChatSettingsOpen: Boolean = false,

    val appDefaultSettings: AppDefaultSettings = AppDefaultSettings(),
    val isAppSettingsOpen: Boolean = false,

    val geminiSettings: GeminiSettings = GeminiSettings(),
    val geminiUsageStats: GeminiUsageStats = GeminiUsageStats(),
    val isGeminiDialogOpen: Boolean = false,
    val isFetchingGeminiModels: Boolean = false,
    val isTestingGeminiConnection: Boolean = false,

    val webSearchEnabled: Boolean = true,
    val chatInput: String = "",
    val chatMessages: List<ChatMessage> = emptyList(),
    val isChatLoading: Boolean = false,
    val chatError: String? = null,

    val imageSubTab: ImageSubTab = ImageSubTab.GENERATE,
    val imagePersianPrompt: String = "",
    val imageEnglishPrompt: String = "",
    val isImageTranslating: Boolean = false,
    val editReferenceImage: PickedImage? = null,
    val imageMaxDim: Int = 1024,
    val imageAspectRatio: String = "9:16",
    val imageSteps: Int = 20,
    val imageCfg: Float = 3.5f,
    val imageJob: ActiveJobState = ActiveJobState(),
    val imageError: String? = null,

    val videoSubTab: VideoSubTab = VideoSubTab.TEXT_TO_VIDEO,
    val videoPersianPrompt: String = "",
    val videoEnglishPrompt: String = "",
    val isVideoTranslating: Boolean = false,
    val videoStartFrame: PickedImage? = null,
    val videoDurationSeconds: Int = 5,
    val videoAspectRatio: String = "9:16",
    val videoJob: ActiveJobState = ActiveJobState(),
    val videoError: String? = null,

    val isRecoveryOpen: Boolean = false,
    val isRecoveryLoading: Boolean = false,
    val recoveryOutputs: List<ServerOutputItem> = emptyList(),
    val recoveryError: String? = null,

    val isDownloadingMedia: Boolean = false
)
