package com.zenfocus.pro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenfocus.pro.ui.ZenFocusTab
import com.zenfocus.pro.ui.ZenFocusViewModel
import com.zenfocus.pro.ui.screens.AppBlockerScreen
import com.zenfocus.pro.ui.screens.MiuiGuardSetupScreen
import com.zenfocus.pro.ui.screens.SanctuaryTimerHubScreen
import com.zenfocus.pro.ui.screens.SoundscapesScreen
import com.zenfocus.pro.ui.theme.DeepForestObsidian
import com.zenfocus.pro.ui.theme.EmeraldDeep
import com.zenfocus.pro.ui.theme.EmeraldGlow
import com.zenfocus.pro.ui.theme.JadeMist
import com.zenfocus.pro.ui.theme.SageMuted
import com.zenfocus.pro.ui.theme.SanctuarySurface
import com.zenfocus.pro.ui.theme.ZenFocusProTheme
import com.zenfocus.pro.util.PermissionAndMiuiHelper

class MainActivity : ComponentActivity() {

    private val viewModel: ZenFocusViewModel by viewModels {
        ZenFocusViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZenFocusProTheme {
                ZenFocusProApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionStatuses()
    }
}

@Composable
fun ZenFocusProApp(viewModel: ZenFocusViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val sessionState by viewModel.runtimeSessionState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferencesState.collectAsStateWithLifecycle()
    val blockedApps by viewModel.blockedAppsList.collectAsStateWithLifecycle()
    val totalFocusedMinutes by viewModel.totalFocusedMinutes.collectAsStateWithLifecycle()
    val completedSessionsCount by viewModel.completedSessionsCount.collectAsStateWithLifecycle()
    val appPickerState by viewModel.appPickerState.collectAsStateWithLifecycle()
    val guardStatus by viewModel.miuiGuardStatus.collectAsStateWithLifecycle()

    // Runtime notification permission launcher for Android 13+ (MIUI 14) sticky foreground timer notification
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.onBonsaiTreeTapped()
    }

    val deviceAdminLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshPermissionStatuses()
    }

    // Refresh MIUI guard status whenever returning from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissionStatuses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // BackHandler on secondary tabs returns cleanly to the Sanctuary Timer Hub
    BackHandler(enabled = selectedTab != ZenFocusTab.SANCTUARY) {
        viewModel.selectTab(ZenFocusTab.SANCTUARY)
    }

    val handleBonsaiTapWithNotificationCheck = {
        if (!sessionState.isRunning &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.onBonsaiTreeTapped()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepForestObsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = SanctuarySurface,
                tonalElevation = 8.dp
            ) {
                ZenFocusTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    ZenFocusTab.SANCTUARY -> if (isSelected) Icons.Filled.SelfImprovement else Icons.Outlined.SelfImprovement
                                    ZenFocusTab.SOUNDSCAPES -> if (isSelected) Icons.Filled.GraphicEq else Icons.Outlined.GraphicEq
                                    ZenFocusTab.APP_BLOCKER -> if (isSelected) Icons.Filled.Block else Icons.Outlined.Block
                                    ZenFocusTab.MIUI_GUARD -> if (isSelected) Icons.Filled.Shield else Icons.Outlined.Shield
                                },
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldGlow,
                            selectedTextColor = JadeMist,
                            indicatorColor = EmeraldDeep,
                            unselectedIconColor = SageMuted,
                            unselectedTextColor = SageMuted
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                ZenFocusTab.SANCTUARY -> {
                    SanctuaryTimerHubScreen(
                        sessionState = sessionState,
                        preferences = preferences,
                        totalFocusedMinutes = totalFocusedMinutes,
                        completedSessionsCount = completedSessionsCount,
                        blockedAppsCount = blockedApps.size,
                        isCoreGuardActive = guardStatus.coreProtectionReady,
                        onBonsaiTapped = handleBonsaiTapWithNotificationCheck,
                        onSelectDurationMinutes = viewModel::selectDurationPreset,
                        onTogglePauseResume = viewModel::togglePauseResumeTimer,
                        onStopFocus = viewModel::stopFocusTimer,
                        onToggleSoundMute = viewModel::togglePlaySoundDuringFocus,
                        onNavigateToSoundscapes = { viewModel.selectTab(ZenFocusTab.SOUNDSCAPES) },
                        onNavigateToBlocker = { viewModel.selectTab(ZenFocusTab.APP_BLOCKER) },
                        onNavigateToGuard = { viewModel.selectTab(ZenFocusTab.MIUI_GUARD) }
                    )
                }

                ZenFocusTab.SOUNDSCAPES -> {
                    SoundscapesScreen(
                        sessionState = sessionState,
                        preferences = preferences,
                        onSelectPreset = viewModel::selectSoundPreset,
                        onVolumeChange = viewModel::setSoundVolume,
                        onTogglePlayDuringFocus = viewModel::togglePlaySoundDuringFocus,
                        onToggleLivePreview = viewModel::toggleLiveSoundPreview
                    )
                }

                ZenFocusTab.APP_BLOCKER -> {
                    AppBlockerScreen(
                        appPickerState = appPickerState,
                        strictBlockerEnabled = preferences.strictBlockerEnabled,
                        blockedCount = blockedApps.size,
                        guardStatus = guardStatus,
                        onToggleStrictBlocker = viewModel::setStrictBlockerEnabled,
                        onSearchQueryChange = viewModel::updateAppSearchQuery,
                        onToggleAppBlocked = viewModel::toggleAppBlocked,
                        onReloadApps = viewModel::reloadInstalledApps,
                        onPreviewCalmOverlay = { viewModel.testCalmBlockingOverlay(context) },
                        onNavigateToGuardSetup = { viewModel.selectTab(ZenFocusTab.MIUI_GUARD) }
                    )
                }

                ZenFocusTab.MIUI_GUARD -> {
                    MiuiGuardSetupScreen(
                        guardStatus = guardStatus,
                        onRefreshStatuses = viewModel::refreshPermissionStatuses,
                        onOpenAccessibilitySettings = {
                            runCatching {
                                context.startActivity(
                                    PermissionAndMiuiHelper.buildAccessibilitySettingsIntent()
                                )
                            }
                        },
                        onOpenOverlaySettings = {
                            runCatching {
                                context.startActivity(
                                    PermissionAndMiuiHelper.buildOverlayPermissionIntent(context)
                                )
                            }
                        },
                        onRequestIgnoreBatteryOptimizations = {
                            val launchedDirect = runCatching {
                                context.startActivity(
                                    PermissionAndMiuiHelper.buildIgnoreBatteryOptimizationIntent(context)
                                )
                                true
                            }.getOrDefault(false)

                            if (!launchedDirect) {
                                runCatching {
                                    context.startActivity(
                                        PermissionAndMiuiHelper.buildBatteryOptimizationSettingsFallbackIntent()
                                    )
                                }
                            }
                        },
                        onToggleDeviceAdminGuard = { enable ->
                            if (enable) {
                                runCatching {
                                    deviceAdminLauncher.launch(
                                        PermissionAndMiuiHelper.buildEnableDeviceAdminIntent(context)
                                    )
                                }
                            } else {
                                viewModel.disableDeviceAdminGuard(context)
                            }
                        },
                        onOpenMiuiAutostartSettings = {
                            PermissionAndMiuiHelper.openMiuiAutostartOrAppDetails(context)
                        }
                    )
                }
            }
        }
    }
}
