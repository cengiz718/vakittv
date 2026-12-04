package com.vakittv.app.data.daily

import com.vakittv.app.data.model.DailyWisdom
import java.util.Calendar

object DailyIslamicContent {

    private val items = listOf(
        DailyWisdom(
            dayIndex = 0,
            ayetArabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            ayetMeali = "Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur.",
            ayetSource = "Ra'd Suresi, 28. Ayet",
            hadisText = "İnsanların en hayırlısı, insanlara faydalı olandır.",
            hadisSource = "Taberânî, el-Mu'cemü'l-Evsat"
        ),
        DailyWisdom(
            dayIndex = 1,
            ayetArabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            ayetMeali = "Şüphesiz güçlükle beraber bir kolaylık vardır.",
            ayetSource = "İnşirah Suresi, 5. Ayet",
            hadisText = "Kolaylaştırınız, zorlaştırmayınız; müjdeleyiniz, nefret ettirmeyiniz.",
            hadisSource = "Buhârî, İlim 11; Müslim, Cihâd 6"
        ),
        DailyWisdom(
            dayIndex = 2,
            ayetArabic = "وَقُل رَّبِّ زِدْنِي عِلْمًا",
            ayetMeali = "De ki: Rabbim! İlmimi artır.",
            ayetSource = "Tâhâ Suresi, 114. Ayet",
            hadisText = "Mümin, bir delikten iki defa sokulmaz (aynı hataya iki kez düşmez).",
            hadisSource = "Buhârî, Edeb 83; Müslim, Zühd 63"
        ),
        DailyWisdom(
            dayIndex = 3,
            ayetArabic = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            ayetMeali = "Şüphesiz Allah sabredenlerle beraberdir.",
            ayetSource = "Bakara Suresi, 153. Ayet",
            hadisText = "Güzel söz sadakadır.",
            hadisSource = "Buhârî, Edeb 34; Müslim, Zekât 56"
        ),
        DailyWisdom(
            dayIndex = 4,
            ayetArabic = "وَتَعَاوَنُوا عَلَى الْبِرِّ وَالتَّقْوَىٰ",
            ayetMeali = "İyilik ve takva (Allah'a karşı gelmekten sakınma) üzere yardımlaşın.",
            ayetSource = "Mâide Suresi, 2. Ayet",
            hadisText = "Merhamet etmeyene merhamet olunmaz.",
            hadisSource = "Buhârî, Edeb 18; Müslim, Fezâil 66"
        ),
        DailyWisdom(
            dayIndex = 5,
            ayetArabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            ayetMeali = "Allah, bir kimseyi ancak gücünün yettiği şeyle yükümlü kılar.",
            ayetSource = "Bakara Suresi, 286. Ayet",
            hadisText = "Amellerin Allah'a en sevimli olanı, az da olsa devamlı olanıdır.",
            hadisSource = "Buhârî, Rikâk 18; Müslim, Müsâfirîn 218"
        ),
        DailyWisdom(
            dayIndex = 6,
            ayetArabic = "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ",
            ayetMeali = "Nerede olursanız olun, O sizinle beraberdir.",
            ayetSource = "Hadîd Suresi, 4. Ayet",
            hadisText = "Temizlik imanın yarısıdır.",
            hadisSource = "Müslim, Tahâret 1"
        )
    )

    fun getTodayWisdom(): DailyWisdom {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return items[dayOfYear % items.size]
    }
}
