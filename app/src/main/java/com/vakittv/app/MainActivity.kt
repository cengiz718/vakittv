package com.vakittv.app

import android.Manifest
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vakittv.app.data.model.ChannelCategory
import com.vakittv.app.ui.VakitViewModel
import com.vakittv.app.ui.components.DailyAyetHadisDialog
import com.vakittv.app.ui.components.UpdateAvailableDialog
import com.vakittv.app.ui.screens.ChannelsScreen
import com.vakittv.app.ui.screens.HomeScreen
import com.vakittv.app.ui.screens.PlayerScreen
import com.vakittv.app.ui.screens.PrayerTimesScreen
import com.vakittv.app.ui.screens.SettingsScreen
import com.vakittv.app.ui.theme.GoldAccent
import com.vakittv.app.ui.theme.MidnightSurface
import com.vakittv.app.ui.theme.MutedSlate
import com.vakittv.app.ui.theme.ObsidianBg
import com.vakittv.app.ui.theme.VakitTvTheme

enum class AppTab(val label: String) {
    HOME("Ana Sayfa"),
    CHANNELS("Kanallar"),
    PLAYER("Oynatıcı"),
    PRAYER("Ezan Vakti"),
    SETTINGS("Ayarlar")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uiModeManager = getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        val isTvMode = uiModeManager.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION

        setContent {
            VakitTvTheme {
                val vm: VakitViewModel = viewModel()
                val channels by vm.channels.collectAsState()
                val searchResults by vm.searchResults.collectAsState()
                val isSearching by vm.isSearching.collectAsState()
                val isLoading by vm.isLoadingChannels.collectAsState()
                val settings by vm.settings.collectAsState()
                val playerState by vm.playerState.collectAsState()
                val prayerTimes by vm.prayerTimes.collectAsState()
                val showDailyDialog by vm.showDailyDialog.collectAsState()
                val updateInfo by vm.updateInfo.collectAsState()

                var currentTab by remember { mutableStateOf(AppTab.HOME) }
                var selectedCategory by remember { mutableStateOf(ChannelCategory.ALL) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    vm.refreshPrayerTimes()
                }

                LaunchedEffect(Unit) {
                    val perms = mutableListOf(Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        perms.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    permissionLauncher.launch(perms.toTypedArray())
                }

                val nextPrayerPair = remember(prayerTimes) {
                    prayerTimes?.let { vm.prayerRepo.getNextPrayerInfo(it) }
                }

                if (updateInfo != null) {
                    UpdateAvailableDialog(
                        updateInfo = updateInfo!!,
                        onUpdateClick = {
                            val url = updateInfo!!.downloadUrl
                            vm.dismissUpdateDialog()
                            runCatching {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        onDismiss = vm::dismissUpdateDialog
                    )
                }

                if (showDailyDialog) {
                    DailyAyetHadisDialog(
                        wisdom = vm.todayWisdom,
                        onDismiss = vm::dismissDailyDialog
                    )
                }

                val tabs = AppTab.entries
                val tabIcons = mapOf(
                    AppTab.HOME to Icons.Default.Home,
                    AppTab.CHANNELS to Icons.Default.LiveTv,
                    AppTab.PLAYER to Icons.Default.PlayCircle,
                    AppTab.PRAYER to Icons.Default.Mosque,
                    AppTab.SETTINGS to Icons.Default.Settings
                )

                if (isTvMode) {
                    // ANDROID TV D-PAD SOL MENÜ
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBg)
                    ) {
                        if (currentTab != AppTab.PLAYER) {
                            NavigationRail(containerColor = MidnightSurface) {
                                tabs.forEach { tab ->
                                    NavigationRailItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(tabIcons[tab]!!, contentDescription = tab.label) },
                                        label = { Text(tab.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = Color.Black,
                                            selectedTextColor = GoldAccent,
                                            indicatorColor = GoldAccent,
                                            unselectedIconColor = MutedSlate,
                                            unselectedTextColor = MutedSlate
                                        )
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    channels = channels,
                                    currentPlayingId = playerState.currentChannel?.id,
                                    prayerTimes = prayerTimes,
                                    nextPrayerPair = nextPrayerPair,
                                    onChannelClick = { ch ->
                                        vm.playChannel(ch)
                                        currentTab = AppTab.PLAYER
                                    },
                                    onCategoryClick = { cat ->
                                        selectedCategory = cat
                                        currentTab = AppTab.CHANNELS
                                    },
                                    onOpenDailyWisdom = vm::openDailyDialogManually,
                                    onOpenPrayerTimes = { currentTab = AppTab.PRAYER }
                                )
                                AppTab.CHANNELS -> ChannelsScreen(
                                    channels = channels,
                                    searchResults = searchResults,
                                    selectedCategory = selectedCategory,
                                    currentPlayingId = playerState.currentChannel?.id,
                                    isSearching = isSearching,
                                    isLoading = isLoading,
                                    isTvMode = true,
                                    onSelectCategory = { selectedCategory = it },
                                    onSearchOnline = vm::searchOnline,
                                    onRefresh = vm::refreshOnlineChannels,
                                    onChannelClick = { ch ->
                                        vm.playChannel(ch)
                                        currentTab = AppTab.PLAYER
                                    }
                                )
                                AppTab.PLAYER -> PlayerScreen(
                                    playerManager = vm.playerManager,
                                    playerState = playerState,
                                    bufferProfile = settings.bufferProfile,
                                    ambientTheme = settings.radioAmbientTheme,
                                    isLowRam = vm.isLowRamDevice,
                                    onSelectBuffer = vm::updateBufferProfile,
                                    onSelectAmbientTheme = vm::updateRadioAmbientTheme,
                                    onBack = { currentTab = AppTab.CHANNELS }
                                )
                                AppTab.PRAYER -> PrayerTimesScreen(
                                    prayerTimes = prayerTimes,
                                    nextPrayerPair = nextPrayerPair,
                                    onRefresh = vm::refreshPrayerTimes
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    isLowRamDevice = vm.isLowRamDevice,
                                    cities = vm.prayerRepo.turkishCities,
                                    viewModel = vm
                                )
                            }
                        }
                    }
                } else {
                    // MOBİL ALT MENÜ
                    Scaffold(
                        containerColor = ObsidianBg,
                        bottomBar = {
                            if (currentTab != AppTab.PLAYER) {
                                NavigationBar(containerColor = MidnightSurface) {
                                    tabs.forEach { tab ->
                                        NavigationBarItem(
                                            selected = currentTab == tab,
                                            onClick = { currentTab = tab },
                                            icon = { Icon(tabIcons[tab]!!, contentDescription = tab.label) },
                                            label = { Text(tab.label) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Color.Black,
                                                selectedTextColor = GoldAccent,
                                                indicatorColor = GoldAccent,
                                                unselectedIconColor = MutedSlate,
                                                unselectedTextColor = MutedSlate
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    channels = channels,
                                    currentPlayingId = playerState.currentChannel?.id,
                                    prayerTimes = prayerTimes,
                                    nextPrayerPair = nextPrayerPair,
                                    onChannelClick = { ch ->
                                        vm.playChannel(ch)
                                        currentTab = AppTab.PLAYER
                                    },
                                    onCategoryClick = { cat ->
                                        selectedCategory = cat
                                        currentTab = AppTab.CHANNELS
                                    },
                                    onOpenDailyWisdom = vm::openDailyDialogManually,
                                    onOpenPrayerTimes = { currentTab = AppTab.PRAYER }
                                )
                                AppTab.CHANNELS -> ChannelsScreen(
                                    channels = channels,
                                    searchResults = searchResults,
                                    selectedCategory = selectedCategory,
                                    currentPlayingId = playerState.currentChannel?.id,
                                    isSearching = isSearching,
                                    isLoading = isLoading,
                                    isTvMode = false,
                                    onSelectCategory = { selectedCategory = it },
                                    onSearchOnline = vm::searchOnline,
                                    onRefresh = vm::refreshOnlineChannels,
                                    onChannelClick = { ch ->
                                        vm.playChannel(ch)
                                        currentTab = AppTab.PLAYER
                                    }
                                )
                                AppTab.PLAYER -> PlayerScreen(
                                    playerManager = vm.playerManager,
                                    playerState = playerState,
                                    bufferProfile = settings.bufferProfile,
                                    ambientTheme = settings.radioAmbientTheme,
                                    isLowRam = vm.isLowRamDevice,
                                    onSelectBuffer = vm::updateBufferProfile,
                                    onSelectAmbientTheme = vm::updateRadioAmbientTheme,
                                    onBack = { currentTab = AppTab.CHANNELS }
                                )
                                AppTab.PRAYER -> PrayerTimesScreen(
                                    prayerTimes = prayerTimes,
                                    nextPrayerPair = nextPrayerPair,
                                    onRefresh = vm::refreshPrayerTimes
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    isLowRamDevice = vm.isLowRamDevice,
                                    cities = vm.prayerRepo.turkishCities,
                                    viewModel = vm
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
