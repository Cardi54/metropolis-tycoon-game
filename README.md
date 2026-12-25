# Metropolis Tycoon: City Empire

Küçük bir kahve dükkânından başlayarak 7 farklı bölge ve 20 evrimleşen işletmeden oluşan modern bir izometrik şehir imparatorluğu kurma oyunu.

> **Sürüm 1.0 (MVP):** Tamamen çalışan, reklamsız (Ad-Free) yerel (native) Android sürümü. Standart **Google Play Store** yayını ve ileride **AdMob + Google Play Billing** entegrasyonuna hazır modüler mimariyle tasarlanmıştır.

## Ekran Görüntüleri

| Açılış Ekranı | İzometrik Şehir | İşletmeler | Yöneticiler |
| :---: | :---: | :---: | :---: |
| *(eklenecek)* | *(eklenecek)* | *(eklenecek)* | *(eklenecek)* |

## Mimari & Özellikler

- **Dil & UI:** Kotlin + Jetpack Compose + Material 3 (60 FPS hedefli prosedürel izometrik Canvas)
- **Kalıcı Kayıt:** Room v2 (SQLite, v1'den kayıpsız `MIGRATION_1_2`) + çevrimdışı kazanç (8 saat sınırı ve saat atlamaya karşı koruma)
- **İleride Bulut Kayıt:** `CloudSavePort` arayüzü (Google Play Games Cloud Save için hazır)
- **Reklam & Satın Alma Mimarisi (`com.example.game.monetization`):**
  - `MonetizationConfig`: Reklam bekleme süreleri, seviye eşikleri, resmi Google test kimlikleri ve Play Billing SKU tanımları
  - `AdService` (`DisabledAdService`): Ödüllü ve geçiş reklamları için soyut katman (v1'de sahte reklam yok, tamamen kapalı)
  - `BillingService` (`NotConnectedBillingService`): Google Play Billing için soyut katman
  - `AnalyticsPort` (`LocalAnalyticsPort`): Elde tutma ve ekonomi dengesi olay kayıtları
- **Oyun İçeriği:** 7 bölge, 20 evrimleşen bina (5 görsel aşama), 4 özel arsa genişlemesi, 6 Ar-Ge teknolojisi, 16 yetenekli yönetici (Common–Legendary), günlük ödüller, günlük/haftalık/kurumsal görevler ve başarımlar, prestij sistemi, 7 günlük gelir grafiği & İmparatorluk Analizi ekranı, 5 gökyüzü teması (`imperial_gold` dahil), Eko Performans Modu, prosedürel ses/müzik motoru, **Türkçe / İngilizce** anlık dil değişimi

## Neden Native Kotlin + Jetpack Compose?

İlk istekte belirtilen Phaser 3 / HTML5 Canvas + Capacitor seçeneği yerine doğrudan **Kotlin + Jetpack Compose** seçildi:
- WebView katmanı olmadan çok daha düşük bellek tüketimi ve akıcı 60 FPS izometrik Canvas.
- Doğrudan Room SQLite, AdMob Android SDK ve Google Play Billing Library uyumu.
- GitHub Actions üzerinden tek adımda imzalı Android `.aab` (App Bundle) çıktısı.

## Termux & GitHub Kurulumu

1. Termux'u aç ve gerekli araçları kur:
   ```bash
   pkg update && pkg upgrade -y
   pkg install git -y
   ```
2. Repoyu klonla:
   ```bash
   git clone https://github.com/KULLANICI_ADIN/metropolis-tycoon.git
   cd metropolis-tycoon
   ```
3. Kodu düzenledikten sonra GitHub'a gönder; **GitHub Actions** otomatik olarak unit testleri çalıştırır ve **debug APK** üretir:
   ```bash
   git add .
   git commit -m "Update Metropolis Tycoon"
   git push origin main
   ```
4. **Derlenen APK / AAB'yi indirme:** GitHub reposunda **Actions** sekmesine gir → en son çalışan workflow'u aç → **Artifacts** bölümünden `app-debug.apk` dosyasını telefonuna indirip kur.

*(Yerel bilgisayarda veya Android Studio'da `./gradlew :app:testDebugUnitTest` ve `./gradlew :app:bundleRelease` komutlarıyla da doğrudan derleyebilirsin.)*

## İleride AdMob ve Play Billing Ekleme (v2 Yol Haritası)

1. `app/build.gradle.kts` içine gerçek Google Mobile Ads ve Billing bağımlılıklarını ekle.
2. Gerçek AdMob App ID / Ad Unit ID değerlerini **asla GitHub'a yazma**; `.env` veya **GitHub Repository Secrets** üzerinden `BuildConfig` ile aktar.
3. `AdService` için `AdMobAdService` ve `BillingService` için `PlayBillingService` sınıfını yazıp `GameViewModel` içinde bağla.
4. Standart Play Store için `docs/PLAY_STORE_CHECKLIST.md` dosyasındaki adımları tamamla.

## Gizlilik & Güvenlik

- Gerçek API anahtarları, keystore dosyaları (`.jks`) ve `.env` dosyaları `.gitignore` ile korunur.
- v1 sürümü tamamen çevrimdışı çalışır ve kişisel veri toplamaz.

## Lisans

Bu proje [MIT Lisansı](LICENSE) altında sunulmaktadır.
