package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.ActiveJobState
import com.example.data.JobPhase
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioRed
import com.example.ui.theme.StudioRedContainer
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceInput
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    borderColor: Color = StudioBorder,
    containerColor: Color = StudioSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StudioBadge(
    text: String,
    accentColor: Color,
    icon: ImageVector? = null,
    isMono: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = 0.14f))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = if (isMono) JetBrainsMonoFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = accentColor
        )
    }
}

@Composable
fun StudioErrorBanner(
    message: String,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = StudioRedContainer.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, StudioRed.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = StudioRed,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = StudioTextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.recovery_close),
                        tint = StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun JobProgressCard(
    job: ActiveJobState,
    accentColor: Color,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (job.phase != JobPhase.SUBMITTING && job.phase != JobPhase.RUNNING) return

    val animatedProgress by animateFloatAsState(
        targetValue = job.progress.coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 350),
        label = "job_progress"
    )
    val percent = (animatedProgress * 100).toInt()

    StudioCard(
        modifier = modifier.testTag("job_progress_card"),
        borderColor = accentColor.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.2.dp,
                    color = accentColor
                )
                Column {
                    Text(
                        text = job.statusText.ifBlank { stringResource(R.string.job_processing) },
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioTextPrimary
                    )
                    if (!job.jobId.isNullOrBlank()) {
                        Text(
                            text = "Job #${job.jobId}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = StudioTextSecondary
                        )
                    }
                }
            }
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(StudioSurfaceInput)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accentColor, StudioBlue, StudioEmerald)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.testTag("cancel_job_button")
            ) {
                Text(
                    text = stringResource(R.string.job_cancel),
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioTextSecondary
                )
            }
        }
    }
}

@Composable
fun StudioVideoPlayer(
    videoUrl: String,
    aspectRatio: String = "9:16",
    modifier: Modifier = Modifier
) {
    var isPrepared by remember(videoUrl) { mutableStateOf(false) }
    var isPlaying by remember(videoUrl) { mutableStateOf(true) }
    var hasError by remember(videoUrl) { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    val ratio = if (aspectRatio.startsWith("16")) 16f / 9f else 9f / 14f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.dp, StudioPurple.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    val controller = MediaController(ctx)
                    controller.setAnchorView(this)
                    setMediaController(controller)
                    setOnPreparedListener { mp ->
                        mp.isLooping = true
                        isPrepared = true
                        hasError = false
                        start()
                        isPlaying = true
                    }
                    setOnErrorListener { _, _, _ ->
                        isPrepared = false
                        hasError = true
                        true
                    }
                    setVideoURI(Uri.parse(videoUrl))
                    videoViewRef = this
                }
            },
            update = { view ->
                videoViewRef = view
                if (view.tag != videoUrl) {
                    view.tag = videoUrl
                    isPrepared = false
                    hasError = false
                    view.setVideoURI(Uri.parse(videoUrl))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (!isPrepared && !hasError) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(
                    color = StudioPurple,
                    modifier = Modifier.size(30.dp),
                    strokeWidth = 2.5.dp
                )
                Text(
                    text = "در حال بارگذاری ویدئو…",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioTextSecondary
                )
            }
        }

        if (hasError) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = StudioRed,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "پخش مستقیم ممکن نشد؛ می‌توانید فایل MP4 را دانلود کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTextPrimary
                )
            }
        }

        if (isPrepared) {
            IconButton(
                onClick = {
                    val v = videoViewRef ?: return@IconButton
                    if (v.isPlaying) {
                        v.pause()
                        isPlaying = false
                    } else {
                        v.start()
                        isPlaying = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "توقف" else "پخش",
                    tint = StudioTextPrimary
                )
            }
        }
    }
}
