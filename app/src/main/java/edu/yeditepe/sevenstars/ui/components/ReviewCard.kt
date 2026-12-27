package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

// Figma "Yorum Kartı": 18 dp köşe, 16 dp iç boşluk, satırlar arası 10 dp.
private val ReviewCardShape = RoundedCornerShape(18.dp)

/**
 * Anonim yorum kartı (Figma "Yorum Kartı"): üstte "VCD 344 · Güz 2025" ve 7 yıldız, ortada yorum,
 * altta "Faydalı (n)" hapı ve "Bildir". Yazarın kimliği gösterilmez.
 * [onHelpfulClick] / [onReportClick] null ise ilgili öğe görünür ama tıklanmaz.
 */
@Composable
fun ReviewCard(
    title: String,
    rating: Double?,
    comment: String?,
    helpfulCount: Int,
    modifier: Modifier = Modifier,
    onHelpfulClick: (() -> Unit)? = null,
    onReportClick: (() -> Unit)? = null,
) {
    SevenStarsCard(
        modifier = modifier,
        shape = ReviewCardShape,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StarRating(rating = rating)
        }
        if (!comment.isNullOrBlank()) {
            Text(
                text = comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HelpfulPill(count = helpfulCount, onClick = onHelpfulClick)
            ReportLink(onClick = onReportClick)
        }
    }
}

/** "Faydalı (n)": 1 dp gri çerçeveli hap, 12/8 dp iç boşluk, 16 dp başparmak, 6 dp aralık. */
@Composable
private fun HelpfulPill(count: Int, onClick: (() -> Unit)?) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_thumb_up), contentDescription = null, modifier = Modifier.size(16.dp))
            Text(text = stringResource(R.string.review_helpful, count), style = MaterialTheme.typography.labelMedium)
        }
    }
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val color = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.secondary
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = color,
            contentColor = contentColor,
            border = border,
            content = content,
        )
    } else {
        Surface(shape = CircleShape, color = color, contentColor = contentColor, border = border, content = content)
    }
}

/** "Bildir": 15 dp bayrak + gri küçük metin, çerçevesiz. */
@Composable
private fun ReportLink(onClick: (() -> Unit)?) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_flag), contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Text(text = stringResource(R.string.review_report), style = MaterialTheme.typography.bodySmall, color = color)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF4F6FA, widthDp = 360)
@Composable
private fun ReviewCardPreview() {
    SevenStarsTheme {
        ReviewCard(
            title = "VCD 344 · Güz 2025",
            rating = 5.0,
            comment = "İlk haftalar yoğun ama ders kayıtları paylaşıldığı için yetişmek mümkün.",
            helpfulCount = 9,
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            onHelpfulClick = {},
            onReportClick = {},
        )
    }
}
