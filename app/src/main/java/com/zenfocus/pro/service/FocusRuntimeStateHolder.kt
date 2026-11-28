package com.zenfocus.pro.service

import com.zenfocus.pro.data.model.SoundPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class BonsaiGrowthStage(val title: String, val progressThreshold: Float) {
    SEEDLING("Ancient Seed Awakening", 0.0f),
    SPROUT("Emerald Sprout Forming", 0.25f),
    CANOPY("Sacred Canopy Expanding", 0.55f),
    LUMINOUS_ZEN("Full Luminous Zen Bloom", 0.85f);

    companion object {
        fun fromProgress(progress: Float): BonsaiGrowthStage {
            return when {
                progress >= 0.85f -> LUMINOUS_ZEN
                progress >= 0.55f -> CANOPY
                progress >= 0.25f -> SPROUT
                else -> SEEDLING
            }
        }
    }
}

data class ActiveTimerSessionState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val activeSoundPreset: SoundPreset = SoundPreset.OM_CHANTING,
    val isPreviewingSound: Boolean = false,
    val volume: Float = 0.72f,
    val playSoundDuringFocus: Boolean = true,
    val strictBlockerEnabled: Boolean = true,
    val blockedPackages: Set<String> = emptySet(),
    val lastBlockedAppName: String? = null
) {
    val progressFraction: Float
        get() = if (!isRunning || totalSeconds <= 0) 0f
        else ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)

    val bonsaiStage: BonsaiGrowthStage
        get() = BonsaiGrowthStage.fromProgress(progressFraction)

    val formattedTimeRemaining: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}

/**
 * Shared in-process state holder allowing instant zero-latency synchronization between
 * MainActivity/ViewModel, ZenFocusForegroundService, ZenFocusAccessibilityService, and CalmBlockingOverlayManager.
 */
object FocusRuntimeStateHolder {
    private val _sessionState = MutableStateFlow(ActiveTimerSessionState())
    val sessionState: StateFlow<ActiveTimerSessionState> = _sessionState.asStateFlow()

    fun updateState(transform: (ActiveTimerSessionState) -> ActiveTimerSessionState) {
        _sessionState.update(transform)
    }

    fun isPackageCurrentlyBlocked(packageName: String): Boolean {
        val state = _sessionState.value
        if (!state.isRunning || state.isPaused || !state.strictBlockerEnabled) return false
        return state.blockedPackages.contains(packageName)
    }
}
