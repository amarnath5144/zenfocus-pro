package com.zenfocus.pro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.R
import com.zenfocus.pro.data.local.ZenPreferencesState
import com.zenfocus.pro.service.ActiveTimerSessionState
import com.zenfocus.pro.ui.components.InteractiveBonsaiCanvas
import com.zenfocus.pro.ui.theme.AlertCoral
import com.zenfocus.pro.ui.theme.DeepForestObsidian
import com.zenfocus.pro.ui.theme.EmeraldDeep
import com.zenfocus.pro.ui.theme.EmeraldGlow
import com.zenfocus.pro.ui.theme.JadeMist
import com.zenfocus.pro.ui.theme.SageMuted
import com.zenfocus.pro.ui.theme.SanctuaryCardElevated
import com.zenfocus.pro.ui.theme.SanctuaryCardSurface
import com.zenfocus.pro.ui.theme.SlateBorder
import com.zenfocus.pro.ui.theme.WarmGold

private val DURATION_PRESETS = listOf(15, 25, 45, 60)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SanctuaryTimerHubScreen(
    sessionState: ActiveTimerSessionState,
    preferences: ZenPreferencesState,
    totalFocusedMinutes: Int,
    completedSessionsCount: Int,
    blockedAppsCount: Int,
    isCoreGuardActive: Boolean,
    onBonsaiTapped: () -> Unit,
    onSelectDurationMinutes: (Int) -> Unit,
    onTogglePauseResume: () -> Unit,
    onStopFocus: () -> Unit,
    onToggleSoundMute: (Boolean) -> Unit,
    onNavigateToSoundscapes: () -> Unit,
    onNavigateToBlocker: () -> Unit,
    onNavigateToGuard: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomDurationDialog by remember { mutableStateOf(false) }
    var customMinutesInput by remember(preferences.selectedDurationMinutes) {
        mutableStateOf(preferences.selectedDurationMinutes.toString())
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sanctuary Top Atmospheric Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, SlateBorder),
            colors = CardDefaults.cardColors(containerColor = SanctuaryCardSurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sanctuary_banner_1795799004860),
                    contentDescription = "Zen Focus Sanctuary Twilight Garden",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    DeepForestObsidian.copy(alpha = 0.90f),
                                    DeepForestObsidian.copy(alpha = 0.65f),
                                    DeepForestObsidian.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ZENFOCUS PRO • SANCTUARY",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (sessionState.isRunning) {
                                    "Deep Focus in Progress"
                                } else {
                                    "Cultivate Stillness & Clarity"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = JadeMist
                            )
                            Text(
                                text = "$totalFocusedMinutes mins focused • $completedSessionsCount trees grown",
                                style = MaterialTheme.typography.bodySmall,
                                color = SageMuted
                            )
                        }

                        // Quick Guard Shield Status Pill
                        Surface(
                            color = if (isCoreGuardActive) EmeraldDeep else SanctuaryCardElevated,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isCoreGuardActive) EmeraldGlow else WarmGold
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onNavigateToGuard() }
                                .testTag("sanctuary_guard_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "MIUI Guard Status",
                                    tint = if (isCoreGuardActive) EmeraldGlow else WarmGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCoreGuardActive) "MIUI Ready" else "Setup Guard",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = JadeMist
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Central Interactive Bonsai Tree Canvas
        InteractiveBonsaiCanvas(
            isRunning = sessionState.isRunning,
            isPaused = sessionState.isPaused,
            progressFraction = sessionState.progressFraction,
            formattedTime = sessionState.formattedTimeRemaining,
            stageTitle = sessionState.bonsaiStage.title,
            onBonsaiTapped = onBonsaiTapped
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (!sessionState.isRunning) {
                "Tap the glowing Bonsai tree to start your focus countdown immediately"
            } else {
                "Bonsai Stage: ${sessionState.bonsaiStage.title} (${(sessionState.progressFraction * 100).toInt()}%)"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = SageMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Duration Presets (15m, 25m, 45m, 60m, Custom) selectable before starting
        AnimatedVisibility(visible = !sessionState.isRunning) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "SELECT FOCUS DURATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmGold
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DURATION_PRESETS.forEach { presetMins ->
                        val isSelected = preferences.selectedDurationMinutes == presetMins
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectDurationMinutes(presetMins) },
                            label = {
                                Text(
                                    text = "${presetMins}m",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldGlow,
                                selectedLabelColor = DeepForestObsidian,
                                containerColor = SanctuaryCardSurface,
                                labelColor = JadeMist
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = SlateBorder,
                                selectedBorderColor = EmeraldGlow
                            ),
                            modifier = Modifier.testTag("duration_chip_${presetMins}m")
                        )
                    }

                    val isCustomSelected = preferences.selectedDurationMinutes !in DURATION_PRESETS
                    FilterChip(
                        selected = isCustomSelected,
                        onClick = { showCustomDurationDialog = true },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Custom Duration",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (isCustomSelected) {
                                    "Custom (${preferences.selectedDurationMinutes}m)"
                                } else {
                                    "Custom"
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmGold,
                            selectedLabelColor = DeepForestObsidian,
                            containerColor = SanctuaryCardSurface,
                            labelColor = JadeMist
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isCustomSelected,
                            borderColor = SlateBorder,
                            selectedBorderColor = WarmGold
                        ),
                        modifier = Modifier.testTag("duration_chip_custom")
                    )
                }
            }
        }

        // Active Session Controls when running
        AnimatedVisibility(visible = sessionState.isRunning) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Button(
                    onClick = onTogglePauseResume,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (sessionState.isPaused) EmeraldGlow else WarmGold,
                        contentColor = DeepForestObsidian
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("pause_resume_focus_button")
                ) {
                    Icon(
                        imageVector = if (sessionState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (sessionState.isPaused) "Resume Focus" else "Pause Timer",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedButton(
                    onClick = onStopFocus,
                    border = BorderStroke(1.dp, AlertCoral),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCoral),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("stop_focus_button")
                ) {
                    Icon(imageVector = Icons.Default.Stop, contentDescription = "End Session")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "End", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Meditative Soundscape & App Blocker Summary Cards
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Soundscape Card (Om Chanting default)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigateToSoundscapes() }
                    .testTag("sanctuary_sound_card"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SlateBorder),
                colors = CardDefaults.cardColors(containerColor = SanctuaryCardSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = EmeraldDeep,
                            shape = CircleShape,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = "Soundscape",
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleSoundMute(!preferences.playSoundDuringFocus) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (preferences.playSoundDuringFocus) {
                                    Icons.Outlined.VolumeUp
                                } else {
                                    Icons.Outlined.VolumeOff
                                },
                                contentDescription = "Toggle Focus Audio",
                                tint = if (preferences.playSoundDuringFocus) EmeraldGlow else SageMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SOUNDSCAPE",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmGold
                    )
                    Text(
                        text = preferences.selectedSoundPreset.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = JadeMist,
                        maxLines = 1
                    )
                    Text(
                        text = if (preferences.playSoundDuringFocus) {
                            "16-bit PCM • ${(preferences.soundVolume * 100).toInt()}% Vol"
                        } else {
                            "Muted during focus"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SageMuted
                    )
                }
            }

            // Package Blocker Summary Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigateToBlocker() }
                    .testTag("sanctuary_blocker_card"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SlateBorder),
                colors = CardDefaults.cardColors(containerColor = SanctuaryCardSurface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SanctuaryCardElevated,
                            shape = CircleShape,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SelfImprovement,
                                    contentDescription = "App Shield",
                                    tint = WarmGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            color = if (preferences.strictBlockerEnabled) EmeraldDeep else SanctuaryCardElevated,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (preferences.strictBlockerEnabled) "ON" else "OFF",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (preferences.strictBlockerEnabled) EmeraldGlow else SageMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "APP SHIELD",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmGold
                    )
                    Text(
                        text = "$blockedAppsCount Blocked Apps",
                        style = MaterialTheme.typography.titleMedium,
                        color = JadeMist,
                        maxLines = 1
                    )
                    Text(
                        text = "Calm Overlay & Home redirect",
                        style = MaterialTheme.typography.bodySmall,
                        color = SageMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showCustomDurationDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDurationDialog = false },
            containerColor = SanctuaryCardSurface,
            titleContentColor = JadeMist,
            textContentColor = SageMuted,
            icon = {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = EmeraldGlow
                )
            },
            title = {
                Text(
                    text = "Custom Focus Duration",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter your desired focus session duration in minutes (1 – 240):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customMinutesInput,
                        onValueChange = { value ->
                            customMinutesInput = value.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("Minutes") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_duration_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customMinutesInput.toIntOrNull()?.coerceIn(1, 240) ?: 25
                        onSelectDurationMinutes(parsed)
                        showCustomDurationDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGlow,
                        contentColor = DeepForestObsidian
                    )
                ) {
                    Text("Set Duration")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDurationDialog = false }) {
                    Text("Cancel", color = SageMuted)
                }
            }
        )
    }
}
