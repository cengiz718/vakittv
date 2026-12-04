package com.vakittv.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakittv.app.data.model.ChannelCategory
import com.vakittv.app.data.model.MediaChannel
import com.vakittv.app.data.model.PrayerTimesDay
import com.vakittv.app.ui.components.ChannelCard
import com.vakittv.app.ui.theme.EmeraldAccent
import com.vakittv.app.ui.theme.GoldAccent
import com.vakittv.app.ui.theme.MidnightSurface
import com.vakittv.app.ui.theme.MutedSlate
import com.vakittv.app.ui.theme.ObsidianBg
import com.vakittv.app.ui.theme.SoftWhite

@Composable
fun HomeScreen(
    channels: List<MediaChannel>,
    currentPlayingId: String?,
    prayerTimes: PrayerTimesDay?,
    nextPrayerPair: Pair<String, String>?,
    onChannelClick: (MediaChannel) -> Unit,
    onCategoryClick: (ChannelCategory) -> Unit,
    onOpenDailyWisdom: () -> Unit,
    onOpenPrayerTimes: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Üst Ezan & Günün Sözü Hero Kartı
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF152238), Color(0xFF0E2923))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "VakitTV Pro",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccent
                                )
                                Text(
                                    text = prayerTimes?.locationName ?: "Konum alınıyor...",
                                    fontSize = 13.sp,
                                    color = MutedSlate
                                )
                            }
                            AssistChip(
                                onClick = {},
                                label = { Text("+18 Kapalı • Aile Modu", fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = EmeraldAccent
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    labelColor = EmeraldAccent,
                                    containerColor = Color.Black.copy(alpha = 0.3f)
                                )
                            )
                        }

                        if (nextPrayerPair != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Mosque, contentDescription = null, tint = GoldAccent)
                                Text(
                                    text = "Sıradaki Vakit: ${nextPrayerPair.first} • ${nextPrayerPair.second}",
                                    color = SoftWhite,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AssistChip(
                                onClick = onOpenDailyWisdom,
                                label = { Text("Günün Ayeti & Hadisi") },
                                leadingIcon = {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent)
                                },
                                colors = AssistChipDefaults.assistChipColors(labelColor = SoftWhite)
                            )
                            AssistChip(
                                onClick = onOpenPrayerTimes,
                                label = { Text("Tüm Vakitler") },
                                colors = AssistChipDefaults.assistChipColors(labelColor = EmeraldAccent)
                            )
                        }
                    }
                }
            }
        }

        // Kategorilere Göre Bölümler
        val categories = listOf(
            ChannelCategory.TV,
            ChannelCategory.RADIO,
            ChannelCategory.KIDS,
            ChannelCategory.RELIGIOUS
        )

        categories.forEach { cat ->
            val catChannels = channels.filter { it.category == cat }.take(12)
            if (catChannels.isNotEmpty()) {
                item(key = cat.name) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.titleTr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )
                            AssistChip(
                                onClick = { onCategoryClick(cat) },
                                label = { Text("Tümünü Gör", fontSize = 12.sp) },
                                colors = AssistChipDefaults.assistChipColors(labelColor = GoldAccent)
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(catChannels, key = { it.id }) { channel ->
                                ChannelCard(
                                    channel = channel,
                                    isPlaying = channel.id == currentPlayingId,
                                    onClick = { onChannelClick(channel) },
                                    modifier = Modifier.width(250.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
