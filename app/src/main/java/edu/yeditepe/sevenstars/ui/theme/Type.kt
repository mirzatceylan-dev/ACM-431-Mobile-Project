package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import edu.yeditepe.sevenstars.R

// Figma'daki font: Plus Jakarta Sans (SIL Open Font License 1.1, ücretsiz).
private val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

// Figma satır yüksekliğini çarpan olarak verir ve fazlalığı yazının üstüne/altına eşit dağıtır.
// Not: satır yüksekliği fontun kendi yüksekliğinden küçükse (ör. Logo 1,1) Android fontun
// yüksekliğini kullanır; gerektiğinde ekranda Modifier.height ile Figma'daki yer verilir.
private fun style(size: Float, lineHeightMultiplier: Float, weight: FontWeight) =
    TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (size * lineHeightMultiplier).sp,
        letterSpacing = 0.sp,
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None,
        ),
    )

/**
 * Figma yazı stilleri → Material 3 karşılıkları:
 * displayLarge = Puan/Büyük (40) · displayMedium = Logo (34)
 * headlineLarge = Başlık/Büyük (26) · headlineMedium = Başlık/Ekran (22)
 * titleLarge = Başlık/Bölüm (16) · titleMedium = Başlık/Kart (15) · titleSmall = Etiket/Menü (11)
 * bodyLarge = Metin/Normal (15) · bodyMedium = Metin/Yorum (14) · bodySmall = Metin/Küçük (13)
 * labelLarge = Etiket/Buton (16) · labelMedium = Etiket/Çip (13) · labelSmall = Etiket/Rozet (12)
 * displaySmall ve headlineSmall Figma'da yok; yalnızca geçici ekranlar için.
 */
val Typography = Typography(
    displayLarge = style(40f, 1f, FontWeight.ExtraBold),
    displayMedium = style(34f, 1.1f, FontWeight.ExtraBold),
    displaySmall = style(34f, 1.1f, FontWeight.ExtraBold),
    headlineLarge = style(26f, 1.2f, FontWeight.ExtraBold),
    headlineMedium = style(22f, 1.25f, FontWeight.ExtraBold),
    headlineSmall = style(22f, 1.25f, FontWeight.ExtraBold),
    titleLarge = style(16f, 1.3f, FontWeight.ExtraBold),
    titleMedium = style(15f, 1.3f, FontWeight.Bold),
    titleSmall = style(11f, 1.2f, FontWeight.SemiBold),
    bodyLarge = style(15f, 1.5f, FontWeight.Normal),
    bodyMedium = style(14f, 1.55f, FontWeight.Normal),
    bodySmall = style(13f, 1.45f, FontWeight.Normal),
    labelLarge = style(16f, 1.2f, FontWeight.Bold),
    labelMedium = style(13f, 1.2f, FontWeight.SemiBold),
    labelSmall = style(12f, 1.2f, FontWeight.Bold),
)
