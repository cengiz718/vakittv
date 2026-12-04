# VakitTV Pro — Mobil & Android TV (Kotlin + Jetpack Compose + Media3)

## Özellikler
- **Mobil + Android TV Uyumlu Arayüz**: Telefonlarda dokunmatik alt menü, Android TV'lerde D-Pad kumanda odaklamalı sol menü (`LEANBACK_LAUNCHER` + `LAUNCHER`).
- **Seçkin Kanallar & İnternet Araması**: Canlı TV, Canlı Radyo, Çocuk Kanalları ve Dini Kanallar (IPTV-org & Radio-Browser API entegrasyonu).
- **Kalıcı +18 Güvenlik Filtresi**: Tüm kanal listelerinde ve internet aramalarında yetişkin içerikler sistem seviyesinde engellenir (`ContentSafetyFilter.kt`).
- **Donma Önleyici Güçlü Media3 ExoPlayer**: `LOW_RAM`, `BALANCED` ve `ULTRA_STABLE` buffer profilleri, otomatik yeniden bağlanma (5 deneme), donanım kod çözme ve video kalite seçimi.
- **Düşük RAM Optimizasyonu**: `ActivityManager.isLowRamDevice` algılaması, `RGB_565` görsel belleği, sınırlı Coil önbelleği ve ağır olmayan arayüz.
- **Konuma Göre Ezan Vakti & Sesli Uyarı**: GPS veya şehir seçimi ile Diyanet uyumlu (Aladhan Method 13) vakitler, `AlarmManager` ile tam vaktinde bildirim + Ezan sesi.
- **Açılışta Günlük Ayet ve Hadis Penceresi**: Program açılır açılmaz günün ayeti (Arapça + Türkçe meal) ve hadis-i şerifi şık bir pencereyle gösterilir.
- **Radyo Arka Plan Manzaraları**: Radyo dinlerken Kar/Kış, İlkbahar, Şömine Ateşi ve Sonbahar manzara slaytları + hafif parçacık efekti.

## Derleme (Android Studio)
1. Bu klasörü **Android Studio** (Ladybug veya üzeri) ile açın.
2. Gradle Sync işleminin tamamlanmasını bekleyin.
3. Mobil cihaz veya Android TV emülatörünü seçip **Run (Shift+F10)** ile çalıştırın.
4. Release APK / AAB için `Build > Generate Signed Bundle / APK` adımını kullanın (ProGuard/R8 aktif ve küçültülmüştür).
