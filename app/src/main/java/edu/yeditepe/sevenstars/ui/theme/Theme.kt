package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = OnPurpleContainer,
    background = Background,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    error = ErrorRed,
)

// Koyu tema isteğe bağlı (görev 45); şimdilik yalnızca okunabilir bir karşılık.
private val DarkColorScheme = darkColorScheme(
    primary = PurpleLight,
    onPrimary = OnPurpleContainer,
    primaryContainer = PurpleDarkContainer,
    onPrimaryContainer = PurpleContainer,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    error = ErrorRedDark,
)

/**
 * 7Stars uygulama teması. Marka rengi sabit kalsın diye dinamik renk (Android 12+) kullanılmıyor.
 */
@Composable
fun SevenStarsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
