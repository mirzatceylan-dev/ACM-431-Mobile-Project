package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Tasarımdaki font Figma'dan teyit edilince (Plus Jakarta Sans'a benziyor) res/font'a eklenip
// yalnızca bu değer değiştirilecek.
private val AppFontFamily = FontFamily.Default

private fun style(size: Int, lineHeight: Int, weight: FontWeight, letterSpacing: Double = 0.0) =
    TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
    )

/**
 * Kullanım rehberi:
 * displaySmall = büyük puan (5,6), logo · headlineMedium = ekran başlığı ("Hoşgeldin!")
 * titleLarge = bölüm başlığı ("Popüler dersler") · titleMedium = kart başlığı
 * labelLarge = buton · labelMedium = input etiketi · bodyLarge/bodyMedium = metin, yardım yazısı
 */
val Typography = Typography(
    displaySmall = style(size = 40, lineHeight = 48, weight = FontWeight.Bold),
    headlineLarge = style(size = 28, lineHeight = 36, weight = FontWeight.Bold),
    headlineMedium = style(size = 26, lineHeight = 34, weight = FontWeight.Bold),
    headlineSmall = style(size = 22, lineHeight = 30, weight = FontWeight.Bold),
    titleLarge = style(size = 19, lineHeight = 26, weight = FontWeight.Bold),
    titleMedium = style(size = 17, lineHeight = 24, weight = FontWeight.SemiBold),
    titleSmall = style(size = 15, lineHeight = 22, weight = FontWeight.SemiBold),
    bodyLarge = style(size = 16, lineHeight = 24, weight = FontWeight.Normal),
    bodyMedium = style(size = 14, lineHeight = 20, weight = FontWeight.Normal),
    bodySmall = style(size = 12, lineHeight = 16, weight = FontWeight.Normal),
    labelLarge = style(size = 16, lineHeight = 22, weight = FontWeight.SemiBold),
    labelMedium = style(size = 14, lineHeight = 20, weight = FontWeight.Medium),
    labelSmall = style(size = 12, lineHeight = 16, weight = FontWeight.Medium, letterSpacing = 0.2),
)
