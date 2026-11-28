package com.zenfocus.pro.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.zenfocus.pro.util.MiuiGuardStatus

/**
 * One-Tap Permission & MIUI 14 Setup Screen.
 *
 * Shows live status indicators (Active/Missing) with direct Intent shortcuts for:
 * 1. Accessibility Service
 * 2. Display Over Other Apps (Overlay)
 * 3. Ignore Battery Optimizations (crucial for MIUI 14)
 * 4. Optional Device Admin Anti-Uninstall Guard (never enabled automatically on launch so the user can always uninstall cleanly)
 */
@Composable
fun MiuiGuardSetupScreen(
    guardStatus: MiuiGuardStatus,
    onRefreshStatuses: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onRequestIgnoreBatteryOptimizations: () -> Unit,
    onToggleDeviceAdminGuard: (Boolean) -> Unit,
    onOpenMiuiAutostartSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ANDROID 13 & MIUI 14 OPTIMIZATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmGold
                )
                Text(
                    text = "Permission & MIUI Guard",
                    style = MaterialTheme.typography.displayMedium,
                    color = JadeMist
                )
            }

            IconButton(
                onClick = onRefreshStatuses,
                modifier = Modifier.testTag("refresh_permissions_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Permission Statuses",
                    tint = EmeraldGlow
                )
            }
        }

        Text(
            text = "Configure your device with one tap so MIUI 14 never terminates your Bonsai timer or blocks your Calm Sanctuary overlay.",
            style = MaterialTheme.typography.bodyMedium,
            color = SageMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Overall Readiness Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                1.dp,
                if (guardStatus.coreProtectionReady) EmeraldGlow else WarmGold
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (guardStatus.coreProtectionReady) EmeraldDeep else SanctuaryCardElevated
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (guardStatus.coreProtectionReady) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.WarningAmber
                    },
                    contentDescription = null,
                    tint = if (guardStatus.coreProtectionReady) EmeraldGlow else WarmGold,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = if (guardStatus.coreProtectionReady) {
                            "All Core MIUI 14 Protections Active"
                        } else {
                            "Core Permissions Needed for Full Blocking"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = JadeMist
                    )
                    Text(
                        text = if (guardStatus.coreProtectionReady) {
                            "Sticky Foreground Timer, Package Blocker, and Calm Overlay are fully armed."
                        } else {
                            "Tap the shortcut buttons below to activate any missing item."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (guardStatus.coreProtectionReady) JadeMist else SageMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Accessibility Service Card
        PermissionSetupItemCard(
            stepNumber = 1,
            title = "Accessibility Service (Package Detector)",
            description = "Detects foreground package events (TYPE_WINDOW_STATE_CHANGED) when a blocked app opens during focus. Zero screen-text or view-hierarchy scraping.",
            isActive = guardStatus.isAccessibilityEnabled,
            icon = Icons.Default.AccessibilityNew,
            actionButtonLabel = if (guardStatus.isAccessibilityEnabled) "Manage in Settings" else "Enable Accessibility",
            onActionClick = onOpenAccessibilitySettings,
            testTag = "guard_accessibility_button"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Display Over Other Apps (Overlay)
        PermissionSetupItemCard(
            stepNumber = 2,
            title = "Display Over Other Apps (Calm Overlay)",
            description = "Grants SYSTEM_ALERT_WINDOW permission to launch the full-screen Calm Blocking Overlay with remaining Bonsai focus time.",
            isActive = guardStatus.isOverlayGranted,
            icon = Icons.Default.Layers,
            actionButtonLabel = if (guardStatus.isOverlayGranted) "Configure Overlay" else "Grant Overlay Permission",
            onActionClick = onOpenOverlaySettings,
            testTag = "guard_overlay_button"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Ignore Battery Optimizations (MIUI 14 Essential)
        PermissionSetupItemCard(
            stepNumber = 3,
            title = "Ignore Battery Optimizations (MIUI 14)",
            description = "Prevents MIUI 14 Battery Saver from throttling the sticky ZenFocusForegroundService countdown or interrupting 16-bit PCM Om Chanting.",
            isActive = guardStatus.isBatteryOptimizationIgnored,
            icon = Icons.Default.BatteryChargingFull,
            actionButtonLabel = if (guardStatus.isBatteryOptimizationIgnored) "Unrestricted Active" else "Allow Unrestricted Battery",
            onActionClick = onRequestIgnoreBatteryOptimizations,
            testTag = "guard_battery_button"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Optional Device Admin Anti-Uninstall Guard (Explicit Toggle — never auto-enabled on launch)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(
                1.dp,
                if (guardStatus.isDeviceAdminEnabled) EmeraldGlow else SlateBorder
            ),
            colors = CardDefaults.cardColors(containerColor = SanctuaryCardSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = if (guardStatus.isDeviceAdminEnabled) EmeraldDeep else SanctuaryCardElevated,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = if (guardStatus.isDeviceAdminEnabled) EmeraldGlow else WarmGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "4. Optional Anti-Uninstall Guard",
                                style = MaterialTheme.typography.titleMedium,
                                color = JadeMist
                            )
                            StatusPillBadge(
                                isActive = guardStatus.isDeviceAdminEnabled,
                                activeText = "ACTIVE (OPTIONAL)",
                                missingText = "OFF (CLEAN UNINSTALL READY)"
                            )
                        }
                    }

                    Switch(
                        checked = guardStatus.isDeviceAdminEnabled,
                        onCheckedChange = { shouldEnable ->
                            onToggleDeviceAdminGuard(shouldEnable)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepForestObsidian,
                            checkedTrackColor = EmeraldGlow
                        ),
                        modifier = Modifier.testTag("guard_device_admin_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Optional Device Admin lock that prevents impulsively uninstalling ZenFocus Pro during a focus session. Kept strictly optional and off by default so you can toggle it off anytime to uninstall cleanly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SageMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // MIUI 14 Extra Tip & Direct Security Center Autostart Shortcut
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, SlateBorder),
            colors = CardDefaults.cardColors(containerColor = SanctuaryCardElevated)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SettingsSuggest,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MIUI 14 / HyperOS Background Persistence Tip",
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "On Xiaomi / Redmi / POCO devices running MIUI 14, enable 'Autostart' and lock ZenFocus Pro in Recent Apps so the Accessibility Service remains permanently bound across reboots.",
                    style = MaterialTheme.typography.bodySmall,
                    color = JadeMist
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenMiuiAutostartSettings,
                    border = BorderStroke(1.dp, WarmGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("miui_autostart_shortcut_button")
                ) {
                    Text("Open MIUI Autostart / App Details")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PermissionSetupItemCard(
    stepNumber: Int,
    title: String,
    description: String,
    isActive: Boolean,
    icon: ImageVector,
    actionButtonLabel: String,
    onActionClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) EmeraldGlow.copy(alpha = 0.7f) else SlateBorder
        ),
        colors = CardDefaults.cardColors(containerColor = SanctuaryCardSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (isActive) EmeraldDeep else SanctuaryCardElevated,
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isActive) EmeraldGlow else WarmGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "$stepNumber. $title",
                            style = MaterialTheme.typography.titleMedium,
                            color = JadeMist
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        StatusPillBadge(
                            isActive = isActive,
                            activeText = "ACTIVE",
                            missingText = "MISSING"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = SageMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onActionClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) SanctuaryCardElevated else EmeraldGlow,
                    contentColor = if (isActive) JadeMist else DeepForestObsidian
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            ) {
                Text(
                    text = actionButtonLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun StatusPillBadge(
    isActive: Boolean,
    activeText: String,
    missingText: String
) {
    Surface(
        color = if (isActive) EmeraldDeep else AlertCoral.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            0.5.dp,
            if (isActive) EmeraldGlow else AlertCoral
        )
    ) {
        Text(
            text = if (isActive) activeText else missingText,
            style = MaterialTheme.typography.labelMedium,
            color = if (isActive) EmeraldGlow else AlertCoral,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
