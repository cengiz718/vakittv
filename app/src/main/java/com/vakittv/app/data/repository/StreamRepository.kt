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
                logoUrl = "
