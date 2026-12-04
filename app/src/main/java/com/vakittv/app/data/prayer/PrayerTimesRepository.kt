package com.vakittv.app.data.prayer

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.vakittv.app.data.model.PrayerTimesDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class PrayerTimesRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val turkishCities = listOf(
        "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Aksaray", "Amasya", "Ankara", "Antalya",
        "Ardahan", "Artvin", "Aydın", "Balıkesir", "Bartın", "Batman", "Bayburt", "Bilecik",
        "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa", "Çanakkale", "Çankırı", "Çorum",
        "Denizli", "Diyarbakır", "Düzce", "Edirne", "Elazığ", "Erzincan", "Erzurum", "Eskişehir",
        "Gaziantep", "Giresun", "Gümüşhane", "Hakkari", "Hatay", "Iğdır", "Isparta", "İstanbul",
        "İzmir", "Kahramanmaraş", "Karabük", "Karaman", "Kars", "Kastamonu", "Kayseri", "Kırıkkale",
        "Kırklareli", "Kırşehir", "Kilis", "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa",
        "Mardin", "Mersin", "Muğla", "Muş", "Nevşehir", "Niğde", "Ordu", "Osmaniye", "Rize",
        "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Şanlıurfa", "Şırnak", "Tekirdağ",
        "Tokat", "Trabzon", "Tunceli", "Uşak", "Van", "Yalova", "Yozgat", "Zonguldak"
    )

    @SuppressLint("MissingPermission")
    suspend fun getDeviceCoordinates(): Pair<Double, Double>? = suspendCancellableCoroutine { cont ->
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) cont.resume(loc.latitude to loc.longitude)
                else cont.resume(null)
            }
            .addOnFailureListener { cont.resume(null) }
    }

    suspend fun fetchTodayPrayerTimes(useGps: Boolean, manualCity: String): PrayerTimesDay = withContext(Dispatchers.IO) {
        val coords = if (useGps) runCatching { getDeviceCoordinates() }.getOrNull() else null

        val url = if (coords != null) {
            "https://api.aladhan.com/v1/timings?latitude=${coords.first}&longitude=${coords.second}&method=13"
        } else {
            val encodedCity = URLEncoder.encode(manualCity, "UTF-8")
            "https://api.aladhan.com/v1/timingsByCity?city=$encodedCity&country=Turkey&method=13"
        }

        val resolvedCity = if (coords != null) {
            runCatching {
                @Suppress("DEPRECATION")
                val list = Geocoder(context, Locale("tr", "TR")).getFromLocation(coords.first, coords.second, 1)
                list?.firstOrNull()?.adminArea ?: list?.firstOrNull()?.locality ?: manualCity
            }.getOrDefault(manualCity)
        } else manualCity

        runCatching {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val root = JSONObject(resp.body?.string().orEmpty())
                    val data = root.getJSONObject("data")
                    val timings = data.getJSONObject("timings")
                    val dateStr = data.getJSONObject("date").optString("readable", getTodayFormatted())
                    return@withContext PrayerTimesDay(
                        dateReadable = dateStr,
                        locationName = resolvedCity,
                        imsak = cleanTime(timings.optString("Fajr", "05:45")),
                        gunes = cleanTime(timings.optString("Sunrise", "07:15")),
                        ogle = cleanTime(timings.optString("Dhuhr", "12:30")),
                        ikindi = cleanTime(timings.optString("Asr", "15:10")),
                        aksam = cleanTime(timings.optString("Maghrib", "17:35")),
                        yatsi = cleanTime(timings.optString("Isha", "18:55"))
                    )
                }
            }
        }

        // Çevrimdışı yedek vakitler
        PrayerTimesDay(
            dateReadable = getTodayFormatted(),
            locationName = manualCity,
            imsak = "05:50",
            gunes = "07:20",
            ogle = "12:35",
            ikindi = "15:15",
            aksam = "17:40",
            yatsi = "19:00"
        )
    }

    private fun cleanTime(raw: String): String {
        return raw.substringBefore(" ").trim().take(5)
    }

    private fun getTodayFormatted(): String {
        return SimpleDateFormat("dd MMM yyyy", Locale("tr", "TR")).format(Calendar.getInstance().time)
    }

    fun getNextPrayerInfo(times: PrayerTimesDay): Pair<String, String> {
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val ordered = listOf(
            "İmsak" to times.imsak,
            "Güneş" to times.gunes,
            "Öğle" to times.ogle,
            "İkindi" to times.ikindi,
            "Akşam" to times.aksam,
            "Yatsı" to times.yatsi
        )
        for ((label, hhmm) in ordered) {
            val parts = hhmm.split(":")
            if (parts.size == 2) {
                val mins = (parts[0].toIntOrNull() ?: 0) * 60 + (parts[1].toIntOrNull() ?: 0)
                if (mins > nowMinutes) {
                    val diff = mins - nowMinutes
                    val h = diff / 60
                    val m = diff % 60
                    val remain = if (h > 0) "${h} sa ${m} dk kaldı" else "${m} dk kaldı"
                    return "$label ($hhmm)" to remain
                }
            }
        }
        return "İmsak (${times.imsak})" to "Yarın"
    }
}
