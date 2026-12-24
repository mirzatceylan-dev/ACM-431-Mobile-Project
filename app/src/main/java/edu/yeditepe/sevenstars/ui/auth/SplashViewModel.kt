package edu.yeditepe.sevenstars.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Açılış ekranından sonra gidilecek yer. */
enum class SplashDestination {
    /** Oturum açık ve e-posta doğrulanmış: Keşfet. */
    HOME,

    /** Oturum yok ya da e-posta doğrulanmamış: Giriş. */
    AUTH,
}

/**
 * Açılışta kayıtlı oturumu bir kez kontrol eder. Ayrı bir bekleme süresi yoktur;
 * karar verilir verilmez [destination] dolar.
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val user = runCatching { authRepository.currentUser.first() }.getOrNull()
            _destination.value = if (user?.isEmailVerified == true) SplashDestination.HOME else SplashDestination.AUTH
        }
    }
}
