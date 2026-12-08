# 7Stars

7Stars, Yeditepe Üniversitesi öğrencilerinin dersleri ve hocaları **7 yıldız** üzerinden **anonim** olarak puanlayıp yorum yazdığı bir Android uygulamasıdır.

ACM 431 (Mobile Application Development) ders projesidir. Arayüz tasarımını VCD 471 (görsel iletişim) ekibi Figma'da yapıyor. Yazılım ekibi 3 kişidir.

> Claude Code ile çalışanlar için proje kuralları [`CLAUDE.md`](CLAUDE.md) dosyasındadır. Ekipteki herkes de oradaki sahiplik ve Git kurallarına uyar.

## İlkeler

- Kayıt yalnızca `@std.yeditepe.edu.tr` maili ve e-posta doğrulamasıyla yapılır.
- Değerlendirmeler anonimdir; yorumlarda ad veya mail görünmez. *"Dersi değerlendir, kişiyi değil."*
- Ders ve hoca verisi yeditepeders.com'dan, site sahibinin izniyle yılda bir kez çekilip Firestore'a aktarılır.

## Özellikler

| Alan | İçerik |
|---|---|
| Giriş / Kayıt | Öğrenci maili ile kayıt, e-posta doğrulama, giriş, şifre sıfırlama |
| Keşfet | Selamlama, arama, bölüm çipleri, popüler dersler, en yüksek puanlı hocalar |
| Ara | Ders kodu, ders adı veya hoca adı ile arama; filtreler |
| Ders / Hoca detay | Genel puan, 5 kriter, etiketler, hocalar/dersler, yorumlar |
| Değerlendir | 5 kriter için 1–7 yıldız, etiketler, isteğe bağlı yorum (en fazla 1000 karakter) |
| Yorumlar | "Faydalı" oyu ve "Bildir" |
| Favoriler | Ders ve hoca favorileme |
| Profil | İstatistikler, değerlendirmelerim, ayarlar |

## Teknolojiler

| Katman | Seçim |
|---|---|
| Dil / arayüz | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Mimari | MVVM + Repository, Hilt (Ekran → ViewModel → Repository → veri kaynağı) |
| Kimlik | Firebase Authentication |
| Veritabanı | Cloud Firestore |
| Sunucu | Firebase Cloud Functions |
| Yerel önbellek | Room |
| Veri aktarımı | Python (`scripts/`) |
| Test | JUnit, Compose UI testleri, Firebase Emulator Suite |

Paket adı: `edu.yeditepe.sevenstars` · minSdk 24 · Kotlin DSL; sürümler `gradle/libs.versions.toml` içinde.

## Proje yapısı

```
app/src/main/java/edu/yeditepe/sevenstars/
├── MainActivity.kt    SevenStarsTheme → SevenStarsApp
├── domain/            Kişi 1 – modeller, repository arayüzleri
├── data/
│   ├── remote/        Kişi 1 – Firebase Auth ve Firestore
│   └── local/         Kişi 2 – Room önbellek
├── di/                Kişi 1 – Hilt modülleri
└── ui/
    ├── theme/         Kişi 3 – renk, yazı tipi, tema
    ├── components/    Kişi 3 – ortak bileşenler (PlaceholderScreen …)
    ├── navigation/    Kişi 3 – Routes, NavGraph, alt menü
    ├── auth/          Kişi 3 – giriş, kayıt, şifre sıfırlama
    ├── rate/          Kişi 3 – Değerlendir
    ├── profile/       Kişi 3 – profil
    ├── discover/      Kişi 2 – Keşfet
    ├── search/        Kişi 2 – Ara
    ├── course/        Kişi 2 – ders detay
    ├── instructor/    Kişi 2 – hoca detay
    └── favorites/     Kişi 2 – Favorilerim
functions/             Kişi 1 – Cloud Functions
scripts/               Kişi 2 – veri çekme ve aktarma (Python)
```

Klasör sahipleri [`.github/CODEOWNERS`](.github/CODEOWNERS) dosyasında da tanımlıdır.

### İskeletin şu anki durumu

- Uygulama `auth` ekranıyla açılır. "Giriş yap" ile Keşfet'e geçilir.
- Alt menüde Keşfet, Ara, Favoriler ve Profil vardır. Alt menü yalnızca bu dört sekmede görünür.
- Ders detay, hoca detay ve Değerlendir ekranlarında geri ok vardır, alt menü yoktur.
- Tüm ekranlar şimdilik `PlaceholderScreen` kullanıyor. Sahibi gerçek ekranı yazınca NavGraph'taki ilgili kullanım değiştirilir.
- Ekranlar `NavController`'ı tanımaz; yalnızca `onCourseClick`, `onBack` gibi lambda'lar alır.

## Kurulum

1. Android Studio'nun güncel sürümünü kurun. JDK, Android Studio ile birlikte gelir.
2. Repoyu klonlayın ve `dev` dalına geçin:
   ```
   git clone https://github.com/mirzatceylan-dev/ACM-431-Mobile-Project.git
   cd ACM-431-Mobile-Project
   git switch dev
   ```
3. Projeyi Android Studio'da açın ve Gradle senkronizasyonunun bitmesini bekleyin.
4. Firebase eklendikten sonra `google-services.json` dosyasını Kişi 1'den alıp `app/` klasörüne koyun.

## Komutlar

Windows'ta `gradlew.bat`, macOS/Linux'ta `./gradlew` kullanılır.

```
gradlew.bat assembleDebug               # derle
gradlew.bat testDebugUnitTest           # birim testleri
gradlew.bat connectedDebugAndroidTest   # cihaz/emülatör testleri
gradlew.bat lint                        # lint
```

## Ekip

| Kişi | Rol | GitHub |
|---|---|---|
| Kişi 1 | Takım lideri · Backend · Güvenlik | `@omeryigit1` |
| Kişi 2 | Veri · İçerik ekranları | `@berkaybasyilmaz` |
| Kişi 3 | Arayüz · Görsel iletişim köprüsü (repo yöneticisi) | `@mirzatceylan-dev` |

## Git iş akışı (özet)

- `main`: her hafta sonu çalışan sürüm. `dev`: biten işlerin birleştiği dal. İkisine de doğrudan push yapılmaz.
- Görev dalları `feature/<no>-<kısa-ad>`, hata dalları `fix/<no>-<kısa-ad>` biçimindedir. Dal her zaman güncel `dev`'den açılır.
- Commit mesajı biçimi `tür(alan): #görev açıklama` şeklindedir, örneğin `feat(course): #21 kriter çubukları eklendi`.
- PR `dev`'e açılır. Açıklamada `Closes #<no>`, test adımları ve gerekiyorsa ekran görüntüsü bulunur. Onaydan sonra "Squash and merge" yapılır.

Ayrıntılar için [`CLAUDE.md`](CLAUDE.md) dosyasına bakın.

## Gizli dosyalar

`local.properties`, `*.jks` / `*.keystore`, `serviceAccountKey.json` ve `.env` **asla** repoya eklenmez. Bu dosyalar `.gitignore` içindedir.
