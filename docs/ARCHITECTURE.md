# 7Stars – Mimari ve veri modeli

Görev 2 (mimari notu) ve görev 7 (Firestore veri modeli). Sahibi: Kişi 1. Değişiklik önerileri Kişi 1'e.

## Katmanlar

```
ui/<ekran>/        Composable ekran + ViewModel (StateFlow<UiState>)      Kişi 2 / Kişi 3
      │  yalnızca domain arayüzlerini bilir
domain/            Saf Kotlin: modeller (model/) ve repository arayüzleri  Kişi 1
      │  (repository/). Android ve Firebase sınıfı içermez.
data/remote/       Repository uygulamaları: Firebase Auth + Firestore       Kişi 1
data/local/        Room önbellek (ders/hoca listeleri internetsiz)         Kişi 2
di/                Hilt modülleri: arayüz → uygulama bağlantısı            Kişi 1
```

Bir isteğin yolu, örnek "Bu dersi değerlendir → Gönder":

1. `ui/rate/RateScreen` formu doldurur, `RateViewModel.submit()` çağrılır.
2. ViewModel `ReviewRules.isComplete(draft)` ile kontrol eder, `ReviewRepository.submitReview(draft)` çağırır.
3. `data/remote/FirestoreReviewRepository` tek bir batch ile değerlendirmeyi ve kullanıcının özel kaydını yazar.
4. Firestore güvenlik kuralları mail alan adını, doğrulamayı, puan aralığını ve tek değerlendirme sınırını sunucuda tekrar kontrol eder.
5. Ortalamalar güncellenir (Cloud Function ya da istemci transaction'ı; Blaze kararı açık).
6. Ekranlar `observe…()` akışlarıyla yeni puanı kendiliğinden görür.

Kurallar:

- Ekranlar Firebase'i doğrudan çağırmaz; yalnızca `domain/repository` arayüzlerini enjekte eder (`hiltViewModel()`).
- Repository'ler hata fırlatmaz, `AppResult` döner. Hata metni arayüzde `AppError`'a göre `strings_*.xml`'den seçilir.
- Okuma işlemleri `Flow`, yazma işlemleri `suspend fun` olarak tanımlanır.
- Geliştirmede Firebase Emulator Suite kullanılır: `~/.gradle/gradle.properties` dosyasına `useFirebaseEmulator=true` (repoya girmez).

## Firestore koleksiyonları

| Yol | Belge kimliği | Alanlar | Kim yazar |
|---|---|---|---|
| `departments/{id}` | bölüm slug'ı | `name`, `faculty` | Kişi 2 scripti |
| `courses/{id}` | ders slug'ı, ör. `cse-344` | `code`, `nameTr`, `nameEn`, `credits`, `ects`, `departmentId`, `faculty`, `openThisTerm`, `isElective?`, `rating` (aşağıda), `structureTags` | script (katalog) + ortalama hesaplayıcı (`rating`, `structureTags`) |
| `instructors/{id}` | normalleştirilmiş ad, ör. `ahmet-cagri-yilmaz` | `name`, `title?`, `departmentIds`, `rating` | script + ortalama hesaplayıcı |
| `offerings/{courseId}__{instructorId}` | ders + hoca | `courseId`, `instructorId`, `terms` (dizi), `isCurrentTerm`, `rating` | script + ortalama hesaplayıcı |
| `reviews/{reviewId}` | rastgele | `courseId`, `instructorId`, `term`, `scores` (5 kriter), `tags`, `comment?`, `helpfulCount`, `status`, `createdAt`, `updatedAt?` | yazar (kurallarla), sayaçlar hesaplayıcı |
| `reviews/{reviewId}/helpfulVotes/{uid}` | oy veren | `createdAt` | oy veren |
| `users/{uid}` | Auth uid | `displayName`, `email`, `reviewCount`, `helpfulReceived`, `favoriteCount` | kullanıcı (sayaçlar hesaplayıcı) |
| `users/{uid}/myReviews/{courseId}__{instructorId}` | ders + hoca | `reviewId`, `createdAt` | kullanıcı, değerlendirmeyle aynı batch'te |
| `users/{uid}/favorites/{type}__{targetId}` | `COURSE__cse-344` | `type`, `targetId`, `addedAt` | kullanıcı |
| `reports/{reviewId}__{uid}` | yorum + bildiren | `reviewId`, `reason`, `note?`, `createdAt` | bildiren; okuma yalnızca yönetici |

`rating` alanı her yerde aynı biçimdedir:

```json
{ "overall": 5.6, "count": 86, "sums": { "SATISFACTION": 482, "DIFFICULTY": 361, "WORKLOAD": 413, "TEACHING": 507, "GRADING": 456 } }
```

Ortalama `sums[k] / count` ile hesaplanır. Toplam tutmak, değerlendirme silinince ya da düzenlenince ortalamayı yeniden hesaplamayı tek bir çıkarma/ekleme işlemine indirir.

Ders kodunda tasarımdaki "CSE 344 / VCD 344" çelişkisi veri tarafında yok: kimlik her zaman yeditepeders.com'daki slug'dır (`cse-344`).

## Anonimlik (güvenlik kararı)

Değerlendirme belgesinde (`reviews/{id}`) yazarın uid'si **tutulmaz**. Uid belgede olsaydı, giriş yapmış herhangi bir kullanıcı Firestore'u doğrudan sorgulayıp bir kişinin bütün yorumlarını eşleştirebilirdi. Bunun yerine:

- Yazarlık `users/{uid}/myReviews/{courseId}__{instructorId}` belgesinde tutulur. Bu alt koleksiyonu yalnızca sahibi okuyabilir.
- Değerlendirme ve bu özel kayıt tek batch'te yazılır. Kurallar `getAfter()` ile ikisinin birlikte oluşturulduğunu doğrular.
- Belge kimliği `{courseId}__{instructorId}` olduğu için aynı ders–hoca için ikinci değerlendirme oluşturulamaz (görev 27).
- Düzenleme ve silme kuralı, `myReviews` içinde o `reviewId`'ye işaret eden kayıt olup olmadığına bakar.
- Faydalı oylar (`helpfulVotes/{uid}`) yalnızca oy verenin kendisi tarafından okunabilir; sayım `helpfulCount` alanındadır.

## Açık kararlar

| Konu | Seçenekler | Etkisi |
|---|---|---|
| Ortalama hesaplama | Cloud Function (Blaze planı) ya da istemci transaction'ı | `rating`, `helpfulCount`, sayaçlar. İstemci yolunda kurallar sayaç alanlarının yalnızca ±1 ve tutarlı değişmesine izin vermeli. |
| Ulaşılabilirlik kriteri | Değerlendir formuna 6. kriter ya da hoca sayfasından kaldırma | `InstructorCriterion.ACCESSIBILITY` şimdilik boş kalır. |
| Seçmeli/zorunlu, unvan | Görsel iletişim / elle girilmiş liste | Sitede yok; alanlar nullable. |
