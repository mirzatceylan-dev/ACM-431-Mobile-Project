package edu.yeditepe.sevenstars.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

// Figma: ana buton 54 dp, ikincil (çerçeveli) buton 50 dp yüksekliğinde.
private val PrimaryButtonHeight = 54.dp
private val SecondaryButtonHeight = 50.dp
private val ButtonPadding = PaddingValues(horizontal = 24.dp)

/**
 * Mor dolgu buton ("Giriş yap", "Bu dersi değerlendir").
 * [loading] açıkken buton rengini korur, tıklamayı yok sayar ve yükleniyor göstergesi çizer.
 * Genişlik çağıran tarafından verilir, ör. `Modifier.fillMaxWidth()`.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    @DrawableRes leadingIcon: Int? = null,
) {
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier.height(PrimaryButtonHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        contentPadding = ButtonPadding,
    ) {
        ButtonContent(text = text, loading = loading, leadingIcon = leadingIcon)
    }
}

/** Çerçeveli ikincil buton ("Tekrar gönder"). */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    @DrawableRes leadingIcon: Int? = null,
) {
    OutlinedButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier.height(SecondaryButtonHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.secondary,
        ),
        contentPadding = ButtonPadding,
    ) {
        ButtonContent(text = text, loading = loading, leadingIcon = leadingIcon)
    }
}

@Composable
private fun ButtonContent(text: String, loading: Boolean, @DrawableRes leadingIcon: Int?) {
    if (loading) {
        val loadingLabel = stringResource(R.string.common_loading)
        CircularProgressIndicator(
            modifier = Modifier
                .size(22.dp)
                .semantics { contentDescription = loadingLabel },
            strokeWidth = 2.5.dp,
            color = LocalContentColor.current,
        )
    } else {
        if (leadingIcon != null) {
            Icon(painterResource(leadingIcon), contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun ButtonsPreview() {
    SevenStarsTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton("Giriş yap", onClick = {}, modifier = Modifier.fillMaxWidth())
            PrimaryButton("Giriş yap", onClick = {}, modifier = Modifier.fillMaxWidth(), loading = true)
            PrimaryButton("Giriş yap", onClick = {}, modifier = Modifier.fillMaxWidth(), enabled = false)
            SecondaryButton("Tekrar gönder", onClick = {}, modifier = Modifier.fillMaxWidth())
        }
    }
}
