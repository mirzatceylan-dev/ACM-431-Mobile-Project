package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.ui.graphics.Color

// Açık tema renkleri Figma değişkenlerinden alındı (parantez içinde Figma'daki adı).

// Marka
val Indigo = Color(0xFF6155F5)         // Accents/Indigo: butonlar, mor başlık alanları
val Navy = Color(0xFF13294B)           // renk/ana: lacivert yazı ve ikonlar
val NavyContainer = Color(0xFFE6ECF5)  // renk/ana-zemin: ikon dairesi

// Yüzeyler ve yazılar
val ScreenBackground = Color(0xFFF4F6FA) // zemin/ekran (sekme zemini de)
val CardSurface = Color(0xFFFFFFFF)      // zemin/kart
val TextPrimary = Color(0xFF111827)      // yazı/ana
val TextSecondary = Color(0xFF5B6475)    // yazı/ikincil
val TextOnHeaderSecondary = Color(0xFFD5DDEA) // yazı/başlık-ikincil: mor alan üzerindeki ikincil yazı
val Outline = Color(0xFFCBD2DE)          // kenar/normal
val Divider = Color(0xFFD9DEE7)          // kenar/ayırıcı

// Vurgu (sarı) ve durum
val Accent = Color(0xFFF2A900)           // renk/vurgu
val AccentContainer = Color(0xFFFFF4D6)  // renk/vurgu-zemin: bilgi notu zemini
val OnAccentContainer = Color(0xFF8A5A00) // renk/vurgu-yazı: bilgi notu yazısı
val ErrorRed = Color(0xFFB42318)         // durum/hata

// Puan gösterimi (Figma "Puan", "Puan Girişi", "Kriter Çubuğu")
val StarInputEmpty = Color(0xFFFFFFFE)   // Puan Girişi'nde seçilmemiş yıldız
val BarFill = Color(0xFF000000)          // Grays/Black: kriter çubuğu dolgusu, büyük puan

// Koyu tema (görev 45, isteğe bağlı): Figma'da yok, şimdilik yalnızca okunabilir karşılıklar
val IndigoLight = Color(0xFFC4BFFF)
val OnIndigoLight = Color(0xFF1F1870)
val BackgroundDark = Color(0xFF121318)
val SurfaceDark = Color(0xFF1C1D24)
val SurfaceContainerDark = Color(0xFF24252D)
val SurfaceContainerHighDark = Color(0xFF2E3039)
val TextPrimaryDark = Color(0xFFE5E6EE)
val TextSecondaryDark = Color(0xFFB4B8C5)
val OutlineDark = Color(0xFF474A56)
val DividerDark = Color(0xFF363844)
val StarEmptyDark = Color(0xFF474A56)
val AccentContainerDark = Color(0xFF4A3B12)
val OnAccentContainerDark = Color(0xFFF3DC9B)
val ErrorRedDark = Color(0xFFFFB4AB)
