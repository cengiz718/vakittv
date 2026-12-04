package com.vakittv.app.prayer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.vakittv.app.data.model.PrayerTimesDay
import java.util.Calendar

object EzanScheduler {

    fun scheduleDay(context: Context, times: PrayerTimesDay, enabled: Boolean) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val entries = listOf(
            101 to ("İmsak Vakti" to times.imsak),
            102 to ("Öğle Ezanı" to times.ogle),
            103 to ("İkindi Ezanı" to times.ikindi),
            104 to ("Akşam Ezanı" to times.aksam),
            105 to ("Yatsı Ezanı" to times.yatsi)
        )

        val now = Calendar.getInstance()
        for ((reqCode, pair) in entries) {
            val intent = Intent(context, EzanAlarmReceiver::class.java).apply {
                putExtra("prayer_name", pair.first)
                putExtra("prayer_time", pair.second)
                putExtra("location_name", times.locationName)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)

            if (!enabled) continue

            val parts = pair.second.split(":")
            if (parts.size == 2) {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, parts[0].toIntOrNull() ?: 12)
                    set(Calendar.MINUTE, parts[1].toIntOrNull() ?: 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (cal.after(now)) {
                    runCatching {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                        } else {
                            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                        }
                    }
                }
            }
        }
    }
}
