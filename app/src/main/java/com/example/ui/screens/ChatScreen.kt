package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AiTone
import com.example.data.AppDefaultSettings
import com.example.data.CategorizedMemory
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.ChatSettings
import com.example.data.DynamicServer
import com.example.data.GEMINI_DIRECT_SERVER_ID
import com.example.data.GeminiSettings
import com.example.data.GeminiUsageStats
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioErrorBanner
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBlueContainer
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceInput
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun ChatScreen(
    availableTextServers: List<DynamicServer>,
    selectedTextServerId: String?,
    onSelectTextServer: (DynamicServer) -> Unit,
    geminiSettings: GeminiSettings,
    geminiUsageStats: GeminiUsageStats,
    isGeminiDialogOpen: Boolean,
    isFetchingGeminiModels: Boolean,
    isTestingGeminiConnection: Boolean,
    onSelectGeminiEngine: () -> Unit,
    onOpenGeminiSettings: () -> Unit,
    onCloseGeminiSettings: () -> Unit,
    onSaveGeminiSettings: (GeminiSettings) -> Unit,
    onFetchGeminiModels: (String) -> Unit,
    onTestGeminiConnection: (String, String) -> Unit,
    onResetGeminiUsage: () -> Unit,
    chatSessions: List<ChatSession>,
    activeChatSessionId: String?,
    onCreateNewChat: () -> Unit,
    onSelectChatSession: (String) -> Unit,
    onDeleteChatSession: (String) -> Unit,
    onRenameChatSession: (String, String) -> Unit,
    categorizedMemory: CategorizedMemory,
    isMemoryDialogOpen: Boolean,
    onOpenMemoryDialog: () -> Unit,
    onCloseMemoryDialog: () -> Unit,
    onSaveCategorizedMemory: (CategorizedMemory) -> Unit,
    isChatSettingsOpen: Boolean,
    onOpenChatSettings: () -> Unit,
    onCloseChatSettings: () -> Unit,
    onSaveChatSettings: (ChatSettings) -> Unit,
    appDefaultSettings: AppDefaultSettings,
    isAppSettingsOpen: Boolean,
    onOpenAppSettings: () -> Unit,
    onCloseAppSettings: () -> Unit,
    onSaveAppDefaultSettings: (AppDefaultSettings) -> Unit,
    onClearAllChatSessions: () -> Unit,
    webSearchEnabled: Boolean,
    chatInput: String,
    messages: List<ChatMessage>,
    isLoading: Boolean,
    errorMessage: String?,
    onToggleWebSearch: (Boolean) -> Unit,
    onChatInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onClearChat: () -> Unit,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val activeSession = chatSessions.find { it.id == activeChatSessionId } ?: chatSessions.firstOrNull()

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (isGeminiDialogOpen) {
        GeminiSettingsDialog(
            currentSettings = geminiSettings,
            usageStats = geminiUsageStats,
            isFetchingModels = isFetchingGeminiModels,
            isTestingConnection = isTestingGeminiConnection,
            onDismiss = onCloseGeminiSettings,
            onSave = onSaveGeminiSettings,
            onFetchModels = onFetchGeminiModels,
            onTestConnection = onTestGeminiConnection,
            onResetUsage = onResetGeminiUsage
        )
    }

    if (isAppSettingsOpen) {
        AppSettingsDialog(
            currentDefaults = appDefaultSettings,
            onDismiss = onCloseAppSettings,
            onSave = onSaveAppDefaultSettings,
            onClearAllChats = onClearAllChatSessions
        )
    }

    if (isChatSettingsOpen && activeSession != null) {
        PerChatSettingsDialog(
            currentTitle = activeSession.title,
            currentSettings = activeSession.settings,
            onDismiss = onCloseChatSettings,
            onRename = { newTitle -> onRenameChatSession(activeSession.id, newTitle) },
            onResetDefaults = { onSaveChatSettings(ChatSettings()) },
            onSave = onSaveChatSettings
        )
    }

    if (isMemoryDialogOpen) {
        CategorizedMemoryDialog(
            currentMemory = categorizedMemory,
            onDismiss = onCloseMemoryDialog,
            onSave = onSaveCategorizedMemory
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ردیف اول: نوار مدیریت چت‌ها
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onCreateNewChat() },
                shape = RoundedCornerShape(12.dp),
                color = StudioBlue.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, StudioBlue)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(16.dp))
                    Text(
                        text = "چت جدید",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioBlue
                    )
                }
            }

            val hasCustomSettings = activeSession?.settings?.customSystemPrompt?.isNotBlank() == true ||
                activeSession?.settings?.tone != AiTone.DEFAULT
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenChatSettings() },
                shape = RoundedCornerShape(12.dp),
                color = if (hasCustomSettings) StudioEmerald.copy(alpha = 0.22f) else StudioSurface,
                border = BorderStroke(1.dp, if (hasCustomSettings) StudioEmerald else StudioBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = if (hasCustomSettings) StudioEmerald else StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "تنظیمات چت",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (hasCustomSettings) StudioEmerald else StudioTextSecondary
                    )
                }
            }

            val hasMemory = categorizedMemory.isNotEmpty()
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenMemoryDialog() },
                shape = RoundedCornerShape(12.dp),
                color = if (hasMemory) StudioPurple.copy(alpha = 0.22f) else StudioSurface,
                border = BorderStroke(1.dp, if (hasMemory) StudioPurple else StudioBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = if (hasMemory) StudioPurple else StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (hasMemory) "حافظه فعال" else "حافظه",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (hasMemory) StudioPurple else StudioTextSecondary
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenAppSettings() },
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = StudioAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "پیش‌فرض‌ها",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioTextSecondary
                    )
                }
            }

            chatSessions.forEach { session ->
                val isCurrent = session.id == activeChatSessionId
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectChatSession(session.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCurrent) StudioSurfaceElevated else StudioSurface,
                    border = BorderStroke(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = if (isCurrent) StudioAmber else StudioBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = if (isCurrent) StudioAmber else StudioTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isCurrent) StudioTextPrimary else StudioTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 120.dp)
                        )
                        if (chatSessions.size > 1) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "حذف گفتگو",
                                tint = StudioTextSecondary.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { onDeleteChatSession(session.id) }
                            )
                        }
                    }
                }
            }
        }

        // ردیف دوم: نوار انتخاب سریع موتورهای چت
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isGeminiSelected = selectedTextServerId == GEMINI_DIRECT_SERVER_ID
            val allKeys = geminiSettings.resolvedKeys()
            val keyBadge = if (allKeys.size > 1) {
                " • کلید ${geminiSettings.activeKeyIndex.coerceIn(0, allKeys.lastIndex) + 1}/${allKeys.size}"
            } else ""

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectGeminiEngine() },
                shape = RoundedCornerShape(12.dp),
                color = if (isGeminiSelected) StudioBlue.copy(alpha = 0.24f) else StudioSurface,
                border = BorderStroke(
                    width = if (isGeminiSelected) 1.5.dp else 1.dp,
                    color = if (isGeminiSelected) StudioBlue else StudioBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isGeminiSelected) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (isGeminiSelected) StudioBlue else StudioAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (allKeys.isNotEmpty()) {
                            "✨ Gemini (${geminiSettings.modelName}$keyBadge)"
                        } else {
                            "✨ Gemini API"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isGeminiSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isGeminiSelected) StudioTextPrimary else StudioTextSecondary
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(StudioSurfaceElevated)
                            .clickable { onOpenGeminiSettings() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "تنظیمات Gemini API",
                            tint = StudioTextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            availableTextServers.forEach { srv ->
                val isSelected = srv.id == selectedTextServerId ||
                    (selectedTextServerId == null && srv == availableTextServers.last())
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTextServer(srv) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) StudioEmerald.copy(alpha = 0.20f) else StudioSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) StudioEmerald else StudioBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = if (isSelected) StudioEmerald else StudioTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = srv.getBadgeTitle(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) StudioTextPrimary else StudioTextSecondary
                        )
                    }
                }
            }
        }

        // Live Web Search Toggle Header Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = StudioSurface,
            border = BorderStroke(
                1.dp,
                if (webSearchEnabled) StudioBlue.copy(alpha = 0.55f) else StudioBorder
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (webSearchEnabled) StudioBlue.copy(alpha = 0.18f)
                                else StudioSurfaceElevated
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = if (webSearchEnabled) StudioBlue else StudioTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "🌐 ${stringResource(R.string.chat_web_search_toggle)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioTextPrimary
                        )
                        Text(
                            text = stringResource(
                                if (webSearchEnabled) R.string.chat_web_search_active
                                else R.string.chat_web_search_inactive
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (webSearchEnabled) StudioEmerald else StudioTextSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("chat_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.chat_clear_cd),
                                tint = StudioTextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Switch(
                        checked = webSearchEnabled,
                        onCheckedChange = onToggleWebSearch,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = StudioBlue,
                            uncheckedThumbColor = StudioTextSecondary,
                            uncheckedTrackColor = StudioSurfaceInput,
                            uncheckedBorderColor = StudioBorder
                        ),
                        modifier = Modifier.testTag("web_search_switch")
                    )
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            StudioErrorBanner(message = errorMessage)
        }

        // Message History Bubble View
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty() && !isLoading) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(StudioBlue.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StudioBlue,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.chat_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.chat_empty_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubbleItem(
                            message = msg,
                            onCopy = { onCopyText(msg.text) }
                        )
                    }

                    if (isLoading) {
                        item(key = "typing_indicator") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = StudioSurface,
                                    border = BorderStroke(1.dp, StudioBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(15.dp),
                                            strokeWidth = 2.dp,
                                            color = StudioBlue
                                        )
                                        Text(
                                            text = stringResource(R.string.chat_typing),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Chat Input Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = onChatInputChange,
                    maxLines = 4,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.chat_input_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioTextSecondary.copy(alpha = 0.7f)
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioBlue,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = StudioBlue
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )

                val canSend = chatInput.isNotBlank() && !isLoading
                IconButton(
                    onClick = onSend,
                    enabled = canSend,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (canSend) StudioBlue else StudioSurfaceElevated)
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.chat_send_cd),
                        tint = if (canSend) Color.White else StudioTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiSettingsDialog(
    currentSettings: GeminiSettings,
    usageStats: GeminiUsageStats,
    isFetchingModels: Boolean,
    isTestingConnection: Boolean,
    onDismiss: () -> Unit,
    onSave: (GeminiSettings) -> Unit,
    onFetchModels: (String) -> Unit,
    onTestConnection: (String, String) -> Unit,
    onResetUsage: () -> Unit
) {
    var enabledDraft by remember(currentSettings) { mutableStateOf(currentSettings.enabled) }
    val keysListDraft = remember(currentSettings) {
        mutableStateListOf<String>().apply { addAll(currentSettings.resolvedKeys()) }
    }
    var activeIdxDraft by remember(currentSettings) {
        mutableStateOf(
            if (currentSettings.resolvedKeys().isEmpty()) 0
            else currentSettings.activeKeyIndex.coerceIn(0, currentSettings.resolvedKeys().lastIndex)
        )
    }
    var newKeyInput by remember { mutableStateOf("") }
    var isNewKeyVisible by remember { mutableStateOf(false) }

    var modelNameDraft by remember(currentSettings) { mutableStateOf(currentSettings.modelName) }
    var rpmDraft by remember(currentSettings) { mutableStateOf(currentSettings.maxRequestsPerMinute.toString()) }

    var minLimitDraft by remember(currentSettings) { mutableStateOf(currentSettings.minuteTokenLimit.toString()) }
    var minAlertDraft by remember(currentSettings) { mutableStateOf(currentSettings.minuteAlertPercent.toString()) }

    var dayLimitDraft by remember(currentSettings) { mutableStateOf(currentSettings.dailyTokenLimit.toString()) }
    var dayAlertDraft by remember(currentSettings) { mutableStateOf(currentSettings.dailyAlertPercent.toString()) }

    var weekLimitDraft by remember(currentSettings) { mutableStateOf(currentSettings.weeklyTokenLimit.toString()) }
    var weekAlertDraft by remember(currentSettings) { mutableStateOf(currentSettings.weeklyAlertPercent.toString()) }

    fun maskKey(k: String): String {
        return if (k.length <= 10) "••••••" else "${k.take(6)}••••••${k.takeLast(4)}"
    }

    fun buildCurrentDraft(): GeminiSettings {
        val pending = newKeyInput.trim()
        val combined = if (pending.isNotBlank() && !keysListDraft.contains(pending)) {
            keysListDraft.toList() + pending
        } else {
            keysListDraft.toList()
        }
        val safeIdx = if (combined.isEmpty()) 0 else activeIdxDraft.coerceIn(0, combined.lastIndex)
        return GeminiSettings(
            enabled = enabledDraft,
            apiKey = combined.getOrElse(safeIdx) { "" },
            apiKeys = combined,
            activeKeyIndex = safeIdx,
            modelName = modelNameDraft.trim().ifBlank { "gemini-3.5-flash-lite" },
            fetchedModels = currentSettings.fetchedModels,
            maxRequestsPerMinute = rpmDraft.toIntOrNull()?.coerceIn(1, 120) ?: currentSettings.maxRequestsPerMinute,
            minuteTokenLimit = minLimitDraft.toIntOrNull()?.coerceAtLeast(100) ?: currentSettings.minuteTokenLimit,
            minuteAlertPercent = minAlertDraft.toIntOrNull()?.coerceIn(10, 100) ?: currentSettings.minuteAlertPercent,
            dailyTokenLimit = dayLimitDraft.toIntOrNull()?.coerceAtLeast(500) ?: currentSettings.dailyTokenLimit,
            dailyAlertPercent = dayAlertDraft.toIntOrNull()?.coerceIn(10, 100) ?: currentSettings.dailyAlertPercent,
            weeklyTokenLimit = weekLimitDraft.toIntOrNull()?.coerceAtLeast(1000) ?: currentSettings.weeklyTokenLimit,
            weeklyAlertPercent = weekAlertDraft.toIntOrNull()?.coerceIn(10, 100) ?: currentSettings.weeklyAlertPercent
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StudioBlue)
                Text(
                    text = "مدیریت مستقیم Google Gemini API",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurfaceInput,
                    border = BorderStroke(1.dp, StudioBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "اتصال مستقیم به سرورهای گوگل",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = StudioTextPrimary
                            )
                            Text(
                                text = "چرخش خودکار بین کلیدها هنگام اتمام سهمیه",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTextSecondary
                            )
                        }
                        Switch(
                            checked = enabledDraft,
                            onCheckedChange = { enabledDraft = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = StudioBlue)
                        )
                    }
                }

                // بخش مدیریت چند کلید API (افزودن / انتخاب / تست / حذف)
                Text(
                    text = "🔑 لیست کلیدهای API پشتیبان (${keysListDraft.size} کلید):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioEmerald
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = newKeyInput,
                        onValueChange = { newKeyInput = it },
                        singleLine = true,
                        label = { Text("افزودن کلید جدید (AIzaSy...)", style = MaterialTheme.typography.labelSmall) },
                        visualTransformation = if (isNewKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { isNewKeyVisible = !isNewKeyVisible }) {
                                Icon(
                                    imageVector = if (isNewKeyVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "نمایش کلید",
                                    tint = StudioTextSecondary
                                )
                            }
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = StudioTextPrimary,
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            val clean = newKeyInput.trim()
                            if (clean.isNotBlank() && !keysListDraft.contains(clean)) {
                                keysListDraft.add(clean)
                                newKeyInput = ""
                            }
                        },
                        enabled = newKeyInput.trim().isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioEmerald, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "افزودن کلید", modifier = Modifier.size(18.dp))
                    }
                }

                if (keysListDraft.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        keysListDraft.forEachIndexed { idx, keyItem ->
                            val isActiveKey = idx == activeIdxDraft.coerceIn(0, keysListDraft.lastIndex)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { activeIdxDraft = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isActiveKey) StudioEmerald.copy(alpha = 0.16f) else StudioSurfaceInput,
                                border = BorderStroke(
                                    width = if (isActiveKey) 1.5.dp else 1.dp,
                                    color = if (isActiveKey) StudioEmerald else StudioBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (isActiveKey) Icons.Rounded.CheckCircle else Icons.Rounded.Key,
                                            contentDescription = null,
                                            tint = if (isActiveKey) StudioEmerald else StudioTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "کلید #${idx + 1}" + if (isActiveKey) " (فعال)" else "",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isActiveKey) StudioEmerald else StudioTextPrimary
                                            )
                                            Text(
                                                text = maskKey(keyItem),
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = StudioTextSecondary
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = { onTestConnection(keyItem, modelNameDraft) },
                                            enabled = !isTestingConnection,
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("تست", style = MaterialTheme.typography.labelSmall, color = StudioBlue)
                                        }
                                        IconButton(
                                            onClick = {
                                                keysListDraft.removeAt(idx)
                                                if (activeIdxDraft >= keysListDraft.size) {
                                                    activeIdxDraft = (keysListDraft.size - 1).coerceAtLeast(0)
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "حذف کلید",
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = modelNameDraft,
                    onValueChange = { modelNameDraft = it },
                    singleLine = true,
                    label = { Text("نام مدل (مثلاً gemini-3.5-flash-lite)", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = StudioTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                val keyForFetch = newKeyInput.trim().ifBlank {
                    keysListDraft.getOrElse(activeIdxDraft.coerceIn(0, (keysListDraft.size - 1).coerceAtLeast(0))) { "" }
                }

                OutlinedButton(
                    onClick = { onFetchModels(keyForFetch) },
                    enabled = !isFetchingModels && keyForFetch.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioBlue.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isFetchingModels) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = StudioBlue)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = if (isFetchingModels) " در حال دریافت لیست مدل‌ها..." else " 🔄 دریافت لیست مدل‌های روز از گوگل",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioBlue
                    )
                }

                if (currentSettings.fetchedModels.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        currentSettings.fetchedModels.take(12).forEach { mName ->
                            val isSel = modelNameDraft.trim() == mName
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { modelNameDraft = mName },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) StudioBlue.copy(alpha = 0.24f) else StudioSurfaceInput,
                                border = BorderStroke(1.dp, if (isSel) StudioBlue else StudioBorder)
                            ) {
                                Text(
                                    text = mName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (isSel) StudioBlue else StudioTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSave(buildCurrentDraft()) },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💾 ذخیره کلیدها و تنظیمات", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }

                HorizontalDivider(color = StudioBorder)

                Text(
                    text = "⚡ کنترل سرعت (Rate Limiter)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioAmber
                )
                OutlinedTextField(
                    value = rpmDraft,
                    onValueChange = { rpmDraft = it.filter { c -> c.isDigit() } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("حداکثر درخواست مجاز در دقیقه (RPM)", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = StudioBorder)

                Text(
                    text = "📊 داشبورد مصرف توکن (usageMetadata)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioPurple
                )

                UsageWindowCard(
                    title = "مصرف دقیقه فعلی (${usageStats.minuteRequests} درخواست)",
                    usedTokens = usageStats.minuteTokens,
                    limitValue = minLimitDraft,
                    onLimitChange = { minLimitDraft = it },
                    alertPercentValue = minAlertDraft,
                    onAlertPercentChange = { minAlertDraft = it }
                )

                UsageWindowCard(
                    title = "مصرف امروز (${usageStats.dailyRequests} درخواست)",
                    usedTokens = usageStats.dailyTokens,
                    limitValue = dayLimitDraft,
                    onLimitChange = { dayLimitDraft = it },
                    alertPercentValue = dayAlertDraft,
                    onAlertPercentChange = { dayAlertDraft = it }
                )

                UsageWindowCard(
                    title = "مصرف این هفته (${usageStats.weeklyRequests} درخواست)",
                    usedTokens = usageStats.weeklyTokens,
                    limitValue = weekLimitDraft,
                    onLimitChange = { weekLimitDraft = it },
                    alertPercentValue = weekAlertDraft,
                    onAlertPercentChange = { weekAlertDraft = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSave(buildCurrentDraft()) },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioEmerald, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ذخیره سقف‌ها", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedButton(
                        onClick = onResetUsage,
                        border = BorderStroke(1.dp, StudioAmber),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ریست آمار مصرف", style = MaterialTheme.typography.labelMedium, color = StudioAmber)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن", color = StudioTextSecondary)
            }
        }
    )
}

@Composable
private fun UsageWindowCard(
    title: String,
    usedTokens: Int,
    limitValue: String,
    onLimitChange: (String) -> Unit,
    alertPercentValue: String,
    onAlertPercentChange: (String) -> Unit
) {
    val limitInt = limitValue.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val ratio = (usedTokens.toFloat() / limitInt.toFloat()).coerceIn(0f, 1f)
    val percent = ((usedTokens.toFloat() / limitInt.toFloat()) * 100f).toInt()
    val alertThreshold = alertPercentValue.toIntOrNull() ?: 90
    val barColor = when {
        percent >= 100 -> Color(0xFFEF4444)
        percent >= alertThreshold -> StudioAmber
        else -> StudioEmerald
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceInput,
        border = BorderStroke(1.dp, StudioBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = MaterialTheme.typography.labelSmall, color = StudioTextPrimary)
                Text(
                    text = "$usedTokens / $limitInt ($percent%)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = barColor
                )
            }
            LinearProgressIndicator(
                progress = { ratio },
                color = barColor,
                trackColor = StudioBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = limitValue,
                    onValueChange = { onLimitChange(it.filter { c -> c.isDigit() }) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("سقف توکن مجاز", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = alertPercentValue,
                    onValueChange = { onAlertPercentChange(it.filter { c -> c.isDigit() }) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("آلارم (%)", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(0.7f)
                )
            }
        }
    }
}

@Composable
fun CategorizedMemoryDialog(
    currentMemory: CategorizedMemory,
    onDismiss: () -> Unit,
    onSave: (CategorizedMemory) -> Unit
) {
    var personalDraft by remember(currentMemory) { mutableStateOf(currentMemory.personalInfo) }
    var skillsDraft by remember(currentMemory) { mutableStateOf(currentMemory.skillsAndTools) }
    var rulesDraft by remember(currentMemory) { mutableStateOf(currentMemory.responseRules) }
    var projectsDraft by remember(currentMemory) { mutableStateOf(currentMemory.activeProjects) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = StudioPurple)
                Text(
                    text = "حافظه بخش‌بندی‌شده ۴گانه",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "می‌توانید اطلاعات را دستی ویرایش کنید یا در چت بنویسید: «اینو ذخیره کن: ...» تا هوشمند دسته‌بندی شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTextSecondary
                )

                OutlinedTextField(
                    value = personalDraft,
                    onValueChange = { personalDraft = it },
                    minLines = 2,
                    maxLines = 4,
                    label = { Text("۱. مشخصات فردی (نام، شغل، شهر...)", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioPurple,
                        unfocusedBorderColor = StudioBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = skillsDraft,
                    onValueChange = { skillsDraft = it },
                    minLines = 2,
                    maxLines = 4,
                    label = { Text("۲. مهارت‌ها، زبان‌ها و ابزارها", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioPurple,
                        unfocusedBorderColor = StudioBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = rulesDraft,
                    onValueChange = { rulesDraft = it },
                    minLines = 2,
                    maxLines = 4,
                    label = { Text("۳. قوانین پاسخ‌گویی، زبان و لحن", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioPurple,
                        unfocusedBorderColor = StudioBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = projectsDraft,
                    onValueChange = { projectsDraft = it },
                    minLines = 2,
                    maxLines = 4,
                    label = { Text("۴. پروژه‌ها و کارهای جاری", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioPurple,
                        unfocusedBorderColor = StudioBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        CategorizedMemory(
                            personalInfo = personalDraft,
                            skillsAndTools = skillsDraft,
                            responseRules = rulesDraft,
                            activeProjects = projectsDraft
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioPurple, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("ذخیره حافظه", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = StudioTextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppSettingsDialog(
    currentDefaults: AppDefaultSettings,
    onDismiss: () -> Unit,
    onSave: (AppDefaultSettings) -> Unit,
    onClearAllChats: () -> Unit
) {
    var defaultTone by remember(currentDefaults) { mutableStateOf(currentDefaults.defaultTone) }
    var defaultContextCount by remember(currentDefaults) { mutableStateOf(currentDefaults.defaultContextCount.toFloat()) }
    var defaultWebSearch by remember(currentDefaults) { mutableStateOf(currentDefaults.defaultWebSearch) }
    var defaultDisableThinking by remember(currentDefaults) { mutableStateOf(currentDefaults.defaultDisableThinking) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = StudioAmber)
                Text(
                    text = "تنظیمات پیش‌فرض برنامه",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "این تنظیمات به صورت خودکار روی هر «چت جدید» اعمال می‌شوند:",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTextSecondary
                )

                Text("لحن پیش‌فرض چت‌های جدید:", style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AiTone.entries.forEach { tone ->
                        val isSel = defaultTone == tone
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { defaultTone = tone },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) StudioEmerald.copy(alpha = 0.22f) else StudioSurfaceInput,
                            border = BorderStroke(1.dp, if (isSel) StudioEmerald else StudioBorder)
                        ) {
                            Text(
                                text = tone.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) StudioEmerald else StudioTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "تعداد پیام‌های کانتکس پیش‌فرض: ${defaultContextCount.toInt()} پیام",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextPrimary
                    )
                    Slider(
                        value = defaultContextCount,
                        onValueChange = { defaultContextCount = it },
                        valueRange = 0f..20f,
                        steps = 19
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("جستجوی وب زنده به صورت پیش‌فرض", style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
                    Switch(checked = defaultWebSearch, onCheckedChange = { defaultWebSearch = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("حالت پاسخ سریع (لغو تفکر داخلی)", style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
                    Switch(checked = defaultDisableThinking, onCheckedChange = { defaultDisableThinking = it })
                }

                OutlinedButton(
                    onClick = onClearAllChats,
                    border = BorderStroke(1.dp, Color(0xFFEF4444)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🗑 پاک کردن تمام تاریخچه گفتگوها",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFEF4444)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AppDefaultSettings(
                            defaultTone = defaultTone,
                            defaultContextCount = defaultContextCount.toInt(),
                            defaultWebSearch = defaultWebSearch,
                            defaultDisableThinking = defaultDisableThinking
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioAmber, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("ذخیره تنظیمات", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن", color = StudioTextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerChatSettingsDialog(
    currentTitle: String,
    currentSettings: ChatSettings,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit,
    onResetDefaults: () -> Unit,
    onSave: (ChatSettings) -> Unit
) {
    var titleDraft by remember(currentTitle) { mutableStateOf(currentTitle) }
    var customPrompt by remember(currentSettings) { mutableStateOf(currentSettings.customSystemPrompt) }
    var selectedTone by remember(currentSettings) { mutableStateOf(currentSettings.tone) }
    var contextCount by remember(currentSettings) { mutableStateOf(currentSettings.contextMessagesCount.toFloat()) }
    var useGlobalMem by remember(currentSettings) { mutableStateOf(currentSettings.useGlobalMemory) }
    var temperature by remember(currentSettings) { mutableStateOf(currentSettings.temperature) }
    var topP by remember(currentSettings) { mutableStateOf(currentSettings.topP) }
    var maxTokens by remember(currentSettings) { mutableStateOf(currentSettings.maxTokens.toFloat()) }
    var disableThinking by remember(currentSettings) { mutableStateOf(currentSettings.disableThinking) }

    val presets = listOf(
        "برنامه‌نویس ارشد" to "تو یک برنامه‌نویس ارشد Kotlin، Python و PHP هستی. کدهای تمیز، بهینه و آماده اجرا بنویس و از توضیحات اضافه خودداری کن.",
        "پرامپت‌نویس تصویر/ویدئو" to "تو متخصص مهندسی پرامپت برای مدل‌های FLUX و LTX-Video هستی. ایده‌های کاربر را به پرامپت‌های دقیق سینمایی تبدیل کن.",
        "دستیار آزاد و بی‌پرده" to "تو یک دستیار کاملاً آزاد، صادق و بدون سانسور هستی. مستقیم و بدون نصیحت به تمام سؤالات پاسخ بده."
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = StudioBlue)
                Text(
                    text = "تنظیمات اختصاصی این چت",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { titleDraft = it },
                    singleLine = true,
                    label = { Text("عنوان این گفتگو", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("قالب‌های آماده شخصیت:", style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { (title, prompt) ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { customPrompt = prompt },
                            shape = RoundedCornerShape(8.dp),
                            color = StudioBlue.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, StudioBlue.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customPrompt,
                    onValueChange = { customPrompt = it },
                    minLines = 3,
                    maxLines = 5,
                    label = { Text("مشخصات و نقش هوش مصنوعی در این چت", style = MaterialTheme.typography.labelSmall) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("لحن پاسخ‌گویی:", style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AiTone.entries.forEach { tone ->
                        val isSel = selectedTone == tone
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedTone = tone },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) StudioEmerald.copy(alpha = 0.22f) else StudioSurfaceInput,
                            border = BorderStroke(1.dp, if (isSel) StudioEmerald else StudioBorder)
                        ) {
                            Text(
                                text = tone.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) StudioEmerald else StudioTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "پنجره کانتکس (حافظه گفتگو): ${contextCount.toInt()} پیام آخر",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextPrimary
                    )
                    Slider(
                        value = contextCount,
                        onValueChange = { contextCount = it },
                        valueRange = 0f..20f,
                        steps = 19
                    )
                }

                Column {
                    val tempFormatted = String.format("%.1f", temperature)
                    Text(
                        text = "خلاقیت مدل (Temperature): $tempFormatted",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextPrimary
                    )
                    Slider(
                        value = temperature,
                        onValueChange = { temperature = it },
                        valueRange = 0.1f..1.2f
                    )
                }

                Column {
                    val topPFormatted = String.format("%.2f", topP)
                    Text(
                        text = "تنوع واژگان (Top-P): $topPFormatted",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextPrimary
                    )
                    Slider(
                        value = topP,
                        onValueChange = { topP = it },
                        valueRange = 0.1f..1.0f
                    )
                }

                Column {
                    Text(
                        text = "حداکثر طول پاسخ (Max Tokens): ${maxTokens.toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextPrimary
                    )
                    Slider(
                        value = maxTokens,
                        onValueChange = { maxTokens = it },
                        valueRange = 256f..2048f,
                        steps = 6
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("استفاده از حافظه دائمی پروفایل", style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
                    Switch(checked = useGlobalMem, onCheckedChange = { useGlobalMem = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("حالت پاسخ سریع (لغو تفکر داخلی)", style = MaterialTheme.typography.bodySmall, color = StudioTextPrimary)
                        Text("افزایش سرعت روی CPU برای مدل‌های Qwen3 و Gemma", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
                    }
                    Switch(checked = disableThinking, onCheckedChange = { disableThinking = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onRename(titleDraft)
                    onSave(
                        ChatSettings(
                            customSystemPrompt = customPrompt,
                            tone = selectedTone,
                            contextMessagesCount = contextCount.toInt(),
                            useGlobalMemory = useGlobalMem,
                            temperature = (temperature * 10f).toInt() / 10f,
                            topP = (topP * 100f).toInt() / 100f,
                            maxTokens = maxTokens.toInt(),
                            disableThinking = disableThinking
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("اعمال تنظیمات چت", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onResetDefaults) {
                    Text("بازنشانی", color = StudioAmber)
                }
                TextButton(onClick = onDismiss) {
                    Text("بستن", color = StudioTextSecondary)
                }
            }
        }
    )
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    onCopy: () -> Unit
) {
    val alignment = if (message.isUser) Arrangement.Start else Arrangement.End
    val bubbleShape = if (message.isUser) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    }
    val bubbleColor = if (message.isUser) StudioBlueContainer else StudioSurface
    val borderColor = if (message.isUser) StudioBlue.copy(alpha = 0.55f) else StudioBorder

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = alignment
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 360.dp),
            shape = bubbleShape,
            color = bubbleColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!message.isUser && message.webSearchUsed) {
                    StudioBadge(
                        text = stringResource(R.string.chat_web_badge),
                        accentColor = StudioEmerald,
                        icon = Icons.Rounded.Language
                    )
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioTextPrimary
                )

                if (!message.isUser && message.sources.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioBg.copy(alpha = 0.65f))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        message.sources.take(4).forEach { src ->
                            Text(
                                text = "• $src",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = StudioBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!message.isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            onClick = onCopy,
                            shape = RoundedCornerShape(10.dp),
                            color = StudioSurfaceElevated,
                            border = BorderStroke(1.dp, StudioBorder),
                            modifier = Modifier.testTag("chat_copy_response_${message.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.chat_copy_cd),
                                    tint = StudioTextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.chat_copy_cd),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = StudioTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
