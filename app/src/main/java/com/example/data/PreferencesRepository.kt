package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DevicePresetId
import com.example.model.HapticStrength
import com.example.model.HidKeyAction
import com.example.model.SwipeAxis
import com.example.model.TouchPadLayout
import com.example.model.UserPreferences
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.inkTurnDataStore: DataStore<Preferences> by preferencesDataStore(name = "inkturn_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_PRESET = stringPreferencesKey("selected_preset")
        val CUSTOM_NEXT_KEY = stringPreferencesKey("custom_next_key")
        val CUSTOM_PREV_KEY = stringPreferencesKey("custom_prev_key")
        val CUSTOM_EXTRA_KEY = stringPreferencesKey("custom_extra_key")
        val VOLUME_KEY_ENABLED = booleanPreferencesKey("volume_key_enabled")
        val INVERT_VOLUME_KEYS = booleanPreferencesKey("invert_volume_keys")
        val SWIPE_ENABLED = booleanPreferencesKey("swipe_enabled")
        val SWIPE_AXIS = stringPreferencesKey("swipe_axis")
        val INVERT_SWIPE = booleanPreferencesKey("invert_swipe")
        val PAD_LAYOUT = stringPreferencesKey("pad_layout")
        val HAPTIC_STRENGTH = stringPreferencesKey("haptic_strength")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val AUTO_TURN_INTERVAL = intPreferencesKey("auto_turn_interval")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_RECONNECT_ENABLED = booleanPreferencesKey("auto_reconnect_enabled")
        val LAST_CONNECTED_ADDR = stringPreferencesKey("last_connected_addr")
        val LAST_CONNECTED_NAME = stringPreferencesKey("last_connected_name")
    }

    val preferencesFlow: Flow<UserPreferences> = context.inkTurnDataStore.data.map { prefs ->
        UserPreferences(
            selectedPresetId = DevicePresetId.fromNameOrDefault(prefs[Keys.SELECTED_PRESET]),
            customNextKey = HidKeyAction.fromNameOrDefault(prefs[Keys.CUSTOM_NEXT_KEY], HidKeyAction.PAGE_DOWN),
            customPrevKey = HidKeyAction.fromNameOrDefault(prefs[Keys.CUSTOM_PREV_KEY], HidKeyAction.PAGE_UP),
            customExtraKey = HidKeyAction.fromNameOrDefault(prefs[Keys.CUSTOM_EXTRA_KEY], HidKeyAction.ENTER),
            volumeKeyEnabled = prefs[Keys.VOLUME_KEY_ENABLED] ?: true,
            invertVolumeKeys = prefs[Keys.INVERT_VOLUME_KEYS] ?: true,
            swipeEnabled = prefs[Keys.SWIPE_ENABLED] ?: true,
            swipeAxis = SwipeAxis.fromNameOrDefault(prefs[Keys.SWIPE_AXIS]),
            invertSwipe = prefs[Keys.INVERT_SWIPE] ?: false,
            padLayout = TouchPadLayout.fromNameOrDefault(prefs[Keys.PAD_LAYOUT]),
            hapticStrength = HapticStrength.fromNameOrDefault(prefs[Keys.HAPTIC_STRENGTH]),
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
            autoTurnIntervalSec = (prefs[Keys.AUTO_TURN_INTERVAL] ?: 15).coerceIn(3, 120),
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] }
                ?: ThemeMode.PAPER_LIGHT,
            autoReconnectEnabled = prefs[Keys.AUTO_RECONNECT_ENABLED] ?: true,
            lastConnectedAddress = prefs[Keys.LAST_CONNECTED_ADDR] ?: "",
            lastConnectedName = prefs[Keys.LAST_CONNECTED_NAME] ?: "",
        )
    }

    suspend fun selectPreset(presetId: DevicePresetId) {
        context.inkTurnDataStore.edit { it[Keys.SELECTED_PRESET] = presetId.name }
    }

    suspend fun updateCustomKeys(next: HidKeyAction, prev: HidKeyAction, extra: HidKeyAction) {
        context.inkTurnDataStore.edit {
            it[Keys.CUSTOM_NEXT_KEY] = next.name
            it[Keys.CUSTOM_PREV_KEY] = prev.name
            it[Keys.CUSTOM_EXTRA_KEY] = extra.name
            it[Keys.SELECTED_PRESET] = DevicePresetId.CUSTOM.name
        }
    }

    suspend fun setVolumeKeyEnabled(enabled: Boolean) {
        context.inkTurnDataStore.edit { it[Keys.VOLUME_KEY_ENABLED] = enabled }
    }

    suspend fun setInvertVolumeKeys(invert: Boolean) {
        context.inkTurnDataStore.edit { it[Keys.INVERT_VOLUME_KEYS] = invert }
    }

    suspend fun setSwipeEnabled(enabled: Boolean) {
        context.inkTurnDataStore.edit { it[Keys.SWIPE_ENABLED] = enabled }
    }

    suspend fun setSwipeAxis(axis: SwipeAxis) {
        context.inkTurnDataStore.edit { it[Keys.SWIPE_AXIS] = axis.name }
    }

    suspend fun setInvertSwipe(invert: Boolean) {
        context.inkTurnDataStore.edit { it[Keys.INVERT_SWIPE] = invert }
    }

    suspend fun setPadLayout(layout: TouchPadLayout) {
        context.inkTurnDataStore.edit { it[Keys.PAD_LAYOUT] = layout.name }
    }

    suspend fun setHapticStrength(strength: HapticStrength) {
        context.inkTurnDataStore.edit { it[Keys.HAPTIC_STRENGTH] = strength.name }
    }

    suspend fun setKeepScreenAwake(awake: Boolean) {
        context.inkTurnDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = awake }
    }

    suspend fun setAutoTurnIntervalSec(seconds: Int) {
        context.inkTurnDataStore.edit { it[Keys.AUTO_TURN_INTERVAL] = seconds.coerceIn(3, 120) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.inkTurnDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoReconnectEnabled(enabled: Boolean) {
        context.inkTurnDataStore.edit { it[Keys.AUTO_RECONNECT_ENABLED] = enabled }
    }

    suspend fun setLastConnectedDevice(address: String, name: String) {
        context.inkTurnDataStore.edit {
            it[Keys.LAST_CONNECTED_ADDR] = address
            it[Keys.LAST_CONNECTED_NAME] = name
        }
    }

    suspend fun clearLastConnectedDevice() {
        context.inkTurnDataStore.edit {
            it[Keys.LAST_CONNECTED_ADDR] = ""
            it[Keys.LAST_CONNECTED_NAME] = ""
        }
    }
}
