package com.vakittv.app.data.model

enum class ChannelCategory(val titleTr: String) {
    ALL("Tümü"),
    TV("Canlı TV"),
    RADIO("Canlı Radyo"),
    KIDS("Çocuk"),
    RELIGIOUS("Dini")
}

data class MediaChannel(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String = "",
    val category: ChannelCategory,
    val country: String = "TR",
    val isRadio: Boolean = false,
    val groupTitle: String = "",
    val isCurated: Boolean = false
)

enum class BufferProfile(
    val titleTr: String,
    val descriptionTr: String,
    val minBufferMs: Int,
    val maxBufferMs: Int,
    val playbackStartMs: Int,
    val rebufferMs: Int
) {
    LOW_RAM(
        titleTr = "Düşük RAM (Hızlı & Hafif)",
        descriptionTr = "1-2 GB RAM'li TV ve telefonlar için donmadan minimum bellek tüketimi",
        minBufferMs = 8_000,
        maxBufferMs = 20_000,
        playbackStartMs = 1_500,
        rebufferMs = 3_000
    ),
    BALANCED(
        titleTr = "Dengeli (Önerilen)",
        descriptionTr = "Hızlı açılış ve kesintisiz yayın dengesi",
        minBufferMs = 15_000,
        maxBufferMs = 50_000,
        playbackStartMs = 2_500,
        rebufferMs = 5_000
    ),
    ULTRA_STABLE(
        titleTr = "Maksimum Buffer (Donma Önleyici)",
        descriptionTr = "Zayıf internet bağlantılarında yüksek önbellek ile sıfır takılma",
        minBufferMs = 25_000,
        maxBufferMs = 90_000,
        playbackStartMs = 4_000,
        rebufferMs = 8_000
    )
}

enum class VideoQuality(val titleTr: String, val maxHeight: Int) {
    AUTO("Otomatik (Uyarlanabilir)", Int.MAX_VALUE),
    HD_720P("720p HD (Dengeli)", 720),
    SD_480P("480p SD (Tasarruf)", 480),
    LOW_360P("360p (Düşük RAM / İnternet)", 360)
}

enum class RadioAmbientTheme(val titleTr: String) {
    WINTER_SNOW("Kar & Kış Manzarası"),
    SPRING_BLOOM("İlkbahar & Doğa"),
    FIREPLACE("Şömine Ateşi"),
    AUTUMN_FOREST("Sonbahar & Orman")
}

data class PrayerTimesDay(
    val dateReadable: String,
    val locationName: String,
    val imsak: String,
    val gunes: String,
    val ogle: String,
    val ikindi: String,
    val aksam: String,
    val yatsi: String
)

data class DailyWisdom(
    val dayIndex: Int,
    val ayetArabic: String,
    val ayetMeali: String,
    val ayetSource: String,
    val hadisText: String,
    val hadisSource: String
)
