package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightColorScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = CardSurface,
    secondary = Navy,
    onSecondary = CardSurface,
    secondaryContainer = NavyContainer,
    onSecondaryContainer = Navy,
    background = ScreenBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = ScreenBackground,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = CardSurface,
    surfaceContainer = ScreenBackground,
    surfaceContainerHigh = NavyContainer,
    surfaceContainerHighest = NavyContainer,
    outline = Outline,
    outlineVariant = Divider,
    error = ErrorRed,
)

// Koyu tema isteğe bağlı (görev 45); şimdilik yalnızca okunabilir bir karşılık.
private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = OnIndigoLight,
    secondary = IndigoLight,
    onSecondary = OnIndigoLight,
    secondaryContainer = SurfaceContainerHighDark,
    onSecondaryContainer = TextPrimaryDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = SurfaceDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = DividerDark,
    error = ErrorRedDark,
)

/**
 * 7Stars uygulama teması. Marka rengi sabit kalsın diye dinamik renk (Android 12+) kullanılmıyor.
 * Renkler: MaterialTheme.colorScheme ve SevenStarsTheme.extendedColors (yıldız, bilgi notu …).
 */
@Composable
fun SevenStarsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalExtendedColors provides if (darkTheme) DarkExtendedColors else LightExtendedColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content,
        )
    }
}

object SevenStarsTheme {
    val extendedColors: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}
