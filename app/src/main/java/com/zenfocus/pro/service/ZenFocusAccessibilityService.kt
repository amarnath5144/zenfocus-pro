package com.zenfocus.pro.service

import android.accessibilityservice.AccessibilityService
import android.content.pm.PackageManager
import android.os.Build
import android.view.accessibility.AccessibilityEvent

/**
 * Lightweight Package-Level App Blocker AccessibilityService.
 *
 * STRICT COMPLIANCE:
 * - Listens ONLY to TYPE_WINDOW_STATE_CHANGED to read event.packageName.
 * - Does NOT perform any YouTube Shorts blocking, Instagram Reels blocking, or deep UI view-hierarchy scraping.
 * - Immediately performs GLOBAL_ACTION_HOME and launches CalmBlockingOverlayManager when a blocked package opens
 *   during an active focus session.
 */
class ZenFocusAccessibilityService : AccessibilityService() {

    private var lastBlockedTimestampMs: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val detectedPackage = event.packageName?.toString() ?: return
        if (detectedPackage == packageName) return

        if (FocusRuntimeStateHolder.isPackageCurrentlyBlocked(detectedPackage)) {
            val now = System.currentTimeMillis()
            if (now - lastBlockedTimestampMs < 600L) return
            lastBlockedTimestampMs = now

            val readableLabel = resolveReadableAppName(detectedPackage)

            FocusRuntimeStateHolder.updateState { current ->
                current.copy(lastBlockedAppName = readableLabel)
            }

            // Immediately return user to Home screen and display the Calm Blocking Overlay
            performGlobalAction(GLOBAL_ACTION_HOME)
            CalmBlockingOverlayManager.showOverlay(applicationContext, readableLabel)
        }
    }

    override fun onInterrupt() {
        // No-op: lightweight package listener
    }

    private fun resolveReadableAppName(pkg: String): String {
        return runCatching {
            val pm = applicationContext.packageManager
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(pkg, 0)
            }
            pm.getApplicationLabel(appInfo).toString().ifBlank { pkg }
        }.getOrDefault(pkg)
    }
}
