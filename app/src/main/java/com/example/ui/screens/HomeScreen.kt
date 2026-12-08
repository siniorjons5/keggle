package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AiModelSpec
import com.example.data.ConnectionStatus
import com.example.data.DynamicServer
import com.example.data.GeneratorCategory
import com.example.data.HealthInfo
import com.example.data.KaggleServerTemplate
import com.example.data.ModelLoadSource
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceInput
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    healthInfo: HealthInfo,
    bridgeIdea: String,
    dynamicServers: List<DynamicServer>,
    pendingServerUrlInput: String,
    isVerifyingServerUrl: Boolean,
    textConnectionStatus: ConnectionStatus,
    imageConnectionStatus: ConnectionStatus,
    videoConnectionStatus: ConnectionStatus,
    connectionMessage: String?,
    onPendingServerUrlChange: (String) -> Unit,
    onConfirmRegisterServer: (AiModelSpec, Boolean, String, String) -> Unit,
    onSelectDynamicServer: (DynamicServer) -> Unit,
    onRemoveDynamicServer: (String) -> Unit,
    onBridgeIdeaChange: (String) -> Unit,
    onOpenChat: () -> Unit,
    onOpenImage: () -> Unit,
    onOpenVideo: () -> Unit,
    onOpenRecovery: () -> Unit,
    onSendBridgeToImage: () -> Unit,
    onSendBridgeToVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedCategory by remember { mutableStateOf(GeneratorCategory.TEXT) }
    val modelsInCategory = remember(selectedCategory) {
        KaggleServerTemplate.ALL_MODELS.filter { it.category == selectedCategory }
    }
    var selectedModel by remember {
        mutableStateOf(
            KaggleServerTemplate.ALL_MODELS.first { it.category == GeneratorCategory.TEXT }
        )
    }
    var loadSource by remember { mutableStateOf(ModelLoadSource.HUGGINGFACE_DOWNLOAD) }
    var customHfRepoInput by remember { mutableStateOf("") }
    var useGpu by remember { mutableStateOf(false) }

    LaunchedEffect(selectedCategory) {
        val firstInCat = KaggleServerTemplate.ALL_MODELS.firstOrNull { it.category == selectedCategory }
        if (firstInCat != null && selectedModel.category != selectedCategory) {
            selectedModel = firstInCat
            customHfRepoInput = ""
        }
    }

    LaunchedEffect(selectedCategory, selectedModel) {
        useGpu = when (selectedCategory) {
            GeneratorCategory.IMAGE, GeneratorCategory.VIDEO -> true
            GeneratorCategory.TEXT -> !selectedModel.isCpuOnly
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Banner Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_hero_banner"),
                shape = RoundedCornerShape(22.dp),
                color = StudioSurface,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            StudioBlue.copy(alpha = 0.65f),
                            StudioPurple.copy(alpha = 0.45f),
                            StudioEmerald.copy(alpha = 0.5f)
                        )
                    )
                )
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_studio_1796331295890),
                        contentDescription = stringResource(R.string.cd_hero_bg),
                        contentScale = ContentScale.Crop,
                        alpha = 0.45f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        StudioBg.copy(alpha = 0.92f),
                                        StudioSurface.copy(alpha = 0.78f),
                                        StudioBlue.copy(alpha = 0.22f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.hero_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = StudioTextPrimary
                        )
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioTextSecondary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StudioBadge(
                                text = healthInfo.vramText.ifBlank { stringResource(R.string.badge_vram) },
                                accentColor = StudioBlue,
                                icon = Icons.Rounded.Memory,
                                isMono = true
                            )
                            StudioBadge(
                                text = healthInfo.ramText.ifBlank { stringResource(R.string.badge_ram) },
                                accentColor = StudioPurple,
                                icon = Icons.Rounded.SdStorage,
                                isMono = true
                            )
                            StudioBadge(
                                text = stringResource(R.string.badge_web_search),
                                accentColor = StudioEmerald,
                                icon = Icons.Rounded.Public
                            )
                        }
                    }
                }
            }
        }

        // 2. بخش تنظیمات نوت‌بوک دستی، کپی کد پایتون و ثبت سرور
        item {
            StudioCard(
                borderColor = StudioEmerald.copy(alpha = 0.55f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioEmerald.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = StudioEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ساخت کد پایتون و اتصال به سرور Kaggle / Colab",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StudioTextPrimary
                        )
                        Text(
                            text = "۱. مدل و درصد سانسور را انتخاب کنید  ۲. کد را در کگل یا کولب اجرا کنید  ۳. آدرس را ثبت کنید",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // گام ۱: انتخاب نوع سرور (متن / عکس / ویدئو)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        Triple(GeneratorCategory.TEXT, "متن", textConnectionStatus),
                        Triple(GeneratorCategory.IMAGE, "عکس", imageConnectionStatus),
                        Triple(GeneratorCategory.VIDEO, "ویدئو", videoConnectionStatus)
                    )
                    tabs.forEach { (cat, label, status) ->
                        val isSelected = selectedCategory == cat
                        val color = when (cat) {
                            GeneratorCategory.TEXT -> StudioBlue
                            GeneratorCategory.IMAGE -> StudioEmerald
                            GeneratorCategory.VIDEO -> StudioPurple
                        }
                        val statusDot = if (status == ConnectionStatus.CONNECTED) "🟢 " else ""

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) color.copy(alpha = 0.22f) else StudioSurfaceInput,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) color else StudioBorder
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$statusDot$label",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) color else StudioTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // گام ۲: انتخاب نحوه بارگذاری مدل (دانلود سریع یا فضای شخصی کگل)
                Text(
                    text = "روش بارگذاری هوش مصنوعی:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sources = listOf(
                        Triple(ModelLoadSource.HUGGINGFACE_DOWNLOAD, "دانلود مستقیم (سریع)", Icons.Rounded.CloudDownload),
                        Triple(ModelLoadSource.KAGGLE_PRIVATE, "فضای شخصی کگل", Icons.Rounded.Folder)
                    )
                    sources.forEach { (src, label, icon) ->
                        val isSelected = loadSource == src
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { loadSource = src },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) StudioBlue.copy(alpha = 0.2f) else StudioSurfaceInput,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) StudioBlue else StudioBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) StudioBlue else StudioTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) StudioBlue else StudioTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (loadSource == ModelLoadSource.HUGGINGFACE_DOWNLOAD) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customHfRepoInput,
                        onValueChange = { customHfRepoInput = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "شناسه دلخواه Hugging Face (خالی = مدل انتخابی زیر)",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTextSecondary.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = StudioSurfaceInput,
                            unfocusedContainerColor = StudioSurfaceInput,
                            focusedBorderColor = StudioBlue,
                            unfocusedBorderColor = StudioBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // لیست مدل‌های این دسته
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    modelsInCategory.forEach { model ->
                        val isSelected = selectedModel.id == model.id && customHfRepoInput.isBlank()
                        val accentColor = when (selectedCategory) {
                            GeneratorCategory.TEXT -> StudioBlue
                            GeneratorCategory.IMAGE -> StudioEmerald
                            GeneratorCategory.VIDEO -> StudioPurple
                        }
                        ModelSpecSelectionCard(
                            model = model,
                            isSelected = isSelected,
                            accentColor = accentColor,
                            onSelect = {
                                selectedModel = model
                                customHfRepoInput = ""
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // سوئیچ گرافیک (روشن / خاموش)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurfaceInput,
                    border = BorderStroke(1.dp, if (useGpu) StudioEmerald.copy(alpha = 0.5f) else StudioBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (useGpu) "⚡ گرافیک روشن (GPU T4)" else "🧊 گرافیک خاموش (CPU رایگان)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (useGpu) StudioEmerald else StudioTextPrimary
                            )
                            Text(
                                text = if (selectedCategory != GeneratorCategory.TEXT) {
                                    "برای عکس و ویدئو گرافیک باید روشن باشد"
                                } else {
                                    "برای متن سبک روی CPU رایگان قرار دهید"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTextSecondary
                            )
                        }
                        Switch(
                            checked = useGpu,
                            enabled = (selectedCategory == GeneratorCategory.TEXT),
                            onCheckedChange = { useGpu = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StudioEmerald
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // دکمه اصلی: ایجاد و کپی کد پایتون
                Button(
                    onClick = {
                        val codeToCopy = KaggleServerTemplate.buildPythonScript(
                            selectedModel = selectedModel,
                            useGpu = useGpu,
                            loadSource = loadSource,
                            customHfRepo = customHfRepoInput
                        )
                        clipboardManager.setText(AnnotatedString(codeToCopy))
                        Toast.makeText(
                            context,
                            "✅ کد پایتون کپی شد! در نوت‌بوک Kaggle یا Colab پیست و اجرا کنید.",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioEmerald,
                        contentColor = Color(0xFF042018)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ایجاد و کپی کد پایتون", fontWeight = FontWeight.Bold)
                }

                if (!connectionMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = connectionMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioAmber
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // کادر وارد کردن آدرس کپی‌شده از سرور و دکمه تأیید اتصال
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pendingServerUrlInput,
                        onValueChange = onPendingServerUrlChange,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "آدرس https://....trycloudflare.com را اینجا بچسبانید",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTextSecondary.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = StudioSurfaceInput,
                            unfocusedContainerColor = StudioSurfaceInput,
                            focusedBorderColor = StudioBlue,
                            unfocusedBorderColor = StudioBorder
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            val label = customHfRepoInput.trim().substringAfterLast("/")
                            onConfirmRegisterServer(selectedModel, useGpu, pendingServerUrlInput, label)
                        },
                        enabled = !isVerifyingServerUrl && pendingServerUrlInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        if (isVerifyingServerUrl) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Text("تأیید اتصال", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // نمایش لیست داینامیک سرورهای ثبت‌شده
                if (dynamicServers.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "سرورهای ثبت‌شده شما (${dynamicServers.size}):",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dynamicServers.forEach { srv ->
                            val badgeColor = when (srv.category) {
                                GeneratorCategory.TEXT -> StudioBlue
                                GeneratorCategory.IMAGE -> StudioEmerald
                                GeneratorCategory.VIDEO -> StudioPurple
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectDynamicServer(srv) },
                                shape = RoundedCornerShape(12.dp),
                                color = badgeColor.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Dns, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
                                        Column {
                                            Text(
                                                text = srv.getBadgeTitle(),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = StudioTextPrimary
                                            )
                                            Text(
                                                text = srv.url,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StudioTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onRemoveDynamicServer(srv.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "حذف سرور",
                                            tint = StudioTextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. 2x2 Quick-Launch Module Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleCard(
                        title = stringResource(R.string.module_chat_title),
                        description = stringResource(R.string.module_chat_desc),
                        icon = Icons.Rounded.ChatBubble,
                        accent = StudioBlue,
                        onClick = onOpenChat,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_card_chat")
                    )
                    ModuleCard(
                        title = stringResource(R.string.module_image_title),
                        description = stringResource(R.string.module_image_desc),
                        icon = Icons.Rounded.Brush,
                        accent = StudioEmerald,
                        onClick = onOpenImage,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_card_image")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModuleCard(
                        title = stringResource(R.string.module_video_title),
                        description = stringResource(R.string.module_video_desc),
                        icon = Icons.Rounded.MovieCreation,
                        accent = StudioPurple,
                        onClick = onOpenVideo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_card_video")
                    )
                    ModuleCard(
                        title = stringResource(R.string.module_recovery_title),
                        description = stringResource(R.string.module_recovery_desc),
                        icon = Icons.Rounded.FolderSpecial,
                        accent = StudioAmber,
                        onClick = onOpenRecovery,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_card_recovery")
                    )
                }
            }
        }

        // 4. Quick Persian Prompt Bridge
        item {
            StudioCard(
                borderColor = StudioBlue.copy(alpha = 0.42f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioBlue.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StudioBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.bridge_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = bridgeIdea,
                    onValueChange = onBridgeIdeaChange,
                    minLines = 3,
                    maxLines = 5,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.bridge_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary.copy(alpha = 0.7f)
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioBlue,
                        unfocusedBorderColor = StudioBorder,
                        cursorColor = StudioBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bridge_persian_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSendBridgeToImage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioEmerald,
                            contentColor = Color(0xFF042018)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("bridge_send_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.bridge_send_image),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onSendBridgeToVideo,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("bridge_send_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.bridge_send_video),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelSpecSelectionCard(
    model: AiModelSpec,
    isSelected: Boolean,
    accentColor: Color,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.14f) else StudioSurfaceInput,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accentColor else StudioBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) accentColor else StudioTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = model.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            if (model.bestFor.isNotBlank()) {
                Text(
                    text = model.bestFor,
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "⚡ ${model.paramsBillion}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StudioBg.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = "💾 ${model.sizeInfo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = StudioTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
