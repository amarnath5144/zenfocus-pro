package com.zenfocus.pro.util

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.zenfocus.pro.receiver.ZenFocusDeviceAdminReceiver
import com.zenfocus.pro.service.ZenFocusAccessibilityService

data class MiuiGuardStatus(
    val isAccessibilityEnabled: Boolean = false,
    val isOverlayGranted: Boolean = false,
    val isBatteryOptimizationIgnored: Boolean = false,
    val isDeviceAdminEnabled: Boolean = false
) {
    val coreProtectionReady: Boolean
        get() = isAccessibilityEnabled && isOverlayGranted && isBatteryOptimizationIgnored
}

object PermissionAndMiuiHelper {

    fun checkAllStatuses(context: Context): MiuiGuardStatus {
        return MiuiGuardStatus(
            isAccessibilityEnabled = isAccessibilityServiceEnabled(context),
            isOverlayGranted = isOverlayPermissionGranted(context),
            isBatteryOptimizationIgnored = isIgnoringBatteryOptimizations(context),
            isDeviceAdminEnabled = isDeviceAdminActive(context)
        )
    }

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            ?: return false
        val enabledServices = am.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        )
        val expectedPackage = context.packageName
        val expectedClass = ZenFocusAccessibilityService::class.java.name
        val expectedShortClass = ".service.ZenFocusAccessibilityService"

        if (enabledServices.any { info ->
                val serviceInfo = info.resolveInfo?.serviceInfo
                serviceInfo?.packageName == expectedPackage &&
                    (serviceInfo.name == expectedClass || serviceInfo.name.endsWith("ZenFocusAccessibilityService"))
            }
        ) {
            return true
        }

        val colonSeparated = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return colonSeparated.split(':').any { flat ->
            flat.equals("$expectedPackage/$expectedClass", ignoreCase = true) ||
                flat.equals("$expectedPackage/$expectedShortClass", ignoreCase = true)
        }
    }

    fun isOverlayPermissionGranted(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun isDeviceAdminActive(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return false
        val adminComponent = ComponentName(context, ZenFocusDeviceAdminReceiver::class.java)
        return dpm.isAdminActive(adminComponent)
    }

    fun buildAccessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildOverlayPermissionIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildIgnoreBatteryOptimizationIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildBatteryOptimizationSettingsFallbackIntent(): Intent {
        return Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildEnableDeviceAdminIntent(context: Context): Intent {
        val adminComponent = ComponentName(context, ZenFocusDeviceAdminReceiver::class.java)
        return Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Optional guard to prevent impulsive uninstallation during deep focus sessions. You can toggle this off anytime in the MIUI Guard tab."
            )
        }
    }

    fun removeDeviceAdmin(context: Context) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return
        val adminComponent = ComponentName(context, ZenFocusDeviceAdminReceiver::class.java)
        if (dpm.isAdminActive(adminComponent)) {
            dpm.removeActiveAdmin(adminComponent)
        }
    }

    /**
     * Optional MIUI 14 / Xiaomi Autostart settings shortcut fallback.
     */
    fun openMiuiAutostartOrAppDetails(context: Context) {
        val miuiIntent = Intent().apply {
            component = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launchedMiui = runCatching {
            context.startActivity(miuiIntent)
            true
        }.getOrDefault(false)

        if (!launchedMiui) {
            val detailsIntent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(detailsIntent) }
        }
    }
}
