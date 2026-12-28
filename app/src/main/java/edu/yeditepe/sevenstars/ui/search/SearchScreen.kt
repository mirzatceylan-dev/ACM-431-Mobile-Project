package edu.yeditepe.sevenstars.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.RatingSummary
import edu.yeditepe.sevenstars.ui.components.CourseCard
import edu.yeditepe.sevenstars.ui.components.EmptyContent
import edu.yeditepe.sevenstars.ui.components.SelectablePill
import edu.yeditepe.sevenstars.ui.discover.departmentChipLabel
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Ara (Figma: 04 · Ara). Beyaz başlıkta "Ara" ve arama kutusu, altında filtre çipleri;
 * gri zeminde sonuç sayısı ve ders kartları.
 *
 * Bölüm, Hoca ve Fakülte çiplerine dokununca seçim penceresi açılır. Bu pencerelerin tasarımı
 * yok; Material 3 alt pencere ile sade yapıldı.
 */
@Composable
fun SearchScreen(
    onCourseClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    SearchContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::onClearQuery,
        onToggleOpenThisTerm = viewModel::onToggleOpenThisTerm,
        onToggleMinRating = viewModel::onToggleMinRating,
        onDepartmentSelect = viewModel::onDepartmentSelect,
        onFacultySelect = viewModel::onFacultySelect,
        onInstructorSelect = viewModel::onInstructorSelect,
        onCourseClick = onCourseClick,
        modifier = modifier,
    )
}

/** Hangi filtrenin seçim penceresi açık. */
private enum class FilterKind { DEPARTMENT, INSTRUCTOR, FACULTY }

private data class PickerOption(val id: String, val label: String)

/** Ekranın ViewModel'den bağımsız hali (Preview ve UI testi için). */
@Composable
fun SearchContent(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onToggleOpenThisTerm: () -> Unit,
    onToggleMinRating: () -> Unit,
    onDepartmentSelect: (String?) -> Unit,
    onFacultySelect: (String?) -> Unit,
    onInstructorSelect: (String?) -> Unit,
    onCourseClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var openSheet by remember { mutableStateOf<FilterKind?>(null) }
    val filters = uiState.filters

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SearchHeader(
            query = filters.query,
            filters = filters,
            departmentLabel = uiState.departments.firstOrNull { it.id == filters.departmentId }
                ?.let { departmentChipLabel(it.name) },
            instructorLabel = uiState.instructors.firstOrNull { it.id == filters.instructorId }?.name,
            facultyLabel = filters.faculty?.let(::facultyChipLabel),
            onQueryChange = onQueryChange,
            onClearQuery = onClearQuery,
            onToggleOpenThisTerm = onToggleOpenThisTerm,
            onToggleMinRating = onToggleMinRating,
            onOpenPicker = { openSheet = it },
        )
        val results = uiState.results
        when {
            // İlk sonuç henüz gelmedi (Room'dan okuma milisaniyeler sürer)
            results == null -> Box(modifier = Modifier.weight(1f))
            results.isEmpty() -> Box(modifier = Modifier.weight(1f)) {
                EmptyContent(
                    message = stringResource(
                        if (filters.hasActiveFilters) R.string.search_no_results else R.string.search_no_courses,
                    ),
                )
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.search_result_count, results.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(results, key = { it.id }) { course ->
                    CourseCard(course = course, onClick = { onCourseClick(course.id) })
                }
            }
        }
    }

    when (openSheet) {
        FilterKind.DEPARTMENT -> FilterPickerSheet(
            title = stringResource(R.string.search_picker_department),
            options = uiState.departments.map { PickerOption(it.id, departmentChipLabel(it.name)) },
            selectedId = filters.departmentId,
            onSelect = { onDepartmentSelect(it); openSheet = null },
            onDismiss = { openSheet = null },
        )
        FilterKind.INSTRUCTOR -> FilterPickerSheet(
            title = stringResource(R.string.search_picker_instructor),
            options = uiState.instructors.map { PickerOption(it.id, it.name) },
            selectedId = filters.instructorId,
            onSelect = { onInstructorSelect(it); openSheet = null },
            onDismiss = { openSheet = null },
        )
        FilterKind.FACULTY -> FilterPickerSheet(
            title = stringResource(R.string.search_picker_faculty),
            options = uiState.faculties.map { PickerOption(it, facultyChipLabel(it)) },
            selectedId = filters.faculty,
            onSelect = { onFacultySelect(it); openSheet = null },
            onDismiss = { openSheet = null },
        )
        null -> Unit
    }
}

/** Beyaz başlık alanı: "Ara" + arama kutusu ve altında filtre çipleri. */
@Composable
private fun SearchHeader(
    query: String,
    filters: SearchFilters,
    departmentLabel: String?,
    instructorLabel: String?,
    facultyLabel: String?,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onToggleOpenThisTerm: () -> Unit,
    onToggleMinRating: () -> Unit,
    onOpenPicker: (FilterKind) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.search_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                SearchField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onClear = onClearQuery,
                    modifier = Modifier.weight(1f),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SelectablePill(
                    text = stringResource(R.string.search_filter_open_term),
                    selected = filters.openThisTermOnly,
                    onClick = onToggleOpenThisTerm,
                )
                SelectablePill(
                    text = departmentLabel ?: stringResource(R.string.search_filter_department),
                    selected = filters.departmentId != null,
                    onClick = { onOpenPicker(FilterKind.DEPARTMENT) },
                )
                SelectablePill(
                    text = instructorLabel ?: stringResource(R.string.search_filter_instructor),
                    selected = filters.instructorId != null,
                    onClick = { onOpenPicker(FilterKind.INSTRUCTOR) },
                )
                SelectablePill(
                    text = facultyLabel ?: stringResource(R.string.search_filter_faculty),
                    selected = filters.faculty != null,
                    onClick = { onOpenPicker(FilterKind.FACULTY) },
                )
                SelectablePill(
                    text = stringResource(R.string.search_filter_min_rating),
                    selected = filters.minRatingOn,
                    onClick = onToggleMinRating,
                )
            }
        }
    }
}

/** Lacivert çerçeveli arama kutusu: simge, yazı alanı ve metin varken temizle (X) düğmesi. */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .border(2.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_nav_search),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = secondary,
        )
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = secondary,
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                painter = painterResource(R.drawable.ic_search_clear),
                contentDescription = stringResource(R.string.search_clear),
                modifier = Modifier.size(24.dp).clip(CircleShape).clickable(onClick = onClear),
                tint = secondary,
            )
        }
    }
}

/** Seçenek listesi olan alt pencere. İlk satır "Tümü": filtreyi kaldırır. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterPickerSheet(
    title: String,
    options: List<PickerOption>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                PickerRow(
                    label = stringResource(R.string.search_picker_all),
                    selected = selectedId == null,
                    onClick = { onSelect(null) },
                )
            }
            items(options, key = { it.id }) { option ->
                PickerRow(
                    label = option.label,
                    selected = option.id == selectedId,
                    onClick = { onSelect(option.id) },
                )
            }
        }
    }
}

@Composable
private fun PickerRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

// --- Önizlemeler (örnek veriyle) --------------------------------------------------------------------

private val previewDepartments = listOf(
    Department("bm", "Bilgisayar Mühendisliği Lisans Programı", "Mühendislik ve Doğa Bilimleri Fakültesi"),
    Department("vcd", "Görsel İletişim Tasarımı Lisans Programı", "İletişim Fakültesi"),
)

private fun previewCourse(id: String, code: String, name: String, overall: Double?, count: Int) = Course(
    id = id, code = code, nameTr = name, nameEn = null, credits = 3, ects = 6, departmentId = "bm",
    faculty = "Mühendislik ve Doğa Bilimleri Fakültesi", openThisTerm = true, isElective = true,
    rating = RatingSummary(overall, count),
)

private val previewState = SearchUiState(
    filters = SearchFilters(query = "mobil", openThisTermOnly = true),
    results = listOf(
        previewCourse("cse-344", "CSE 344", "Mobil Cihaz Uygulama Geliştirme", 5.6, 86),
        previewCourse("cse-476", "CSE 476", "Mobil ve Kablosuz Ağlar", 4.9, 31),
        previewCourse("mis-312", "MIS 312", "Mobil Ticaret", 5.2, 18),
    ),
    departments = previewDepartments,
    instructors = listOf(Instructor("can-aksoy", "Can Aksoy", departmentIds = listOf("bm"))),
)

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun SearchContentPreview() {
    SevenStarsTheme {
        SearchContent(
            uiState = previewState,
            onQueryChange = {}, onClearQuery = {}, onToggleOpenThisTerm = {}, onToggleMinRating = {},
            onDepartmentSelect = {}, onFacultySelect = {}, onInstructorSelect = {}, onCourseClick = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 500)
@Composable
private fun SearchNoResultsPreview() {
    SevenStarsTheme {
        SearchContent(
            uiState = previewState.copy(results = emptyList()),
            onQueryChange = {}, onClearQuery = {}, onToggleOpenThisTerm = {}, onToggleMinRating = {},
            onDepartmentSelect = {}, onFacultySelect = {}, onInstructorSelect = {}, onCourseClick = {},
        )
    }
}
