package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.EpisodeDownloadEntity
import com.example.data.model.KDrama
import com.example.ui.theme.MintCompleted
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SakuraPinkBright
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflinePlayerSheet(
    download: EpisodeDownloadEntity,
    drama: KDrama?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isPlaying by remember { mutableStateOf(true) }
    var activeAudioCode by remember(download.id) { mutableStateOf(download.audioShortCode) }
    val totalSeconds = (download.durationMinutes * 60).coerceAtLeast(1800)
    var currentSecond by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        while (isPlaying && currentSecond < totalSeconds) {
            delay(1000L)
            currentSecond = (currentSecond + 1f).coerceAtMost(totalSeconds.toFloat())
        }
    }

    val episodeSummary = drama?.episodes?.find { it.number == download.episodeNumber }?.summary
        ?: drama?.synopsis
        ?: "Offline episode guide loaded from local device storage."

    val sampleCaption = remember(activeAudioCode, currentSecond.toInt() / 8) {
        when {
            activeAudioCode.contains("HI") || activeAudioCode.contains("DUAL") -> listOf(
                "“चाहे मौसम कितना भी बदले, मैं यहीं तुम्हारा इंतज़ार करूँगा।”",
                "“यह कहानी हमारे पहले वसंत से शुरू हुई थी।”",
                "“तुम्हारी यादें हर बारिश में वापस लौट आती हैं।”"
            )[(currentSecond.toInt() / 8) % 3]
            else -> listOf(
                "\"Even when every season changes, I'll stay right here beside you.\"",
                "\"This promise began on the very first spring night in Seoul.\"",
                "\"Every drop of rain brings back the moment we met.\""
            )[(currentSecond.toInt() / 8) % 3]
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.WifiOff, null, tint = MintCompleted, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Offline Preview Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = MintCompleted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(8.dp), color = SakuraPink.copy(alpha = 0.2f)) {
                        Text(
                            text = download.qualityBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = SakuraPinkBright,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                        Text(
                            text = download.audioShortCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Cinema Preview Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, SakuraPink.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            ) {
                if (drama != null) {
                    DramaPosterImage(
                        resId = drama.posterResId,
                        contentDescription = drama.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = sampleCaption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${download.dramaTitle} • Ep ${download.episodeNumber}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = download.episodeTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SakuraPinkBright
                )
                Text(
                    text = episodeSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Scrubber + Timer
            Column {
                Slider(
                    value = currentSecond,
                    onValueChange = { currentSecond = it },
                    valueRange = 0f..totalSeconds.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = SakuraPink,
                        activeTrackColor = SakuraPink,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatClock(currentSecond.toInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatClock(totalSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentSecond = (currentSecond - 10f).coerceAtLeast(0f) }) {
                    Icon(Icons.Rounded.Replay10, "Back 10 seconds", tint = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .size(56.dp)
                        .background(SakuraPink, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause preview" else "Play preview",
                        tint = Color(0xFF280515),
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(onClick = { currentSecond = (currentSecond + 10f).coerceAtMost(totalSeconds.toFloat()) }) {
                    Icon(Icons.Rounded.Forward10, "Forward 10 seconds", tint = MaterialTheme.colorScheme.onSurface)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Subtitles, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Text(
                    text = "Audio & Subtitles • ${formatStorageMb(download.estimatedSizeMb)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("HI DUB" to "Hindi Dub", "KO • HI" to "HI Sub", "KO • EN" to "EN Sub", "EN DUB" to "EN Dub").forEach { (code, label) ->
                    val selected = activeAudioCode == code
                    FilterChip(
                        selected = selected,
                        onClick = { activeAudioCode = code },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (code == "HI DUB") MaterialTheme.colorScheme.secondary else SakuraPink,
                            selectedLabelColor = Color(0xFF280515)
                        )
                    )
                }
            }

            drama?.platforms?.firstOrNull()?.let { platform ->
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(platform.officialUrl)))
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Stream Full Episode on ${platform.name}")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

private fun formatClock(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
