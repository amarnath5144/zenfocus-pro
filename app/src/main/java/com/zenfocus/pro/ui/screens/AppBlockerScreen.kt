package com.zenfocus.pro.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.data.model.InstalledAppInfo
import com.zenfocus.pro.ui.AppPickerUiState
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

@Composable
fun AppBlockerScreen(
    appPickerState: AppPickerUiState,
    strictBlockerEnabled: Boolean,
    blockedCount: Int,
    guardStatus: MiuiGuardStatus,
    onToggleStrictBlocker: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleAppBlocked: (InstalledAppInfo) -> Unit,
    onReloadApps: () -> Unit,
    onPreviewCalmOverlay: () -> Unit,
    onNavigateToGuardSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PACKAGE-LEVEL DISTRACTION SHIELD",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmGold
                )
                Text(
                    text = "App Blocker",
                    style = MaterialTheme.typography.displayMedium,
                    color = JadeMist
                )
            }

            IconButton(
                onClick = onReloadApps,
                modifier = Modifier.testTag("reload_installed_apps_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload Installed Apps",
                    tint = EmeraldGlow
                )
            }
        }

        Text(
            text = "Select distracting apps below. System launchers and ZenFocus Pro are automatically excluded.",
            style = MaterialTheme.typography.bodyMedium,
            color = SageMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Permission Warning Banner if Accessibility or Overlay is missing
        if (!guardStatus.isAccessibilityEnabled || !guardStatus.isOverlayGranted) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, WarmGold),
                colors = CardDefaults.cardColors(containerColor = SanctuaryCardElevated)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Activate Accessibility & Overlay Guard",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmGold
                        )
                        Text(
                            text = "Required to detect blocked packages and display the Calm Blocking Overlay.",
                            style = MaterialTheme.typography.bodySmall,
                            color = JadeMist
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onNavigateToGuardSetup,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmGold,
                            contentColor = DeepForestObsidian
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("blocker_open_guard_button")
                    ) {
                        Text("Setup", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Master Shield Switch & Preview Calm Overlay Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = EmeraldDeep,
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Enforce App Blocker During Focus",
                                style = MaterialTheme.typography.titleMedium,
                                color = JadeMist
                            )
                            Text(
                                text = "$blockedCount packages selected for blocking",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldGlow
                            )
                        }
                    }

                    Switch(
                        checked = strictBlockerEnabled,
                        onCheckedChange = onToggleStrictBlocker,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepForestObsidian,
                            checkedTrackColor = EmeraldGlow
                        ),
                        modifier = Modifier.testTag("master_blocker_switch")
                    )
                }

                if (guardStatus.isOverlayGranted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onPreviewCalmOverlay,
                        border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGlow),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preview_calm_overlay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Preview Full-Screen Calm Blocking Overlay")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search input field
        OutlinedTextField(
            value = appPickerState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search installed apps or package ID...", color = SageMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Apps",
                    tint = EmeraldGlow
                )
            },
            trailingIcon = {
                if (appPickerState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear Search",
                            tint = SageMuted
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldGlow,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SanctuaryCardSurface,
                unfocusedContainerColor = SanctuaryCardSurface,
                focusedTextColor = JadeMist,
                unfocusedTextColor = JadeMist
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("app_blocker_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (appPickerState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldGlow)
            }
        } else if (appPickerState.filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = null,
                        tint = SageMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No matching launchable packages found",
                        style = MaterialTheme.typography.titleMedium,
                        color = JadeMist
                    )
                    Text(
                        text = "Try clearing your search filter or tapping refresh.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SageMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("installed_apps_lazy_list"),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = appPickerState.filteredApps,
                    key = { it.packageName }
                ) { appInfo ->
                    InstalledAppRowCard(
                        app = appInfo,
                        onToggle = { onToggleAppBlocked(appInfo) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InstalledAppRowCard(
    app: InstalledAppInfo,
    onToggle: () -> Unit
) {
    val iconBitmap = remember(app.packageName, app.icon) {
        app.icon?.toBitmapOrNull(96)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggle() }
            .testTag("app_item_${app.packageName}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (app.isBlocked) AlertCoral.copy(alpha = 0.7f) else SlateBorder
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (app.isBlocked) SanctuaryCardElevated else SanctuaryCardSurface
        )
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
                modifier = Modifier.weight(1f)
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap.asImageBitmap(),
                        contentDescription = app.appName,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                } else {
                    Surface(
                        color = EmeraldDeep,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Android,
                                contentDescription = app.appName,
                                tint = EmeraldGlow
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = JadeMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelMedium,
                        color = SageMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Switch(
                checked = app.isBlocked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeepForestObsidian,
                    checkedTrackColor = AlertCoral,
                    uncheckedThumbColor = SageMuted,
                    uncheckedTrackColor = DeepForestObsidian
                )
            )
        }
    }
}

private fun Drawable.toBitmapOrNull(maxSizePx: Int): Bitmap? {
    return runCatching {
        if (this is BitmapDrawable && this.bitmap != null) {
            return this.bitmap
        }
        val width = if (intrinsicWidth > 0) intrinsicWidth.coerceAtMost(maxSizePx) else maxSizePx
        val height = if (intrinsicHeight > 0) intrinsicHeight.coerceAtMost(maxSizePx) else maxSizePx
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp
    }.getOrNull()
}
