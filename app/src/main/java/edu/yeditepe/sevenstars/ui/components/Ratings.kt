package edu.yeditepe.sevenstars.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.InstructorCriterion
import edu.yeditepe.sevenstars.domain.model.ReviewRules
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme
import edu.yeditepe.sevenstars.ui.theme.lineHeightBox
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_STARS = ReviewRules.MAX_SCORE
private val TurkishLocale: Locale = Locale.forLanguageTag("tr-TR")

/** Puanı tasarımdaki gibi tek ondalık ve virgülle yazar: 5.6 → "5,6". */
fun formatScore(score: Double): String = String.format(TurkishLocale, "%.1f", score)

/**
 * 7 üzerinden puan gösterimi (Figma "Puan"): dolu yıldız sayısı puanın yuvarlanmış hali
 * (5,6 → 6 yıldız). [rating] null ise tüm yıldızlar boş.
 * Varsayılanlar Figma'daki küçük boy: 14 dp yıldız, 2 dp aralık.
 */
@Composable
fun StarRating(
    rating: Double?,
    modifier: Modifier = Modifier,
    starSize: Dp = 14.dp,
    spacing: Dp = 2.dp,
) {
    val filled = rating?.roundToInt()?.coerceIn(0, MAX_STARS) ?: 0
    val description = rating?.let { stringResource(R.string.rating_stars_description, formatScore(it)) }
    val colors = SevenStarsTheme.extendedColors
    Row(
        modifier = modifier.clearAndSetSemantics {
            if (description != null) contentDescription = description
        },
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        repeat(MAX_STARS) { index ->
            Icon(
                painter = painterResource(R.drawable.ic_rating_star),
                contentDescription = null,
                tint = if (index < filled) colors.star else colors.starEmpty,
                modifier = Modifier.size(starSize),
            )
        }
    }
}

/**
 * Tek yıldız ve puan (Figma "Hoca Satırı" sağ kısmı: "★ 5,9").
 * Yıldız 16 dp, yazı Başlık/Kart lacivert; aralarında 12 dp.
 */
@Composable
fun StarScore(
    score: Double?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_rating_star),
            contentDescription = null,
            tint = SevenStarsTheme.extendedColors.star,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = score?.let(::formatScore) ?: stringResource(R.string.rating_missing),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

/**
 * Genel puan kartı (Figma "Puan kartı"): büyük puan, 7 yıldız, değerlendirme sayısı ve
 * "7 üzerinden ortalama". Henüz değerlendirme yoksa puan yerine "–" yazar.
 */
@Composable
fun RatingSummaryCard(
    overall: Double?,
    count: Int,
    modifier: Modifier = Modifier,
) {
    val scoreStyle = MaterialTheme.typography.displayLarge
    RatingCardSurface(modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = overall?.let(::formatScore) ?: stringResource(R.string.rating_missing),
                style = scoreStyle,
                color = SevenStarsTheme.extendedColors.strong,
                modifier = Modifier.lineHeightBox(scoreStyle),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StarRating(rating = overall)
                Text(
                    text = pluralStringResource(R.plurals.rating_count, count, count),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.rating_out_of_seven),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Kriter kartındaki bir satır: ad ve ortalaması. [score] null ise çubuk boş, değer "–". */
data class CriterionScore(val label: String, val score: Double?)

/**
 * Kriter kartı (Figma "Kriterler"): her kriter için ad, çubuk ve değer; altta isteğe bağlı not
 * (ders detayında "Zorluk ve iş yükünde düşük değer…").
 */
@Composable
fun CriteriaCard(
    criteria: List<CriterionScore>,
    modifier: Modifier = Modifier,
    footnote: String? = null,
) {
    RatingCardSurface(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            criteria.forEach { CriterionBar(label = it.label, score = it.score) }
            if (footnote != null) {
                Text(
                    text = footnote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Kriter çubuğu (Figma "Kriter Çubuğu"): 96 dp ad, 8 dp yüksekliğinde çubuk, değer.
 * Doluluk genişliği = değer ÷ 7.
 */
@Composable
fun CriterionBar(
    label: String,
    score: Double?,
    modifier: Modifier = Modifier,
) {
    val barShape = RoundedCornerShape(4.dp)
    val fraction = ((score ?: 0.0) / MAX_STARS).toFloat().coerceIn(0f, 1f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.width(96.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(barShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(barShape)
                        .background(SevenStarsTheme.extendedColors.strong),
                )
            }
        }
        Text(
            text = score?.let(::formatScore) ?: stringResource(R.string.rating_missing),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Değerlendir formundaki 1–7 yıldız seçimi (Figma "Puan Girişi"): 30 dp yıldız, 10 dp aralık.
 * Dokunma alanı yıldızla aralığı kapsar (40 dp genişlik). [value] 0 ise hiçbiri seçili değil.
 */
@Composable
fun StarRatingInput(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = SevenStarsTheme.extendedColors
    Row(modifier = modifier.selectableGroup()) {
        for (star in 1..MAX_STARS) {
            val description = pluralStringResource(R.plurals.rating_input_star_description, star, star)
            Box(
                modifier = Modifier
                    .selectable(
                        selected = value == star,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onValueChange(star) },
                    )
                    .semantics { contentDescription = description }
                    // Son yıldızdan sonra aralık yok
                    .padding(end = if (star < MAX_STARS) 10.dp else 0.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_rating_star),
                    contentDescription = null,
                    tint = if (star <= value) colors.star else colors.starInputEmpty,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}

/** Puan ve kriter kartlarının ortak zemini: beyaz, 1 dp mor çerçeve, 20 dp köşe. */
@Composable
private fun RatingCardSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        content = content,
    )
}

/** Ders kriterinin ekranda görünen adı. */
@StringRes
fun CourseCriterion.labelRes(): Int = when (this) {
    CourseCriterion.SATISFACTION -> R.string.criterion_satisfaction
    CourseCriterion.DIFFICULTY -> R.string.criterion_difficulty
    CourseCriterion.WORKLOAD -> R.string.criterion_workload
    CourseCriterion.TEACHING -> R.string.criterion_teaching
    CourseCriterion.GRADING -> R.string.criterion_grading
}

/** Hoca kriterinin ekranda görünen adı. */
@StringRes
fun InstructorCriterion.labelRes(): Int = when (this) {
    InstructorCriterion.TEACHING -> R.string.criterion_teaching
    InstructorCriterion.GRADING -> R.string.criterion_grading
    InstructorCriterion.ACCESSIBILITY -> R.string.criterion_accessibility
    InstructorCriterion.DIFFICULTY -> R.string.criterion_difficulty
    InstructorCriterion.WORKLOAD -> R.string.criterion_workload
}

@Preview(showBackground = true, backgroundColor = 0xFFF4F6FA, widthDp = 360)
@Composable
private fun RatingsPreview() {
    SevenStarsTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RatingSummaryCard(overall = 5.6, count = 86, modifier = Modifier.fillMaxWidth())
            CriteriaCard(
                criteria = CourseCriterion.entries.zip(listOf(5.6, 4.2, 4.8, 5.9, 5.3)) { criterion, score ->
                    CriterionScore(stringResource(criterion.labelRes()), score)
                },
                footnote = stringResource(R.string.criteria_footnote),
                modifier = Modifier.fillMaxWidth(),
            )
            StarScore(score = 5.9)
            StarRatingInput(value = 4, onValueChange = {})
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF4F6FA, widthDp = 360)
@Composable
private fun RatingsEmptyPreview() {
    SevenStarsTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RatingSummaryCard(overall = null, count = 0, modifier = Modifier.fillMaxWidth())
            CriterionBar(label = "Ulaşılabilirlik", score = null)
        }
    }
}
