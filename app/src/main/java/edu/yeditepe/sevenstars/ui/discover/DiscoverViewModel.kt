package edu.yeditepe.sevenstars.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Department
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.repository.CatalogRepository
import edu.yeditepe.sevenstars.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Keşfet ekranının durumu.
 *
 * @param isRefreshing Katalog sunucudan tazeleniyor.
 * @param hasCatalog Yerel önbellekte en az bir ders var (ekran içeriği gösterilebilir).
 * @param error Son tazelemenin hatası. Önbellekte veri varsa ekranda gösterilmez, eski liste görünür.
 * @param greetingName Selamlamadaki ad; bilinmiyorsa null ("Merhaba").
 * @param selectedDepartmentId Seçili bölüm çipi; null ise "Tümü".
 */
data class DiscoverUiState(
    val isRefreshing: Boolean = true,
    val hasCatalog: Boolean = false,
    val error: AppError? = null,
    val greetingName: String? = null,
    val departments: List<Department> = emptyList(),
    val selectedDepartmentId: String? = null,
    val popularCourses: List<Course> = emptyList(),
    val topInstructors: List<Instructor> = emptyList(),
)

@HiltViewModel
class DiscoverViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private val selectedDepartmentId = MutableStateFlow<String?>(null)

    init {
        observeCatalog()
        userRepository.observeProfile()
            .map { firstName(it?.displayName) }
            .catch { emit(null) }
            .onEach { name -> _uiState.update { it.copy(greetingName = name) } }
            .launchIn(viewModelScope)
        refresh()
    }

    /** Katalogu sunucudan tazeler; "Tekrar dene" de bunu çağırır. Hata olursa eski önbellek ekranda kalır. */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            val result = catalogRepository.refresh()
            _uiState.update {
                it.copy(isRefreshing = false, error = (result as? AppResult.Failure)?.error)
            }
        }
    }

    /** Bölüm çipine dokunuldu; null "Tümü" demektir. */
    fun onDepartmentSelect(departmentId: String?) {
        selectedDepartmentId.value = departmentId
    }

    /** Önbellekteki katalog değiştikçe (ilk açılış, tazeleme, bölüm seçimi) ekran durumunu günceller. */
    private fun observeCatalog() {
        combine(
            catalogRepository.observeDepartments(),
            catalogRepository.observePopularCourses(CATALOG_LIMIT),
            catalogRepository.observeTopInstructors(CATALOG_LIMIT),
            selectedDepartmentId,
        ) { departments, courses, instructors, selected ->
            CatalogSlice(departments, courses, instructors, selected)
        }
            .onEach { slice ->
                _uiState.update {
                    it.copy(
                        hasCatalog = slice.courses.isNotEmpty(),
                        departments = slice.departments,
                        selectedDepartmentId = slice.selectedDepartmentId,
                        popularCourses = selectPopularCourses(slice.courses, slice.selectedDepartmentId),
                        topInstructors = selectTopInstructors(slice.instructors, slice.selectedDepartmentId),
                    )
                }
            }
            .catch { _uiState.update { it.copy(isRefreshing = false, error = AppError.UNKNOWN) } }
            .launchIn(viewModelScope)
    }

    private data class CatalogSlice(
        val departments: List<Department>,
        val courses: List<Course>,
        val instructors: List<Instructor>,
        val selectedDepartmentId: String?,
    )

    private companion object {
        /** Bölüme göre süzme bellekte yapıldığı için önce tüm katalog (bu projede ~70 ders) çekilir. */
        const val CATALOG_LIMIT = 200
    }
}
