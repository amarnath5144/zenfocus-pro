package com.zenfocus.pro.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zenfocus.pro.audio.ProceduralSoundSynthesizer
import com.zenfocus.pro.data.local.BlockedAppEntity
import com.zenfocus.pro.data.local.FocusSessionEntity
import com.zenfocus.pro.data.local.ZenPreferencesState
import com.zenfocus.pro.data.model.InstalledAppInfo
import com.zenfocus.pro.data.model.SoundPreset
import com.zenfocus.pro.data.repository.ZenFocusRepository
import com.zenfocus.pro.service.ActiveTimerSessionState
import com.zenfocus.pro.service.CalmBlockingOverlayManager
import com.zenfocus.pro.service.FocusRuntimeStateHolder
import com.zenfocus.pro.service.ZenFocusForegroundService
import com.zenfocus.pro.util.MiuiGuardStatus
import com.zenfocus.pro.util.PermissionAndMiuiHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ZenFocusTab(val route: String, val label: String) {
    SANCTUARY("sanctuary_hub", "Sanctuary"),
    SOUNDSCAPES("meditative_sounds", "Sounds"),
    APP_BLOCKER("package_blocker", "Blocker"),
    MIUI_GUARD("miui_guard_setup", "Guard")
}

data class AppPickerUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val allApps: List<InstalledAppInfo> = emptyList()
) {
    val filteredApps: List<InstalledAppInfo>
        get() {
            if (searchQuery.isBlank()) return allApps
            val q = searchQuery.trim().lowercase()
            return allApps.filter {
                it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }
}

class ZenFocusViewModel(
    application: Application,
    private val repository: ZenFocusRepository
) : AndroidViewModel(application) {

    private val _selectedTab = MutableStateFlow(ZenFocusTab.SANCTUARY)
    val selectedTab: StateFlow<ZenFocusTab> = _selectedTab.asStateFlow()

    val runtimeSessionState: StateFlow<ActiveTimerSessionState> =
        FocusRuntimeStateHolder.sessionState

    val preferencesState: StateFlow<ZenPreferencesState> = repository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ZenPreferencesState()
        )

    val blockedAppsList: StateFlow<List<BlockedAppEntity>> = repository.blockedAppsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentSessions: StateFlow<List<FocusSessionEntity>> = repository.recentSessionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalFocusedMinutes: StateFlow<Int> = repository.totalFocusedMinutesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val completedSessionsCount: StateFlow<Int> = repository.completedSessionsCountFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    private val _appPickerState = MutableStateFlow(AppPickerUiState())
    val appPickerState: StateFlow<AppPickerUiState> = _appPickerState.asStateFlow()

    private val _miuiGuardStatus = MutableStateFlow(
        PermissionAndMiuiHelper.checkAllStatuses(application)
    )
    val miuiGuardStatus: StateFlow<MiuiGuardStatus> = _miuiGuardStatus.asStateFlow()

    init {
        // Keep FocusRuntimeStateHolder synced with persisted DataStore preferences & blocked packages
        viewModelScope.launch {
            combine(
                repository.preferencesFlow,
                repository.blockedAppsFlow
            ) { prefs, blockedList ->
                Pair(prefs, blockedList.map { it.packageName }.toSet())
            }.collectLatest { (prefs, blockedSet) ->
                FocusRuntimeStateHolder.updateState { current ->
                    if (current.isRunning) {
                        current.copy(
                            activeSoundPreset = prefs.selectedSoundPreset,
                            volume = prefs.soundVolume,
                            playSoundDuringFocus = prefs.playSoundDuringFocus,
                            strictBlockerEnabled = prefs.strictBlockerEnabled,
                            blockedPackages = blockedSet
                        )
                    } else {
                        current.copy(
                            totalSeconds = prefs.selectedDurationMinutes * 60,
                            remainingSeconds = prefs.selectedDurationMinutes * 60,
                            activeSoundPreset = prefs.selectedSoundPreset,
                            volume = prefs.soundVolume,
                            playSoundDuringFocus = prefs.playSoundDuringFocus,
                            strictBlockerEnabled = prefs.strictBlockerEnabled,
                            blockedPackages = blockedSet
                        )
                    }
                }
                refreshInstalledAppsList(blockedSet)
            }
        }
    }

    fun selectTab(tab: ZenFocusTab) {
        _selectedTab.value = tab
    }

    fun refreshPermissionStatuses() {
        _miuiGuardStatus.value = PermissionAndMiuiHelper.checkAllStatuses(getApplication())
    }

    /**
     * Tapping the Bonsai tree starts the focus countdown timer immediately if not running,
     * or toggles pause/resume if already active.
     */
    fun onBonsaiTreeTapped() {
        val current = runtimeSessionState.value
        val prefs = preferencesState.value
        val appContext = getApplication<Application>()

        if (!current.isRunning) {
            if (current.isPreviewingSound) {
                FocusRuntimeStateHolder.updateState { it.copy(isPreviewingSound = false) }
            }
            ZenFocusForegroundService.startFocusSession(
                context = appContext,
                durationMinutes = prefs.selectedDurationMinutes,
                soundPreset = prefs.selectedSoundPreset,
                volume = prefs.soundVolume,
                playSound = prefs.playSoundDuringFocus
            )
        } else {
            ZenFocusForegroundService.togglePauseResume(appContext)
        }
    }

    fun startFocusTimerImmediate() {
        val prefs = preferencesState.value
        val appContext = getApplication<Application>()
        FocusRuntimeStateHolder.updateState { it.copy(isPreviewingSound = false) }
        ZenFocusForegroundService.startFocusSession(
            context = appContext,
            durationMinutes = prefs.selectedDurationMinutes,
            soundPreset = prefs.selectedSoundPreset,
            volume = prefs.soundVolume,
            playSound = prefs.playSoundDuringFocus
        )
    }

    fun togglePauseResumeTimer() {
        ZenFocusForegroundService.togglePauseResume(getApplication())
    }

    fun stopFocusTimer() {
        ZenFocusForegroundService.stopFocusSession(getApplication())
    }

    fun selectDurationPreset(minutes: Int) {
        val clamped = minutes.coerceIn(1, 240)
        viewModelScope.launch {
            repository.updateDurationMinutes(clamped)
            FocusRuntimeStateHolder.updateState { current ->
                if (!current.isRunning) {
                    current.copy(
                        totalSeconds = clamped * 60,
                        remainingSeconds = clamped * 60
                    )
                } else {
                    current
                }
            }
        }
    }

    fun selectSoundPreset(preset: SoundPreset) {
        viewModelScope.launch {
            repository.updateSoundPreset(preset)
            FocusRuntimeStateHolder.updateState { it.copy(activeSoundPreset = preset) }
            val current = runtimeSessionState.value
            if ((current.isRunning && !current.isPaused && current.playSoundDuringFocus) || current.isPreviewingSound) {
                ProceduralSoundSynthesizer.start(preset, current.volume)
                ProceduralSoundSynthesizer.setPreset(preset)
            }
        }
    }

    fun setSoundVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        ProceduralSoundSynthesizer.setVolume(clamped)
        FocusRuntimeStateHolder.updateState { it.copy(volume = clamped) }
        viewModelScope.launch {
            repository.updateSoundVolume(clamped)
        }
    }

    fun togglePlaySoundDuringFocus(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePlaySoundDuringFocus(enabled)
            FocusRuntimeStateHolder.updateState { it.copy(playSoundDuringFocus = enabled) }
            val current = runtimeSessionState.value
            if (current.isRunning && !current.isPaused) {
                if (enabled) {
                    ProceduralSoundSynthesizer.start(current.activeSoundPreset, current.volume)
                } else {
                    ProceduralSoundSynthesizer.stopWithFadeOut()
                }
            }
        }
    }

    fun toggleLiveSoundPreview() {
        val current = runtimeSessionState.value
        if (current.isRunning) {
            togglePlaySoundDuringFocus(!current.playSoundDuringFocus)
            return
        }

        val nextPreview = !current.isPreviewingSound
        FocusRuntimeStateHolder.updateState { it.copy(isPreviewingSound = nextPreview) }
        if (nextPreview) {
            ProceduralSoundSynthesizer.start(current.activeSoundPreset, current.volume)
            ProceduralSoundSynthesizer.setPreset(current.activeSoundPreset)
            ProceduralSoundSynthesizer.setVolume(current.volume)
        } else {
            ProceduralSoundSynthesizer.stopWithFadeOut()
        }
    }

    fun setStrictBlockerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateStrictBlockerEnabled(enabled)
            FocusRuntimeStateHolder.updateState { it.copy(strictBlockerEnabled = enabled) }
        }
    }

    fun updateAppSearchQuery(query: String) {
        _appPickerState.update { it.copy(searchQuery = query) }
    }

    fun toggleAppBlocked(app: InstalledAppInfo) {
        val targetBlocked = !app.isBlocked
        // Optimistic UI update
        _appPickerState.update { state ->
            state.copy(
                allApps = state.allApps.map { item ->
                    if (item.packageName == app.packageName) {
                        item.copy(isBlocked = targetBlocked)
                    } else {
                        item
                    }
                }
            )
        }
        viewModelScope.launch {
            repository.setAppBlocked(
                packageName = app.packageName,
                appName = app.appName,
                isBlocked = targetBlocked
            )
        }
    }

    fun reloadInstalledApps() {
        viewModelScope.launch {
            _appPickerState.update { it.copy(isLoading = true) }
            val blockedSet = repository.getBlockedPackageNamesSnapshot()
            refreshInstalledAppsList(blockedSet)
        }
    }

    private suspend fun refreshInstalledAppsList(blockedSet: Set<String>) {
        val apps = repository.queryLaunchableApps(blockedSet)
        _appPickerState.update { state ->
            state.copy(
                isLoading = false,
                allApps = apps
            )
        }
    }

    fun testCalmBlockingOverlay(context: Context) {
        CalmBlockingOverlayManager.showOverlay(context, "Sample Distracting App")
    }

    fun disableDeviceAdminGuard(context: Context) {
        PermissionAndMiuiHelper.removeDeviceAdmin(context)
        refreshPermissionStatuses()
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repository = ZenFocusRepository.getInstance(application)
            return ZenFocusViewModel(application, repository) as T
        }
    }
}
