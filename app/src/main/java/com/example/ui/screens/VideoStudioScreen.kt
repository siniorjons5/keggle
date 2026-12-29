package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ActiveJobState
import com.example.data.AiModelEntry
import com.example.data.AiModelPurpose
import com.example.data.ConnectionStatus
import com.example.data.JobPhase
import com.example.data.PickedImage
import com.example.data.VideoSubTab
import com.example.ui.components.AiModelStrip
import com.example.ui.components.JobProgressCard
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioErrorBanner
import com.example.ui.components.StudioVideoPlayer
import com.example.ui.components.TabServerUrlCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderBright
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceInput
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun VideoStudioScreen(
    subTab: VideoSubTab,
    persianPrompt: String,
    englishPrompt: String,
    isTranslating: Boolean,
    startFrame: PickedImage?,
    durationSeconds: Int,
    aspectRatio: String,
    jobState: ActiveJobState,
    errorMessage: String?,
    isBusyTransfer: Boolean,
    onSelectSubTab: (VideoSubTab) -> Unit,
    onPersianPromptChange: (String) -> Unit,
    onEnglishPromptChange: (String) -> Unit,
    onTranslatePrompt: () -> Unit,
    onFramePicked: (android.net.Uri) -> Unit,
    onClearStartFrame: () -> Unit,
    onDurationChange: (Int) -> Unit,
    onAspectRatioChange: (String) -> Unit,
    onStartVideoJob: () -> Unit,
    onCancelJob: () -> Unit,
    onDownloadMp4: (String, String) -> Unit,
    videoModels: List<AiModelEntry> = emptyList(),
    selectedModelId: String? = null,
    onSelectModel: (AiModelEntry) -> Unit = {},
    onEditModel: (AiModelEntry) -> Unit = {},
    onCopyModelCode: (AiModelEntry) -> Unit = {},
    onAddNewModel: (AiModelPurpose) -> Unit = {},
    serverUrlInput: String = "",
    connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    onServerUrlChange: (String) -> Unit = {},
    onConnectServer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val framePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onFramePicked(uri)
        }
    }

    val isI2V = subTab == VideoSubTab.IMAGE_TO_VIDEO
    val isJobActive = jobState.phase == JobPhase.SUBMITTING || jobState.phase == JobPhase.RUNNING

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sub-Tab Selector (Text-to-Video vs Image-to-Video)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubTabPill(
                        label = "📝 ${stringResource(R.string.video_tab_t2v)}",
                        selected = !isI2V,
                        accent = StudioPurple,
                        onClick = { onSelectSubTab(VideoSubTab.TEXT_TO_VIDEO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("video_subtab_t2v")
                    )
                    SubTabPill(
                        label = "🖼️ ${stringResource(R.string.video_tab_i2v)}",
                        selected = isI2V,
                        accent = StudioBlue,
                        onClick = { onSelectSubTab(VideoSubTab.IMAGE_TO_VIDEO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("video_subtab_i2v")
                    )
                }
            }
        }

        // 1.2. آدرس سرور Kaggle اختصاصی تب ویدئو
        item {
            TabServerUrlCard(
                tabLabel = "ویدئو",
                urlInput = serverUrlInput,
                connectionStatus = connectionStatus,
                accentColor = if (isI2V) StudioBlue else StudioPurple,
                onUrlChange = onServerUrlChange,
                onConnect = onConnectServer,
                testTagPrefix = "video_tab"
            )
        }

        // 1.5. لیست مدل‌های هوش مصنوعی ویدئو
        item {
            val targetPurpose = if (isI2V) AiModelPurpose.VIDEO_I2V else AiModelPurpose.VIDEO_T2V
            val filteredModels = videoModels.filter { it.purpose == targetPurpose }
            StudioCard(borderColor = StudioPurple.copy(alpha = 0.45f)) {
                Text(
                    text = "انتخاب هوش مصنوعی",
                    style = MaterialTheme.typography.titleSmall,
                    color = StudioTextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                AiModelStrip(
                    models = filteredModels,
                    selectedModelId = selectedModelId,
                    accentColor = if (isI2V) StudioBlue else StudioPurple,
                    onSelectModel = onSelectModel,
                    onEditModel = onEditModel,
                    onCopyModelCode = onCopyModelCode,
                    onAddNewModel = { onAddNewModel(targetPurpose) }
                )
            }
        }

        // 2. Starting Frame Picker (Image-to-Video Only)
        if (isI2V) {
            item {
                StudioCard(borderColor = StudioPurple.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = StudioPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.video_pick_frame_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioTextPrimary
                            )
                        }
                        if (startFrame != null) {
                            StudioBadge(
                                text = "${startFrame.width}×${startFrame.height}",
                                accentColor = StudioPurple,
                                isMono = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.video_pick_frame_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (startFrame != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(StudioBg)
                                .border(1.dp, StudioBorderBright, RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = startFrame.bytes,
                                contentDescription = stringResource(R.string.cd_selected_image),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = onClearStartFrame,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .testTag("clear_video_frame_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.recovery_close),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedButton(
                        onClick = {
                            framePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, StudioPurple.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pick_video_frame_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = StudioPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (startFrame == null) R.string.image_pick_button
                                else R.string.image_change_button
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioTextPrimary
                        )
                    }
                }
            }
        }

        // 3. Persian-to-Video-Prompt Engine
        item {
            StudioCard(borderColor = StudioPurple.copy(alpha = 0.38f)) {
                Text(
                    text = stringResource(R.string.video_persian_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = StudioTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = persianPrompt,
                    onValueChange = onPersianPromptChange,
                    minLines = 2,
                    maxLines = 4,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.video_persian_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary.copy(alpha = 0.7f)
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioPurple,
                        unfocusedBorderColor = StudioBorder,
                        cursorColor = StudioPurple
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_persian_prompt_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onTranslatePrompt,
                    enabled = !isTranslating && persianPrompt.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioPurple.copy(alpha = 0.22f),
                        contentColor = StudioPurple
                    ),
                    border = BorderStroke(1.dp, StudioPurple.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("video_translate_prompt_button")
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = StudioPurple
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.translating_prompt),
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "✨ ${stringResource(R.string.action_translate_prompt)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.video_english_prompt_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = englishPrompt,
                        onValueChange = onEnglishPromptChange,
                        minLines = 3,
                        maxLines = 6,
                        placeholder = {
                            Text(
                                text = "Smooth cinematic tracking shot, camera motion prompt...",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = StudioTextSecondary.copy(alpha = 0.6f)
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = StudioTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = StudioSurfaceInput,
                            unfocusedContainerColor = StudioSurfaceInput,
                            focusedBorderColor = StudioPurple,
                            unfocusedBorderColor = StudioBorder,
                            cursorColor = StudioPurple
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("video_english_prompt_input")
                    )
                }
            }
        }

        // 4. Video Settings Card (Duration & Aspect Ratio)
        item {
            StudioCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = StudioPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.video_duration_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioTextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(3 to R.string.duration_3s, 5 to R.string.duration_5s).forEach { (sec, labelRes) ->
                        val selected = durationSeconds == sec
                        Surface(
                            onClick = { onDurationChange(sec) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) StudioPurple.copy(alpha = 0.2f) else StudioSurfaceInput,
                            border = BorderStroke(1.dp, if (selected) StudioPurple else StudioBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("video_duration_${sec}s")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${stringResource(labelRes)} (${sec}s)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) StudioPurple else StudioTextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AspectRatio,
                        contentDescription = null,
                        tint = StudioBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.video_aspect_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioTextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("9:16" to R.string.aspect_reels, "16:9" to R.string.aspect_landscape).forEach { (ratio, labelRes) ->
                        val selected = aspectRatio == ratio
                        Surface(
                            onClick = { onAspectRatioChange(ratio) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) StudioBlue.copy(alpha = 0.2f) else StudioSurfaceInput,
                            border = BorderStroke(1.dp, if (selected) StudioBlue else StudioBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("video_aspect_$ratio")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) StudioBlue else StudioTextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onStartVideoJob,
                    enabled = !isJobActive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("video_start_job_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MovieCreation,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_generate_video),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // 5. Errors & Progress
        if (!errorMessage.isNullOrBlank()) {
            item { StudioErrorBanner(message = errorMessage) }
        }
        if (jobState.phase == JobPhase.FAILED && !jobState.errorText.isNullOrBlank()) {
            item { StudioErrorBanner(message = jobState.errorText) }
        }
        if (isJobActive) {
            item {
                JobProgressCard(
                    job = jobState,
                    accentColor = StudioPurple,
                    onCancel = onCancelJob
                )
            }
        }

        // 6. Video Result Player + MP4 Download
        if (jobState.phase == JobPhase.COMPLETED && !jobState.resultUrl.isNullOrBlank()) {
            item {
                val videoUrl = jobState.resultUrl
                val fileName = "studio_video_${jobState.jobId ?: System.currentTimeMillis()}.mp4"
                StudioCard(borderColor = StudioPurple.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.job_completed),
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioEmerald
                        )
                        StudioBadge(
                            text = "MP4 • $aspectRatio",
                            accentColor = StudioPurple,
                            isMono = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    StudioVideoPlayer(
                        videoUrl = videoUrl,
                        aspectRatio = aspectRatio
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onDownloadMp4(videoUrl, fileName) },
                        enabled = !isBusyTransfer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioEmerald,
                            contentColor = Color(0xFF042018)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("download_video_mp4_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_download_mp4),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
