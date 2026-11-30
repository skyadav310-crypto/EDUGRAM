package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ClosedCaptionOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.VideoNotes
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun BiteSizedVideoContent(
    postId: String,
    title: String,
    videoNotes: VideoNotes,
    customImageUri: String?,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.18f) }
    var speedMultiplier by remember { mutableFloatStateOf(1.0f) }
    var captionsEnabled by remember { mutableStateOf(true) }
    var notesExpanded by remember { mutableStateOf(false) }
    var copiedFeedback by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(isPlaying, speedMultiplier) {
        while (isPlaying) {
            delay(60L)
            val step = (0.06f / videoNotes.durationSeconds.coerceAtLeast(10)) * speedMultiplier
            progress = if (progress + step >= 1f) 0f else progress + step
        }
    }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1800L)
            copiedFeedback = false
        }
    }

    val currentSecond = (progress * videoNotes.durationSeconds).toInt()
    val activeCaption = if (videoNotes.captions.isNotEmpty()) {
        val idx = ((progress * videoNotes.captions.size).toInt())
            .coerceIn(0, videoNotes.captions.lastIndex)
        videoNotes.captions[idx]
    } else {
        title
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Reels-style vertical player container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(Color(0xFF090D1A))
                .clickable { isPlaying = !isPlaying }
                .testTag("video_player_$postId")
        ) {
            if (customImageUri != null) {
                AsyncImage(
                    model = customImageUri,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (videoNotes.coverRes != null) {
                Image(
                    painter = painterResource(id = videoNotes.coverRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Live animated wave/signal canvas overlay reflecting playback time
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val phase = progress * 10f * PI.toFloat()

                val wave1 = Path().apply {
                    val baseY = h * 0.45f
                    moveTo(0f, baseY)
                    var x = 0f
                    while (x <= w) {
                        val y = baseY + sin((x / w) * 4f * PI.toFloat() + phase) * 26f
                        lineTo(x, y)
                        x += 8f
                    }
                }
                val wave2 = Path().apply {
                    val baseY = h * 0.55f
                    moveTo(0f, baseY)
                    var x = 0f
                    while (x <= w) {
                        val y = baseY + sin((x / w) * 3f * PI.toFloat() - phase * 1.3f) * 20f
                        lineTo(x, y)
                        x += 8f
                    }
                }
                drawPath(
                    path = wave1,
                    color = Color(0x9938BDF8),
                    style = Stroke(width = 3.dp.toPx())
                )
                drawPath(
                    path = wave2,
                    color = Color(0x88A78BFA),
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // Moving focal particle
                val px = (progress * w) % w
                val py = h * 0.45f + sin((px / w) * 4f * PI.toFloat() + phase) * 26f
                drawCircle(
                    color = Color(0xFFFBBF24),
                    radius = 6.dp.toPx(),
                    center = Offset(px, py)
                )
            }

            // Gradient scrim for controls legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x66000000),
                            0.45f to Color.Transparent,
                            1.0f to Color(0xCC050814)
                        )
                    )
            )

            // Top overlay badges (Duration + Speed + Captions)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xAA0F172A)
                ) {
                    Text(
                        text = String.format("0:%02d / 0:%02d", currentSecond, videoNotes.durationSeconds),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                speedMultiplier = if (speedMultiplier == 1.0f) 1.5f else 1.0f
                            },
                        shape = RoundedCornerShape(50),
                        color = Color(0xAA0F172A)
                    ) {
                        Text(
                            text = if (speedMultiplier == 1.0f) "1.0x" else "1.5x",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { captionsEnabled = !captionsEnabled },
                        shape = RoundedCornerShape(50),
                        color = Color(0xAA0F172A)
                    ) {
                        Icon(
                            imageVector = if (captionsEnabled) {
                                Icons.Filled.ClosedCaption
                            } else {
                                Icons.Outlined.ClosedCaptionOff
                            },
                            contentDescription = "Toggle Captions",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .size(18.dp)
                        )
                    }
                }
            }

            // Center Play/Pause indicator when paused
            if (!isPlaying) {
                Surface(
                    modifier = Modifier
                        .size(58.dp)
                        .align(Alignment.Center),
                    shape = CircleShape,
                    color = Color(0xCC0F172A)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play video",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            // Bottom synced captions + timeline scrubber
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (captionsEnabled) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xB80F172A)
                    ) {
                        Text(
                            text = activeCaption,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x881E293B))
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape),
                        color = Color(0xFF38BDF8),
                        trackColor = Color(0x44FFFFFF)
                    )
                }
            }
        }

        // Expandable "Key Takeaways & Code/Formula Notes" drawer underneath
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable { notesExpanded = !notesExpanded }
                .testTag("video_notes_toggle_$postId"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Key Takeaways & Formula Notes",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = if (notesExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (notesExpanded) "Collapse notes" else "Expand notes",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = notesExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0F172A)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = videoNotes.formulaOrCodeTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(videoNotes.formulaOrCode))
                                                copiedFeedback = true
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy note",
                                            tint = Color(0xFF38BDF8),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (copiedFeedback) "Copied" else "Copy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF38BDF8)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = videoNotes.formulaOrCode,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        lineHeight = 18.sp
                                    ),
                                    color = Color(0xFFF8FAFC)
                                )
                            }
                        }

                        videoNotes.keyTakeaways.forEachIndexed { idx, bullet ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
