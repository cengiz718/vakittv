package com.vakittv.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakittv.app.data.model.PrayerTimesDay
import com.vakittv.app.prayer.EzanAlarmReceiver
import com.vakittv.app.ui.theme.ElevatedCard
import com.vakittv.app.ui.theme.EmeraldAccent
import com.vakittv.app.ui.theme.GoldAccent
import com.vakittv.app.ui.theme.MidnightSurface
import com.vakittv.app.ui.theme.MutedSlate
import com.vakittv.app.ui.theme.ObsidianBg
import com.vakittv.app.ui.theme.SoftWhite

@Composable
fun PrayerTimesScreen(
    prayerTimes: PrayerTimesDay?,
    nextPrayerPair: Pair<String, String>?,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldAccent)
                        Text(
                            text = prayerTimes?.locationName ?: "Konum Yükleniyor...",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftWhite
                        )
                    }
                    Text(
                        text = prayerTimes?.dateReadable ?: "",
                        color = MutedSlate,
                        fontSize = 13.sp
                    )
                    if (nextPrayerPair != null) {
                        Text(
                            text = "Sıradaki Vakit: ${nextPrayerPair.first} • ${nextPrayerPair.second}",
                            color = EmeraldAccent,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        if (prayerTimes != null) {
            val rows = listOf(
                "İmsak" to prayerTimes.imsak,
                "Güneş" to prayerTimes.gunes,
                "Öğle" to prayerTimes.ogle,
                "İkindi" to prayerTimes.ikindi,
                "Akşam" to prayerTimes.aksam,
                "Yatsı" to prayerTimes.yatsi
            )
            items(rows.size) { idx ->
                val (label, time) = rows[idx]
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = label, color = SoftWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(text = time, color = GoldAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Text("  Vakitleri Güncelle", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        val testIntent = Intent(context, EzanAlarmReceiver::class.java).apply {
                            putExtra("prayer_name", "Test Ezan Vakti")
                            putExtra("prayer_time", "Şimdi")
                            putExtra("location_name", prayerTimes?.locationName ?: "Konum")
                        }
                        context.sendBroadcast(testIntent)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GoldAccent)
                    Text("  Ezanı Test Et", color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
