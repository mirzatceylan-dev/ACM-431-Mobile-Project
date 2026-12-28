package edu.yeditepe.sevenstars.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.repository.CatalogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import java.text.Collator
import java.util.Locale
import javax.inject.Inject

/**
 * Ara ekranının durumu.
 *
 * @param results Aramaya uyan dersler; ilk sonuç gelene kadar null.
 * @param departments Bölüm seçim penceresi için tüm bölümler.
 * @param instructors Hoca seçim penceresi için tüm hocalar (ada göre sıralı).
 */
data class SearchUiState(
    val filters: SearchFilters = SearchFilters(),
    val results: List<Course>? = null,
    val departments: List<Department> = emptyList(),
    val instructors: List<Instructor> = emptyList(),
) {
    /** Fakülte seçim penceresindeki fakülteler (bölümlerden türetilir), ada göre sıralı. */
    val faculties: List<String>
        get() = departments.map { it.faculty }.filter { it.isNotBlank() }.distinct().sortedWith(TURKISH_COLLATOR)
}

private val TURKISH_COLLATOR: Collator = Collator.getInstance(Locale.forLanguageTag("tr-TR"))

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val filters = MutableStateFlow(SearchFilters())

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        // Kullanıcı yazarken her harfte sorgu atılmasın diye metin varsa kısa süre beklenir;
        // metin boşsa ve filtre değişince sonuç hemen güncellenir.
        val results = filters
            .debounce { if (it.query.isBlank()) 0L else QUERY_DEBOUNCE_MILLIS }
            .distinctUntilChanged()
            .flatMapLatest { catalogRepository.observeCourses(it.toCourseFilter()) }

        combine(
            filters,
            results,
            catalogRepository.observeDepartments(),
            catalogRepository.observeTopInstructors(INSTRUCTOR_LIMIT),
        ) { currentFilters, courses, departments, instructors ->
            SearchUiState(
                filters = currentFilters,
                results = courses,
                departments = departments,
                instructors = instructors.sortedWith { a, b -> TURKISH_COLLATOR.compare(a.name, b.name) },
            )
        }
            .onEach { _uiState.value = it }
            .catch { _uiState.update { state -> state.copy(results = emptyList()) } }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(query: String) = filters.update { it.copy(query = query) }

    fun onClearQuery() = filters.update { it.copy(query = "") }

    fun onToggleOpenThisTerm() = filters.update { it.copy(openThisTermOnly = !it.openThisTermOnly) }

    fun onToggleMinRating() = filters.update { it.copy(minRatingOn = !it.minRatingOn) }

    /** Seçim penceresinden gelir; null "Tümü" (filtreyi kaldır) demektir. */
    fun onDepartmentSelect(departmentId: String?) = filters.update { it.copy(departmentId = departmentId) }

    fun onFacultySelect(faculty: String?) = filters.update { it.copy(faculty = faculty) }

    fun onInstructorSelect(instructorId: String?) = filters.update { it.copy(instructorId = instructorId) }

    private companion object {
        const val QUERY_DEBOUNCE_MILLIS = 250L

        /** Hoca seçim penceresi için tüm hocalar çekilir (bu projede ~100). */
        const val INSTRUCTOR_LIMIT = 500
    }
}
