package com.vakittv.app.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import com.vakittv.app.data.model.BufferProfile
import com.vakittv.app.data.model.RadioAmbientTheme
import com.vakittv.app.player.PlayerUiState
import com.vakittv.app.player.StreamPlayerManager
import com.vakittv.app.ui.components.RadioAmbientBackground
import com.vakittv.app.ui.theme.EmeraldAccent
import com.vakittv.app.ui.theme.GoldAccent
import com.vakittv.app.ui.theme.MidnightSurface
import com.vakittv.app.ui.theme.MutedSlate
import com.vakittv.app.ui.theme.SoftWhite

@Composable
fun PlayerScreen(
    playerManager: StreamPlayerManager,
    playerState: PlayerUiState,
    bufferProfile: BufferProfile,
    ambientTheme: RadioAmbientTheme,
    isLowRam: Boolean,
    onSelectBuffer: (BufferProfile) -> Unit,
    onSelectAmbientTheme: (RadioAmbientTheme) -> Unit,
    onBack: () -> Unit
) {
    val channel = playerState.currentChannel
    val exoPlayer = playerManager.getOrCreatePlayer(
        bufferProfile = bufferProfile,
        videoQuality = com.vakittv.app.data.model.VideoQuality.AUTO,
        hardwareDecoding = true,
        autoReconnectEnabled = true
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (channel?.isRadio == true) {
            // RADYO MODU: Arka planda sürekli manzara resimleri (Kar, İlkbahar, Şömine vb.)
            RadioAmbientBackground(
                theme = ambientTheme,
                isLowRam = isLowRam,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = SoftWhite)
                    }

                    AssistChip(
                        onClick = {},
                        label = { Text("Canlı Radyo • ${bufferProfile.titleTr}", fontSize = 12.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.Black.copy(alpha = 0.55f),
                            labelColor = EmeraldAccent
                        )
                    )
                }

                // Orta Radyo Bilgisi
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Text(
                        text = channel.name,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftWhite
                    )
                    if (playerState.isBuffering) {
                        CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(28.dp))
                    }
                    if (playerState.errorMessage != null) {
                        Text(text = playerState.errorMessage, color = GoldAccent, fontSize = 13.sp)
                    }
                    IconButton(
                        onClick = {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(GoldAccent)
                    ) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Oynat/Duraklat",
                            tint = Color.Black,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Alt Manzara Teması Seçici
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Arka Plan Manzarası:",
                        color = SoftWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RadioAmbientTheme.entries) { theme ->
                            FilterChip(
                                selected = theme == ambientTheme,
                                onClick = { onSelectAmbientTheme(theme) },
                                label = { Text(theme.titleTr) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent,
                                    selectedLabelColor = Color.Black,
                                    containerColor = Color.Black.copy(alpha = 0.6f),
                                    labelColor = SoftWhite
                                )
                            )
                        }
                    }
                }
            }
        } else {
            // TV / VİDEO MODU: Güçlü Media3 ExoPlayer
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Üst Kontrol Barı
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = SoftWhite)
                    }
                    Text(
                        text = channel?.name ?: "Canlı Yayın",
                        color = SoftWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // Hızlı Buffer Profili Değiştirici
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BufferProfile.entries) { prof ->
                        FilterChip(
                            selected = prof == bufferProfile,
                            onClick = { onSelectBuffer(prof) },
                            label = {
                                Text(
                                    text = when (prof) {
                                        BufferProfile.LOW_RAM -> "Düşük RAM"
                                        BufferProfile.BALANCED -> "Dengeli"
                                        BufferProfile.ULTRA_STABLE -> "Max Buffer"
                                    },
                                    fontSize = 11.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldAccent,
                                selectedLabelColor = Color.Black,
                                containerColor = MidnightSurface.copy(alpha = 0.8f),
                                labelColor = SoftWhite
                            )
                        )
                    }
                }
            }

            if (playerState.isBuffering) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = GoldAccent)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = playerState.errorMessage ?: "Yayın tamponlanıyor (Buffer)...",
                        color = SoftWhite,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else if (playerState.errorMessage != null) {
                Text(
                    text = playerState.errorMessage,
                    color = GoldAccent,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                )
            }
        }
    }
}
