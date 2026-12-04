package com.vakittv.app.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultAllocator
import com.vakittv.app.data.model.BufferProfile
import com.vakittv.app.data.model.MediaChannel
import com.vakittv.app.data.model.VideoQuality
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PlayerUiState(
    val currentChannel: MediaChannel? = null,
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val errorMessage: String? = null,
    val retryAttempt: Int = 0
)

class StreamPlayerManager(private val context: Context) {

    private var player: ExoPlayer? = null
    private var currentBufferProfile = BufferProfile.BALANCED
    private var currentQuality = VideoQuality.AUTO
    private var autoReconnect = true
    private var retryJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState

    @OptIn(UnstableApi::class)
    fun getOrCreatePlayer(
        bufferProfile: BufferProfile,
        videoQuality: VideoQuality,
        hardwareDecoding: Boolean,
        autoReconnectEnabled: Boolean
    ): ExoPlayer {
        autoReconnect = autoReconnectEnabled
        val needsRebuild = player == null || currentBufferProfile != bufferProfile

        if (needsRebuild) {
            release()
            currentBufferProfile = bufferProfile
            currentQuality = videoQuality

            val allocator = DefaultAllocator(true, C.DEFAULT_BUFFER_SEGMENT_SIZE)
            val loadControl = DefaultLoadControl.Builder()
                .setAllocator(allocator)
                .setBufferDurationsMs(
                    bufferProfile.minBufferMs,
                    bufferProfile.maxBufferMs,
                    bufferProfile.playbackStartMs,
                    bufferProfile.rebufferMs
                )
                .setPrioritizeTimeOverSizeThresholds(true)
                .build()

            val trackSelector = DefaultTrackSelector(context).apply {
                setParameters(
                    buildUponParameters()
                        .setMaxVideoSize(Int.MAX_VALUE, videoQuality.maxHeight)
                        .setForceLowestBitrate(videoQuality == VideoQuality.LOW_360P)
                )
            }

            val renderersFactory = DefaultRenderersFactory(context).apply {
                setExtensionRendererMode(
                    if (hardwareDecoding) DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
                    else DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
                )
                setEnableDecoderFallback(true)
            }

            player = ExoPlayer.Builder(context, renderersFactory)
                .setLoadControl(loadControl)
                .setTrackSelector(trackSelector)
                .build()
                .apply {
                    playWhenReady = true
                    addListener(playerListener)
                }
        } else if (currentQuality != videoQuality) {
            currentQuality = videoQuality
            (player?.trackSelector as? DefaultTrackSelector)?.let { ts ->
                ts.setParameters(
                    ts.buildUponParameters()
                        .setMaxVideoSize(Int.MAX_VALUE, videoQuality.maxHeight)
                        .setForceLowestBitrate(videoQuality == VideoQuality.LOW_360P)
                )
            }
        }

        return player!!
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            _uiState.value = _uiState.value.copy(
                isBuffering = buffering,
                errorMessage = if (playbackState == Player.STATE_READY) null else _uiState.value.errorMessage,
                retryAttempt = if (playbackState == Player.STATE_READY) 0 else _uiState.value.retryAttempt
            )
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
        }

        override fun onPlayerError(error: PlaybackException) {
            val channel = _uiState.value.currentChannel
            val attempt = _uiState.value.retryAttempt + 1
            if (autoReconnect && channel != null && attempt <= 5) {
                _uiState.value = _uiState.value.copy(
                    isBuffering = true,
                    retryAttempt = attempt,
                    errorMessage = "Bağlantı yenileniyor ($attempt/5)..."
                )
                retryJob?.cancel()
                retryJob = scope.launch {
                    delay(attempt * 1500L)
                    playChannel(channel)
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isBuffering = false,
                    errorMessage = "Yayın geçici olarak açılamadı: ${error.errorCodeName}"
                )
            }
        }
    }

    fun playChannel(channel: MediaChannel) {
        _uiState.value = _uiState.value.copy(
            currentChannel = channel,
            isBuffering = true,
            errorMessage = null
        )
        val item = MediaItem.Builder()
            .setUri(channel.streamUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(channel.name)
                    .setArtist(channel.category.titleTr)
                    .build()
            )
            .build()

        player?.apply {
            setMediaItem(item)
            prepare()
            playWhenReady = true
        }
    }

    fun stop() {
        retryJob?.cancel()
        player?.stop()
        _uiState.value = _uiState.value.copy(isPlaying = false, isBuffering = false)
    }

    fun release() {
        retryJob?.cancel()
        player?.removeListener(playerListener)
        player?.release()
        player = null
    }
}
