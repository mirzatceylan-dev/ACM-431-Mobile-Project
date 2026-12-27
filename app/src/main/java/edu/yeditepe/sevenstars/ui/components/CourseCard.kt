package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Ders kartı (Figma "Ders Kartı"): kod rozeti + "Seçmeli · 6 AKTS", ders adı,
 * yıldızlar ve "5,6 · 86 değerlendirme". Keşfet, Ara, Favoriler ve Profil'de kullanılır.
 */
@Composable
fun CourseCard(
    course: Course,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    SevenStarsCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CodeBadge(course.code)
            val meta = courseMeta(course)
            if (meta.isNotEmpty()) {
                Text(text = meta, style = MaterialTheme.typography.bodySmall, color = secondary)
            }
        }
        Text(text = course.nameTr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StarRating(rating = course.rating.overall)
            val count = pluralStringResource(R.plurals.rating_count, course.rating.count, course.rating.count)
            val overall = course.rating.overall
            Text(
                text = if (overall != null) "${formatScore(overall)} · $count" else count,
                style = MaterialTheme.typography.bodySmall,
                color = secondary,
            )
        }
    }
}

/** "Seçmeli · 6 AKTS"; bilinmeyen kısım yazılmaz. */
@Composable
private fun courseMeta(course: Course): String = listOfNotNull(
    course.isElective?.let { stringResource(if (it) R.string.course_elective else R.string.course_required) },
    course.ects?.let { stringResource(R.string.course_ects, it) },
).joinToString(" · ")

@Preview(showBackground = true, backgroundColor = 0xFFF4F6FA, widthDp = 360)
@Composable
private fun CourseCardPreview() {
    SevenStarsTheme {
        CourseCard(
            course = Course(
                id = "vcd-344",
                code = "VCD 344",
                nameTr = "Tasarım Becerileri",
                nameEn = null,
                credits = 3,
                ects = 6,
                departmentId = "vcd",
                faculty = "Güzel Sanatlar",
                openThisTerm = true,
                isElective = true,
                rating = RatingSummary(overall = 5.6, count = 86),
            ),
            onClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
