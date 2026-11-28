package com.zenfocus.pro.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.zenfocus.pro.data.local.BlockedAppEntity
import com.zenfocus.pro.data.local.FocusSessionEntity
import com.zenfocus.pro.data.local.ZenFocusDao
import com.zenfocus.pro.data.local.ZenFocusDatabase
import com.zenfocus.pro.data.local.ZenFocusPreferencesManager
import com.zenfocus.pro.data.local.ZenPreferencesState
import com.zenfocus.pro.data.model.InstalledAppInfo
import com.zenfocus.pro.data.model.SoundPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ZenFocusRepository(
    private val context: Context,
    private val dao: ZenFocusDao,
    private val preferencesManager: ZenFocusPreferencesManager
) {
    val blockedAppsFlow: Flow<List<BlockedAppEntity>> = dao.getAllBlockedApps()
    val recentSessionsFlow: Flow<List<FocusSessionEntity>> = dao.getRecentFocusSessions()
    val totalFocusedMinutesFlow: Flow<Int> = dao.getTotalFocusedMinutes()
    val completedSessionsCountFlow: Flow<Int> = dao.getCompletedSessionsCount()
    val preferencesFlow: Flow<ZenPreferencesState> = preferencesManager.preferencesFlow

    suspend fun getBlockedPackageNamesSnapshot(): Set<String> = withContext(Dispatchers.IO) {
        dao.getBlockedPackageNamesSnapshot().toSet()
    }

    suspend fun setAppBlocked(packageName: String, appName: String, isBlocked: Boolean) {
        withContext(Dispatchers.IO) {
            if (isBlocked) {
                dao.insertBlockedApp(BlockedAppEntity(packageName = packageName, appName = appName))
            } else {
                dao.removeBlockedApp(packageName)
            }
        }
    }

    suspend fun recordFocusSession(
        durationMinutes: Int,
        completedMinutes: Int,
        soundPreset: SoundPreset,
        completedSuccessfully: Boolean
    ) {
        withContext(Dispatchers.IO) {
            dao.insertFocusSession(
                FocusSessionEntity(
                    durationMinutes = durationMinutes,
                    completedMinutes = completedMinutes,
                    soundPresetName = soundPreset.displayName,
                    completedSuccessfully = completedSuccessfully
                )
            )
        }
    }

    suspend fun updateDurationMinutes(minutes: Int) =
        preferencesManager.updateDurationMinutes(minutes)

    suspend fun updateSoundPreset(preset: SoundPreset) =
        preferencesManager.updateSoundPreset(preset)

    suspend fun updateSoundVolume(volume: Float) =
        preferencesManager.updateSoundVolume(volume)

    suspend fun updatePlaySoundDuringFocus(enabled: Boolean) =
        preferencesManager.updatePlaySoundDuringFocus(enabled)

    suspend fun updateStrictBlockerEnabled(enabled: Boolean) =
        preferencesManager.updateStrictBlockerEnabled(enabled)

    /**
     * Queries installed launchable apps while filtering out system home launchers and ZenFocus Pro itself.
     */
    suspend fun queryLaunchableApps(blockedPackages: Set<String>): List<InstalledAppInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val ownPackage = context.packageName

            // Identify default and installed home launcher packages to exclude them
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val launcherPackages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    homeIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }.mapNotNull { it.activityInfo?.packageName }.toSet()

            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    mainIntent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }

            val distinctApps = LinkedHashMap<String, InstalledAppInfo>()
            for (resolveInfo in resolveInfos) {
                val pkg = resolveInfo.activityInfo?.packageName ?: continue
                if (pkg == ownPackage) continue
                if (launcherPackages.contains(pkg)) continue
                if (pkg == "com.android.systemui" || pkg == "com.android.settings") continue

                if (!distinctApps.containsKey(pkg)) {
                    val label = runCatching {
                        resolveInfo.loadLabel(pm).toString().ifBlank { pkg }
                    }.getOrDefault(pkg)
                    val icon = runCatching {
                        resolveInfo.loadIcon(pm)
                    }.getOrNull()

                    distinctApps[pkg] = InstalledAppInfo(
                        packageName = pkg,
                        appName = label,
                        isBlocked = blockedPackages.contains(pkg),
                        icon = icon
                    )
                }
            }

            distinctApps.values.sortedWith(
                compareByDescending<InstalledAppInfo> { it.isBlocked }
                    .thenBy { it.appName.lowercase() }
            )
        }

    companion object {
        @Volatile
        private var INSTANCE: ZenFocusRepository? = null

        fun getInstance(context: Context): ZenFocusRepository {
            return INSTANCE ?: synchronized(this) {
                val appContext = context.applicationContext
                val database = ZenFocusDatabase.getInstance(appContext)
                val prefs = ZenFocusPreferencesManager(appContext)
                val instance = ZenFocusRepository(appContext, database.zenFocusDao(), prefs)
                INSTANCE = instance
                instance
            }
        }
    }
}
