package edu.yeditepe.sevenstars.ui.instructor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Instructor
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.repository.CatalogRepository
import edu.yeditepe.sevenstars.domain.repository.CourseFilter
import edu.yeditepe.sevenstars.domain.repository.ReviewRepository
import edu.yeditepe.sevenstars.domain.repository.ReviewSort
import edu.yeditepe.sevenstars.ui.navigation.Routes
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Hoca detay ekranının durumu.
 *
 * @param isLoading İlk hoca bilgisi henüz gelmedi.
 * @param instructor Hoca; yükleme bittiği halde null ise hoca bulunamadı demektir.
 * @param departmentsLabel Hocanın ders verdiği bölümler ("Bilgisayar Mühendisliği, Görsel İletişim Tasarımı").
 * @param courses Hocanın verdiği dersler (sıralı).
 * @param reviews Son yorumlar; gelene kadar null.
 * @param reviewsFailed Yorumlar okunamadı (hoca bilgisi yine de gösterilir).
 */
data class InstructorDetailUiState(
    val isLoading: Boolean = true,
    val instructor: Instructor? = null,
    val departmentsLabel: String? = null,
    val courses: List<InstructorCourse> = emptyList(),
    val reviews: List<InstructorReview>? = null,
    val reviewsFailed: Boolean = false,
)

/** Tek seferlik olaylar (ekranda geçici mesaj olarak gösterilir). */
sealed interface InstructorDetailEvent {
    data class ActionFailed(val error: AppError) : InstructorDetailEvent
}

@HiltViewModel
class InstructorDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val reviewRepository: ReviewRepository,
) : ViewModel() {

    /** Rota `instructor/{instructorId}` ile açıldığı için kimlik SavedStateHandle'dan gelir. */
    val instructorId: String =
        checkNotNull(savedStateHandle[Routes.ARG_INSTRUCTOR_ID]) { "instructorId rota argümanı yok" }

    private val _uiState = MutableStateFlow(InstructorDetailUiState())
    val uiState: StateFlow<InstructorDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<InstructorDetailEvent>(Channel.BUFFERED)
    val events: Flow<InstructorDetailEvent> = _events.receiveAsFlow()

    private sealed interface ReviewsResult {
        data object Loading : ReviewsResult
        data object Failed : ReviewsResult
        data class Loaded(val items: List<Review>) : ReviewsResult
    }

    init {
        val reviews = reviewRepository.observeInstructorReviews(instructorId, ReviewSort.NEWEST)
            .map<List<Review>, ReviewsResult> { ReviewsResult.Loaded(it) }
            .onStart { emit(ReviewsResult.Loading) }
            .catch { emit(ReviewsResult.Failed) }

        combine(
            catalogRepository.observeInstructor(instructorId),
            catalogRepository.observeOfferingsForInstructor(instructorId),
            catalogRepository.observeCourses(CourseFilter(instructorId = instructorId)),
            catalogRepository.observeDepartments(),
            reviews,
        ) { instructor, offerings, courses, departments, reviewsResult ->
            InstructorDetailUiState(
                isLoading = false,
                instructor = instructor,
                departmentsLabel = instructor?.let { instructorDepartmentsLabel(it.departmentIds, departments) },
                courses = buildInstructorCourses(offerings, courses),
                reviews = (reviewsResult as? ReviewsResult.Loaded)?.let { buildInstructorReviews(it.items, courses) },
                reviewsFailed = reviewsResult is ReviewsResult.Failed,
            )
        }
            .onEach { _uiState.value = it }
            .catch { _uiState.value = InstructorDetailUiState(isLoading = false) }
            .launchIn(viewModelScope)
    }

    /** "Faydalı" oyunu açar/kapatır; başarısız olursa ekrana hata olayı gider. */
    fun onHelpfulClick(reviewId: String) {
        viewModelScope.launch {
            val result = reviewRepository.toggleHelpful(reviewId)
            if (result is AppResult.Failure) _events.send(InstructorDetailEvent.ActionFailed(result.error))
        }
    }
}
