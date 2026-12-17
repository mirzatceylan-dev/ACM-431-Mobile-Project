# 7Stars – İmzalı sürüm (görev 38)

Teslim edilecek APK, release derlemesinin bizim anahtarımızla imzalanmış halidir. İmzalama ayarı
`app/build.gradle.kts` içinde hazır; anahtar ve şifreler repoya girmez. Sahibi: Kişi 1.

## Bir kez: anahtarı oluştur

1. Repo klasörünün **dışında** bir klasör aç, ör. `C:\Users\<ad>\7stars-anahtar\`.
2. Terminalde (Java yoksa önce `$env:Path = "C:\Program Files\Android\Android Studio\jbr\bin;" + $env:Path`):

   ```powershell
   keytool -genkeypair -v -keystore C:\Users\<ad>\7stars-anahtar\7stars-release.jks -alias 7stars -keyalg RSA -keysize 2048 -validity 10000
   ```

   Şifre ve ad/kurum soruları gelir. "Ad soyad" için `7Stars`, kurum için `Yeditepe University` yazılabilir.
3. Proje kökünde `keystore.properties.example` dosyasını `keystore.properties` adıyla kopyala ve
   yolu (düz bölü ile) ve şifreleri doldur.
4. `.jks` dosyasını ve şifreleri ikinci bir yerde sakla (şifre yöneticisi). Anahtar kaybolursa
   aynı uygulamanın güncellemesi imzalanamaz.

`keystore.properties`, `*.jks` ve `*.keystore` `.gitignore`'da. `git status`'ta görünürlerse commit etme.

## Her sürümde

1. `app/build.gradle.kts` içinde `versionCode`'u 1 artır, `versionName`'i güncelle (ör. `1.0` → `1.1`).
2. Derle:

   ```powershell
   gradlew.bat assembleRelease
   ```

   Çıktı: `app\build\outputs\apk\release\app-release.apk`. Dosya adında `unsigned` varsa
   `keystore.properties` okunamamıştır (yol ya da dosya adı yanlış).
3. İmzayı kontrol et:

   ```powershell
   keytool -printcert -jarfile app\build\outputs\apk\release\app-release.apk
   ```

   Sahip satırında anahtarı oluştururken girilen ad görünmeli.
4. Emülatöre ya da telefona kur ve kayıt → giriş → ara → puanla akışını dene:

   ```powershell
   adb install -r app\build\outputs\apk\release\app-release.apk
   ```

   Release derlemesinde kod küçültme (R8) açık; debug'da çalışıp release'te çöken bir şey olursa
   Kişi 1'e Logcat çıktısıyla bildir.

## Notlar

- Release derlemesi gerçek Firebase projesine bağlanır; emülatör ayarı (`useFirebaseEmulator`) kapalı olmalı.
- Beta dağıtımı (görev 34, Kişi 3) bu APK ile yapılır.
