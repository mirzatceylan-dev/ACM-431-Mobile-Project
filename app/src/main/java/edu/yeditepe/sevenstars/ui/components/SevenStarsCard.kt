package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Beyaz, yuvarlak köşeli kart. [onClick] verilirse tıklanabilir olur (ders kartı);
 * [highlighted] mor çerçeve çizer (ders detaydaki puan ve kriter kartları).
 * Varsayılanlar Figma "Ders Kartı"ndan: 20 dp köşe, 16 dp iç boşluk, öğeler arası 8 dp.
 */
@Composable
fun SevenStarsCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = if (highlighted) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
    val inner: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            content = inner,
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            content = inner,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF4F6FA)
@Composable
private fun SevenStarsCardPreview() {
    SevenStarsTheme {
        SevenStarsCard(modifier = Modifier.fillMaxWidth().padding(16.dp), onClick = {}) {
            CodeBadge("CSE 344")
            Text("Mobil Cihaz Uygulama Geliştirme", style = MaterialTheme.typography.titleMedium)
        }
    }
}
