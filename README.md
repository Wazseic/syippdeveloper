# SyCord Android + GitHub Actions (Refactored)

Kotlin, Jetpack Compose, Material 3, Retrofit ve Android Keystore tabanlı SyCord mobil yönetim uygulaması.

## Yapılan İyileştirmeler

- **Başlık Tabanlı WebSocket Güvenliği:** `Authorization: Bearer <JWT>` ve `x-api-key` değerleri yalnızca HTTP upgrade başlıklarıyla gönderilir; URL üzerinden token sızıntısı kaldırılmıştır.
- **Otomatik Yeniden Bağlanma:** Üstel geri çekilme (`2s → 4s → 8s → 16s → 30s`) ve bağlantı koptuğunda `ConnectionStatusBanner` uyarısı.
- **Canlı Rate Limit Geri Sayımı:** `RateLimitScreen` üzerinde `resetAtMs`, global 429 bekleme (`globalResetAtMs`) ve Discord `bucket` bilgisi her saniye güncellenir.
- **Kanal ve Mesaj Doğruluğu:** Erişilemeyen kanallar kilitli gösterilir (`accessible: false`); `Message Content Intent` kapalıysa `contentRestricted` açıklaması sunulur.
- **Sunucu Eşleşmesi:** `POST /api/auth/logout`, `/api/auth/users`, `/api/system/audit`, `/api/system/backups`, `/api/system/backup` ve `/api/system/restore` uç noktaları Retrofit ve Repository katmanına eklendi.
- **Oturum ve Yedekleme Kontrolleri:** 401 yanıtında otomatik güvenli çıkış, Ayarlar ekranında sunucu sağlık testi ve yönetici yedek oluşturma butonu.
- **Çoklu Bot Token Doğrulama:** `MultiBotScreen` üzerinde ekleme öncesi bağımsız `Token Doğrula` önizlemesi ve intent uyarısı.

## GitHub Actions APK Derleme

`.github/workflows/android.yml` iş akışı:
- `concurrency` ile gereksiz paralel koşuları iptal eder.
- `build-debug` ve `build-release` işlerini birbirinden bağımsız çalıştırır.
- `platforms;android-35` ve `build-tools;35.0.0` bileşenlerini açıkça kurar ve doğrular.
- **Resmi Gradle Wrapper 8.9:** `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties` ve resmi `gradle/wrapper/gradle-wrapper.jar` (SHA-256: `498495120a03b9a6ab5d155f5de3c8f0d986a449153702fb80fc80e134484f17`) dahildir.
- **Gradle Wrapper ile Çalışma:** `.github/workflows/android.yml` temiz `ubuntu-latest` runner üzerinde `chmod +x gradlew && ./gradlew :app:assembleDebug` çalıştırır.
- **Release İmzalama:** İmzalama secret değerleri (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`) eksikse özet raporunda açıkça uyarır ve `require_signed_release=true` ise işi başarısız sayar.
- **Temizlik:** Geçici `app/sycord-release.jks` dosyası derleme sonunda `always()` ile silinir.

## Android Studio ve Yerel Kullanım

1. Projeyi Android Studio (Ladybug / 2024.2+) ile açıp **Gradle Sync** çalıştırın.
2. İlk açılışta SyCord Server **HTTPS** adresinizi, **`x-api-key`** anahtarınızı ve yönetici bilgilerinizi girin.
3. Terminalden derlemek için `./gradlew :app:assembleDebug` (Windows: `gradlew.bat :app:assembleDebug`) çalıştırabilirsiniz.

## Önemli Doğrulama Notu

Bu teslim paketi oluşturulan ortamda JDK / Android SDK / Gradle kurulu olmadığından ve harici GitHub Actions runner tetikleme erişimi bulunmadığından APK derlemesi bu ortamda çalıştırılamamıştır. Gerçek APK derlemesi GitHub Actions üzerinde veya Android Studio kurulu bir bilgisayarda gerçekleştirilmelidir.

