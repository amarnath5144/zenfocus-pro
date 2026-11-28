package com.zenfocus.pro.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.data.local.ZenPreferencesState
import com.zenfocus.pro.data.model.SoundPreset
import com.zenfocus.pro.service.ActiveTimerSessionState
import com.zenfocus.pro.ui.theme.DeepForestObsidian
import com.zenfocus.pro.ui.theme.EmeraldDeep
import com.zenfocus.pro.ui.theme.EmeraldGlow
import com.zenfocus.pro.ui.theme.EmeraldVibrant
import com.zenfocus.pro.ui.theme.JadeMist
import com.zenfocus.pro.ui.theme.SageMuted
import com.zenfocus.pro.ui.theme.SanctuaryCardElevated
import com.zenfocus.pro.ui.theme.SanctuaryCardSurface
import com.zenfocus.pro.ui.theme.SlateBorder
import com.zenfocus.pro.ui.theme.WarmGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SoundscapesScreen(
    sessionState: ActiveTimerSessionState,
    preferences: ZenPreferencesState,
    onSelectPreset: (SoundPreset) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTogglePlayDuringFocus: (Boolean) -> Unit,
    onToggleLivePreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isAudioActive = (sessionState.isRunning && !sessionState.isPaused && preferences.playSoundDuringFocus) ||
        sessionState.isPreviewingSound

    val sortedPresets = SoundPreset.entries.sortedBy { it.order }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = "PROCEDURAL 16-BIT PCM SYNTHESIZER",
            style = MaterialTheme.typography.labelMedium,
            color = WarmGold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Meditative Soundscapes",
            style = MaterialTheme.typography.displayMedium,
            color = JadeMist
        )
        Text(
            text = "Real-time mathematical AudioTrack synthesis with zero external audio files. Smooth fade-in and harmonic breathing modulation.",
            style = MaterialTheme.typography.bodyMedium,
            color = SageMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Live Oscillator Waveform & Master Volume Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, if (isAudioActive) EmeraldGlow else SlateBorder),
            colors = CardDefaults.cardColors(containerColor = SanctuaryCardSurface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = preferences.selectedSoundPreset.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = JadeMist
                        )
                        Text(
                            text = preferences.selectedSoundPreset.frequencyTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldGlow
                        )
                    }

                    Button(
                        onClick = onToggleLivePreview,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAudioActive) WarmGold else EmeraldGlow,
                            contentColor = DeepForestObsidian
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("sound_preview_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isAudioActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAudioActive) "Stop Audio" else "Test Synth",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Real-time animated harmonic wave visualizer
                LiveHarmonicWaveformCanvas(
                    isActive = isAudioActive,
                    preset = preferences.selectedSoundPreset,
                    volume = preferences.soundVolume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Volume Control Slider
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VolumeUp,
                        contentDescription = "Master Synthesis Volume",
                        tint = EmeraldGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Slider(
                        value = preferences.soundVolume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldGlow,
                            activeTrackColor = EmeraldGlow,
                            inactiveTrackColor = SanctuaryCardElevated
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sound_volume_slider")
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${(preferences.soundVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = JadeMist
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auto-play soundscape during focus sessions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SageMuted
                    )
                    Switch(
                        checked = preferences.playSoundDuringFocus,
                        onCheckedChange = onTogglePlayDuringFocus,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepForestObsidian,
                            checkedTrackColor = EmeraldGlow
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "SYNTHESIS PRESETS (OM CHANTING PRIORITY DEFAULT)",
            style = MaterialTheme.typography.labelMedium,
            color = WarmGold
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Sound Presets strictly ordered 1..4 with Om Chanting (ॐ) first
        sortedPresets.forEach { preset ->
            val isSelected = preferences.selectedSoundPreset == preset
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelectPreset(preset) }
                    .testTag("sound_preset_card_${preset.order}"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) EmeraldGlow else SlateBorder
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) SanctuaryCardElevated else SanctuaryCardSurface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = if (isSelected) EmeraldGlow else EmeraldDeep,
                                shape = CircleShape,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (preset == SoundPreset.OM_CHANTING) {
                                        Text(
                                            text = "ॐ",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) DeepForestObsidian else WarmGold
                                        )
                                    } else {
                                        Icon(
                                            imageVector = iconForPreset(preset),
                                            contentDescription = preset.displayName,
                                            tint = if (isSelected) DeepForestObsidian else EmeraldGlow,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${preset.order}. ${preset.displayName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = JadeMist
                                    )
                                    if (preset == SoundPreset.OM_CHANTING) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = WarmGold.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(0.5.dp, WarmGold)
                                        ) {
                                            Text(
                                                text = "DEFAULT",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = WarmGold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldGlow
                                )
                            }
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected Preset",
                                tint = EmeraldGlow,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = preset.synthesisDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = SageMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun iconForPreset(preset: SoundPreset): ImageVector {
    return when (preset) {
        SoundPreset.OM_CHANTING -> Icons.Default.SelfImprovement
        SoundPreset.SOFT_ASMR_RAIN -> Icons.Default.WaterDrop
        SoundPreset.TIBETAN_SINGING_BOWL -> Icons.Default.NotificationsActive
        SoundPreset.DEEP_FOREST_WIND -> Icons.Default.Air
    }
}

@Composable
private fun LiveHarmonicWaveformCanvas(
    isActive: Boolean,
    preset: SoundPreset,
    volume: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "synth_waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val amp = if (isActive) (h * 0.36f * volume.coerceAtLeast(0.15f)) else (h * 0.08f)

        val freqMultiplier = when (preset) {
            SoundPreset.OM_CHANTING -> 2.2f
            SoundPreset.SOFT_ASMR_RAIN -> 5.5f
            SoundPreset.TIBETAN_SINGING_BOWL -> 3.4f
            SoundPreset.DEEP_FOREST_WIND -> 1.6f
        }

        val primaryPath = Path()
        val harmonicPath = Path()
        val steps = 80
        for (i in 0..steps) {
            val x = (i.toFloat() / steps) * w
            val normX = (i.toFloat() / steps) * (2f * PI).toFloat()
            val envelope = sin((i.toFloat() / steps) * PI).toFloat()

            val y1 = midY + sin(normX * freqMultiplier + phase) * amp * envelope
            val y2 = midY + sin(normX * (freqMultiplier * 2f) - phase * 1.3f) * (amp * 0.55f) * envelope

            if (i == 0) {
                primaryPath.moveTo(x, y1)
                harmonicPath.moveTo(x, y2)
            } else {
                primaryPath.lineTo(x, y1)
                harmonicPath.lineTo(x, y2)
            }
        }

        drawLine(
            color = SlateBorder,
            start = Offset(0f, midY),
            end = Offset(w, midY),
            strokeWidth = 1.dp.toPx()
        )

        drawPath(
            path = harmonicPath,
            color = WarmGold.copy(alpha = if (isActive) 0.55f else 0.25f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        drawPath(
            path = primaryPath,
            color = if (isActive) EmeraldGlow else EmeraldVibrant.copy(alpha = 0.45f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
