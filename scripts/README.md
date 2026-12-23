# scripts/ – Veri aktarma (Kişi 2)

yeditepeders.com'daki ders ve hoca verisini çekip Firestore'a aktaran Python scriptleri burada yer alacak (görev 8 ve 9).

Kurallar:
- Veri **yılda bir kez**, site sahibinin izniyle ve **yavaş isteklerle** (istekler arasında bekleme) çekilir. Sık veya sürekli istek atan kod yazılmaz.
- Firestore'a yazmak için kullanılan `serviceAccountKey.json` ve `.env` **asla** repoya eklenmez.
- Gerçek ders/hoca verisini yalnızca bu scriptler yazar; denemeler Firebase Emulator Suite'e yapılır.

## Dosyalar
| Dosya | Ne yapar |
|---|---|
| `SITE_ANALIZI.md` | Site analizi, çekilen alanlar, seçilen bölümler (görev 6) |
| `yeditepe_cek.py` | Seçilen bölümlerin ders ve hoca verisini çeker, JSON üretir (görev 8) |
| `output/yeditepe_veri.json` | Çıktı: bölümler, dersler, hocalar, ders–hoca–dönem eşleşmeleri |
| `firestore_aktar.py` | JSON'u Firestore'a aktarır: Emulator'e ya da gerçek veritabanına (görev 9) |
| `test_firestore_aktar.py` | Aktarma scriptinin dönüştürme mantığı testleri |
| `requirements.txt` | Python bağımlılıkları |
| `cache/` | Ham sayfa önbelleği (repoya girmez) |

## Kurulum ve çalıştırma
Python 3.10 veya üstü gerekir. Sanal ortam repo dışında ya da `scripts/.venv` içinde tutulur.

```
python3 -m venv scripts/.venv
scripts/.venv/bin/pip install -r scripts/requirements.txt
scripts/.venv/bin/python scripts/yeditepe_cek.py --limit 3   # deneme: 3 ders
scripts/.venv/bin/python scripts/yeditepe_cek.py             # seçilen tüm bölümler
```

- Bölüm listesi `yeditepe_cek.py` içindeki `DEPARTMENT_SLUGS` listesindedir (şu an 4 bölüm, ~68 ders).
- İstekler arası varsayılan bekleme 2,5 sn'dir. Sayfalar `cache/` içine kaydedilir; script yeniden çalışınca önbellekteki sayfaları siteden tekrar istemez. Yeni yılın verisi için `cache/` klasörü silinir.
- Site 403/429 dönerse script ısrar etmeden durur.
- Kimlikler `docs/ARCHITECTURE.md` ile uyumludur: ders kimliği sitenin slug'ı (`acm-105`), hoca kimliği addan üretilir (`berc-deruni`).

## Firestore'a aktarma (görev 9)
`firestore_aktar.py`, `output/yeditepe_veri.json` dosyasını `docs/ARCHITECTURE.md` şemasına göre yazar:
`departments` (4), `courses` (68), `instructors` (100), `offerings` (221; her ders–hoca ikilisi için tek belge, dönemler `terms` dizisinde).

```
scripts/.venv/bin/python scripts/firestore_aktar.py             # deneme: hiçbir yere bağlanmaz
scripts/.venv/bin/python scripts/firestore_aktar.py --emulator  # Firebase Emulator'e yazar
scripts/.venv/bin/python scripts/firestore_aktar.py --production --key /yol/serviceAccountKey.json
python -m unittest discover -s scripts -p "test_*.py"           # testler (scripts/ klasöründen import eder)
```

Emulator'ü başlatmak için (ayrı bir terminalde, repo kökünden; Java ve Node gerekir):
```
npx firebase-tools emulators:start --only firestore --project demo-7stars
```
Emulator arayüzü: http://127.0.0.1:4000/firestore. Emulator kapanınca içindeki veri silinir.

- Belge kimlikleri sabittir; script tekrar çalışınca kopya oluşmaz. Yazma `merge=True` iledir: uygulamanın yazdığı `rating`, `tagCounts`, `lastReviewId` alanlarına dokunulmaz, script bu alanları yazmaz.
- Script hiçbir belge silmez. Aktarım sonunda Firestore'dan geri okuyup beklenenle karşılaştırır.
- Gerçek veritabanına yazmak için `--production` ve `--key` gerekir; script proje kimliğini yazdırıp onay ister. `serviceAccountKey.json` repoya girmez: repo dışında tutulur, yolu `--key` ile verilir. Emulator ortam değişkeni tanımlıyken `--production` reddedilir.
- Yazılacak alanlar: ders için `code`, `nameTr`, `nameEn`, `credits`, `ects`, `departmentId`, `faculty`, `openThisTerm`; hoca için `name`, `departmentIds` (verdiği derslerin bölümlerinden türetilir); `isElective` ve `title` siteden gelmediği için yazılmaz.
