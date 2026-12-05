package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AiModelSpec
import com.example.data.ConnectionStatus
import com.example.data.GeneratorCategory
import com.example.data.HealthInfo
import com.example.data.KaggleServerTemplate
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
    textConnectionStatus: ConnectionStatus,
    imageConnectionStatus: ConnectionStatus,
    videoConnectionStatus: ConnectionStatus,
    connectionMessage: String?,
    onLaunchRemoteModel: (AiModelSpec, String) -> Unit,
    onStopRemoteCategory: (GeneratorCategory) -> Unit,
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

    var selectedCategory by remember { mutableStateOf(GeneratorCategory.IMAGE) }
    val modelsInCategory = remember(selectedCategory) {
        KaggleServerTemplate.ALL_MODELS.filter { it.category == selectedCategory }
    }
    var selectedModel by remember(selectedCategory) {
        mutableStateOf(modelsInCategory.first())
    }
    var driveFolderIdInput by remember { mutableStateOf("") }

    val activeStatusForCategory = when (selectedCategory) {
        GeneratorCategory.TEXT -> textConnectionStatus
        GeneratorCategory.IMAGE -> imageConnectionStatus
        GeneratorCategory.VIDEO -> videoConnectionStatus
    }
    val isCategoryBusy = activeStatusForCategory == ConnectionStatus.CHECKING
    val isCategoryConnected = activeStatusForCategory == ConnectionStatus.CONNECTED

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

        // 2. کنترل از راه دور و استارت خودکار سرورهای Kaggle (Zero-Touch)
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
                            text = "کنترل خودکار سرور Kaggle (بدون خروج از اپ)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StudioTextPrimary
                        )
                        Text(
                            text = "مدل دلخواه را انتخاب و مستقیماً روی کگل استارت یا متوقف کنید",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // انتخاب بین ۳ قسمت: کار با متن / کار با عکس / تولید ویدئو
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        Triple(GeneratorCategory.TEXT, "کار با متن", textConnectionStatus),
                        Triple(GeneratorCategory.IMAGE, "کار با عکس", imageConnectionStatus),
                        Triple(GeneratorCategory.VIDEO, "تولید ویدئو", videoConnectionStatus)
                    )
                    tabs.forEach { (cat, label, status) ->
                        val isSelected = selectedCategory == cat
                        val color = when (cat) {
                            GeneratorCategory.TEXT -> StudioBlue
                            GeneratorCategory.IMAGE -> StudioEmerald
                            GeneratorCategory.VIDEO -> StudioPurple
                        }
                        val statusDot = when (status) {
                            ConnectionStatus.CONNECTED -> "🟢 "
                            ConnectionStatus.CHECKING -> "🟡 "
                            ConnectionStatus.DISCONNECTED -> ""
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedCategory = cat
                                },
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

                Spacer(modifier = Modifier.height(14.dp))

                // نوار وضعیت زنده سرور انتخاب‌شده
                if (isCategoryBusy || isCategoryConnected || !connectionMessage.isNullOrBlank()) {
                    val bannerColor = when {
                        isCategoryConnected -> StudioEmerald
                        isCategoryBusy -> StudioAmber
                        else -> StudioBlue
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = bannerColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isCategoryBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = bannerColor
                                )
                            } else {
                                Icon(
                                    imageVector = if (isCategoryConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                    contentDescription = null,
                                    tint = bannerColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = connectionMessage ?: if (isCategoryConnected) {
                                    "سرور بخش ${selectedCategory.title} آنلاین و آماده استفاده است."
                                } else {
                                    "در حال راه‌اندازی نوت‌بوک روی کگل..."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = StudioTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // لیست هوش مصنوعی‌های این بخش با مشخصات کامل کنار هر مدل
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    modelsInCategory.forEach { model ->
                        val isSelected = selectedModel.id == model.id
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
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // باکس توضیحات فنی و راهنمای مدل انتخاب شده
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = StudioAmber.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, StudioAmber.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = StudioAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "راهنمای اجرای ${selectedModel.name}:",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = StudioAmber
                            )
                            Text(
                                text = selectedModel.usageNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTextPrimary.copy(alpha = 0.9f),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // فیلد اختیاری آیدی فولدر گوگل درایو
                OutlinedTextField(
                    value = driveFolderIdInput,
                    onValueChange = { driveFolderIdInput = it },
                    singleLine = true,
                    label = {
                        Text(
                            text = "آیدی فولدر در Google Drive (اختیاری - مدل‌های Private خودکار مانت می‌شوند)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    placeholder = {
                        Text(
                            text = "مثال: 1A2B3C4D5E6F...",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary.copy(alpha = 0.6f)
                        )
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioEmerald,
                        unfocusedBorderColor = StudioBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // دکمه اصلی ۱: استارت مستقیم و خودکار روی کگل
                Button(
                    onClick = {
                        onLaunchRemoteModel(selectedModel, driveFolderIdInput)
                    },
                    enabled = !isCategoryBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioEmerald,
                        contentColor = Color(0xFF042018),
                        disabledContainerColor = StudioEmerald.copy(alpha = 0.35f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isCategoryBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF042018)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "در حال استارت و اتصال خودکار...",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "استارت مستقیم ${selectedModel.name.substringBefore("(").trim()} روی کگل",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // دکمه ۲: توقف فوری سرور و آزادسازی سهمیه ۳۰ ساعته GPU
                if (isCategoryConnected || isCategoryBusy) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onStopRemoteCategory(selectedCategory)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StopCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "توقف فوری سرور ${selectedCategory.title} (حفظ سهمیه GPU)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // دکمه‌های پشتیبان (کپی دستی کد یا باز کردن مرورگر در صورت نیاز)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val codeToCopy = KaggleServerTemplate.buildPythonScript(
                                selectedModel = selectedModel,
                                driveFolderId = driveFolderIdInput
                            )
                            clipboardManager.setText(AnnotatedString(codeToCopy))
                            Toast.makeText(
                                context,
                                "کد پایتون در کلیپ‌بورد کپی شد",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        border = BorderStroke(1.dp, StudioBlue.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = StudioBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "کپی کد (پشتیبان)",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioBlue,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.kaggle.com/code")
                                )
                                context.startActivity(intent)
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "مرورگر برای باز کردن Kaggle یافت نشد",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInBrowser,
                            contentDescription = null,
                            tint = StudioTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "پنل کگل",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioTextSecondary,
                            maxLines = 1
                        )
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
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

            // تگ‌های چند میلیاردی و میزان حجم/VRAM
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

            // کاربرد و نقاط قوت
            Text(
                text = "🎯 مناسب برای: ${model.bestFor}",
                style = MaterialTheme.typography.bodySmall,
                color = StudioTextPrimary
            )
            Text(
                text = "✨ نقاط قوت: ${model.strengths}",
                style = MaterialTheme.typography.bodySmall,
                color = StudioTextSecondary
            )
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
