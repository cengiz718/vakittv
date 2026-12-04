package com.vakittv.app.data.repository

import com.vakittv.app.data.filter.ContentSafetyFilter
import com.vakittv.app.data.model.ChannelCategory
import com.vakittv.app.data.model.MediaChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class StreamRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    fun getCuratedChannels(): List<MediaChannel> {
        val list = listOf(
            // CANLI TV
            MediaChannel(
                id = "trt1",
                name = "TRT 1 HD",
                streamUrl = "https://tv-trt1.medya.trt.com.tr/master.m3u8",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8a/TRT_1_logo_%282021-%29.svg/320px-TRT_1_logo_%282021-%29.svg.png",
                category = ChannelCategory.TV,
                isCurated = true
            ),
            MediaChannel(
                id = "trt_haber",
                name = "TRT Haber HD",
                streamUrl = "https://tv-trthaber.medya.trt.com.tr/master.m3u8",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6b/TRT_Haber_logo.svg/320px-TRT_Haber_logo.svg.png",
                category = ChannelCategory.TV,
                isCurated = true
            ),
            MediaChannel(
                id = "trt_belgesel",
                name = "TRT Belgesel",
                streamUrl = "https://tv-trtbelgesel.medya.trt.com.tr/master.m3u8",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/TRT_Belgesel_logo.svg/320px-TRT_Belgesel_logo.svg.png",
                category = ChannelCategory.TV,
                isCurated = true
            ),
            MediaChannel(
                id = "trt_spor",
                name = "TRT Spor",
                streamUrl = "https://tv-trtspor1.medya.trt.com.tr/master.m3u8",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/25/TRT_Spor_logo.svg/320px-TRT_Spor_logo.svg.png",
                category = ChannelCategory.TV,
                isCurated = true
            ),
            // ÇOCUK KANALLARI
            MediaChannel(
                id = "trt_cocuk",
                name = "TRT Çocuk",
                streamUrl = "https://tv-trtcocuk.medya.trt.com.tr/master.m3u8",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7d/TRT_%C3%87ocuk_logo.svg/320px-TRT_%C3%87ocuk_logo.svg.png",
                category = ChannelCategory.KIDS,
                isCurated = true
            ),
            MediaChannel(
                id = "minika_cocuk",
                name = "Minika Çocuk",
                streamUrl = "https://trkvz-live.ercdn.net/minikacocuk/minikacocuk.m3u8",
                category = ChannelCategory.KIDS,
                isCurated = true
            ),
            MediaChannel(
                id = "minika_go",
                name = "Minika GO",
                streamUrl = "https://trkvz-live.ercdn.net/minikago/minikago.m3u8",
                category = ChannelCategory.KIDS,
                isCurated = true
            ),
            // DİNİ KANALLAR
            MediaChannel(
                id = "diyanet_tv",
                name = "Diyanet TV",
                streamUrl = "https://eustr73.mediatriple.net/videoonlylive/mtkgeuihrlfwlive/uystkxrvlxl/playlist.m3u8",
                category = ChannelCategory.RELIGIOUS,
                isCurated = true
            ),
            MediaChannel(
                id = "semerkand_tv",
                name = "Semerkand TV",
                streamUrl = "https://b01c02nl.mediatriple.net/videoonlylive/mtkgeuihrlfwlive/uystkxrvlxl/playlist.m3u8",
                category = ChannelCategory.RELIGIOUS,
                isCurated = true
            ),
            MediaChannel(
                id = "kabe_canli",
                name = "Mekke-i Mükerreme (Kabe Canlı)",
                streamUrl = "https://win.hololivetv.com/live/quran/playlist.m3u8",
                category = ChannelCategory.RELIGIOUS,
                isCurated = true
            ),
            // CANLI RADYO
            MediaChannel(
                id = "diyanet_radyo",
                name = "Diyanet Radyo",
                streamUrl = "https://eustr73.mediatriple.net/audioonlylive/mtkgeuihrlfwlive/uystkxrvlxl/playlist.m3u8",
                category = ChannelCategory.RADIO,
                isRadio = true,
                isCurated = true
            ),
            MediaChannel(
                id = "trt_fm",
                name = "TRT FM",
                streamUrl = "https://radio-trtfm.medya.trt.com.tr/master.m3u8",
                category = ChannelCategory.RADIO,
                isRadio = true,
                isCurated = true
            ),
            MediaChannel(
                id = "trt_turku",
                name = "TRT Türkü",
                streamUrl = "https://radio-trtturku.medya.trt.com.tr/master.m3u8",
                category = ChannelCategory.RADIO,
                isRadio = true,
                isCurated = true
            ),
            MediaChannel(
                id = "trt_nagme",
                name = "TRT Nağme",
                streamUrl = "https://radio-trtnagme.medya.trt.com.tr/master.m3u8",
                category = ChannelCategory.RADIO,
                isRadio = true,
                isCurated = true
            ),
            MediaChannel(
                id = "kuran_radyo",
                name = "Diyanet Kur'an Radyo",
                streamUrl = "https://rd-diyanetkuran.medya.trt.com.tr/master.m3u8",
                category = ChannelCategory.RADIO,
                isRadio = true,
                isCurated = true
            )
        )
        return ContentSafetyFilter.filterSafeChannels(list)
    }

    suspend fun fetchOnlineChannels(): List<MediaChannel> = withContext(Dispatchers.IO) {
        val results = mutableListOf<MediaChannel>()
        results.addAll(getCuratedChannels())

        runCatching {
            val req = Request.Builder()
                .url("https://iptv-org.github.io/iptv/countries/tr.m3u")
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    results.addAll(parseM3u(body))
                }
            }
        }

        runCatching {
            val req = Request.Builder()
                .url("https://de1.api.radio-browser.info/json/stations/bycountrycodeexact/TR?limit=25&order=clickcount&reverse=true&hidebroken=true")
                .header("User-Agent", "VakitTVPro/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val json = JSONArray(resp.body?.string().orEmpty())
                    for (i in 0 until json.length()) {
                        val obj = json.getJSONObject(i)
                        val name = obj.optString("name").trim()
                        val url = obj.optString("url_resolved").ifBlank { obj.optString("url") }
                        val tags = obj.optString("tags")
                        val favicon = obj.optString("favicon")
                        if (name.isNotBlank() && url.isNotBlank() && ContentSafetyFilter.isSafe(name, tags, url)) {
                            results.add(
                                MediaChannel(
                                    id = "rb_${obj.optString("stationuuid", i.toString())}",
                                    name = name,
                                    streamUrl = url,
                                    logoUrl = favicon,
                                    category = ChannelCategory.RADIO,
                                    isRadio = true,
                                    groupTitle = tags
                                )
                            )
                        }
                    }
                }
            }
        }

        ContentSafetyFilter.filterSafeChannels(results).distinctBy { it.name.lowercase().trim() }
    }

    suspend fun searchInternetChannels(query: String): List<MediaChannel> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val found = mutableListOf<MediaChannel>()

        runCatching {
            val req = Request.Builder()
                .url("https://de1.api.radio-browser.info/json/stations/byname/$encoded?limit=20&hidebroken=true")
                .header("User-Agent", "VakitTVPro/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val json = JSONArray(resp.body?.string().orEmpty())
                    for (i in 0 until json.length()) {
                        val obj = json.getJSONObject(i)
                        val name = obj.optString("name").trim()
                        val url = obj.optString("url_resolved").ifBlank { obj.optString("url") }
                        val tags = obj.optString("tags")
                        val favicon = obj.optString("favicon")
                        if (name.isNotBlank() && url.isNotBlank() && ContentSafetyFilter.isSafe(name, tags, url)) {
                            found.add(
                                MediaChannel(
                                    id = "search_rb_${obj.optString("stationuuid", i.toString())}",
                                    name = name,
                                    streamUrl = url,
                                    logoUrl = favicon,
                                    category = ChannelCategory.RADIO,
                                    isRadio = true,
                                    groupTitle = tags
                                )
                            )
                        }
                    }
                }
            }
        }

        ContentSafetyFilter.filterSafeChannels(found)
    }

    private fun parseM3u(m3uText: String): List<MediaChannel> {
        val list = mutableListOf<MediaChannel>()
        val lines = m3uText.lines()
        var currentName = ""
        var currentLogo = ""
        var currentGroup = ""

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("#EXTINF")) {
                currentName = trimmed.substringAfterLast(",").trim()
                currentLogo = Regex("""tvg-logo="([^"]*)"""").find(trimmed)?.groupValues?.getOrNull(1).orEmpty()
                currentGroup = Regex("""group-title="([^"]*)"""").find(trimmed)?.groupValues?.getOrNull(1).orEmpty()
            } else if (trimmed.startsWith("http")) {
                if (currentName.isNotBlank() && ContentSafetyFilter.isSafe(currentName, currentGroup, trimmed)) {
                    val lower = "${currentName.lowercase()} ${currentGroup.lowercase()}"
                    val category = when {
                        lower.contains("çocuk") || lower.contains("cocuk") || lower.contains("kids") || lower.contains("cartoon") -> ChannelCategory.KIDS
                        lower.contains("diyanet") || lower.contains("kuran") || lower.contains("islam") || lower.contains("religious") || lower.contains("semerkand") -> ChannelCategory.RELIGIOUS
                        lower.contains("radio") || lower.contains("radyo") -> ChannelCategory.RADIO
                        else -> ChannelCategory.TV
                    }
                    list.add(
                        MediaChannel(
                            id = "m3u_${currentName.hashCode()}",
                            name = currentName,
                            streamUrl = trimmed,
                            logoUrl = currentLogo,
                            category = category,
                            isRadio = category == ChannelCategory.RADIO,
                            groupTitle = currentGroup
                        )
                    )
                }
                currentName = ""
                currentLogo = ""
                currentGroup = ""
            }
        }
        return list
    }
}
