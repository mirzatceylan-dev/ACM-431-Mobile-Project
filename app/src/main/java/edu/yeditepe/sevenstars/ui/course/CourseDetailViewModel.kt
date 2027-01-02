package edu.yeditepe.sevenstars.ui.course

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.repository.CatalogRepository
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
 * Ders detay ekranının durumu.
 *
 * @param isLoading İlk ders bilgisi henüz gelmedi.
 * @param course Ders; yükleme bittiği halde null ise ders bulunamadı demektir.
 * @param departmentName Dersin bölümünün tam adı.
 * @param instructors Dersi verenler (sıralı).
 * @param reviews Yorumlar; gelene kadar null.
 * @param reviewsFailed Yorumlar okunamadı (ders bilgisi yine de gösterilir).
 */
data class CourseDetailUiState(
    val isLoading: Boolean = true,
    val course: Course? = null,
    val departmentName: String? = null,
    val instructors: List<CourseInstructor> = emptyList(),
    val reviews: List<CourseReview>? = null,
    val reviewsFailed: Boolean = false,
) {
    /** Kullanıcının bu derse yazdığı yorum (varsa); alttaki düğme buna göre "Değerlendirmeni düzenle" olur. */
    val myReview: CourseReview? get() = reviews?.firstOrNull { it.review.isMine }
}

/** Tek seferlik olaylar (ekranda geçici mesaj olarak gösterilir). */
sealed interface CourseDetailEvent {
    data class ActionFailed(val error: AppError) : CourseDetailEvent
}

@HiltViewModel
class CourseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val reviewRepository: ReviewRepository,
) : ViewModel() {

    /** Rota `course/{courseId}` ile açıldığı için kimlik SavedStateHandle'dan gelir. */
    val courseId: String = checkNotNull(savedStateHandle[Routes.ARG_COURSE_ID]) { "courseId rota argümanı yok" }

    private val _uiState = MutableStateFlow(CourseDetailUiState())
    val uiState: StateFlow<CourseDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<CourseDetailEvent>(Channel.BUFFERED)
    val events: Flow<CourseDetailEvent> = _events.receiveAsFlow()

    private sealed interface ReviewsResult {
        data object Loading : ReviewsResult
        data object Failed : ReviewsResult
        data class Loaded(val items: List<Review>) : ReviewsResult
    }

    init {
        val reviews = reviewRepository.observeCourseReviews(courseId, ReviewSort.NEWEST)
            .map<List<Review>, ReviewsResult> { ReviewsResult.Loaded(it) }
            .onStart { emit(ReviewsResult.Loading) }
            .catch { emit(ReviewsResult.Failed) }

        combine(
            catalogRepository.observeCourse(courseId),
            catalogRepository.observeOfferingsForCourse(courseId),
            catalogRepository.observeTopInstructors(INSTRUCTOR_LIMIT),
            catalogRepository.observeDepartments(),
            reviews,
        ) { course, offerings, instructors, departments, reviewsResult ->
            CourseDetailUiState(
                isLoading = false,
                course = course,
                departmentName = departments.firstOrNull { it.id == course?.departmentId }?.name,
                instructors = buildCourseInstructors(offerings, instructors),
                reviews = (reviewsResult as? ReviewsResult.Loaded)?.let { buildCourseReviews(it.items, instructors) },
                reviewsFailed = reviewsResult is ReviewsResult.Failed,
            )
        }
            .onEach { _uiState.value = it }
            .catch { _uiState.value = CourseDetailUiState(isLoading = false) }
            .launchIn(viewModelScope)
    }

    /** "Faydalı" oyunu açar/kapatır; başarısız olursa ekrana hata olayı gider. */
    fun onHelpfulClick(reviewId: String) {
        viewModelScope.launch {
            val result = reviewRepository.toggleHelpful(reviewId)
            if (result is AppResult.Failure) _events.send(CourseDetailEvent.ActionFailed(result.error))
        }
    }

    private companion object {
        /** Hoca adlarını eşlemek için tüm hocalar okunur (bu projede ~100). */
        const val INSTRUCTOR_LIMIT = 500
    }
}
