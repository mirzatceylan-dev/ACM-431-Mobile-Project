package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Beyaz, yuvarlak köşeli kart. [onClick] verilirse tıklanabilir olur (ders kartı);
 * [highlighted] mor çerçeve çizer (ders detaydaki puan ve kriter kartları).
 * İçerik iç boşluğu kartın kendisinde: 20 dp.
 */
@Composable
fun SevenStarsCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = if (highlighted) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
    val inner: @Composable () -> Unit = {
        Column(modifier = Modifier.padding(20.dp), content = content)
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            content = inner,
        )
    } else {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            content = inner,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F6FA)
@Composable
private fun SevenStarsCardPreview() {
    SevenStarsTheme {
        SevenStarsCard(modifier = Modifier.fillMaxWidth().padding(16.dp), onClick = {}) {
            CodeBadge("CSE 344")
            Text("Mobil Cihaz Uygulama Geliştirme", style = MaterialTheme.typography.titleMedium)
        }
    }
}
