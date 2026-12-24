package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Material 3 renk şemasında karşılığı olmayan 7Stars renkleri.
 * Kullanım: `SevenStarsTheme.extendedColors.star`
 */
@Immutable
data class ExtendedColors(
    /** Dolu yıldız (renk/vurgu) ve boş yıldız (kenar/ayırıcı). */
    val star: Color,
    val starEmpty: Color,
    /** Değerlendir formunda seçilmemiş yıldız. */
    val starInputEmpty: Color,
    /** Kriter çubuğu dolgusu ve büyük puan yazısı (Grays/Black). */
    val strong: Color,
    /** Sarı vurgu (renk/vurgu). */
    val accent: Color,
    /** Bilgi notu zemini ve yazısı (renk/vurgu-zemin, renk/vurgu-yazı). */
    val accentContainer: Color,
    val onAccentContainer: Color,
    /** Mor başlık alanı üzerindeki ikincil yazı (yazı/başlık-ikincil). */
    val onPrimarySecondary: Color,
)

internal val LightExtendedColors = ExtendedColors(
    star = Accent,
    starEmpty = Divider,
    starInputEmpty = StarInputEmpty,
    strong = BarFill,
    accent = Accent,
    accentContainer = AccentContainer,
    onAccentContainer = OnAccentContainer,
    onPrimarySecondary = TextOnHeaderSecondary,
)

internal val DarkExtendedColors = ExtendedColors(
    star = Accent,
    starEmpty = StarEmptyDark,
    starInputEmpty = StarEmptyDark,
    strong = TextPrimaryDark,
    accent = Accent,
    accentContainer = AccentContainerDark,
    onAccentContainer = OnAccentContainerDark,
    onPrimarySecondary = TextSecondaryDark,
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
