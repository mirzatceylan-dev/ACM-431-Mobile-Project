# CLAUDE.md – 7Stars Android

Bu dosya, bu repoda çalışan Claude'a projeyi tanıtır. Ekipteki herkes için ortaktır.
Kaynak belgeler: "7Stars – Proje Tanıtım ve Ekip Rehberi" ve "7Stars – GitHub ile Ortak Çalışma Yol Haritası" (Kişi 1 / Ömer).

## Claude için temel kurallar

- **Türkçe yanıt ver.** Kod içindeki tanımlayıcılar (sınıf, fonksiyon, değişken) İngilizce; açıklama satırları ve kullanıcıya görünen metinler Türkçe.
- **Oturum başında kullanıcının ekipte Kişi 1, Kişi 2 mi yoksa Kişi 3 mü olduğunu bilmiyorsan sor.** Önerilerini ve değişikliklerini o kişinin klasörleriyle sınırla (aşağıdaki sahiplik tablosu).
- **Başkasının klasörüne veya ortak dosyalara dokunacaksan önce açıkça söyle** ve kullanıcıya o dosyanın sahibine haber vermesini hatırlat. Kendiliğinden düzenleme yapma.
- **Yeni kütüphane ekleme.** Gerekirse kullanıcıya hangi kütüphanenin neden gerektiğini söyle; ekleme işini Kişi 1 bir Issue üzerinden yapar.
- **Teknoloji kararlarını tek başına değiştirme** (Compose, MVVM + Repository, Hilt, Firebase, Room). Başka bir yol öneriyorsan önce gerekçesini söyle.
- **`main` veya `dev` dalına commit/push yapma.** Her iş bir görev dalında yapılır (Git iş akışı bölümü).
- **Gizli dosyaları asla repoya ekleme veya ekleme önerme:** `local.properties`, `*.jks` / `*.keystore` ve şifreleri, `serviceAccountKey.json`, `.env`.
- **Belgede yazmayan bir kararı varsayma.** "Açık sorular" bölümündeki konularda kullanıcıya sor.
- **yeditepeders.com'a sık veya sürekli istek atan kod yazma.** Veri yılda bir kez, site sahibinin izniyle, yavaş isteklerle çekilir (yalnızca Kişi 2'nin scripti).

## Proje

7Stars, Yeditepe Üniversitesi öğrencilerinin dersleri ve hocaları 7 yıldız üzerinden anonim olarak puanlayıp yorum yazdığı bir Android uygulaması. ACM 431 (Mobile Application Development) ders projesi; arayüz tasarımını VCD 471 (görsel iletişim) ekibi Figma'da yapıyor, yazılım ekibi 3 kişi.

İlkeler:
- Kayıt yalnızca `@std.yeditepe.edu.tr` maili ve e-posta doğrulamasıyla. Doğrulanmamış mail giriş yapamaz.
- Değerlendirmeler anonim: yorumlarda ad veya mail görünmez. "Dersi değerlendir, kişiyi değil."
- Ders ve hoca verisi yeditepeders.com'dan (izinli), yılda bir kez çekilip Firestore'a aktarılır.
- Hoca çalışan, gerçekçi bir uygulama bekliyor; çok özellik yerine eksiksiz çalışan bir kapsam önemli.

### Özellikler

| Alan | İçerik |
|---|---|
| Giriş / Kayıt | Öğrenci maili ile kayıt, e-posta doğrulama, giriş, şifre sıfırlama |
| Keşfet | Selamlama, arama kutusu, bölüm çipleri, popüler dersler, en yüksek puanlı hocalar |
| Ara | Ders kodu / ders adı / hoca adı ile arama; filtreler: Bu dönem açık, Bölüm, Hoca, Fakülte, Puan 5+ |
| Ders detay | Genel puan (7 üzerinden) + değerlendirme sayısı; 5 kriter: Memnuniyet, Zorluk, İş yükü, Anlatım, Notlandırma; ders yapısı etiketleri (Proje, Vize, Final, Devam zorunlu, Quiz); dersi veren hocalar ve bu dersteki puanları; yorumlar; "Bu dersi değerlendir" |
| Hoca detay | Genel puan; 5 kriter: Anlatım, Notlandırma, Ulaşılabilirlik, Zorluk, İş yükü; verdiği dersler; son yorumlar |
| Değerlendir | Dönem seçimi, hoca seçimi, 5 kriter için 1–7 yıldız, ders yapısı etiketleri, en fazla 1000 karakter isteğe bağlı yorum. 5 kriter puanlanmadan Gönder kapalı. Anonim yayınlanır. |
| Yorumlar | Dönem, hoca, puan, metin; "Faydalı (n)" oyu (kişi başı tek oy) ve "Bildir" |
| Favoriler | Ders ve hoca favorileme; Favorilerim'de Dersler / Hocalar sekmeleri |
| Profil | Ad, mail, istatistikler; değerlendirmelerim (düzenle/sil); Bildirimler, Tema, Topluluk kuralları; dil seçimi |
| Gezinme | Alt menü: Keşfet, Ara, Favoriler, Profil |

**Puanlama:** Her kriter 1–7. Zorluk ve İş yükünde düşük değer dersin daha rahat geçtiği anlamına gelir (1 = çok kolay / çok az, 7 = çok zor / çok fazla). Ortalamalar ders, hoca ve "ders + hoca" ikilisi için ayrı tutulur.

**Tasarım:** Figma: https://www.figma.com/design/SOpXYkMoFdAwd48sf2RyFu/Untitled. Ana renk mor (#6155F5, Figma `Accents/Indigo`), lacivert yazı ve ikonlar (#13294B), font Plus Jakarta Sans, beyaz kartlar, yuvarlak köşeler. Asıl kaynak Figma dosyasıdır; `7stars-tasarim/` içindeki PNG'ler ilk teslimden kalma ve bazı yerlerde eski. Değerler Figma Dev Mode'dan (veya Figma MCP bağlantısından) okunur, PNG'den ölçülmez. Tasarım hâlâ değişiyor; tasarıma bağlı işlerde son hal için kullanıcıya Figma'yı sor.

## Teknik yapı

| Katman | Seçim |
|---|---|
| Dil / arayüz | Kotlin, Jetpack Compose, Material 3, Navigation Compose. XML layout yok. |
| Mimari | MVVM + Repository, Hilt. Akış: Ekran → ViewModel → Repository → veri kaynağı |
| Kimlik | Firebase Authentication (e-posta + şifre) |
| Veritabanı | Cloud Firestore (güvenlik kuralları: yalnızca doğrulanmış öğrenci yazar, herkes sadece kendi değerlendirmesini düzenler) |
| Sunucu | Cloud Functions kullanılmıyor (Blaze planı gerektiği için). Ortalamalar ve sayaçlar uygulama içinden tek `WriteBatch` ile güncellenir, doğruluğu Firestore kuralları denetler (Kişi 1 kararı, 16 Aralık 2026; ayrıntı `docs/ARCHITECTURE.md`) |
| Yerel önbellek | Room: ders ve hoca listeleri internetsiz görüntülenebilir |
| Veri aktarımı | `scripts/` altında Python |
| Test | JUnit, Compose UI testleri, Firebase Emulator Suite |

- Paket adı / applicationId: **`edu.yeditepe.sevenstars`**
- minSdk 24, Kotlin DSL (`build.gradle.kts`), sürümler `gradle/libs.versions.toml` içinde.

### Firestore koleksiyonları (taslak)

| Koleksiyon | İçerik |
|---|---|
| `users` | Ad, mail, takma ad, istatistikler |
| `courses` | Ders kodu, adı, bölüm, fakülte, AKTS, seçmeli/zorunlu, bu dönem açık mı, kriter ortalamaları, değerlendirme sayısı, ders yapısı etiketleri |
| `instructors` | Ad, unvan, bölüm, kriter ortalamaları, değerlendirme sayısı |
| `offerings` | Ders–hoca–dönem eşleşmesi ve bu ikilinin puanları |
| `reviews` | Ders, hoca, dönem, 5 kriter puanı, etiketler, yorum, faydalı oy sayısı, durum (yayında / raporlandı) |
| `helpfulVotes`, `favorites`, `reports` | Faydalı oylar (yorum başına kişi başı tek), favoriler, raporlar |

Veri modelinin sahibi Kişi 1'dir; alan ekleme/değiştirme önerilerini Kişi 1'e yönlendir.

## Ekip ve kod sahipliği

| Kişi | Rol | GitHub | Sahip olduğu yerler | PR'ını onaylayan |
|---|---|---|---|---|
| Kişi 1 | Takım lideri · Backend · Güvenlik | `@omeryigit1` | `domain/`, `data/remote/`, `di/`, `functions/`, `firestore.rules`, Gradle dosyaları, `AndroidManifest.xml` | Kişi 2 |
| Kişi 2 | Veri · İçerik ekranları | `@berkaybasyilmaz` | `scripts/`, `data/local/`, `ui/discover/`, `ui/search/`, `ui/course/`, `ui/instructor/`, `ui/favorites/` | Kişi 3 |
| Kişi 3 | Arayüz · Görsel iletişim köprüsü | `@mirzatceylan-dev` | `ui/theme/`, `ui/components/`, `ui/navigation/`, `ui/auth/`, `ui/rate/`, `ui/profile/` | Kişi 1 |

Repo yöneticisi Kişi 3'tür (`mirzatceylan-dev`); onaylanan PR'ları o birleştirir. Klasör sahipleri `.github/CODEOWNERS` dosyasında da tanımlı.

```
app/src/main/java/edu/yeditepe/sevenstars/
├── MainActivity.kt
├── domain/            Kişi 1 – modeller (Course, Instructor, Review), repository arayüzleri
├── data/
│   ├── remote/        Kişi 1 – Firebase Auth ve Firestore erişimi
│   └── local/         Kişi 2 – Room önbellek
├── di/                Kişi 1 – Hilt modülleri
└── ui/
    ├── theme/         Kişi 3 – renk, yazı tipi, tema
    ├── components/    Kişi 3 – yıldız, kart, kriter çubuğu, butonlar
    ├── navigation/    Kişi 3 – Routes, NavGraph, alt menü
    ├── auth/          Kişi 3 – giriş, kayıt, doğrulama, şifre sıfırlama
    ├── rate/          Kişi 3 – Değerlendir
    ├── profile/       Kişi 3 – profil, KVKK, topluluk kuralları
    ├── discover/      Kişi 2 – Keşfet
    ├── search/        Kişi 2 – Ara ve filtreler
    ├── course/        Kişi 2 – ders detay, tüm yorumlar
    ├── instructor/    Kişi 2 – hoca detay
    └── favorites/     Kişi 2 – Favorilerim
functions/             Kişi 1 – Cloud Functions
firestore.rules        Kişi 1
scripts/               Kişi 2 – yeditepeders.com veri çekme ve aktarma (Python)
```

### Ortak dosya kuralları

- `build.gradle.kts` (kök ve app), `settings.gradle.kts`, `libs.versions.toml`, `AndroidManifest.xml`: **yalnızca Kişi 1** değiştirir.
- `ui/navigation/` (Routes, NavGraph, alt menü): **yalnızca Kişi 3** değiştirir. Yeni ekran için rota Kişi 3'ten istenir.
- Metinler: herkes kendi dosyasını kullanır (`strings_navigation.xml`, `strings_auth.xml`, `strings_course.xml` …). Tek `strings.xml`'e ekleme yapma (yalnızca `app_name` orada).
- `ui/components/` Kişi 3'ündür. Kişi 2 ihtiyaç duyarsa önce kendi klasöründe geçici yazar, sonra Kişi 3'e taşıtır.

## Mevcut durum

**Uygulama iskeleti ve gezinme (Kişi 3)**
- `MainActivity` → `SevenStarsTheme` → `SevenStarsApp` (Scaffold + alt menü + NavGraph).
- `ui/navigation/Routes.kt`: tüm rota sabitleri ve `courseDetail(id)`, `instructorDetail(id)`, `rate(courseId)` yardımcıları.
- `ui/navigation/SevenStarsNavGraph.kt`: başlangıç `splash`. Açılış ekranı oturumu kontrol eder: oturum açık ve e-posta doğrulanmışsa `discover`, değilse `auth`; açılış ekranı yığında kalmaz. Alt menü yalnızca 4 ana sekmede görünür; detay ve Değerlendir ekranları geri oklu, alt menüsüz. Sekme geçişinde yığının kökü `discover`'dır (geri tuşu sekmelerden Keşfet'e döner).
- Alt menü (`BottomNavBar`) Figma "Alt Menü"ye göre; ikonları `res/drawable/ic_nav_*.xml`, Figma'nın orijinal vektörleri (material-icons kütüphanesi kullanılmıyor).
- Android 12+ sistem açılış görüntüsü ve pencere zemini mor (`res/values*/themes.xml`). Uygulama ikonu Giriş ekranındaki logodan (`res/mipmap-*`, uyarlanabilir ikon: zemin #454EA1 + logo; Android 13+ için tek renkli katman; Play Store ikonu `app/src/main/ic_launcher-playstore.png`).

**Tema ve ortak bileşenler (Kişi 3)**
- `ui/theme/`: renkler, yazı stilleri ve köşeler Figma değişkenlerinden. Figma yazı stillerinin Material 3 karşılıkları `Type.kt`'deki tabloda (ör. `headlineMedium` = Başlık/Ekran, `titleSmall` = Etiket/Menü). M3'te karşılığı olmayan renkler `SevenStarsTheme.extendedColors` içinde (yıldız, vurgu, bilgi notu …).
- `ui/components/`: `PrimaryButton`, `SecondaryButton`, `LabeledTextField`, `SegmentedTabs`, `InfoBanner`, `CircleBackButton`, `TextLink`, `SevenStarsCard`, `CodeBadge`, `SelectablePill`, `SectionHeader`, `CourseCard` (Figma "Ders Kartı"), `ReviewCard` (Figma "Yorum Kartı"), `LoadingContent` / `EmptyContent` / `ErrorContent` ve puan bileşenleri (`Ratings.kt`: `StarRating`, `StarScore`, `RatingSummaryCard`, `CriteriaCard`, `CriterionBar`, `StarRatingInput`, `formatScore`, kriter adları için `labelRes()`).
- `CodeBadge`, `SectionHeader`, `SevenStarsCard`, `CourseCard` ve `ReviewCard` Figma Profil çerçeveleriyle karşılaştırıldı; `SelectablePill` henüz karşılaştırılmadı.

**Ekranlar**
- Bitti (Kişi 3, `ui/auth/`): açılış, Giriş / Kayıt, E-posta doğrulama, Şifremi unuttum. Firebase'e bağlı ve gerçek hesapla test edildi.
- Şifremi unuttum akışı: e-posta girilir → bağlantı gönderilince giriş ekranına dönülür ve bilgi mesajı çıkar → kullanıcı yeni şifresini maildeki bağlantıyla Firebase'in tarayıcı sayfasında belirler → uygulamaya dönüp yeni şifresiyle giriş yapar. Uygulama içinde yeni şifre ekranı yok.
- Profil (Kişi 3, `ui/profile/`): ad, mail ve istatistikler gerçek veriden; "Değerlendirme" / "Favori" kutucukları alttaki bölümü değiştirir; Hesap: Bildirimler ve Tema "yakında" mesajı verir, Çıkış yap çalışır. Yorum kartındaki ders kodu ve favori ders kartları `CatalogRepository` (Kişi 2, görev 14) gelince bağlanacak.
- Geri kalan ekranlar (Keşfet, Ara, Ders/Hoca detay, Favoriler, Değerlendir) şimdilik `ui/components/PlaceholderScreen` kullanıyor; sahibi gerçek ekranı yazınca bu kullanım kaldırılır.

**Backend (Kişi 1)**
- `domain/`: modeller (`AppResult`, `AppError`, `AuthUser`, `RatingSummary`, kriter enum'ları …) ve repository arayüzleri; `data/remote/`: Firebase Auth ve Firestore repository'leri; `di/`: Hilt modülleri; `firestore.rules` ve `tests/firestore-rules` altındaki kural testleri; imzalı sürüm ayarı (`docs/RELEASE.md`). Mimari ve anonimlik kararları `docs/ARCHITECTURE.md`'de.

**Veri (Kişi 2)**
- `scripts/`: yeditepeders.com analizi, veri çekme ve Firestore'a aktarma scriptleri. `data/local/` (Room) henüz boş.

**Gezinme sözleşmesi:** Ekranlar `NavController`'ı tanımaz; sadece `onCourseClick: (String) -> Unit`, `onBack: () -> Unit` gibi lambda'lar alır. Bağlantıları NavGraph kurar. Bir ekranın parametre listesini değiştirmek NavGraph'ı etkiler; bu durumda Kişi 3'e haber verilmesi gerektiğini belirt.

## Kod yazma kuralları

- **Compose:** Her ekran/bileşen `modifier: Modifier = Modifier` parametresi alır ve onu en dış öğeye uygular. Durum (state) yukarı taşınır (state hoisting); ekran içeriği ViewModel'den bağımsız bir `XxxContent(uiState, onEvent…)` composable'ında yazılır, böylece Preview ve UI testi kolaylaşır. Her anlamlı bileşene `@Preview` ekle.
- **ViewModel:** Durumu `StateFlow<XxxUiState>` olarak açar; tek seferlik olaylar için ayrı akış kullanılır. İş mantığı ekranda değil ViewModel/Repository'de.
- **Durumlar:** Veri gösteren her ekranda **yükleniyor, boş liste ve hata** durumları ele alınır (ders değerlendirmesinde "error handling" kriteri var). Tasarımı yoksa M3 varsayılanlarıyla sade bir hal yap ve kullanıcıya tasarımının olmadığını belirt.
- **Tema:** Renk ve yazı tiplerini sabit kodlama; `MaterialTheme.colorScheme` / `MaterialTheme.typography` / `SevenStarsTheme.extendedColors` kullan. Ölçüler (boşluk, yükseklik, köşe) Figma'daki değerlerle birebir yazılır. Satır yüksekliği fontun kendisinden küçük olan tek satırlık yazılarda (ör. büyük puan, logo yazısı) Figma'daki kutu için `Modifier.lineHeightBox(style)` kullan.
- **Metinler:** Kullanıcıya görünen metinler sahibinin `strings_*.xml` dosyasına. (`PlaceholderScreen` içindeki geçici metinler istisna.)
- **Kalite:** PR'da deneme için bırakılmış `Log`, sabit şifre veya yorum satırına alınmış eski kod kalmaz.

## Git iş akışı

- Dallar: `main` = her hafta sonu çalışan sürüm; `dev` = biten işlerin birleştiği dal; görev dalları `feature/<no>-<kısa-ad>` (ör. `feature/21-ders-detay`), hata dalları `fix/<no>-<kısa-ad>`. `main` ve `dev`'e doğrudan push yok.
- Döngü: güncel `dev`'den dal aç (`git switch dev`, `git pull`, `git switch -c feature/21-ders-detay`) → küçük commit'ler → gün sonu push → PR öncesi `git pull origin dev` ve çakışmaları çöz → derlendiğini kontrol et → `dev`'e PR (açıklamada `Closes #21`, test adımları, ekran değiştiyse ekran görüntüsü) → onay → "Squash and merge" → dalı sil.
- Commit mesajı: `tür(alan): #görev açıklama` – ör. `feat(course): #21 kriter çubukları eklendi`, `fix(auth): #12 büyük harfli mail kabul edilmiyordu`. Türler: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`.
- PR boyutu: en fazla 1–2 günlük iş (~400 satır). Büyük ekranlar önce sahte veriyle arayüz, sonra gerçek veriye bağlama olarak bölünür.
- Commit mesajı veya PR açıklaması önerirken bu formatı kullan.

### PR öncesi kontrol listesi
- Uygulama derleniyor ve emülatörde açılıyor.
- `dev`'in son hali dala alındı, çakışma yok.
- Sadece kendi klasöründeki dosyalar değişti; ortak dosyaya dokunulduysa sahibine haber verildi.
- Açıklamada `Closes #<görev>`, test adımları, gerekiyorsa ekran görüntüsü var.

## Komutlar (Windows'ta `gradlew.bat`, macOS/Linux'ta `./gradlew`)

```
gradlew.bat assembleDebug            # derle
gradlew.bat testDebugUnitTest        # birim testleri
gradlew.bat connectedDebugAndroidTest  # cihaz/emülatör testleri (UI testleri)
gradlew.bat lint                     # lint
```

## Firebase ve veri

- `google-services.json` `app/` klasörüne konur. `.gitignore`'da; repoya eklenmez, dosyayı Kişi 1 ekip üyelerine ayrıca verir. Dosya yoksa proje derlenmez.
- Geliştirme sırasında deneme yorumları **gerçek veritabanına değil Firebase Emulator Suite'e** yazılır. Gerçek ders/hoca verisini yalnızca Kişi 2'nin aktarma scripti yazar.
- Mail alan adı kısıtı yalnızca arayüzde değil Firestore kurallarında da uygulanmalı (`request.auth.token.email` `@std.yeditepe.edu.tr` ile biter ve `email_verified == true`).

## Yol haritası (12 hafta, takvime henüz oturtulmadı)

| Hafta | Kişi 1 | Kişi 2 | Kişi 3 | Hafta sonunda `main`'de |
|---|---|---|---|---|
| H1 | Repo, dal koruması, Firebase, mimari notu (1, 2, 4) | yeditepeders.com analizi, site sahibiyle teyit (6) | Proje iskeleti, görsel iletişimle toplantı (3, 5) | Boş ekranlar arasında gezilen iskelet |
| H2 | Firestore veri modeli (7) | Veri çekme scripti (8) | Figma teslimi, tasarım soruları (15, 48) | Veri modeli ve tasarım kararları yazılı |
| H3 | Güvenlik kuralları, kayıt, giriş, şifre sıfırlama (10, 12, 13) | Script bitti, Firestore'a aktarma (9) | Compose tema ve ortak bileşenler (16) | Öğrenci maili ile kayıt |
| H4 | Puan hesaplayan Cloud Function (11) | Repository ve Room önbellek (14) | Yıldız bileşenleri, alt gezinme, giriş/kayıt ekranları (17, 43, 18) | Gerçek ders verisi listeleniyor |
| H5 | Değerlendirme kaydetme servisi | Keşfet, Ara (19, 20) | Değerlendir, sahte veriyle (23) | Keşfet ve arama çalışıyor |
| H6 | Faydalı oy (30) | Ara filtreleri, ders ve hoca detay (20, 21, 22) | Değerlendir'i gerçek veriye bağlama (23) | Ders puanlanıyor, ortalama güncelleniyor |
| H7 | Raporlama ve moderasyon (25) | Favoriler, Tümü listeleri (42, 44) | Profil (24) | Kayıt → ara → puanla → profilde gör |
| H8 | Kötüye kullanım sınırları (27) | Küfür filtresi, anonimlik (26, 28) | KVKK ve topluluk kuralları (29) | Tüm özellikler tamam, kod dondurulur |
| H9 | Güvenlik kuralı testleri (33) | Birim testleri (31) | UI testleri, beta hazırlığı (32, 34) | Testler geçiyor |
| H10 | Hata düzeltme (35); zaman kalırsa bildirimler (46) | Hata düzeltme (35); zaman kalırsa dil desteği (47) | Beta dağıtımı (34); zaman kalırsa koyu tema (45) | Beta arkadaşlarda |
| H11 | Hata düzeltme, rapor (35, 39) | Performans, çevrimdışı kontrol (36) | İkon, açılış ekranı (37) | Kritik hata yok |
| H12 | İmzalı sürüm, rapor (38, 39) | Rapora katkı (39) | Final sunumu, demo videosu (40) | v1.0 teslim |

8. hafta sonunda yeni özellik eklenmez. Süre daralırsa ilk çıkarılacaklar: koyu tema, bildirimler, dil desteği.

## Açık sorular (karar verilmiş gibi davranma)

- Hoca sayfasında "Ulaşılabilirlik" kriteri var, Değerlendir formunda yok; puanın kaynağı görsel iletişim ekibiyle netleşecek.
- Aynı ders bazı ekranlarda CSE 344, bazılarında VCD 344; kayıt sekmesi başlığı "Tekrar hoş geldin"; bazı ders detay sayfaları farklı tasarlanmış.
- Değerlendir formunda seçilmemiş yıldızlar Figma'da #FFFFFE (beyaz kartta görünmüyor). Şimdilik Figma'daki gibi; tasarım ekibinin cevabı bekleniyor.
- Kayıt Ol çerçevesinde alanlara sabit yükseklik verilmiş (Giriş çerçevesinde yok); uygulama Giriş'teki gibi yapıldı. Tasarım ekibine iletildi.
- Tasarımı olmayan ekranlar: Tümü listeleri, yorum düzenleme/silme, Bildir penceresi, Bildirimler, KVKK ve topluluk kuralları sayfası, boş liste ve hata durumları. Açılış ekranı giriş ekranının marka alanından türetildi, tasarım ekibine gönderildi.
- Teslim tarihi ve haftaların takvimdeki karşılığı.

### Verilmiş kararlar (kayıt için)
- Logo: Figma'daki Giriş ekranında yer alan yeni logo (`res/drawable-nodpi/logo_7stars.png`); uygulama ikonu da bu logonun aynısı olacak.
- Giriş ekranlarında beyaz panelin köşelerinde Figma çerçevesinin #915FB5 zemini görünüyordu; tasarım hatası sayıldı, mor yapıldı.
- Şifre sıfırlama Firebase'in tarayıcıda açılan sayfasıyla yapılır; uygulama bağlantıyı gönderip giriş ekranına döner. Figma'daki "Yeni Şifre Belirle" 2. ekranı iptal (kullanıcı kararı, 27 Aralık 2026; önceki "uygulama içi sıfırlama" kararının yerine).
- Ortalamalar Cloud Functions yerine uygulama içinden güncelleniyor (Kişi 1, bkz. Teknik yapı).

## ACM 431 değerlendirme kriterleri (hatırlatma)

İşlevsel bütünlük · Kotlin/Compose/state/navigation kullanımı · mimari ve kod kalitesi · tasarıma sadakat · test ve hata yönetimi · işbirliği ve sunum. Final teslim: kaynak kod, çalışan uygulama, tasarıma uygun arayüz, kısa teknik dokümantasyon (amaç, özellikler, mimari, teknolojiler, veri kaynakları), sunum ve demo.
