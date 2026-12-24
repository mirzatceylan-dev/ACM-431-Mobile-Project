package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Ortalanmış lacivert bağlantı yazısı ("Şifremi unuttum", "Farklı bir e-posta kullan").
 * Figma'da buton çerçevesi yok; yazının kendisi tıklanır (Etiket/Çip, renk/ana).
 */
@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Text(
        text = text,
        modifier = modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
        textAlign = TextAlign.Center,
    )
}

@Preview(showBackground = true)
@Composable
private fun TextLinkPreview() {
    SevenStarsTheme {
        TextLink(text = "Şifremi unuttum", onClick = {}, modifier = Modifier.padding(16.dp))
    }
}
