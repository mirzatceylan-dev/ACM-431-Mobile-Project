package edu.yeditepe.sevenstars.ui.course

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.components.SevenStarsCard
import edu.yeditepe.sevenstars.ui.components.StarRating

// Yeni Figma tasarımındaki (Ders detay, Yorumlar) bileşenler. Kişi 3'ün `ui/components` içindekileri bu
// varyantları desteklemediği için önce burada yazıldı; uygun olursa ona taşıtılır.

/** Mor dolgulu, beyaz oklu yuvarlak geri butonu (yeni Ders detay ve Yorumlar başlığı). */
@Composable
internal fun FilledBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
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

/**
 * Mor çerçeveli yorum kartı: üstte "Güz 2025 · Hoca" ve yıldızlar, yorum, altta "Faydalı (n)" ve "Bildir".
 * [onHelpfulClick] null ise oy düğmesi görünür ama tıklanmaz (kendi yorumun).
 * [showReport] false ise "Bildir" hiç çizilmez (kendi yorumunda bildirme yoktur); [onReportClick] null ise
 * "Bildir" görünür ama tıklanmaz (bildirme penceresinin tasarımı yok).
 */
@Composable
internal fun CourseReviewCard(
    title: String,
    rating: Double?,
    comment: String?,
    helpfulCount: Int,
    modifier: Modifier = Modifier,
    onHelpfulClick: (() -> Unit)? = null,
    showReport: Boolean = true,
    onReportClick: (() -> Unit)? = null,
) {
    SevenStarsCard(
        modifier = modifier,
        highlighted = true,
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
            if (showReport) ReportLink(onClick = onReportClick)
        }
    }
}

/** "Faydalı (n)" hapı (Kişi 3'ün `ReviewCard`'ındaki ile aynı ölçüler). */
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

/** "Bildir": bayrak ve gri küçük metin, çerçevesiz. */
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
