package edu.yeditepe.sevenstars.ui.instructor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.CourseCriterion
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.InstructorCriterion
import edu.yeditepe.sevenstars.domain.model.Offering
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.ui.auth.LightStatusBarIcons
import edu.yeditepe.sevenstars.ui.components.BackButtonStyle
import edu.yeditepe.sevenstars.ui.components.CircleBackButton
import edu.yeditepe.sevenstars.ui.components.CodeBadge
import edu.yeditepe.sevenstars.ui.components.CriteriaCard
import edu.yeditepe.sevenstars.ui.components.CriterionScore
import edu.yeditepe.sevenstars.ui.components.EmptyContent
import edu.yeditepe.sevenstars.ui.components.LoadingContent
import edu.yeditepe.sevenstars.ui.components.RatingSummaryCard
import edu.yeditepe.sevenstars.ui.components.ReviewCard
import edu.yeditepe.sevenstars.ui.components.SectionHeader
import edu.yeditepe.sevenstars.ui.components.SevenStarsCard
import edu.yeditepe.sevenstars.ui.components.StarRating
import edu.yeditepe.sevenstars.ui.components.formatScore
import edu.yeditepe.sevenstars.ui.components.labelRes
import edu.yeditepe.sevenstars.ui.course.latestTerm
import edu.yeditepe.sevenstars.ui.discover.initialsOf
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Hoca detay (Figma: 06 · Hoca detay). Mor başlıkta baş harfler, ad ve bölüm; altında genel puan,
 * 5 kriter, verdiği dersler ve son yorumlar.
 *
 * "Ulaşılabilirlik" kriterinin puanı Değerlendir formunda olmadığı için şimdilik "–" görünür (açık soru).
 * "Tümü" bağlantısı hedef ekran (görev 44) hazır olana kadar gizlidir: [onSeeAllReviewsClick] null ise görünmez.
 * Yorumdaki "Bildir" görünür ama tıklanmaz: bildirme penceresinin tasarımı yok.
 */
@Composable
fun InstructorDetailScreen(
    onBack: () -> Unit,
    onCourseClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAllReviewsClick: ((String) -> Unit)? = null,
    viewModel: InstructorDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val failedMessage = stringResource(R.string.instructor_action_failed)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is InstructorDetailEvent.ActionFailed -> snackbarHostState.showSnackbar(failedMessage)
            }
        }
    }

    InstructorDetailContent(
        uiState = uiState,
        onBack = onBack,
        onCourseClick = onCourseClick,
        onHelpfulClick = viewModel::onHelpfulClick,
        modifier = modifier,
        onSeeAllReviewsClick = if (onSeeAllReviewsClick != null) ({ onSeeAllReviewsClick(viewModel.instructorId) }) else null,
        snackbarHostState = snackbarHostState,
    )
}

/** Ekranın ViewModel'den bağımsız hali (Preview ve UI testi için). */
@Composable
fun InstructorDetailContent(
    uiState: InstructorDetailUiState,
    onBack: () -> Unit,
    onCourseClick: (String) -> Unit,
    onHelpfulClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAllReviewsClick: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val instructor = uiState.instructor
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
            instructor == null -> StateWithBack(onBack = onBack, modifier = Modifier.padding(innerPadding)) {
                EmptyContent(message = stringResource(R.string.instructor_not_found))
            }
            else -> LazyColumn(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item {
                    InstructorHeader(
                        name = instructorDisplayName(instructor),
                        initialsSource = instructor.name,
                        subtitle = uiState.departmentsLabel,
                        onBack = onBack,
                    )
                }
                item {
                    RatingSummaryCard(
                        overall = instructor.rating.overall,
                        count = instructor.rating.count,
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp),
                    )
                }
                item {
                    SectionHeader(
                        title = stringResource(R.string.instructor_criteria_title),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp),
                    )
                }
                item {
                    CriteriaCard(
                        criteria = InstructorCriterion.entries.map {
                            CriterionScore(label = stringResource(it.labelRes()), score = instructor.rating.criteria[it])
                        },
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp),
                    )
                }
                item {
                    SectionHeader(
                        title = stringResource(R.string.instructor_courses_title),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp),
                    )
                }
                if (uiState.courses.isEmpty()) {
                    item { InfoText(text = stringResource(R.string.instructor_courses_empty)) }
                }
                items(uiState.courses, key = { it.course.id }) { item ->
                    InstructorCourseCard(
                        item = item,
                        onClick = { onCourseClick(item.course.id) },
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
                    )
                }
                item {
                    SectionHeader(
                        title = stringResource(R.string.instructor_reviews_title),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp),
                        actionText = onSeeAllReviewsClick?.let { stringResource(R.string.instructor_see_all) },
                        onActionClick = { onSeeAllReviewsClick?.invoke() },
                    )
                }
                reviewItems(reviews = uiState.reviews, failed = uiState.reviewsFailed, onHelpfulClick = onHelpfulClick)
            }
        }
    }
}

/** Yorum bölümünün öğeleri: yükleniyor, hata, boş ya da kartlar. */
private fun LazyListScope.reviewItems(
    reviews: List<InstructorReview>?,
    failed: Boolean,
    onHelpfulClick: (String) -> Unit,
) {
    when {
        failed -> item { InfoText(text = stringResource(R.string.instructor_reviews_failed)) }
        reviews == null -> item {
            Box(modifier = Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        reviews.isEmpty() -> item { InfoText(text = stringResource(R.string.instructor_reviews_empty)) }
        else -> items(reviews, key = { it.review.id }) { item ->
            val review = item.review
            ReviewCard(
                title = listOfNotNull(review.term.takeIf { it.isNotBlank() }, item.courseCode).joinToString(" · "),
                rating = review.overall,
                comment = review.comment,
                helpfulCount = review.helpfulCount,
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp),
                onHelpfulClick = { onHelpfulClick(review.id) },
                onReportClick = null,
            )
        }
    }
}

@Composable
private fun InfoText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Yükleniyor ve "hoca bulunamadı" durumlarında da geri dönülebilsin diye sol üste geri butonu koyar. */
@Composable
private fun StateWithBack(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        content()
        CircleBackButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(16.dp))
    }
}

/** Mor, altı yuvarlak başlık: geri butonu, çerçeveli baş harf dairesi, ad ve bölüm. */
@Composable
private fun InstructorHeader(
    name: String,
    initialsSource: String,
    subtitle: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LightStatusBarIcons()
    val onPrimary = MaterialTheme.colorScheme.onPrimary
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
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            CircleBackButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
                style = BackButtonStyle.OnPrimary,
            )
        }
        Box(
            modifier = Modifier.size(72.dp).border(1.5.dp, onPrimary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initialsOf(initialsSource),
                style = MaterialTheme.typography.headlineMedium,
                color = onPrimary,
            )
        }
        Text(
            text = name,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium,
            color = onPrimary,
            textAlign = TextAlign.Center,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = SevenStarsTheme.extendedColors.onPrimarySecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Hocanın verdiği ders kartı (Figma "Verdiği dersler"): kod rozeti, sağda "Son: 2025 Güz", ders adı,
 * yıldızlar ve bu ders + hoca ikilisinin puanı. Kişi 3'ün `CourseCard`'ı dersin kendi puanını gösterdiği
 * için burada ayrı yazıldı.
 */
@Composable
private fun InstructorCourseCard(
    item: InstructorCourse,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val course = item.course
    val rating = item.offering.rating
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    SevenStarsCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CodeBadge(course.code)
            latestTerm(item.offering)?.let { term ->
                Text(
                    text = stringResource(R.string.instructor_course_latest, term.label),
                    style = MaterialTheme.typography.bodySmall,
                    color = secondary,
                )
            }
        }
        Text(
            text = course.nameTr,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            StarRating(rating = rating.overall)
            val count = pluralStringResource(R.plurals.rating_count, rating.count, rating.count)
            Text(
                text = rating.overall?.let { "${formatScore(it)} · $count" } ?: count,
                style = MaterialTheme.typography.bodySmall,
                color = secondary,
            )
        }
    }
}

// --- Önizlemeler (örnek veriyle) ---------------------------------------------------------------------

private val previewCourse = Course(
    id = "cse-344", code = "CSE 344", nameTr = "Mobil Cihaz Uygulama Geliştirme", nameEn = null,
    credits = 3, ects = 6, departmentId = "bm", faculty = "Mühendislik", openThisTerm = true,
)

private val previewState = InstructorDetailUiState(
    isLoading = false,
    instructor = Instructor(
        id = "ayse-yilmaz", name = "Ayşe Yılmaz", title = "Dr.", departmentIds = listOf("bm"),
        rating = RatingSummary(
            overall = 5.9, count = 52,
            criteria = mapOf(
                InstructorCriterion.TEACHING to 6.2, InstructorCriterion.GRADING to 5.8,
                InstructorCriterion.DIFFICULTY to 4.1, InstructorCriterion.WORKLOAD to 4.9,
            ),
        ),
    ),
    departmentsLabel = "Bilgisayar Mühendisliği",
    courses = listOf(
        InstructorCourse(
            previewCourse,
            Offering("cse-344", "ayse-yilmaz", listOf("2025 Bahar", "2025 Güz"), true, RatingSummary(5.9, 34)),
        ),
    ),
    reviews = listOf(
        InstructorReview(
            Review(
                id = "r1", courseId = "cse-344", instructorId = "ayse-yilmaz", term = "2025 Güz",
                scores = CourseCriterion.entries.associateWith { 6 }, tags = emptySet(),
                comment = "Konuyu örneklerle anlatıyor, ofis saatlerinde sorulara her zaman zaman ayırıyor.",
                helpfulCount = 15, status = ReviewStatus.PUBLISHED, createdAtMillis = 0L, updatedAtMillis = null,
            ),
            courseCode = "CSE 344",
        ),
    ),
)

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun InstructorDetailPreview() {
    SevenStarsTheme {
        InstructorDetailContent(
            uiState = previewState,
            onBack = {}, onCourseClick = {}, onHelpfulClick = {}, onSeeAllReviewsClick = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 500)
@Composable
private fun InstructorDetailNotFoundPreview() {
    SevenStarsTheme {
        InstructorDetailContent(
            uiState = InstructorDetailUiState(isLoading = false),
            onBack = {}, onCourseClick = {}, onHelpfulClick = {},
        )
    }
}
