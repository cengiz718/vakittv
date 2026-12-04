package com.vakittv.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakittv.app.data.model.ChannelCategory
import com.vakittv.app.data.model.MediaChannel
import com.vakittv.app.ui.components.ChannelCard
import com.vakittv.app.ui.theme.EmeraldAccent
import com.vakittv.app.ui.theme.GoldAccent
import com.vakittv.app.ui.theme.MidnightSurface
import com.vakittv.app.ui.theme.MutedSlate
import com.vakittv.app.ui.theme.ObsidianBg
import com.vakittv.app.ui.theme.SoftWhite

@Composable
fun ChannelsScreen(
    channels: List<MediaChannel>,
    searchResults: List<MediaChannel>,
    selectedCategory: ChannelCategory,
    currentPlayingId: String?,
    isSearching: Boolean,
    isLoading: Boolean,
    isTvMode: Boolean,
    onSelectCategory: (ChannelCategory) -> Unit,
    onSearchOnline: (String) -> Unit,
    onRefresh: () -> Unit,
    onChannelClick: (MediaChannel) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val displayedChannels = remember(channels, searchResults, selectedCategory, query) {
        if (query.isNotBlank()) {
            searchResults
        } else if (selectedCategory == ChannelCategory.ALL) {
            channels
        } else {
            channels.filter { it.category == selectedCategory }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // İnternet Arama Çubuğu
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    if (it.length >= 2) onSearchOnline(it)
                },
                modifier = Modifier.weight(1f),
                placeholder = { Text("İnternette TV veya Radyo Ara (+18 Kapalı)...", color = MutedSlate) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = {
                            query = ""
                            onSearchOnline("")
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Temizle", tint = MutedSlate)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MidnightSurface,
                    unfocusedContainerColor = MidnightSurface,
                    focusedBorderColor = GoldAccent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                    focusedTextColor = SoftWhite,
                    unfocusedTextColor = SoftWhite
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchOnline(query) })
            )

            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(containerColor = MidnightSurface, contentColor = GoldAccent),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Yenile")
            }
        }

        // Kategori Filtreleri
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ChannelCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category && query.isBlank(),
                    onClick = {
                        query = ""
                        onSelectCategory(category)
                    },
                    label = { Text(category.titleTr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldAccent,
                        selectedLabelColor = Color.Black,
                        containerColor = MidnightSurface,
                        labelColor = SoftWhite
                    )
                )
            }
        }

        if (isSearching || isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(color = EmeraldAccent, strokeWidth = 2.dp)
                Text(
                    text = if (isSearching) "İnternet kaynakları taranıyor..." else "Seçkin kanallar yükleniyor...",
                    color = MutedSlate,
                    fontSize = 13.sp
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = if (isTvMode) 260.dp else 220.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(displayedChannels, key = { it.id + it.name }) { channel ->
                ChannelCard(
                    channel = channel,
                    isPlaying = channel.id == currentPlayingId,
                    onClick = { onChannelClick(channel) }
                )
            }
        }
    }
}
