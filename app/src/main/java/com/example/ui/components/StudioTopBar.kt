package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ConnectionStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderBright
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioRed
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceInput
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun StudioTopBar(
    subtitleGpu: String,
    connectionStatus: ConnectionStatus,
    textStatus: ConnectionStatus,
    imageStatus: ConnectionStatus,
    videoStatus: ConnectionStatus,
    isDrawerOpen: Boolean,
    textServerUrlInput: String,
    imageServerUrlInput: String,
    videoServerUrlInput: String,
    connectionMessage: String?,
    onToggleDrawer: () -> Unit,
    onTextUrlChanged: (String) -> Unit,
    onImageUrlChanged: (String) -> Unit,
    onVideoUrlChanged: (String) -> Unit,
    onTestAndConnect: () -> Unit,
    onCopyKaggleCode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = StudioBg.copy(alpha = 0.96f),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(StudioBlue, StudioPurple)
                                )
                            )
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = stringResource(R.string.cd_app_logo),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "⚡ ${stringResource(R.string.app_name)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StudioTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (subtitleGpu.isNotBlank()) subtitleGpu else stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                val statusColor = when (connectionStatus) {
                    ConnectionStatus.CONNECTED -> StudioEmerald
                    ConnectionStatus.CHECKING -> StudioAmber
                    ConnectionStatus.DISCONNECTED -> StudioRed
                }
                val activeCount = listOf(textStatus, imageStatus, videoStatus).count { it == ConnectionStatus.CONNECTED }
                val statusLabel = when (connectionStatus) {
                    ConnectionStatus.CONNECTED -> if (activeCount > 1) "$activeCount سرور متصل" else stringResource(R.string.status_connected)
                    ConnectionStatus.CHECKING -> stringResource(R.string.status_checking)
                    ConnectionStatus.DISCONNECTED -> stringResource(R.string.status_disconnected)
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .testTag("connection_status_pill")
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleDrawer)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (connectionStatus == ConnectionStatus.CHECKING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(10.dp),
                                strokeWidth = 1.6.dp,
                                color = statusColor
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                        }
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = statusColor
                        )
                        Icon(
                            imageVector = if (isDrawerOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = stringResource(R.string.connection_drawer_title),
                            tint = statusColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isDrawerOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorderBright)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = StudioBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مدیریت سرورهای اختصاصی Kaggle",
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioTextPrimary
                            )
                        }

                        ServerEndpointField(
                            title = "۱. سرور متن و مترجم پرامپت (Qwen 3.5 / LLM)",
                            status = textStatus,
                            value = textServerUrlInput,
                            onValueChange = onTextUrlChanged,
                            accentColor = StudioBlue
                        )

                        ServerEndpointField(
                            title = "۲. سرور استودیو عکس (Qwen-Image / FLUX)",
                            status = imageStatus,
                            value = imageServerUrlInput,
                            onValueChange = onImageUrlChanged,
                            accentColor = StudioEmerald
                        )

                        ServerEndpointField(
                            title = "۳. سرور استودیو ویدئو (Wan 2.1 / HunyuanVideo)",
                            status = videoStatus,
                            value = videoServerUrlInput,
                            onValueChange = onVideoUrlChanged,
                            accentColor = StudioPurple
                        )

                        if (!connectionMessage.isNullOrBlank()) {
                            val msgColor = if (connectionStatus == ConnectionStatus.CONNECTED) StudioEmerald else StudioRed
                            Text(
                                text = connectionMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = msgColor
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onTestAndConnect,
                                enabled = connectionStatus != ConnectionStatus.CHECKING,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudioBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_connect_button")
                            ) {
                                if (connectionStatus == ConnectionStatus.CHECKING) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "اتصال همه سرورها",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = onCopyKaggleCode,
                                border = BorderStroke(1.dp, StudioBorderBright),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_kaggle_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = StudioEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_copy_kaggle_code),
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

            HorizontalDivider(
                thickness = 1.dp,
                color = StudioBorder.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun ServerEndpointField(
    title: String,
    status: ConnectionStatus,
    value: String,
    onValueChange: (String) -> Unit,
    accentColor: Color
) {
    val dotColor = when (status) {
        ConnectionStatus.CONNECTED -> StudioEmerald
        ConnectionStatus.CHECKING -> StudioAmber
        ConnectionStatus.DISCONNECTED -> Color.Gray
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = title,
                color = StudioTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "https://xxxx.trycloudflare.com",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = StudioTextSecondary.copy(alpha = 0.5f)
                    )
                },
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = StudioTextPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioSurfaceInput,
                    unfocusedContainerColor = StudioSurfaceInput,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = StudioBorder,
                    cursorColor = accentColor
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
