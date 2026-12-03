package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ActiveJobState
import com.example.data.ImageSubTab
import com.example.data.JobPhase
import com.example.data.PickedImage
import com.example.ui.components.JobProgressCard
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioErrorBanner
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderBright
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceInput
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import kotlin.math.roundToInt

@Composable
fun ImageStudioScreen(
    subTab: ImageSubTab,
    persianPrompt: String,
    englishPrompt: String,
    isTranslating: Boolean,
    referenceImage: PickedImage?,
    maxDim: Int,
    steps: Int,
    cfg: Float,
    jobState: ActiveJobState,
    errorMessage: String?,
    isBusyTransfer: Boolean,
    onSelectSubTab: (ImageSubTab) -> Unit,
    onPersianPromptChange: (String) -> Unit,
    onEnglishPromptChange: (String) -> Unit,
    onTranslatePrompt: () -> Unit,
    onImagePicked: (android.net.Uri) -> Unit,
    onClearReferenceImage: () -> Unit,
    onMaxDimChange: (Int) -> Unit,
    onStepsChange: (Int) -> Unit,
    onCfgChange: (Float) -> Unit,
    onStartJob: () -> Unit,
    onCancelJob: () -> Unit,
    onDownloadImage: (String, String) -> Unit,
    onSendToEdit: (String) -> Unit,
    onSendToVideo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImagePicked(uri)
        }
    }

    val isEditMode = subTab == ImageSubTab.EDIT
    val isJobActive = jobState.phase == JobPhase.SUBMITTING || jobState.phase == JobPhase.RUNNING

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sub-Tab Selector (Generate vs Edit)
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
                        label = "🖼️ ${stringResource(R.string.image_tab_generate)}",
                        selected = !isEditMode,
                        accent = StudioEmerald,
                        onClick = { onSelectSubTab(ImageSubTab.GENERATE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("image_subtab_generate")
                    )
                    SubTabPill(
                        label = "✏️ ${stringResource(R.string.image_tab_edit)}",
                        selected = isEditMode,
                        accent = StudioBlue,
                        onClick = { onSelectSubTab(ImageSubTab.EDIT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("image_subtab_edit")
                    )
                }
            }
        }

        // 2. Reference Image Uploader (Edit Mode Only)
        if (isEditMode) {
            item {
                StudioCard(borderColor = StudioBlue.copy(alpha = 0.45f)) {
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
                                tint = StudioBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.image_pick_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioTextPrimary
                            )
                        }
                        if (referenceImage != null) {
                            StudioBadge(
                                text = "${referenceImage.width}×${referenceImage.height}",
                                accentColor = StudioEmerald,
                                isMono = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.image_pick_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (referenceImage != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(StudioBg)
                                .border(1.dp, StudioBorderBright, RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = referenceImage.bytes,
                                contentDescription = stringResource(R.string.cd_selected_image),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = onClearReferenceImage,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .testTag("clear_edit_image_button")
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
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, StudioBlue.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pick_edit_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = StudioBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (referenceImage == null) R.string.image_pick_button
                                else R.string.image_change_button
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioTextPrimary
                        )
                    }
                }
            }
        }

        // 3. Persian-to-Prompt Engine Card
        item {
            StudioCard(borderColor = StudioEmerald.copy(alpha = 0.38f)) {
                Text(
                    text = stringResource(
                        if (isEditMode) R.string.image_persian_label_edit
                        else R.string.image_persian_label_generate
                    ),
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
                            text = stringResource(
                                if (isEditMode) R.string.image_persian_hint_edit
                                else R.string.image_persian_hint_generate
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary.copy(alpha = 0.7f)
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = StudioTextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioEmerald,
                        unfocusedBorderColor = StudioBorder,
                        cursorColor = StudioEmerald
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("image_persian_prompt_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onTranslatePrompt,
                    enabled = !isTranslating && persianPrompt.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioBlue.copy(alpha = 0.22f),
                        contentColor = StudioBlue
                    ),
                    border = BorderStroke(1.dp, StudioBlue.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("image_translate_prompt_button")
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = StudioBlue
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
                    text = stringResource(R.string.english_prompt_label),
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
                                text = stringResource(R.string.english_prompt_hint),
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
                            focusedBorderColor = StudioEmerald,
                            unfocusedBorderColor = StudioBorder,
                            cursorColor = StudioEmerald
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("image_english_prompt_input")
                    )
                }
            }
        }

        // 4. Generation / Edit Parameters Card
        item {
            StudioCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = StudioEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.image_params_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.param_max_dim),
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(512, 768, 1024).forEach { dim ->
                        val selected = maxDim == dim
                        Surface(
                            onClick = { onMaxDimChange(dim) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) StudioEmerald.copy(alpha = 0.18f) else StudioSurfaceInput,
                            border = BorderStroke(
                                1.dp,
                                if (selected) StudioEmerald else StudioBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("dim_chip_$dim")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${dim}px",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = if (selected) StudioEmerald else StudioTextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Steps Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.param_steps),
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextSecondary
                    )
                    Text(
                        text = steps.toString(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = StudioEmerald
                    )
                }
                Slider(
                    value = steps.toFloat(),
                    onValueChange = { onStepsChange(it.roundToInt()) },
                    valueRange = 8f..40f,
                    colors = SliderDefaults.colors(
                        thumbColor = StudioEmerald,
                        activeTrackColor = StudioEmerald,
                        inactiveTrackColor = StudioSurfaceInput
                    ),
                    modifier = Modifier.testTag("image_steps_slider")
                )

                // CFG Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.param_cfg),
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextSecondary
                    )
                    Text(
                        text = String.format("%.1f", cfg),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = StudioBlue
                    )
                }
                Slider(
                    value = cfg,
                    onValueChange = onCfgChange,
                    valueRange = 1.0f..10.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = StudioBlue,
                        activeTrackColor = StudioBlue,
                        inactiveTrackColor = StudioSurfaceInput
                    ),
                    modifier = Modifier.testTag("image_cfg_slider")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onStartJob,
                    enabled = !isJobActive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEditMode) StudioBlue else StudioEmerald,
                        contentColor = if (isEditMode) Color.White else Color(0xFF042018)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("image_start_job_button")
                ) {
                    Icon(
                        imageVector = if (isEditMode) Icons.Rounded.Edit else Icons.Rounded.Brush,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (isEditMode) R.string.action_edit_image
                            else R.string.action_generate_image
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // 5. Errors & Live Progress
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
                    accentColor = StudioEmerald,
                    onCancel = onCancelJob
                )
            }
        }

        // 6. Generated Image Output Showcase
        if (jobState.phase == JobPhase.COMPLETED && !jobState.resultUrl.isNullOrBlank()) {
            item {
                val resultUrl = jobState.resultUrl
                val fileName = "studio_img_${jobState.jobId ?: System.currentTimeMillis()}.png"
                StudioCard(borderColor = StudioEmerald.copy(alpha = 0.55f)) {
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
                        if (!jobState.jobId.isNullOrBlank()) {
                            StudioBadge(
                                text = "#${jobState.jobId}",
                                accentColor = StudioEmerald,
                                isMono = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(StudioBg)
                            .border(1.dp, StudioBorderBright, RoundedCornerShape(14.dp))
                    ) {
                        AsyncImage(
                            model = resultUrl,
                            contentDescription = stringResource(R.string.cd_generated_image),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onDownloadImage(resultUrl, fileName) },
                        enabled = !isBusyTransfer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioEmerald,
                            contentColor = Color(0xFF042018)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("download_generated_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_download),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSendToEdit(resultUrl) },
                            enabled = !isBusyTransfer,
                            border = BorderStroke(1.dp, StudioBlue.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("send_result_to_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = StudioBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.action_send_to_edit),
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { onSendToVideo(resultUrl) },
                            enabled = !isBusyTransfer,
                            border = BorderStroke(1.dp, StudioPurple.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("send_result_to_video_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = null,
                                tint = StudioPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.action_send_to_video),
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SubTabPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.55f)) else null
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) accent else StudioTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
