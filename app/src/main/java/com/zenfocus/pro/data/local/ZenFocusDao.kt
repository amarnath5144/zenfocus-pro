package com.zenfocus.pro.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ZenFocusDao {

    @Query("SELECT * FROM blocked_apps ORDER BY appName ASC")
    fun getAllBlockedApps(): Flow<List<BlockedAppEntity>>

    @Query("SELECT packageName FROM blocked_apps")
    suspend fun getBlockedPackageNamesSnapshot(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedApp(app: BlockedAppEntity)

    @Query("DELETE FROM blocked_apps WHERE packageName = :packageName")
    suspend fun removeBlockedApp(packageName: String)

    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC LIMIT 30")
    fun getRecentFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT COALESCE(SUM(completedMinutes), 0) FROM focus_sessions WHERE completedSuccessfully = 1")
    fun getTotalFocusedMinutes(): Flow<Int>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE completedSuccessfully = 1")
    fun getCompletedSessionsCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity)
}
