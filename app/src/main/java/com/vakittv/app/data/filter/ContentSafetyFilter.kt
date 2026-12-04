package com.vakittv.app.data.filter

import com.vakittv.app.data.model.MediaChannel

/**
 * +18 ve yetişkin içerikleri kesin olarak engelleyen güvenlik filtresi.
 * Ayarlardan kapatılamaz; tüm M3U ve internet aramalarında zorunlu çalışır.
 */
object ContentSafetyFilter {
    const val IS_ADULT_FILTER_PERMANENTLY_LOCKED = true

    private val blockedKeywords = listOf(
        "+18", "18+", "xxx", "porn", "adult", "erotic", "sex", "nsfw",
        "hentai", "playboy", "brazzers", "vivid", "hustler", "penthouse",
        "strip", "nude", "camgirl", "escort", "fetish", "hardcore",
        "softcore", "bluehustler", "dorcel", "redlight", "babestation",
        "onlyfans", "xvideos", "pornhub", "xnxx", "milf", "teen18"
    )

    fun isSafe(name: String, groupTitle: String = "", url: String = ""): Boolean {
        val combined = "${name.lowercase()} ${groupTitle.lowercase()} ${url.lowercase()}"
        return blockedKeywords.none { keyword -> combined.contains(keyword) }
    }

    fun filterSafeChannels(channels: List<MediaChannel>): List<MediaChannel> {
        return channels.filter { isSafe(it.name, it.groupTitle, it.streamUrl) }
    }
}
