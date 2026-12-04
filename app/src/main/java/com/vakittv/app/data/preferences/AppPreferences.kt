package com.vakittv.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vakittv.app.data.model.BufferProfile
import com.vakittv.app.data.model.RadioAmbientTheme
import com.vakittv.app.data.model.VideoQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vakittv_settings")

data class UserSettings(
    val bufferProfile: BufferProfile = BufferProfile.BALANCED,
    val videoQuality: VideoQuality = VideoQuality.AUTO,
    val autoReconnect: Boolean = true,
    val hardwareDecoding: Boolean = true,
    val radioAmbientTheme: RadioAmbientTheme = RadioAmbientTheme.WINTER_SNOW,
    val ezanNotificationsEnabled: Boolean = true,
    val ezanAudioEnabled: Boolean = true,
    val useGpsLocation: Boolean = true,
    val manualCity: String = "Adıyaman",
    val dailyPopupEnabled: Boolean = true,
    val dailyPopupEveryLaunch: Boolean = true,
    val lastPopupDate: String = "",
    val lowRamModeForce: Boolean = false
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val BUFFER_PROFILE = stringPreferencesKey("buffer_profile")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
        val HARDWARE_DECODING = booleanPreferencesKey("hardware_decoding")
        val RADIO_AMBIENT_THEME = stringPreferencesKey("radio_ambient_theme")
        val EZAN_NOTIFICATIONS = booleanPreferencesKey("ezan_notifications")
        val EZAN_AUDIO = booleanPreferencesKey("ezan_audio")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val MANUAL_CITY = stringPreferencesKey("manual_city")
        val DAILY_POPUP_ENABLED = booleanPreferencesKey("daily_popup_enabled")
        val DAILY_POPUP_EVERY_LAUNCH = booleanPreferencesKey("daily_popup_every_launch")
        val LAST_POPUP_DATE = stringPreferencesKey("last_popup_date")
        val LOW_RAM_FORCE = booleanPreferencesKey("low_ram_force")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            bufferProfile = prefs[Keys.BUFFER_PROFILE]?.let {
                runCatching { BufferProfile.valueOf(it) }.getOrNull()
            } ?: BufferProfile.BALANCED,
            videoQuality = prefs[Keys.VIDEO_QUALITY]?.let {
                runCatching { VideoQuality.valueOf(it) }.getOrNull()
            } ?: VideoQuality.AUTO,
            autoReconnect = prefs[Keys.AUTO_RECONNECT] ?: true,
            hardwareDecoding = prefs[Keys.HARDWARE_DECODING] ?: true,
            radioAmbientTheme = prefs[Keys.RADIO_AMBIENT_THEME]?.let {
                runCatching { RadioAmbientTheme.valueOf(it) }.getOrNull()
            } ?: RadioAmbientTheme.WINTER_SNOW,
            ezanNotificationsEnabled = prefs[Keys.EZAN_NOTIFICATIONS] ?: true,
            ezanAudioEnabled = prefs[Keys.EZAN_AUDIO] ?: true,
            useGpsLocation = prefs[Keys.USE_GPS] ?: true,
            manualCity = prefs[Keys.MANUAL_CITY] ?: "Adıyaman",
            dailyPopupEnabled = prefs[Keys.DAILY_POPUP_ENABLED] ?: true,
            dailyPopupEveryLaunch = prefs[Keys.DAILY_POPUP_EVERY_LAUNCH] ?: true,
            lastPopupDate = prefs[Keys.LAST_POPUP_DATE] ?: "",
            lowRamModeForce = prefs[Keys.LOW_RAM_FORCE] ?: false
        )
    }

    suspend fun updateBufferProfile(profile: BufferProfile) {
        context.dataStore.edit { it[Keys.BUFFER_PROFILE] = profile.name }
    }

    suspend fun updateVideoQuality(quality: VideoQuality) {
        context.dataStore.edit { it[Keys.VIDEO_QUALITY] = quality.name }
    }

    suspend fun updateAutoReconnect(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_RECONNECT] = enabled }
    }

    suspend fun updateHardwareDecoding(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HARDWARE_DECODING] = enabled }
    }

    suspend fun updateRadioAmbientTheme(theme: RadioAmbientTheme) {
        context.dataStore.edit { it[Keys.RADIO_AMBIENT_THEME] = theme.name }
    }

    suspend fun updateEzanNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EZAN_NOTIFICATIONS] = enabled }
    }

    suspend fun updateEzanAudio(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EZAN_AUDIO] = enabled }
    }

    suspend fun updateUseGps(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_GPS] = enabled }
    }

    suspend fun updateManualCity(city: String) {
        context.dataStore.edit { it[Keys.MANUAL_CITY] = city }
    }

    suspend fun updateDailyPopupEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_POPUP_ENABLED] = enabled }
    }

    suspend fun updateDailyPopupEveryLaunch(everyLaunch: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_POPUP_EVERY_LAUNCH] = everyLaunch }
    }

    suspend fun updateLastPopupDate(date: String) {
        context.dataStore.edit { it[Keys.LAST_POPUP_DATE] = date }
    }

    suspend fun updateLowRamModeForce(force: Boolean) {
        context.dataStore.edit { it[Keys.LOW_RAM_FORCE] = force }
    }
}
