# 7Stars ⭐
 
**Yeditepe Üniversitesi öğrencilerinin dersleri ve hocaları 7 yıldız üzerinden anonim olarak puanladığı Android uygulaması.**
 
Ders seçim döneminde öğrenciler bir dersin ne kadar zor olduğunu, iş yükünü, hocanın anlatımını ve notlandırmasını genelde arkadaşlarına sorarak öğreniyor. 7Stars bu bilgiyi tek bir yerde, düzenli ve güvenilir şekilde topluyor: yalnızca doğrulanmış Yeditepe öğrencileri değerlendirme yazabiliyor, değerlendirmeler ise anonim yayınlanıyor.
 
> ACM 431 – Mobile Application Development dersi projesidir. Arayüz tasarımı VCD 471 (Görsel İletişim Tasarımı) ekibiyle ortak yürütülmektedir.
 
---
 
## Özellikler
 
| Alan | Açıklama |
|---|---|
| **Giriş / Kayıt** | Yalnızca `@std.yeditepe.edu.tr` maili ile kayıt, e-posta doğrulama, giriş, şifre sıfırlama |
| **Keşfet** | Popüler dersler, en yüksek puanlı hocalar, bölüm çipleri |
| **Ara** | Ders kodu, ders adı veya hoca adıyla arama; bölüm, fakülte, hoca, "bu dönem açık" ve puan filtreleri |
| **Ders detay** | 7 üzerinden genel puan, 5 kriter (Memnuniyet, Zorluk, İş yükü, Anlatım, Notlandırma), ders yapısı etiketleri, dersi veren hocalar, yorumlar |
| **Hoca detay** | Genel puan, 5 kriter (Anlatım, Notlandırma, Ulaşılabilirlik, Zorluk, İş yükü), verdiği dersler, son yorumlar |
| **Değerlendir** | Dönem ve hoca seçimi, 5 kriter için 1–7 yıldız, etiketler, en fazla 1000 karakter yorum; anonim yayın |
| **Yorumlar** | "Faydalı" oyu (kişi başı tek oy) ve uygunsuz yorumu bildirme |
| **Favoriler** | Ders ve hocaları favorilere ekleme |
| **Profil** | İstatistikler, kendi değerlendirmelerini düzenleme ve silme, topluluk kuralları |
 
**Puanlama:** Her kriter 1–7 arasıdır. Zorluk ve İş yükünde düşük puan, dersin daha rahat geçtiği anlamına gelir. Ortalamalar ders, hoca ve "ders + hoca" ikilisi için ayrı ayrı hesaplanır.
 
---
 
## Teknolojiler
 
| Katman | Kullanılan |
|---|---|
| Dil ve arayüz | Kotlin · Jetpack Compose · Material Design 3 |
| Gezinme | Navigation Compose |
| Mimari | MVVM + Repository · Hilt (bağımlılık enjeksiyonu) |
| Asenkron işlemler | Kotlin Coroutines · Flow / StateFlow |
| Kimlik doğrulama | Firebase Authentication |
| Veritabanı | Cloud Firestore |
| Sunucu tarafı | Firebase Cloud Functions (puan ortalamaları, faydalı oy sayıları) |
| Yerel önbellek | Room (internetsiz görüntüleme) |
| Veri aktarımı | Python (yeditepeders.com verisi, site sahibinin izniyle, yılda bir kez) |
| Test | JUnit · Compose UI testleri · Firebase Emulator Suite |
 
---
 
## Mimari
 
```
Ekran (Compose)  →  ViewModel (StateFlow<UiState>)  →  Repository  →  Firestore / Room
```
 
- Ekranlar yalnızca arayüzü çizer; durum ve iş mantığı ViewModel'dedir.
- Repository, verinin Firestore'dan mı yoksa Room önbelleğinden mi geleceğine karar verir.
- Ekranlar `NavController`'ı doğrudan kullanmaz; gezinme lambda'larla yapılır ve bağlantılar tek bir yerde (`SevenStarsNavGraph`) kurulur.
 
### Klasör yapısı
 
```
app/src/main/java/edu/yeditepe/sevenstars/
├── MainActivity.kt
├── domain/          Modeller (Course, Instructor, Review) ve repository arayüzleri
├── data/
│   ├── remote/      Firebase Auth ve Firestore erişimi
│   └── local/       Room önbellek
├── di/              Hilt modülleri
└── ui/
    ├── theme/       Renkler, yazı tipleri, tema
    ├── components/  Ortak bileşenler (yıldız, kart, kriter çubuğu)
    ├── navigation/  Rotalar, NavGraph, alt menü
    ├── auth/        Giriş, kayıt, doğrulama, şifre sıfırlama
    ├── discover/    Keşfet
    ├── search/      Ara ve filtreler
    ├── course/      Ders detay
    ├── instructor/  Hoca detay
    ├── rate/        Değerlendir
    ├── favorites/   Favorilerim
    └── profile/     Profil
functions/           Cloud Functions
scripts/             Veri çekme ve aktarma scriptleri (Python)
```
 
### Firestore koleksiyonları
 
| Koleksiyon | İçerik |
|---|---|
| `users` | Kullanıcı bilgileri ve istatistikler |
| `courses` | Ders bilgileri, kriter ortalamaları, değerlendirme sayısı |
| `instructors` | Hoca bilgileri, kriter ortalamaları |
| `offerings` | Ders – hoca – dönem eşleşmeleri ve bu ikilinin puanları |
| `reviews` | Değerlendirmeler (puanlar, etiketler, yorum, faydalı oy sayısı) |
| `helpfulVotes` · `favorites` · `reports` | Faydalı oylar, favoriler, bildirilen yorumlar |
 
---
 
## Kurulum
 
### Gereksinimler
- Android Studio (güncel kararlı sürüm)
- Android 7.0 (API 24) veya üzeri bir emülatör ya da cihaz
- Firebase Emulator Suite için: Node.js ve Firebase CLI *(Firebase kurulumu tamamlandığında)*
- Veri scriptleri için: Python 3
 
### Adımlar
1. Android Studio'da **Clone Repository** seçin ve bu reponun adresini yapıştırın. Varsayılan dal `dev`'dir.
2. `google-services.json` dosyasını ekipten alıp `app/` klasörüne koyun. *(Firebase kurulumu tamamlandığında gerekli olacak.)*
3. Gradle Sync bitince bir emülatör seçip **▶ Run** ile çalıştırın.
 
### Komutlar
 
Windows'ta `gradlew.bat`, macOS/Linux'ta `./gradlew` kullanın.
 
```bash
./gradlew assembleDebug               # Derle
./gradlew testDebugUnitTest           # Birim testleri
./gradlew connectedDebugAndroidTest   # Cihaz / emülatör testleri
./gradlew lint                        # Kod analizi
```
 
---
 
## Ekip ve Çalışma Düzeni
 
| Rol | Sorumluluk | GitHub |
|---|---|---|
| **Kişi 1** · Takım lideri, Backend, Güvenlik | Firebase, veri modeli, güvenlik kuralları, Cloud Functions, kimlik doğrulama altyapısı | [@omeryigit1](https://github.com/omeryigit1) |
| **Kişi 2** · Veri, İçerik ekranları | Veri çekme scriptleri, Room önbellek, Keşfet, Ara, Ders/Hoca detay, Favoriler | [@berkaybasyilmaz](https://github.com/berkaybasyilmaz) |
| **Kişi 3** · Arayüz, Görsel iletişim köprüsü | Tema, ortak bileşenler, gezinme, Giriş/Kayıt, Değerlendir, Profil, VCD ekibiyle iletişim | [@mirzatceylan-dev](https://github.com/mirzatceylan-dev) |
 
Klasör sahipleri `.github/CODEOWNERS` dosyasında tanımlıdır.
 
### Dallar
- `main`: Her hafta sonu çalışan sürüm
- `dev`: Biten işlerin birleştiği dal (varsayılan dal)
- `feature/<görev-no>-<kısa-ad>`: Her görev için ayrı dal (ör. `feature/21-ders-detay`)
- `fix/<görev-no>-<kısa-ad>`: Hata düzeltmeleri
 
`main` ve `dev` dallarına doğrudan push yapılmaz; tüm değişiklikler Pull Request ve en az bir onayla birleştirilir.
 
### Commit mesajı formatı
 
```
tür(alan): #görev açıklama
```
 
Örnekler: `feat(course): #21 kriter çubukları eklendi` · `fix(auth): #12 büyük harfli mail kabul edilmiyordu`
Türler: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`
 
### Pull Request kontrol listesi
- [ ] Uygulama derleniyor ve emülatörde açılıyor
- [ ] `dev` dalının son hali alındı, çakışma yok
- [ ] Yalnızca kendi klasörlerimdeki dosyalar değişti (ortak dosyaya dokunulduysa sahibine haber verildi)
- [ ] Açıklamada `Closes #<görev>`, test adımları ve gerekiyorsa ekran görüntüsü var
 
---
 
## Proje Durumu
 
🚧 **Geliştirme aşamasında.** Proje iskeleti kuruldu: ekranlar arasında alt menüyle gezinilebiliyor, ekranların içerikleri geliştiriliyor.
 
| Aşama | Hedef |
|---|---|
| Hafta 1–4 | İskelet, veri modeli, kayıt/giriş, gerçek ders verisinin listelenmesi |
| Hafta 5–8 | Keşfet, arama, ders/hoca detay, değerlendirme, profil; 8. haftada özellikler kilitlenir |
| Hafta 9–12 | Testler, beta, hata düzeltme, v1.0 teslimi |
 
---
 
## Gizlilik ve Topluluk
 
- Değerlendirmeler anonimdir; yorumlarda ad veya e-posta gösterilmez.
- Yalnızca doğrulanmış `@std.yeditepe.edu.tr` hesapları değerlendirme yazabilir.
- Uygunsuz yorumlar kullanıcılar tarafından bildirilebilir ve incelenir.
- İlke: **Dersi değerlendir, kişiyi değil.**
 
