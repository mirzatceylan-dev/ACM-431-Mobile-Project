package edu.yeditepe.sevenstars.ui.auth

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme
import edu.yeditepe.sevenstars.ui.theme.lineHeightBox

// Figma "Marka alanı": üst 72, alt 36 dp boşluk, logo ile yazı arası 12 dp.
private val HeaderTopPadding = 72.dp
private val HeaderBottomPadding = 36.dp
private val LogoSize = 72.dp

/**
 * Giriş/kayıt ve şifre sıfırlama ekranlarının ortak düzeni (Figma 01 · Giriş):
 * üstte mor alan + logo + "7Stars", altında üst köşeleri 28 dp yuvarlak beyaz panel.
 * Panelde öğeler arası 16 dp, kenarlarda 24 dp boşluk. Klavye açıldığında içerik kaydırılabilir.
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
        val headerHeight = headerHeight()
        val minPanelHeight = (maxHeight - headerHeight).coerceAtLeast(0.dp)
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            AuthHeader(modifier = Modifier.fillMaxWidth())
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minPanelHeight),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = cardContent,
                )
            }
        }
    }
}

/** Mor alanın toplam yüksekliği: boşluklar + logo + yazı satırı (Figma'da 229 dp). */
@Composable
private fun headerHeight() = with(LocalDensity.current) {
    HeaderTopPadding + LogoSize + 12.dp +
        MaterialTheme.typography.displayMedium.lineHeight.toDp() + HeaderBottomPadding
}

/** Logo ve uygulama adı; mor üst alan için Figma boşluklarıyla. */
@Composable
private fun AuthHeader(modifier: Modifier = Modifier) {
    BrandMark(modifier = modifier.padding(top = HeaderTopPadding, bottom = HeaderBottomPadding))
}

/**
 * 7Stars logosu (72 dp, 20 dp köşe) ve altında 12 dp boşlukla "7Stars" yazısı (Figma "Marka alanı").
 * Giriş ekranlarının üst alanında ve açılış ekranında kullanılır.
 */
@Composable
internal fun BrandMark(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.logo_7stars),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(LogoSize)
                .clip(MaterialTheme.shapes.large),
        )
        // Figma'da yazı kutusu 37,4 dp (34 × 1,1); bkz. lineHeightBox.
        val logoTextStyle = MaterialTheme.typography.displayMedium
        Text(
            text = stringResource(R.string.app_name),
            style = logoTextStyle,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.lineHeightBox(logoTextStyle),
        )
    }
}

/**
 * Şifre ekranlarındaki başlık (Figma "şifre belirleme"): üstte boş bir ekran başlığı satırı,
 * ardından 54 dp yüksekliğinde ortalanmış "Yeni Şifre Belirle" yazısı.
 */
@Composable
internal fun AuthPanelTitle(text: String, modifier: Modifier = Modifier) {
    val emptyTitleHeight = with(LocalDensity.current) {
        MaterialTheme.typography.headlineMedium.lineHeight.toDp()
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(emptyTitleHeight))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Mor başlık alanında durum çubuğu ikonları okunsun diye ekrandayken ikonları beyaz yapar. */
@Composable
internal fun LightStatusBarIcons() {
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
