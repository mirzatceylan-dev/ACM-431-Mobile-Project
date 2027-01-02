package edu.yeditepe.sevenstars.ui.course

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.CourseStructureTag
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.ui.auth.LightStatusBarIcons
import edu.yeditepe.sevenstars.ui.components.BackButtonStyle
import edu.yeditepe.sevenstars.ui.components.CircleBackButton
import edu.yeditepe.sevenstars.ui.components.CriteriaCard
import edu.yeditepe.sevenstars.ui.components.CriterionScore
import edu.yeditepe.sevenstars.ui.components.EmptyContent
import edu.yeditepe.sevenstars.ui.components.LoadingContent
import edu.yeditepe.sevenstars.ui.components.PrimaryButton
import edu.yeditepe.sevenstars.ui.components.RatingSummaryCard
import edu.yeditepe.sevenstars.ui.components.ReviewCard
import edu.yeditepe.sevenstars.ui.components.SevenStarsCard
import edu.yeditepe.sevenstars.ui.components.StarScore
import edu.yeditepe.sevenstars.ui.components.TextLink
import edu.yeditepe.sevenstars.ui.components.labelRes
import edu.yeditepe.sevenstars.ui.discover.initialsOf
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Ders detay (Figma: 05 · Ders detay). Mor başlıkta kod, ad ve bölüm bilgisi; altında "Bu dersi değerlendir",
 * genel puan, kriterler, ders yapısı etiketleri, dersi verenler ve yorumlar.
 *
 * "Tümü" bağlantısı hedef ekran (görev 44) hazır olana kadar gizlidir: [onSeeAllReviewsClick] null ise görünmez.
 * Yorumdaki "Bildir" görünür ama tıklanmaz: bildirme penceresinin tasarımı yok.
 */
@Composable
fun CourseDetailScreen(
    onBack: () -> Unit,
    onRateClick: (String) -> Unit,
    onInstructorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAllReviewsClick: ((String) -> Unit)? = null,
    viewModel: CourseDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val failedMessage = stringResource(R.string.course_action_failed)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CourseDetailEvent.ActionFailed -> snackbarHostState.showSnackbar(failedMessage)
            }
        }
    }

    CourseDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRateClick = { onRateClick(viewModel.courseId) },
        onInstructorClick = onInstructorClick,
        onHelpfulClick = viewModel::onHelpfulClick,
        modifier = modifier,
        onSeeAllReviewsClick = if (onSeeAllReviewsClick != null) ({ onSeeAllReviewsClick(viewModel.courseId) }) else null,
        snackbarHostState = snackbarHostState,
    )
}

/** Ekranın ViewModel'den bağımsız hali (Preview ve UI testi için). */
@Composable
fun CourseDetailContent(
    uiState: CourseDetailUiState,
    onBack: () -> Unit,
    onRateClick: () -> Unit,
    onInstructorClick: (String) -> Unit,
    onHelpfulClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAllReviewsClick: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val course = uiState.course
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            uiState.isLoading -> StateWithBack(onBack = onBack, modifier = Modifier.padding(innerPadding)) {
                LoadingContent()
            }
            course == null -> StateWithBack(onBack = onBack, modifier = Modifier.padding(innerPadding)) {
                EmptyContent(message = stringResource(R.string.course_not_found))
            }
            else -> LazyColumn(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item { CourseHeader(course = course, departmentName = uiState.departmentName, onBack = onBack) }
                item {
                    PrimaryButton(
                        text = stringResource(R.string.course_rate_button),
                        onClick = onRateClick,
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp),
                        leadingIcon = R.drawable.ic_rating_star,
                    )
                }
                item {
                    RatingSummaryCard(
                        overall = course.rating.overall,
                        count = course.rating.count,
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp),
                    )
                }
                item {
                    CriteriaCard(
                        criteria = CourseCriterion.entries.map {
                            CriterionScore(label = stringResource(it.labelRes()), score = course.rating.criteria[it])
                        },
                        footnote = stringResource(R.string.criteria_footnote),
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp),
                    )
                }
                if (course.structureTags.isNotEmpty()) {
                    item {
                        StructureTags(
                            tags = CourseStructureTag.entries.filter { it in course.structureTags },
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp),
                        )
                    }
                }
                if (uiState.instructors.isNotEmpty()) {
                    item {
                        InstructorsCard(
                            instructors = uiState.instructors,
                            onInstructorClick = onInstructorClick,
                            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp),
                        )
                    }
                }
                reviewItems(
                    reviews = uiState.reviews,
                    failed = uiState.reviewsFailed,
                    onHelpfulClick = onHelpfulClick,
                    onSeeAllClick = onSeeAllReviewsClick,
                )
            }
        }
    }
}

/** Yorum bölümünün öğeleri: yükleniyor, hata, boş ya da kartlar. */
private fun LazyListScope.reviewItems(
    reviews: List<CourseReview>?,
    failed: Boolean,
    onHelpfulClick: (String) -> Unit,
    onSeeAllClick: (() -> Unit)?,
) {
    when {
        failed -> item { InfoText(text = stringResource(R.string.course_reviews_failed)) }
        reviews == null -> item {
            Box(modifier = Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        reviews.isEmpty() -> item { InfoText(text = stringResource(R.string.course_reviews_empty)) }
        else -> {
            if (onSeeAllClick != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextLink(text = stringResource(R.string.course_see_all), onClick = onSeeAllClick)
                    }
                }
            }
            items(reviews, key = { it.review.id }) { item ->
                val review = item.review
                ReviewCard(
                    title = listOfNotNull(review.term.takeIf { it.isNotBlank() }, item.instructorName)
                        .joinToString(" · "),
                    rating = review.overall,
                    comment = review.comment,
                    helpfulCount = review.helpfulCount,
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp),
                    onHelpfulClick = { onHelpfulClick(review.id) },
                    onReportClick = null,
                )
            }
        }
    }
}

@Composable
private fun InfoText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Yükleniyor ve "ders bulunamadı" durumlarında da geri dönülebilsin diye sol üste geri butonu koyar. */
@Composable
private fun StateWithBack(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        content()
        CircleBackButton(
            onClick = onBack,
            modifier = Modifier.statusBarsPadding().padding(16.dp),
        )
    }
}

/** Mor, altı yuvarlak başlık: geri butonu, ders kodu, ad ve "Bölüm · AKTS · Seçmeli". */
@Composable
private fun CourseHeader(
    course: Course,
    departmentName: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LightStatusBarIcons()
    val meta = listOfNotNull(
        departmentName?.let(::departmentHeaderLabel),
        course.ects?.let { stringResource(R.string.course_ects, it) },
        course.isElective?.let { stringResource(if (it) R.string.course_elective else R.string.course_required) },
    ).joinToString(" · ")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            )
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircleBackButton(onClick = onBack, style = BackButtonStyle.OnPrimary)
        Text(
            text = course.code,
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
        )
        Text(
            text = course.nameTr,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onPrimary,
        )
        if (meta.isNotEmpty()) {
            Text(
                text = meta,
                style = MaterialTheme.typography.bodyMedium,
                color = SevenStarsTheme.extendedColors.onPrimarySecondary,
            )
        }
    }
}

/** Çoğunluğun işaretlediği ders yapısı etiketleri. Dokunulmaz, yalnızca bilgi verir. */
@Composable
private fun StructureTags(
    tags: List<CourseStructureTag>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tags.forEach { StructureTagChip(text = stringResource(structureTagLabel(it))) }
    }
}

/** Dokunulamayan hap (Kişi 3'ün `SelectablePill`'i tıklanır; bu yalnızca bilgi etiketi). */
@Composable
private fun StructureTagChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.secondary,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@StringRes
private fun structureTagLabel(tag: CourseStructureTag): Int = when (tag) {
    CourseStructureTag.PROJECT -> R.string.course_tag_project
    CourseStructureTag.MIDTERM -> R.string.course_tag_midterm
    CourseStructureTag.FINAL -> R.string.course_tag_final
    CourseStructureTag.ATTENDANCE_REQUIRED -> R.string.course_tag_attendance
    CourseStructureTag.QUIZ -> R.string.course_tag_quiz
}

/** Mor çerçeveli "Bu dersi verenler" kartı (Figma "Hoca Satırı"). */
@Composable
private fun InstructorsCard(
    instructors: List<CourseInstructor>,
    onInstructorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    SevenStarsCard(modifier = modifier, highlighted = true, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        instructors.forEach { item ->
            CourseInstructorRow(item = item, onClick = { onInstructorClick(item.instructor.id) })
        }
    }
}

@Composable
private fun CourseInstructorRow(
    item: CourseInstructor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val instructor = item.instructor
    val offering = item.offering
    val count = pluralStringResource(R.plurals.rating_count, offering.rating.count, offering.rating.count)
    val term = latestTerm(offering)?.label
    val subtitle = if (term != null) stringResource(R.string.course_instructor_subtitle, term, count) else count
    Row(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InstructorAvatar(name = instructor.name)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = listOfNotNull(instructor.title, instructor.name).joinToString(" "),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StarScore(score = offering.rating.overall)
    }
}

/** Baş harflerden oluşan mor daire (ör. "BD"). */
@Composable
internal fun InstructorAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Box(
        modifier = modifier.size(size).background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initialsOf(name),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

// --- Önizlemeler (örnek veriyle) ---------------------------------------------------------------------

private val previewInstructor = Instructor("ayse-yilmaz", "Ayşe YILMAZ", departmentIds = listOf("bm"))

private val previewState = CourseDetailUiState(
    isLoading = false,
    course = Course(
        id = "cse-344", code = "CSE 344", nameTr = "Mobil Cihaz Uygulama Geliştirme", nameEn = null,
        credits = 3, ects = 6, departmentId = "bm", faculty = "Mühendislik", openThisTerm = true, isElective = true,
        rating = RatingSummary(
            overall = 5.6, count = 86,
            criteria = mapOf(
                CourseCriterion.SATISFACTION to 5.6, CourseCriterion.DIFFICULTY to 4.2,
                CourseCriterion.WORKLOAD to 4.8, CourseCriterion.TEACHING to 5.9, CourseCriterion.GRADING to 5.3,
            ),
        ),
        structureTags = setOf(CourseStructureTag.PROJECT, CourseStructureTag.MIDTERM, CourseStructureTag.QUIZ),
    ),
    departmentName = "Bilgisayar Mühendisliği Lisans Programı",
    instructors = listOf(
        CourseInstructor(
            previewInstructor,
            Offering("cse-344", "ayse-yilmaz", listOf("2025 Bahar", "2025 Güz"), true, RatingSummary(5.9, 52)),
        ),
    ),
    reviews = listOf(
        CourseReview(
            Review(
                id = "r1", courseId = "cse-344", instructorId = "ayse-yilmaz", term = "2025 Güz",
                scores = CourseCriterion.entries.associateWith { 6 }, tags = emptySet(),
                comment = "Proje ağırlıklı bir ders. Dönem başında takımını erken kur.",
                helpfulCount = 24, status = ReviewStatus.PUBLISHED, createdAtMillis = 0L, updatedAtMillis = null,
            ),
            instructorName = "Ayşe YILMAZ",
        ),
    ),
)

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun CourseDetailPreview() {
    SevenStarsTheme {
        CourseDetailContent(
            uiState = previewState,
            onBack = {}, onRateClick = {}, onInstructorClick = {}, onHelpfulClick = {},
            onSeeAllReviewsClick = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 500)
@Composable
private fun CourseDetailNotFoundPreview() {
    SevenStarsTheme {
        CourseDetailContent(
            uiState = CourseDetailUiState(isLoading = false),
            onBack = {}, onRateClick = {}, onInstructorClick = {}, onHelpfulClick = {},
        )
    }
}
