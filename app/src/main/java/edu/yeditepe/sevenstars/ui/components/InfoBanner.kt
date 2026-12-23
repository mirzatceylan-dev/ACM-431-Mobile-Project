package edu.yeditepe.sevenstars.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/** Sarı bilgi kutusu ("Mail gelmediyse Gereksiz / Spam klasörüne bak."). */
@Composable
fun InfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.ic_info,
) {
    val colors = SevenStarsTheme.extendedColors
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = colors.warningContainer,
        contentColor = colors.onWarningContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text(text = text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InfoBannerPreview() {
    SevenStarsTheme {
        InfoBanner("Mail gelmediyse Gereksiz / Spam klasörüne bak.", modifier = Modifier.padding(16.dp))
    }
}
