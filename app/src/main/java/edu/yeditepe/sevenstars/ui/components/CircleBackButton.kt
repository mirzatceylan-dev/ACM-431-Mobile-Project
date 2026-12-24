package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

enum class BackButtonStyle {
    /** Açık zemin: beyaz daire, koyu ok (e-posta doğrulama). */
    OnSurface,

    /** Mor başlık alanı: şeffaf, beyaz çerçeve ve ok (ders/hoca detay). */
    OnPrimary,
}

/** Tasarımdaki yuvarlak geri butonu. */
@Composable
fun CircleBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: BackButtonStyle = BackButtonStyle.OnSurface,
) {
    val onPrimary = style == BackButtonStyle.OnPrimary
    Surface(
        onClick = onClick,
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = if (onPrimary) Color.Transparent else MaterialTheme.colorScheme.surface,
        contentColor = if (onPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = if (onPrimary) BorderStroke(1.5.dp, MaterialTheme.colorScheme.onPrimary) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_left),
                contentDescription = stringResource(R.string.nav_back),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview
@Composable
private fun CircleBackButtonPreview() {
    SevenStarsTheme {
        Surface(color = MaterialTheme.colorScheme.primary) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircleBackButton(onClick = {})
                CircleBackButton(onClick = {}, style = BackButtonStyle.OnPrimary)
            }
        }
    }
}
