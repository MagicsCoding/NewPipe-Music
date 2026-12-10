package org.schabi.newpipe.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import org.schabi.newpipe.music.model.PlayerUiState
import org.schabi.newpipe.music.ui.theme.GlassBorderSubtle
import org.schabi.newpipe.music.ui.theme.GlassFill
import org.schabi.newpipe.music.ui.theme.SurfaceDark
import org.schabi.newpipe.music.ui.theme.TextPrimary
import org.schabi.newpipe.music.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioControlsSheet(
    playerState: PlayerUiState,
    sleepTimerRemainingSec: Int?,
    onDismiss: () -> Unit,
    onUpdatePlaybackParams: (Float, Float, Boolean) -> Unit,
    onSetSleepTimerMinutes: (Int) -> Unit
) {
    val currentSemitones = ((12.0 * ln(playerState.playbackPitch.toDouble().coerceAtLeast(0.25)) / ln(2.0))
        .roundToInt())
        .coerceIn(-12, 12)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Audio FX & Sleep Timer",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Tempo, semitone pitch, skip silence & auto-pause",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Vibes Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetChip(
                    label = "Normal",
                    selected = playerState.playbackSpeed in 0.98f..1.02f && currentSemitones == 0,
                    onClick = { onUpdatePlaybackParams(1.0f, 1.0f, playerState.skipSilence) },
                    modifier = Modifier.weight(1f)
                )
                PresetChip(
                    label = "Slowed",
                    selected = playerState.playbackSpeed in 0.82f..0.88f && currentSemitones == -2,
                    onClick = {
                        val pitch = 2.0.pow(-2.0 / 12.0).toFloat()
                        onUpdatePlaybackParams(0.85f, pitch, false)
                    },
                    modifier = Modifier.weight(1f)
                )
                PresetChip(
                    label = "Nightcore",
                    selected = playerState.playbackSpeed in 1.18f..1.24f && currentSemitones == 3,
                    onClick = {
                        val pitch = 2.0.pow(3.0 / 12.0).toFloat()
                        onUpdatePlaybackParams(1.2f, pitch, false)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Playback Speed
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Speed", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = "%.2fx".format(playerState.playbackSpeed),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = playerState.playbackSpeed.coerceIn(0.5f, 2.0f),
                onValueChange = { newSpeed ->
                    val snapped = (newSpeed * 20f).roundToInt() / 20f
                    onUpdatePlaybackParams(snapped, playerState.playbackPitch, playerState.skipSilence)
                },
                valueRange = 0.5f..2.0f
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Semitone Pitch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Pitch (Semitones)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = "${if (currentSemitones > 0) "+" else ""}$currentSemitones st",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = currentSemitones.toFloat(),
                onValueChange = { newSt ->
                    val st = newSt.roundToInt().coerceIn(-12, 12)
                    val pitch = 2.0.pow(st / 12.0).toFloat()
                    onUpdatePlaybackParams(playerState.playbackSpeed, pitch, playerState.skipSilence)
                },
                valueRange = -12f..12f,
                steps = 23
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Skip Silence
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Skip silence", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = "Automatically trim quiet gaps in audio",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = playerState.skipSilence,
                    onCheckedChange = { enabled ->
                        onUpdatePlaybackParams(playerState.playbackSpeed, playerState.playbackPitch, enabled)
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Sleep Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Sleep timer", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                if (sleepTimerRemainingSec != null) {
                    val mins = sleepTimerRemainingSec / 60
                    val secs = sleepTimerRemainingSec % 60
                    Text(
                        text = "Pausing in %d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            val timerOptions = listOf(0, 15, 30, 45, 60)
            LazyRow(
                contentPadding = PaddingValues(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(timerOptions) { mins ->
                    val isSelected = if (mins == 0) {
                        sleepTimerRemainingSec == null
                    } else {
                        sleepTimerRemainingSec != null && ((sleepTimerRemainingSec + 59) / 60) == mins
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else GlassFill)
                            .border(
                                1.dp,
                                if (isSelected) Color.Transparent else GlassBorderSubtle,
                                RoundedCornerShape(18.dp)
                            )
                            .clickable { onSetSleepTimerMinutes(mins) }
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = if (mins == 0) "Off" else "${mins}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else GlassFill)
            .border(
                1.dp,
                if (selected) Color.Transparent else GlassBorderSubtle,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
