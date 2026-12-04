package com.vakittv.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakittv.app.data.model.BufferProfile
import com.vakittv.app.data.model.RadioAmbientTheme
import com.vakittv.app.data.model.VideoQuality
import com.vakittv.app.data.preferences.UserSettings
import com.vakittv.app.ui.VakitViewModel
import com.vakittv.app.ui.theme.ElevatedCard
import com.vakittv.app.ui.theme.EmeraldAccent
import com.vakittv.app.ui.theme.GoldAccent
import com.vakittv.app.ui.theme.MidnightSurface
import com.vakittv.app.ui.theme.MutedSlate
import com.vakittv.app.ui.theme.ObsidianBg
import com.vakittv.app.ui.theme.SoftWhite

@Composable
fun SettingsScreen(
    settings: UserSettings,
    isLowRamDevice: Boolean,
    cities: List<String>,
    viewModel: VakitViewModel
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Ayarlar & Sistem Tercihleri",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent
            )
        }

        // +18 Kalıcı Güvenlik Kilidi
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2922)),
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = EmeraldAccent)
                    Column {
                        Text(
                            text = "+18 Yetişkin İçerik Filtresi: KALICI OLARAK KAPALI",
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Tüm TV, radyo ve internet aramalarında +18 içerikler sistem seviyesinde engellenir.",
                            color = SoftWhite.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Player & Buffer Ayarları
        item {
            SettingsSection(title = "Oynatıcı & Donma Önleyici Buffer") {
                Text("Tampon (Buffer) Profili", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BufferProfile.entries) { prof ->
                        FilterChip(
                            selected = settings.bufferProfile == prof,
                            onClick = { viewModel.updateBufferProfile(prof) },
                            label = { Text(prof.titleTr, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }
                Text(settings.bufferProfile.descriptionTr, color = MutedSlate, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(6.dp))
                Text("Video Kalitesi", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VideoQuality.entries) { q ->
                        FilterChip(
                            selected = settings.videoQuality == q,
                            onClick = { viewModel.updateVideoQuality(q) },
                            label = { Text(q.titleTr, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldAccent,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }

                SettingsSwitchRow(
                    title = "Kesintide Otomatik Yeniden Bağlan",
                    subtitle = "Yayın koptuğunda 5 kez otomatik yeniden dener",
                    checked = settings.autoReconnect,
                    onCheckedChange = viewModel::updateAutoReconnect
                )
                SettingsSwitchRow(
                    title = "Donanım Hızlandırma (Hardware Decoder)",
                    subtitle = "TV ve telefonlarda akıcı oynatma için önerilir",
                    checked = settings.hardwareDecoding,
                    onCheckedChange = viewModel::updateHardwareDecoding
                )
                SettingsSwitchRow(
                    title = "Düşük RAM Performans Modu ${if (isLowRamDevice) "(Otomatik Aktif)" else ""}",
                    subtitle = "Görsel efektleri ve bellek önbelleğini minimuma indirir",
                    checked = settings.lowRamModeForce || isLowRamDevice,
                    onCheckedChange = viewModel::updateLowRamModeForce
                )
            }
        }

        // Radyo Arka Plan Manzarası
        item {
            SettingsSection(title = "Radyo Arka Plan Manzarası") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RadioAmbientTheme.entries) { theme ->
                        FilterChip(
                            selected = settings.radioAmbientTheme == theme,
                            onClick = { viewModel.updateRadioAmbientTheme(theme) },
                            label = { Text(theme.titleTr, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }
            }
        }

        // Ezan Vakitleri & Konum
        item {
            SettingsSection(title = "Ezan Vakitleri & Konum Uyarıları") {
                SettingsSwitchRow(
                    title = "Ezan Vakti Bildirimleri",
                    subtitle = "Vakit girdiğinde bildirim gösterir",
                    checked = settings.ezanNotificationsEnabled,
                    onCheckedChange = viewModel::updateEzanNotifications
                )
                SettingsSwitchRow(
                    title = "Vakitlerde Ezan Sesi Çal",
                    subtitle = "Bildirim ile birlikte Ezan okunur",
                    checked = settings.ezanAudioEnabled,
                    onCheckedChange = viewModel::updateEzanAudio
                )
                SettingsSwitchRow(
                    title = "Konumu Otomatik (GPS) Al",
                    subtitle = "Kapalıysa aşağıdaki seçili şehir kullanılır",
                    checked = settings.useGpsLocation,
                    onCheckedChange = viewModel::updateUseGps
                )
                Text(
                    text = "Manuel Şehir Seçimi (Aktif: ${settings.manualCity})",
                    color = SoftWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cities) { city ->
                        FilterChip(
                            selected = !settings.useGpsLocation && settings.manualCity == city,
                            onClick = { viewModel.updateManualCity(city) },
                            label = { Text(city, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldAccent,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }
            }
        }

        // Açılışta Günlük Ayet ve Hadis Penceresi
        item {
            SettingsSection(title = "Açılış Penceresi (Ayet & Hadis)") {
                SettingsSwitchRow(
                    title = "Açılışta Günün Ayet ve Hadisini Göster",
                    subtitle = "Program açılır açılmaz günlük ayet ve hadis penceresi çıkar",
                    checked = settings.dailyPopupEnabled,
                    onCheckedChange = viewModel::updateDailyPopupEnabled
                )
                SettingsSwitchRow(
                    title = "Her Açılışta Göster",
                    subtitle = "Kapalıysa günde yalnızca ilk açılışta gösterilir",
                    checked = settings.dailyPopupEveryLaunch,
                    onCheckedChange = viewModel::updateDailyPopupEveryLaunch
                )
            }
        }

        // Önbellek Temizleme
        item {
            Button(
                onClick = {
                    viewModel.clearCache { freed ->
                        Toast.makeText(context, "Önbellek temizlendi ($freed)", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ElevatedCard, contentColor = GoldAccent),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null)
                Text("  Önbelleği Temizle (RAM & Depolama Rahatlat)", fontWeight = FontWeight.SemiBold)
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = title, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = MutedSlate, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = EmeraldAccent
            )
        )
    }
}
