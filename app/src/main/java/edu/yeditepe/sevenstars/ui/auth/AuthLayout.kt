package edu.yeditepe.sevenstars.ui.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

private val HeaderHeight = 230.dp
private val CardCornerRadius = 28.dp

/**
 * Giriş/kayıt ve şifre sıfırlama ekranlarının ortak düzeni (7stars-tasarim/01-giris):
 * üstte mor alan + logo + "7Stars", altında üst köşeleri yuvarlak beyaz kart.
 * Klavye açıldığında içerik kaydırılabilir.
 */
@Composable
internal fun AuthCardLayout(
    modifier: Modifier = Modifier,
    cardContent: @Composable ColumnScope.() -> Unit,
) {
    LightStatusBarIcons()
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
    ) {
        val minCardHeight = (maxHeight - HeaderHeight).coerceAtLeast(0.dp)
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            AuthHeader(modifier = Modifier.fillMaxWidth())
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minCardHeight),
                shape = RoundedCornerShape(topStart = CardCornerRadius, topEnd = CardCornerRadius),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    content = cardContent,
                )
            }
        }
    }
}

/** Logo kutusu (beyaz çerçeveli kare, sarı yıldız) ve uygulama adı. */
@Composable
private fun AuthHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(HeaderHeight)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .border(1.5.dp, MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = SevenStarsTheme.extendedColors.logoStar,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

/** Mor başlık alanında durum çubuğu ikonları okunsun diye ekrandayken ikonları beyaz yapar. */
@Composable
private fun LightStatusBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (previous != null) controller.isAppearanceLightStatusBars = previous
        }
    }
}

@Preview(showBackground = true, heightDp = 400)
@Composable
private fun AuthCardLayoutPreview() {
    SevenStarsTheme {
        AuthCardLayout {
            Text("Hoşgeldin!", style = MaterialTheme.typography.headlineMedium)
        }
    }
}
