package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints

/**
 * Yazıya Figma'daki satır yüksekliği kadar yer verir.
 *
 * Android, satır yüksekliği fontun kendi yüksekliğinden küçükse (ör. Puan/Büyük 40 × 1,0) fontun
 * yüksekliğini kullanır; Figma ise kutuyu satır yüksekliği kadar çizer. Bu modifier tek satırlık
 * yazıyı ölçer, kutuyu [style] satır yüksekliğine ayarlar ve yazıyı dikeyde ortalar (kesilmez).
 */
fun Modifier.lineHeightBox(style: TextStyle): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val boxHeight = style.lineHeight.roundToPx()
    layout(placeable.width, boxHeight) {
        placeable.place(0, (boxHeight - placeable.height) / 2)
    }
}
