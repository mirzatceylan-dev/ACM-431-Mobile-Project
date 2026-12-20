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
- Çıktıdaki kimlikler (`courses[].id`, `instructors[].id`) geçicidir: ders kimliği sitenin slug'ı (`acm-105`), hoca kimliği addan üretilir (`berc-deruni`). Kişi 1'in veri modeli (görev 7) kesinleşince Firestore aktarma scripti (görev 9) bunlara göre uyarlanır.
