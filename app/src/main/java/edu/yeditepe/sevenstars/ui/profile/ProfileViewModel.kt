package edu.yeditepe.sevenstars.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.model.Course
import edu.yeditepe.sevenstars.domain.model.Review
import edu.yeditepe.sevenstars.domain.model.ReviewStatus
import edu.yeditepe.sevenstars.domain.model.UserProfile
import edu.yeditepe.sevenstars.domain.repository.AuthRepository
import edu.yeditepe.sevenstars.domain.repository.ReviewRepository
import edu.yeditepe.sevenstars.domain.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** İstatistik kutucuklarıyla seçilen alt bölüm (Figma'daki iki Profil çerçevesi). */
enum class ProfileSection { REVIEWS, FAVORITES }

/**
 * @param favoriteCourses Favori derslerin kartları. Ders bilgisi CatalogRepository'den (Kişi 2, görev 14)
 * gelecek; o hazır olana kadar liste boş kalır.
 */
data class ProfileUiState(
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val profile: UserProfile? = null,
    val section: ProfileSection = ProfileSection.REVIEWS,
    val reviews: List<Review> = emptyList(),
    val favoriteCourses: List<Course> = emptyList(),
)

sealed interface ProfileEvent {
    data object SignedOut : ProfileEvent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val reviewRepository: ReviewRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events: Flow<ProfileEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    /** Profil ve değerlendirmeleri dinler; hata durumunda "Tekrar dene" bunu yeniden çağırır. */
    fun load() {
        loadJob?.cancel()
        loadJob = combine(userRepository.observeProfile(), reviewRepository.observeMyReviews()) { profile, reviews ->
            profile to reviews.filter { it.status != ReviewStatus.REMOVED }
        }
            .onStart { _uiState.update { it.copy(isLoading = true, loadFailed = false) } }
            .onEach { (profile, reviews) ->
                _uiState.update {
                    it.copy(isLoading = false, loadFailed = profile == null, profile = profile, reviews = reviews)
                }
            }
            .catch { _uiState.update { it.copy(isLoading = false, loadFailed = true) } }
            .launchIn(viewModelScope)
    }

    fun onSectionSelect(section: ProfileSection) = _uiState.update { it.copy(section = section) }

    fun onSignOut() {
        viewModelScope.launch {
            loadJob?.cancel()
            authRepository.signOut()
            _events.send(ProfileEvent.SignedOut)
        }
    }
}
