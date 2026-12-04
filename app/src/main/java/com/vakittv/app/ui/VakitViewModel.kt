package com.vakittv.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vakittv.app.VakitTvApp
import com.vakittv.app.data.daily.DailyIslamicContent
import com.vakittv.app.data.model.BufferProfile
import com.vakittv.app.data.model.ChannelCategory
import com.vakittv.app.data.model.DailyWisdom
import com.vakittv.app.data.model.MediaChannel
import com.vakittv.app.data.model.PrayerTimesDay
import com.vakittv.app.data.model.RadioAmbientTheme
import com.vakittv.app.data.model.VideoQuality
import com.vakittv.app.data.prayer.PrayerTimesRepository
import com.vakittv.app.data.preferences.AppPreferences
import com.vakittv.app.data.preferences.UserSettings
import com.vakittv.app.data.repository.StreamRepository
import com.vakittv.app.data.update.AppUpdateChecker
import com.vakittv.app.data.update.AppUpdateInfo
import com.vakittv.app.player.PlayerUiState
import com.vakittv.app.player.StreamPlayerManager
import com.vakittv.app.prayer.EzanScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VakitViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val streamRepo = StreamRepository()
    val prayerRepo = PrayerTimesRepository(application)
    val playerManager = StreamPlayerManager(application)

    val isLowRamDevice: Boolean
        get() = (getApplication<Application>() as VakitTvApp).isLowRamDevice || settings.value.lowRamModeForce

    val settings: StateFlow<UserSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val playerState: StateFlow<PlayerUiState> = playerManager.uiState

    private val _channels = MutableStateFlow<List<MediaChannel>>(streamRepo.getCuratedChannels())
    val channels: StateFlow<List<MediaChannel>> = _channels

    private val _searchResults = MutableStateFlow<List<MediaChannel>>(emptyList())
    val searchResults: StateFlow<List<MediaChannel>> = _searchResults

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching

    private val _isLoadingChannels = MutableStateFlow(false)
    val isLoadingChannels: StateFlow<Boolean> = _isLoadingChannels

    private val _prayerTimes = MutableStateFlow<PrayerTimesDay?>(null)
    val prayerTimes: StateFlow<PrayerTimesDay?> = _prayerTimes

    private val _showDailyDialog = MutableStateFlow(false)
    private val _updateInfo = MutableStateFlow<AppUpdateInfo?>(null)
    val updateInfo: StateFlow<AppUpdateInfo?> = _updateInfo
    val showDailyDialog: StateFlow<Boolean> = _showDailyDialog

    val todayWisdom: DailyWisdom = DailyIslamicContent.getTodayWisdom()

    init {
        checkDailyPopupOnLaunch()
        refreshOnlineChannels()
        refreshPrayerTimes()
        checkAppUpdate()
    }

    private fun checkAppUpdate() {
        viewModelScope.launch {
            _updateInfo.value = AppUpdateChecker.checkForUpdate(getApplication())
        }
    }

    fun dismissUpdateDialog() {
        _updateInfo.value = null
    }

    private fun checkDailyPopupOnLaunch() {
        viewModelScope.launch {
            val s = prefs.settingsFlow.first()
            if (!s.dailyPopupEnabled) return@launch
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            if (s.dailyPopupEveryLaunch || s.lastPopupDate != today) {
                _showDailyDialog.value = true
                prefs.updateLastPopupDate(today)
            }
        }
    }

    fun dismissDailyDialog() {
        _showDailyDialog.value = false
    }

    fun openDailyDialogManually() {
        _showDailyDialog.value = true
    }

    fun refreshOnlineChannels() {
        viewModelScope.launch {
            _isLoadingChannels.value = true
            val list = streamRepo.fetchOnlineChannels()
            if (list.isNotEmpty()) {
                _channels.value = list
            }
            _isLoadingChannels.value = false
        }
    }

    fun searchOnline(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _searchResults.value = emptyList()
                return@launch
            }
            _isSearching.value = true
            val localMatches = _channels.value.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.groupTitle.contains(query, ignoreCase = true)
            }
            val internetMatches = streamRepo.searchInternetChannels(query)
            _searchResults.value = (localMatches + internetMatches).distinctBy { it.name.lowercase() }
            _isSearching.value = false
        }
    }

    fun refreshPrayerTimes() {
        viewModelScope.launch {
            val s = prefs.settingsFlow.first()
            val times = prayerRepo.fetchTodayPrayerTimes(s.useGpsLocation, s.manualCity)
            _prayerTimes.value = times
            EzanScheduler.scheduleDay(getApplication(), times, s.ezanNotificationsEnabled)
        }
    }

    fun playChannel(channel: MediaChannel) {
        val s = settings.value
        playerManager.getOrCreatePlayer(
            bufferProfile = if (isLowRamDevice && s.bufferProfile == BufferProfile.ULTRA_STABLE) {
                BufferProfile.LOW_RAM
            } else s.bufferProfile,
            videoQuality = s.videoQuality,
            hardwareDecoding = s.hardwareDecoding,
            autoReconnectEnabled = s.autoReconnect
        )
        playerManager.playChannel(channel)
    }

    fun updateBufferProfile(profile: BufferProfile) = viewModelScope.launch {
        prefs.updateBufferProfile(profile)
        playerState.value.currentChannel?.let { playChannel(it) }
    }

    fun updateVideoQuality(quality: VideoQuality) = viewModelScope.launch {
        prefs.updateVideoQuality(quality)
        playerState.value.currentChannel?.let { playChannel(it) }
    }

    fun updateAutoReconnect(enabled: Boolean) = viewModelScope.launch {
        prefs.updateAutoReconnect(enabled)
    }

    fun updateHardwareDecoding(enabled: Boolean) = viewModelScope.launch {
        prefs.updateHardwareDecoding(enabled)
    }

    fun updateRadioAmbientTheme(theme: RadioAmbientTheme) = viewModelScope.launch {
        prefs.updateRadioAmbientTheme(theme)
    }

    fun updateEzanNotifications(enabled: Boolean) = viewModelScope.launch {
        prefs.updateEzanNotifications(enabled)
        _prayerTimes.value?.let { EzanScheduler.scheduleDay(getApplication(), it, enabled) }
    }

    fun updateEzanAudio(enabled: Boolean) = viewModelScope.launch {
        prefs.updateEzanAudio(enabled)
    }

    fun updateUseGps(enabled: Boolean) = viewModelScope.launch {
        prefs.updateUseGps(enabled)
        refreshPrayerTimes()
        checkAppUpdate()
    }

    private fun checkAppUpdate() {
        viewModelScope.launch {
            _updateInfo.value = AppUpdateChecker.checkForUpdate(getApplication())
        }
    }

    fun dismissUpdateDialog() {
        _updateInfo.value = null
    }

    fun updateManualCity(city: String) = viewModelScope.launch {
        prefs.updateManualCity(city)
        prefs.updateUseGps(false)
        refreshPrayerTimes()
        checkAppUpdate()
    }

    private fun checkAppUpdate() {
        viewModelScope.launch {
            _updateInfo.value = AppUpdateChecker.checkForUpdate(getApplication())
        }
    }

    fun dismissUpdateDialog() {
        _updateInfo.value = null
    }

    fun updateDailyPopupEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.updateDailyPopupEnabled(enabled)
    }

    fun updateDailyPopupEveryLaunch(everyLaunch: Boolean) = viewModelScope.launch {
        prefs.updateDailyPopupEveryLaunch(everyLaunch)
    }

    fun updateLowRamModeForce(force: Boolean) = viewModelScope.launch {
        prefs.updateLowRamModeForce(force)
    }

    fun clearCache(onDone: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val cacheDir = getApplication<Application>().cacheDir
            val sizeBefore = cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
            cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            val mb = String.format(Locale.US, "%.1f MB", sizeBefore / (1024.0 * 1024.0))
            launch(Dispatchers.Main) { onDone(mb) }
        }
    }

    override fun onCleared() {
        playerManager.release()
        super.onCleared()
    }
}
