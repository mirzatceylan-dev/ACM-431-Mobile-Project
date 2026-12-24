package edu.yeditepe.sevenstars.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Köşe yuvarlaklıkları (Figma):
 * small = seçili sekme (12) · medium = buton, metin kutusu, bilgi notu (16)
 * large = logo kutusu, kart (20) · extraLarge = giriş ekranındaki beyaz panel (28)
 */
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
