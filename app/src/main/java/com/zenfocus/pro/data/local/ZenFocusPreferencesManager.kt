package com.zenfocus.pro.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zenfocus.pro.data.model.SoundPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zenFocusDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "zenfocus_pro_preferences"
)

data class ZenPreferencesState(
    val selectedDurationMinutes: Int = 25,
    val selectedSoundPreset: SoundPreset = SoundPreset.OM_CHANTING,
    val soundVolume: Float = 0.72f,
    val playSoundDuringFocus: Boolean = true,
    val strictBlockerEnabled: Boolean = true
)

class ZenFocusPreferencesManager(private val context: Context) {

    companion object {
        private val KEY_DURATION_MINUTES = intPreferencesKey("selected_duration_minutes")
        private val KEY_SOUND_PRESET = stringPreferencesKey("selected_sound_preset")
        private val KEY_SOUND_VOLUME = floatPreferencesKey("sound_volume")
        private val KEY_PLAY_SOUND_DURING_FOCUS = booleanPreferencesKey("play_sound_during_focus")
        private val KEY_STRICT_BLOCKER_ENABLED = booleanPreferencesKey("strict_blocker_enabled")
    }

    val preferencesFlow: Flow<ZenPreferencesState> = context.zenFocusDataStore.data.map { prefs ->
        ZenPreferencesState(
            selectedDurationMinutes = prefs[KEY_DURATION_MINUTES] ?: 25,
            selectedSoundPreset = SoundPreset.fromOrdinalOrName(prefs[KEY_SOUND_PRESET]),
            soundVolume = prefs[KEY_SOUND_VOLUME] ?: 0.72f,
            playSoundDuringFocus = prefs[KEY_PLAY_SOUND_DURING_FOCUS] ?: true,
            strictBlockerEnabled = prefs[KEY_STRICT_BLOCKER_ENABLED] ?: true
        )
    }

    suspend fun updateDurationMinutes(minutes: Int) {
        context.zenFocusDataStore.edit { prefs ->
            prefs[KEY_DURATION_MINUTES] = minutes.coerceIn(1, 240)
        }
    }

    suspend fun updateSoundPreset(preset: SoundPreset) {
        context.zenFocusDataStore.edit { prefs ->
            prefs[KEY_SOUND_PRESET] = preset.name
        }
    }

    suspend fun updateSoundVolume(volume: Float) {
        context.zenFocusDataStore.edit { prefs ->
            prefs[KEY_SOUND_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun updatePlaySoundDuringFocus(enabled: Boolean) {
        context.zenFocusDataStore.edit { prefs ->
            prefs[KEY_PLAY_SOUND_DURING_FOCUS] = enabled
        }
    }

    suspend fun updateStrictBlockerEnabled(enabled: Boolean) {
        context.zenFocusDataStore.edit { prefs ->
            prefs[KEY_STRICT_BLOCKER_ENABLED] = enabled
        }
    }
}
