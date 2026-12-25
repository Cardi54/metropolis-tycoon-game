# Google Play Standart Yayın Kontrol Listesi

Bu liste **Metropolis Tycoon: City Empire** için standart Google Play Console yayın sürecinde tamamlanması gereken adımları özetler.

## 1. v1 (Reklamsız MVP) Yayın Hazırlığı
- [x] Benzersiz paket adı (`applicationId = "com.aistudio.metropolistycoon.rkxmpz"`)
- [x] Özel adaptif uygulama ikonu ve yuvarlak ikon
- [x] Açılış ekranı ve uygulama adı (`Metropolis Tycoon` / `CITY EMPIRE`)
- [x] Sürüm numarası (`versionCode = 1`, `versionName = "1.0"`)
- [x] Gereksiz Android izni yok (`AndroidManifest.xml` v1 çevrimdışı sıfır tehlikeli/gereksiz izin)
- [x] Çevrimdışı kalıcı kayıt (Room v2, kayıpsız `MIGRATION_1_2`) ve saat hilesi koruması
- [x] Ekonomi, denge ve Room v1→v2 geçiş testleri (`EconomyAndFormatterUnitTest`, `ExampleRobolectricTest`)
- [ ] Kendi upload keystore dosyanı oluştur (`.jks`) ve **GitHub Secrets**'a ekle (`UPLOAD_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`)
- [ ] Gizlilik politikası URL'si hazırla (v1 kişisel veri toplamasa bile Google Play zorunlu tutar)
- [ ] Play Console mağaza sayfası görselleri: 512×512 ikon, 1024×500 özellik grafiği, telefon ekran görüntüleri
- [ ] İçerik derecelendirmesi (IARC) anketini doldur
- [ ] Veri Güvenliği (Data Safety) formunu doldur (v1 için: veri toplanmıyor/paylaşılmıyor)
- [ ] Kapalı test (Closed Testing) gereksinimlerini tamamla ve üretim erişimine başvur

## 2. v2 (AdMob + Google Play Billing Eklendiğinde)
- [ ] `app/build.gradle.kts` içine Google Mobile Ads SDK ve Google Play Billing Library ekle
- [ ] `AndroidManifest.xml` içine AdMob App ID (`meta-data`) ve gerekli `AD_ID` beyanını ekle
- [ ] Avrupa/EEA kullanıcıları için Google UMP (User Messaging Platform) onay formunu ekle
- [ ] `DisabledAdService` yerine `AdMobAdService` bağla (`MonetizationConfig` içindeki bekleme sürelerini koru)
- [ ] `NotConnectedBillingService` yerine `PlayBillingService` bağla (`metropolis_remove_ads`, `metropolis_starter_pack`, `metropolis_skyline_bundle`)
- [ ] Play Console'da **Reklam İçeriyor = Evet** beyanını güncelle
- [ ] Veri Güvenliği ve Gizlilik Politikası metnini reklam/analitik SDK'larına göre güncelle
- [ ] Gerçek reklam kimliklerini yayından önce yalnızca üretim derlemesinde kullan (test sırasında her zaman test ID kullan)
