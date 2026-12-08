# scripts/ – Veri aktarma (Kişi 2)

yeditepeders.com'daki ders ve hoca verisini çekip Firestore'a aktaran Python scriptleri burada yer alacak (görev 8 ve 9).

Kurallar:
- Veri **yılda bir kez**, site sahibinin izniyle ve **yavaş isteklerle** (istekler arasında bekleme) çekilir. Sık veya sürekli istek atan kod yazılmaz.
- Firestore'a yazmak için kullanılan `serviceAccountKey.json` ve `.env` **asla** repoya eklenmez.
- Gerçek ders/hoca verisini yalnızca bu scriptler yazar; denemeler Firebase Emulator Suite'e yapılır.
