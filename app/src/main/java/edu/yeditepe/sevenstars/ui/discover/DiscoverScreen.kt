package edu.yeditepe.sevenstars.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.ui.auth.LightStatusBarIcons
import edu.yeditepe.sevenstars.ui.components.CourseCard
import edu.yeditepe.sevenstars.ui.components.EmptyContent
import edu.yeditepe.sevenstars.ui.components.ErrorContent
import edu.yeditepe.sevenstars.ui.components.LoadingContent
import edu.yeditepe.sevenstars.ui.components.SectionHeader
import edu.yeditepe.sevenstars.ui.components.SelectablePill
import edu.yeditepe.sevenstars.ui.components.SevenStarsCard
import edu.yeditepe.sevenstars.ui.components.StarScore
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Keşfet (Figma: 03 · Keşfet). Mor başlıkta selamlama ve arama kutusu, altında bölüm çipleri,
 * popüler dersler ve en yüksek puanlı hocalar.
 *
 * Arama kutusu yalnızca Ara sekmesini açar ([onSearchClick]); yazma orada yapılır.
 * "Tümü" bağlantıları hedef ekranlar (görev 44) hazır olana kadar gizlidir: lambda null ise görünmez.
 */
@Composable
fun DiscoverScreen(
    onSearchClick: () -> Unit,
    onCourseClick: (String) -> Unit,
    onInstructorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAllCoursesClick: (() -> Unit)? = null,
    onSeeAllInstructorsClick: (() -> Unit)? = null,
    viewModel: DiscoverViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    DiscoverContent(
        uiState = uiState,
        onSearchClick = onSearchClick,
        onDepartmentSelect = viewModel::onDepartmentSelect,
        onCourseClick = onCourseClick,
        onInstructorClick = onInstructorClick,
        onRetry = viewModel::refresh,
        modifier = modifier,
        onSeeAllCoursesClick = onSeeAllCoursesClick,
        onSeeAllInstructorsClick = onSeeAllInstructorsClick,
    )
}

/** Ekranın ViewModel'den bağımsız hali: yalnızca [uiState] ve lambdalar alır (Preview ve UI testi için). */
@Composable
fun DiscoverContent(
    uiState: DiscoverUiState,
    onSearchClick: () -> Unit,
    onDepartmentSelect: (String?) -> Unit,
    onCourseClick: (String) -> Unit,
    onInstructorClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onSeeAllCoursesClick: (() -> Unit)? = null,
    onSeeAllInstructorsClick: (() -> Unit)? = null,
) {
    val greeting = uiState.greetingName
        ?.let { stringResource(R.string.discover_greeting_named, it) }
        ?: stringResource(R.string.discover_greeting)

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (!uiState.hasCatalog) {
            // Henüz gösterilecek ders yok: başlık sabit, altında yükleniyor / boş / hata durumu.
            DiscoverHeader(greeting = greeting, onSearchClick = onSearchClick)
            Box(modifier = Modifier.weight(1f)) {
                when (uiState.error) {
                    null -> LoadingContent()
                    AppError.NOT_FOUND -> EmptyContent(message = stringResource(R.string.discover_empty))
                    AppError.NETWORK -> ErrorContent(stringResource(R.string.discover_error_network), onRetry = onRetry)
                    else -> ErrorContent(stringResource(R.string.discover_error_generic), onRetry = onRetry)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                item { DiscoverHeader(greeting = greeting, onSearchClick = onSearchClick) }
                item {
                    DepartmentChips(
                        departments = uiState.departments,
                        selectedId = uiState.selectedDepartmentId,
                        onSelect = onDepartmentSelect,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                }
                item {
                    SectionHeader(
                        title = stringResource(R.string.discover_popular_courses),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp),
                        actionText = onSeeAllCoursesClick?.let { stringResource(R.string.discover_see_all) },
                        onActionClick = { onSeeAllCoursesClick?.invoke() },
                    )
                }
                if (uiState.popularCourses.isEmpty()) {
                    item { SectionEmptyHint() }
                }
                items(uiState.popularCourses, key = { it.id }) { course ->
                    CourseCard(
                        course = course,
                        onClick = { onCourseClick(course.id) },
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
                    )
                }
                item {
                    SectionHeader(
                        title = stringResource(R.string.discover_top_instructors),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp),
                        actionText = onSeeAllInstructorsClick?.let { stringResource(R.string.discover_see_all) },
                        onActionClick = { onSeeAllInstructorsClick?.invoke() },
                    )
                }
                if (uiState.topInstructors.isEmpty()) {
                    item { SectionEmptyHint() }
                } else {
                    item {
                        InstructorList(
                            instructors = uiState.topInstructors,
                            departments = uiState.departments,
                            onInstructorClick = onInstructorClick,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Mor, altı yuvarlak başlık (Profil başlığıyla aynı biçim): selamlama, ekran başlığı, arama kutusu. */
@Composable
private fun DiscoverHeader(
    greeting: String,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LightStatusBarIcons()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            )
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
    ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.bodyLarge,
            color = SevenStarsTheme.extendedColors.onPrimarySecondary,
        )
        Text(
            text = stringResource(R.string.discover_title),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimary,
        )
        SearchBox(onClick = onSearchClick, modifier = Modifier.padding(top = 20.dp))
    }
}

/** Beyaz, hap biçimli arama kutusu. Yazılmaz; dokununca Ara sekmesi açılır. */
@Composable
private fun SearchBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_nav_search),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.discover_search_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Yatay kaydırılan bölüm çipleri: "Tümü" ve her bölüm. */
@Composable
private fun DepartmentChips(
    departments: List<Department>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            SelectablePill(
                text = stringResource(R.string.discover_department_all),
                selected = selectedId == null,
                onClick = { onSelect(null) },
            )
        }
        items(departments, key = { it.id }) { department ->
            SelectablePill(
                text = departmentChipLabel(department.name),
                selected = department.id == selectedId,
                onClick = { onSelect(department.id) },
            )
        }
    }
}

/** Tek kartın içinde, aralarında ince çizgi olan hoca satırları (Figma "Hoca Satırı"). */
@Composable
private fun InstructorList(
    instructors: List<Instructor>,
    departments: List<Department>,
    onInstructorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val departmentNames = departments.associate { it.id to departmentChipLabel(it.name) }
    SevenStarsCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        instructors.forEachIndexed { index, instructor ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            InstructorRow(
                instructor = instructor,
                subtitle = instructor.departmentIds.firstNotNullOfOrNull { departmentNames[it] },
                onClick = { onInstructorClick(instructor.id) },
            )
        }
    }
}

@Composable
private fun InstructorRow(
    instructor: Instructor,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initialsOf(instructor.name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = instructor.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        StarScore(score = instructor.rating.overall)
    }
}

/** Seçili bölümde liste boşsa bölüm başlığının altında gösterilen kısa not. */
@Composable
private fun SectionEmptyHint(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.discover_section_empty),
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// --- Önizlemeler (örnek veriyle; Android Studio'da sağ panelde görünür) ----------------------------

private val previewDepartments = listOf(
    Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "Mühendislik"),
    Department("vcd", "Görsel İletişim Tasarımı Lisans Programı", "İletişim"),
)

private val previewState = DiscoverUiState(
    isRefreshing = false,
    hasCatalog = true,
    greetingName = "Deniz",
    departments = previewDepartments,
    popularCourses = listOf(
        Course(
            id = "cse-344", code = "CSE 344", nameTr = "Mobil Cihaz Uygulama Geliştirme", nameEn = null,
            credits = 3, ects = 6, departmentId = "bm", faculty = "Mühendislik", openThisTerm = true,
            rating = RatingSummary(overall = 5.6, count = 86),
        ),
        Course(
            id = "vcd-111", code = "VCD 111", nameTr = "Temel Tasarım", nameEn = null,
            credits = 3, ects = 5, departmentId = "vcd", faculty = "İletişim", openThisTerm = true,
            isElective = true, rating = RatingSummary(overall = 6.1, count = 142),
        ),
    ),
    topInstructors = listOf(
        Instructor("merve-caskurlu", "Merve Caşkurlu", departmentIds = listOf("vcd"), rating = RatingSummary(6.1, 40)),
        Instructor("can-aksoy", "Can Aksoy", departmentIds = listOf("bm"), rating = RatingSummary(5.8, 25)),
    ),
)

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun DiscoverContentPreview() {
    SevenStarsTheme {
        DiscoverContent(
            uiState = previewState,
            onSearchClick = {}, onDepartmentSelect = {}, onCourseClick = {}, onInstructorClick = {}, onRetry = {},
            onSeeAllCoursesClick = {}, onSeeAllInstructorsClick = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 500)
@Composable
private fun DiscoverLoadingPreview() {
    SevenStarsTheme {
        DiscoverContent(
            uiState = DiscoverUiState(),
            onSearchClick = {}, onDepartmentSelect = {}, onCourseClick = {}, onInstructorClick = {}, onRetry = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 500)
@Composable
private fun DiscoverErrorPreview() {
    SevenStarsTheme {
        DiscoverContent(
            uiState = DiscoverUiState(isRefreshing = false, error = AppError.NETWORK),
            onSearchClick = {}, onDepartmentSelect = {}, onCourseClick = {}, onInstructorClick = {}, onRetry = {},
        )
    }
}
