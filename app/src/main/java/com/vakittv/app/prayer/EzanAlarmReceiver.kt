package com.vakittv.app.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.vakittv.app.data.preferences.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EzanAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "vakittv_ezan_channel"
        // Açık kaynak / güvenilir Ezan sesi URL'si (çevrimdışıysa sistem bildirim sesi çalar)
        private const val EZAN_AUDIO_URL = "https://www.islamcan.com/audio/adhan/azan1.mp3"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Namaz Vakti"
        val prayerTime = intent.getStringExtra("prayer_time") ?: ""
        val location = intent.getStringExtra("location_name") ?: ""

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = AppPreferences(context).settingsFlow.first()
                if (settings.ezanNotificationsEnabled) {
                    showNotification(context, prayerName, "$location • $prayerTime")
                }
                if (settings.ezanAudioEnabled) {
                    playEzanAudio(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(context: Context, title: String, message: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Ezan Vakti Uyarıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Konuma göre namaz vakti ve ezan bildirimleri"
            }
            nm.createNotificationChannel(channel)
        }

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$title Geldi")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        nm.notify(title.hashCode(), notif)
    }

    private fun playEzanAudio(context: Context) {
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                setDataSource(EZAN_AUDIO_URL)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { it.release() }
                setOnErrorListener { player, _, _ ->
                    player.release()
                    playFallbackTone(context)
                    true
                }
                prepareAsync()
            }
            // Garanti için maksimum 4 dakika sonra serbest bırak
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                runCatching { if (mp.isPlaying) mp.stop(); mp.release() }
            }, 240_000L)
        }.onFailure {
            playFallbackTone(context)
        }
    }

    private fun playFallbackTone(context: Context) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(context, uri)?.play()
        }
    }
}
