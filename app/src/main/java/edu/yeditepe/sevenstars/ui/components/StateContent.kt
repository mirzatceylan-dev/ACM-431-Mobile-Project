package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

// Yükleniyor / boş / hata durumları. Tasarımı yok (CLAUDE.md "Açık sorular"); M3 ile sade tutuldu.
// Veri gösteren her ekran bu üç durumu ele almalı.

/** Ortada dönen yükleniyor göstergesi. */
@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    val label = stringResource(R.string.common_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = label })
    }
}

/** Boş liste mesajı ("Henüz favori dersin yok."). */
@Composable
fun EmptyContent(
    message: String,
    modifier: Modifier = Modifier,
) {
    CenteredMessage(message = message, modifier = modifier)
}

/** Hata mesajı ve isteğe bağlı "Tekrar dene" butonu. */
@Composable
fun ErrorContent(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    CenteredMessage(message = message, modifier = modifier) {
        if (onRetry != null) {
            SecondaryButton(text = stringResource(R.string.common_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun CenteredMessage(
    message: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        action()
    }
}

@Preview(showBackground = true, heightDp = 240)
@Composable
private fun ErrorContentPreview() {
    SevenStarsTheme {
        ErrorContent(message = "İnternet bağlantısı yok.", onRetry = {})
    }
}
