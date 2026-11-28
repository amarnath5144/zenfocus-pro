package com.zenfocus.pro.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.zenfocus.pro.MainActivity
import com.zenfocus.pro.R
import com.zenfocus.pro.audio.ProceduralSoundSynthesizer
import com.zenfocus.pro.data.model.SoundPreset
import com.zenfocus.pro.data.repository.ZenFocusRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Sticky Foreground Service backing the Interactive Bonsai Focus Timer & Procedural Sound Engine.
 * Maintains a persistent countdown notification and partial WakeLock so MIUI 14 never kills the timer.
 */
class ZenFocusForegroundService : LifecycleService() {

    companion object {
        const val CHANNEL_ID = "zenfocus_pro_active_timer_channel"
        const val NOTIFICATION_ID = 1081

        const val ACTION_START_FOCUS = "com.zenfocus.pro.action.START_FOCUS"
        const val ACTION_PAUSE_RESUME_FOCUS = "com.zenfocus.pro.action.PAUSE_RESUME_FOCUS"
        const val ACTION_STOP_FOCUS = "com.zenfocus.pro.action.STOP_FOCUS"
        const val ACTION_UPDATE_SOUND = "com.zenfocus.pro.action.UPDATE_SOUND"

        const val EXTRA_DURATION_MINUTES = "extra_duration_minutes"
        const val EXTRA_SOUND_PRESET = "extra_sound_preset"
        const val EXTRA_SOUND_VOLUME = "extra_sound_volume"
        const val EXTRA_PLAY_SOUND = "extra_play_sound"

        fun startFocusSession(
            context: Context,
            durationMinutes: Int,
            soundPreset: SoundPreset,
            volume: Float,
            playSound: Boolean
        ) {
            val intent = Intent(context, ZenFocusForegroundService::class.java).apply {
                action = ACTION_START_FOCUS
                putExtra(EXTRA_DURATION_MINUTES, durationMinutes)
                putExtra(EXTRA_SOUND_PRESET, soundPreset.name)
                putExtra(EXTRA_SOUND_VOLUME, volume)
                putExtra(EXTRA_PLAY_SOUND, playSound)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun togglePauseResume(context: Context) {
            val intent = Intent(context, ZenFocusForegroundService::class.java).apply {
                action = ACTION_PAUSE_RESUME_FOCUS
            }
            context.startService(intent)
        }

        fun stopFocusSession(context: Context) {
            val intent = Intent(context, ZenFocusForegroundService::class.java).apply {
                action = ACTION_STOP_FOCUS
            }
            context.startService(intent)
        }
    }

    private lateinit var repository: ZenFocusRepository
    private var timerJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        repository = ZenFocusRepository.getInstance(applicationContext)
        createNotificationChannel()

        // Keep blocked packages synced in FocusRuntimeStateHolder while service is alive
        lifecycleScope.launch {
            repository.blockedAppsFlow.collectLatest { list ->
                val pkgSet = list.map { it.packageName }.toSet()
                FocusRuntimeStateHolder.updateState { it.copy(blockedPackages = pkgSet) }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START_FOCUS -> {
                val durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, 25).coerceIn(1, 240)
                val presetName = intent.getStringExtra(EXTRA_SOUND_PRESET)
                val preset = SoundPreset.fromOrdinalOrName(presetName)
                val volume = intent.getFloatExtra(EXTRA_SOUND_VOLUME, 0.72f)
                val playSound = intent.getBooleanExtra(EXTRA_PLAY_SOUND, true)

                beginFocusCountdown(
                    durationMinutes = durationMinutes,
                    preset = preset,
                    volume = volume,
                    playSound = playSound
                )
            }

            ACTION_PAUSE_RESUME_FOCUS -> {
                handlePauseOrResume()
            }

            ACTION_UPDATE_SOUND -> {
                val state = FocusRuntimeStateHolder.sessionState.value
                if (state.isRunning && !state.isPaused) {
                    if (state.playSoundDuringFocus) {
                        ProceduralSoundSynthesizer.start(state.activeSoundPreset, state.volume)
                        ProceduralSoundSynthesizer.setPreset(state.activeSoundPreset)
                        ProceduralSoundSynthesizer.setVolume(state.volume)
                    } else {
                        ProceduralSoundSynthesizer.stopWithFadeOut()
                    }
                }
            }

            ACTION_STOP_FOCUS -> {
                stopAndRecordSession(completedSuccessfully = false)
            }
        }

        return START_STICKY
    }

    private fun beginFocusCountdown(
        durationMinutes: Int,
        preset: SoundPreset,
        volume: Float,
        playSound: Boolean
    ) {
        acquireWakeLock(durationMinutes)
        val totalSecs = durationMinutes * 60

        lifecycleScope.launch {
            val blockedSet = repository.getBlockedPackageNamesSnapshot()
            FocusRuntimeStateHolder.updateState { current ->
                current.copy(
                    isRunning = true,
                    isPaused = false,
                    totalSeconds = totalSecs,
                    remainingSeconds = totalSecs,
                    activeSoundPreset = preset,
                    isPreviewingSound = false,
                    volume = volume,
                    playSoundDuringFocus = playSound,
                    blockedPackages = blockedSet,
                    lastBlockedAppName = null
                )
            }
        }

        val initialNotification = buildFocusNotification(
            formattedTime = "%02d:%02d".format(durationMinutes, 0),
            preset = preset,
            bonsaiTitle = BonsaiGrowthStage.SEEDLING.title,
            isPaused = false
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                initialNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, initialNotification)
        }

        if (playSound) {
            ProceduralSoundSynthesizer.start(preset, volume)
            ProceduralSoundSynthesizer.setPreset(preset)
            ProceduralSoundSynthesizer.setVolume(volume)
        } else {
            ProceduralSoundSynthesizer.stopWithFadeOut()
        }

        startTickerLoop()
    }

    private fun startTickerLoop() {
        timerJob?.cancel()
        timerJob = lifecycleScope.launch {
            while (isActive) {
                delay(1000L)
                val current = FocusRuntimeStateHolder.sessionState.value
                if (!current.isRunning) break
                if (current.isPaused) continue

                val nextRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
                FocusRuntimeStateHolder.updateState { state ->
                    state.copy(remainingSeconds = nextRemaining)
                }

                val updated = FocusRuntimeStateHolder.sessionState.value
                updateNotification(
                    formattedTime = updated.formattedTimeRemaining,
                    preset = updated.activeSoundPreset,
                    bonsaiTitle = updated.bonsaiStage.title,
                    isPaused = updated.isPaused
                )

                if (nextRemaining <= 0) {
                    stopAndRecordSession(completedSuccessfully = true)
                    break
                }
            }
        }
    }

    private fun handlePauseOrResume() {
        val current = FocusRuntimeStateHolder.sessionState.value
        if (!current.isRunning) return

        val nowPaused = !current.isPaused
        FocusRuntimeStateHolder.updateState { it.copy(isPaused = nowPaused) }

        if (nowPaused) {
            ProceduralSoundSynthesizer.stopWithFadeOut()
        } else if (current.playSoundDuringFocus) {
            ProceduralSoundSynthesizer.start(current.activeSoundPreset, current.volume)
        }

        val updated = FocusRuntimeStateHolder.sessionState.value
        updateNotification(
            formattedTime = updated.formattedTimeRemaining,
            preset = updated.activeSoundPreset,
            bonsaiTitle = updated.bonsaiStage.title,
            isPaused = nowPaused
        )
    }

    private fun stopAndRecordSession(completedSuccessfully: Boolean) {
        timerJob?.cancel()
        timerJob = null

        val finishedState = FocusRuntimeStateHolder.sessionState.value
        val totalMinutes = (finishedState.totalSeconds / 60).coerceAtLeast(1)
        val elapsedSeconds = (finishedState.totalSeconds - finishedState.remainingSeconds).coerceAtLeast(0)
        val completedMinutes = if (completedSuccessfully) {
            totalMinutes
        } else {
            (elapsedSeconds / 60)
        }

        ProceduralSoundSynthesizer.stopWithFadeOut()
        CalmBlockingOverlayManager.dismissOverlay(applicationContext)

        FocusRuntimeStateHolder.updateState { state ->
            state.copy(
                isRunning = false,
                isPaused = false,
                remainingSeconds = state.totalSeconds,
                lastBlockedAppName = null
            )
        }

        lifecycleScope.launch {
            if (completedMinutes > 0 || completedSuccessfully) {
                repository.recordFocusSession(
                    durationMinutes = totalMinutes,
                    completedMinutes = completedMinutes.coerceAtLeast(1),
                    soundPreset = finishedState.activeSoundPreset,
                    completedSuccessfully = completedSuccessfully
                )
            }
            releaseWakeLock()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildFocusNotification(
        formattedTime: String,
        preset: SoundPreset,
        bonsaiTitle: String,
        isPaused: Boolean
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pauseResumeIntent = Intent(this, ZenFocusForegroundService::class.java).apply {
            action = ACTION_PAUSE_RESUME_FOCUS
        }
        val pauseResumePendingIntent = PendingIntent.getService(
            this,
            1,
            pauseResumeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, ZenFocusForegroundService::class.java).apply {
            action = ACTION_STOP_FOCUS
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val statusPrefix = if (isPaused) "Paused" else "Focusing"
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("ZenFocus Pro • $formattedTime ($statusPrefix)")
            .setContentText("$bonsaiTitle • ${preset.displayName}")
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(
                0,
                if (isPaused) "Resume" else "Pause",
                pauseResumePendingIntent
            )
            .addAction(
                0,
                "End Session",
                stopPendingIntent
            )
            .build()
    }

    private fun updateNotification(
        formattedTime: String,
        preset: SoundPreset,
        bonsaiTitle: String,
        isPaused: Boolean
    ) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        nm.notify(
            NOTIFICATION_ID,
            buildFocusNotification(formattedTime, preset, bonsaiTitle, isPaused)
        )
    }

    private fun acquireWakeLock(durationMinutes: Int) {
        releaseWakeLock()
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "ZenFocusPro::SanctuaryTimerWakeLock"
        ).apply {
            setReferenceCounted(false)
            acquire((durationMinutes + 5) * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    override fun onDestroy() {
        timerJob?.cancel()
        releaseWakeLock()
        super.onDestroy()
    }
}
