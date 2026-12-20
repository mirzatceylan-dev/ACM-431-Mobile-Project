# yeditepeders.com analizi (görev 6, Kişi 2)

Analiz tarihi: 8 Aralık 2026. Analiz için siteye toplam 79 istek atıldı: 7 yapı analizi + seçilen 4 bölümün 72 sayfası (istekler arası ≥3 sn, tanımlayıcı User-Agent).

## İzin
- `robots.txt`: tüm sayfalara izin veriyor (`Allow: /`), `Crawl-delay: 1`. Sitemap: `/sitemap.xml`.
- Site sahibi: `ifrankerem` (sitedeki GitHub bağlantısı). Proje açık kaynak, sahibi 7Stars'ın veriyi kullanacağından haberdar.
- **İzin mesajı kaydı (Excel görev 6 ölçütü):** _TODO – Berkay: yazışmanın tarihi ve kısa özeti buraya yazılacak (ekran görüntüsü repoya konmaz, kişisel veri içerebilir)._

## Site yapısı
Statik Next.js sitesi; veri sayfaların HTML'inde, ayrı bir API yok.

| Sayfa | Adet | İçerik |
|---|---|---|
| `/sitemap.xml` | 1 | 3241 adres: 3137 ders + 94 bölüm + birkaç bilgi sayfası |
| `/dersler/` | 1 | Ders dizini (kod önekine göre gruplu), ders linkleri |
| `/bolumler/` | 1 | 2026 Güz'de ders açan 94 bölüm, fakülteye göre gruplu |
| `/bolumler/<bolum-slug>/` | 94 | Bölümün bu dönem açtığı dersler (kod, ad, kredi, AKTS, şube sayısı) |
| `/dersler/<kod-slug>/` (ör. `acm-105`) | 3137 | Ders detayı, aşağıdaki alanlar |

## Ders sayfasından çıkan alanlar
| Alan | Örnek | Not |
|---|---|---|
| Ders kodu | `ACM 105` | Sayfanın JSON-LD (`courseCode`) bölümünde de var |
| Türkçe ad / İngilizce ad | Enformatik Yönetimi / Informatics Management | |
| Kredi, AKTS | 3, 4 | |
| Bölüm | Bilişim Sistemleri ve Teknolojileri Lisans Programı | |
| Fakülte | Bilgisayar ve Bilişim Bilimleri Fakültesi | |
| Bu dönem açık mı, şube sayısı | "Bu dönem: 2 şube" | Açık değilse bu blok olmayabilir (doğrulanacak) |
| Bu dönemin şubeleri | şube no, tür (LEC), gün, saat, derslik, öğretim üyesi | |
| Açıldığı dönemler | dönem (2025 Güz), şube sayısı, öğretim üyeleri | **Ders–hoca–dönem eşleşmesi buradan çıkar** (`offerings`) |

## Sitede olmayanlar (script üretemez)
- Hoca **unvanı** ve **bölümü**: yalnızca ad soyad var (ör. `Melis ULUSOY AYAN`). Bölüm, hocanın verdiği derslerin bölümünden türetilebilir. Unvan boş kalır.
- Hoca için ayrı sayfa ya da **kimlik** yok: ID'yi biz üreteceğiz (normalleştirilmiş ad). Aynı adı taşıyan iki kişi ya da yazım farkı riski var.
- **Seçmeli/zorunlu** bilgisi ve **ders yapısı etiketleri** (Proje, Vize, Final…): siteden gelmez. Etiketler öğrenci değerlendirmelerinden toplanacak.

## Firestore ile eşleşme (öneri; veri modelinin sahibi Kişi 1)
| Koleksiyon | Siteden dolacak alanlar |
|---|---|
| `courses` | kod, Türkçe/İngilizce ad, kredi, AKTS, bölüm, fakülte, bu dönem açık mı |
| `instructors` | ad, bölüm (türetilmiş) |
| `offerings` | ders, hoca, dönem, şube sayısı |

## Seçilen kapsam (ekip kararı: sunum için 50–100 ders yeterli)
Tüm site yerine 4 bölüm çekilir (8 Aralık 2026 itibarıyla 2026 Güz'de açık dersler):

| Bölüm (slug) | Fakülte | Ders |
|---|---|---|
| `bilisim-sistemleri-ve-teknolojileri-lisans-programi` | Bilgisayar ve Bilişim Bilimleri | 24 |
| `yazilim-gelistirme-lisans-programi` | Bilgisayar ve Bilişim Bilimleri | 5 |
| `bilgisayar-muhendisligi-lisans-programi` | Mühendislik ve Doğa Bilimleri | 20 |
| `gorsel-iletisim-tasarimi-lisans-programi` | İletişim | 19 |

Toplam **68 ders**. Bu derslerde bu dönem **55 hoca**, geçmiş dönemler dahil **100 hoca** görünüyor. Bölüm listesi scriptte ayarlanabilir olacak, başka bölüm eklemek tek satır.

## Çekme planı (görev 8 için)
- Sıra: önce 4 bölüm sayfası (ders linkleri oradan alınır), sonra her ders sayfası. Toplam yaklaşık 72 istek.
- İstekler arası bekleme en az 2 sn (robots.txt `Crawl-delay: 1` isteğinin üstünde); tek sefer, yılda bir.
- Her sayfa yerel önbelleğe yazılır; yeniden çalıştırınca önbellekteki sayfa siteden tekrar istenmez, hata olursa kaldığı yerden devam eder.
- Şube tablosunda satırlar birleştirilmiş (rowspan): aynı şubenin ikinci satırında (ör. LAB) "Öğretim üyesi" sütunu yoktur. Hoca yalnızca tam satırlardan okunur.
- Çıktı: ham değil, yapılandırılmış JSON (dersler, hocalar, ders–hoca–dönem eşleşmesi).

## Veri notları
- İsimler sitede göründüğü gibi alınır (ör. `Dıonysıs GOULARAS`); yalnızca fazla boşluklar temizlenir. Seçilen derslerde farklı yazılmış aynı kişi saptanmadı.
- `VCD 311` bu dönem açık görünüyor ama hoca atanmamış; boş hoca listesi hata sayılmaz.
- Sitede `cse-344` sayfası var, `vcd-344` yok. Tasarımdaki "CSE 344 / VCD 344" çelişkisi sitedeki veriden değil tasarımdan geliyor olabilir.

## Açık noktalar
- Ders kimliği: site `acm-105` gibi küçük harfli slug kullanıyor. ID şemasına Kişi 1 ile karar verilecek (görev 7).
- Tasarımda ders kartlarında "Seçmeli", hoca için unvan (Dr., Doç. Dr.) görünüyor; siteden ikisi de gelmiyor. Görsel iletişim ekibiyle netleşecek.
- Site sahibinin GitHub deposunda ham veri (JSON) varsa sayfaları taramak gerekmeyebilir. Berkay sahibine sorabilir.
