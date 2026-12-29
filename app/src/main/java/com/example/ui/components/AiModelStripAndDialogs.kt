package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AiModelEntry
import com.example.data.AiModelPurpose
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioRed
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceInput
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AiModelStrip(
    models: List<AiModelEntry>,
    selectedModelId: String?,
    accentColor: Color,
    onSelectModel: (AiModelEntry) -> Unit,
    onEditModel: (AiModelEntry) -> Unit,
    onCopyModelCode: (AiModelEntry) -> Unit,
    onAddNewModel: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    showHint: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    var longPressedModel by remember { mutableStateOf<AiModelEntry?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
            }

            models.forEach { model ->
                val isSelected = model.id == selectedModelId
                val hasCode = model.pythonCode.isNotBlank()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) accentColor.copy(alpha = 0.22f) else StudioSurfaceInput,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) accentColor else StudioBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .combinedClickable(
                            onClick = { onSelectModel(model) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                longPressedModel = model
                            }
                        )
                        .testTag("ai_model_chip_${model.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Code,
                                contentDescription = null,
                                tint = when {
                                    isSelected -> accentColor
                                    hasCode -> StudioEmerald
                                    else -> StudioTextSecondary
                                },
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = model.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) accentColor else StudioTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (hasCode) StudioEmerald else StudioAmber.copy(alpha = 0.7f))
                            )
                            Text(
                                text = if (hasCode) "کد پایتون ذخیره شده" else "بدون کد (لانگ کلیک → ویرایش)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasCode) StudioEmerald.copy(alpha = 0.9f) else StudioTextSecondary
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = onAddNewModel,
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("add_ai_model_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "افزودن هوش مصنوعی جدید",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "افزودن مدل",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                }
            }
        }

        if (showHint) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "با لمس مدل انتخاب می‌شود • با لانگ کلیک: ویرایش یا کپی کد پایتون",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary.copy(alpha = 0.85f)
            )
        }
    }

    longPressedModel?.let { target ->
        AlertDialog(
            onDismissRequest = { longPressedModel = null },
            containerColor = StudioSurfaceElevated,
            title = {
                Text(
                    text = target.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "کاربرد: ${target.purpose.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextSecondary
                    )
                    Button(
                        onClick = {
                            longPressedModel = null
                            onEditModel(target)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor.copy(alpha = 0.2f),
                            contentColor = accentColor
                        ),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("model_action_edit")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ویرایش", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            longPressedModel = null
                            onCopyModelCode(target)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioEmerald.copy(alpha = 0.2f),
                            contentColor = StudioEmerald
                        ),
                        border = BorderStroke(1.dp, StudioEmerald.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("model_action_copy")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("کپی کد پایتون", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { longPressedModel = null }) {
                    Text("بستن", color = StudioTextSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiModelEditorDialog(
    initialModel: AiModelEntry?,
    defaultPurpose: AiModelPurpose,
    onDismiss: () -> Unit,
    onSave: (existingId: String?, name: String, purpose: AiModelPurpose, pythonCode: String) -> Unit,
    onDelete: (String) -> Unit
) {
    var name by remember(initialModel) { mutableStateOf(initialModel?.name.orEmpty()) }
    var purpose by remember(initialModel, defaultPurpose) { mutableStateOf(initialModel?.purpose ?: defaultPurpose) }
    var pythonCode by remember(initialModel) { mutableStateOf(initialModel?.pythonCode.orEmpty()) }
    var confirmDelete by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurfaceElevated,
        title = {
            Text(
                text = if (initialModel == null) "افزودن هوش مصنوعی جدید" else "ویرایش هوش مصنوعی",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = StudioTextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام هوش مصنوعی") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceInput,
                        unfocusedContainerColor = StudioSurfaceInput,
                        focusedBorderColor = StudioEmerald,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = StudioTextPrimary,
                        unfocusedTextColor = StudioTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("model_editor_name_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "جهت چه کاری استفاده می‌شود؟",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioTextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiModelPurpose.entries.forEach { option ->
                            val selected = purpose == option
                            Surface(
                                onClick = { purpose = option },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) StudioEmerald.copy(alpha = 0.22f) else StudioSurfaceInput,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) StudioEmerald else StudioBorder
                                ),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) StudioEmerald else StudioTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "کد پایتون",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioTextPrimary
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = pythonCode,
                            onValueChange = { pythonCode = it },
                            minLines = 7,
                            maxLines = 12,
                            placeholder = {
                                Text(
                                    text = "# کد سالم پایتون خود را اینجا پیست کنید...",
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
                                unfocusedBorderColor = StudioBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("model_editor_code_input")
                        )
                    }
                }

                if (initialModel != null) {
                    if (confirmDelete) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "حذف شود؟",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioRed,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { confirmDelete = false }) {
                                Text("خیر", color = StudioTextSecondary)
                            }
                            Button(
                                onClick = { onDelete(initialModel.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudioRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("بله، حذف")
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { confirmDelete = true },
                            border = BorderStroke(1.dp, StudioRed.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = StudioRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حذف این مدل", color = StudioRed)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(initialModel?.id, name.trim(), purpose, pythonCode)
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioEmerald,
                    contentColor = Color(0xFF042018)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("model_editor_save_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ذخیره", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("انصراف", color = StudioTextSecondary)
            }
        }
    )
}
