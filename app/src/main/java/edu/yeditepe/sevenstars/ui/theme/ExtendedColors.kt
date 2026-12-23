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
    val star: Color,
    val starEmpty: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val textMuted: Color,
    val logoStar: Color,
)

internal val LightExtendedColors = ExtendedColors(
    star = StarFilled,
    starEmpty = StarEmpty,
    warningContainer = WarningContainer,
    onWarningContainer = OnWarningContainer,
    textMuted = TextMuted,
    logoStar = LogoStar,
)

internal val DarkExtendedColors = ExtendedColors(
    star = StarFilled,
    starEmpty = StarEmptyDark,
    warningContainer = WarningContainerDark,
    onWarningContainer = OnWarningContainerDark,
    textMuted = TextMutedDark,
    logoStar = LogoStar,
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
