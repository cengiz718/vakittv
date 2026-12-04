package com.vakittv.app.prayer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vakittv.app.data.prayer.PrayerTimesRepository
import com.vakittv.app.data.preferences.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settings = AppPreferences(context).settingsFlow.first()
                    if (settings.ezanNotificationsEnabled) {
                        val repo = PrayerTimesRepository(context)
                        val times = repo.fetchTodayPrayerTimes(settings.useGpsLocation, settings.manualCity)
                        EzanScheduler.scheduleDay(context, times, true)
                    }
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
