package edu.yeditepe.sevenstars.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VerifyEmailUiState(
    val email: String = "",
    val isChecking: Boolean = false,
    val isResending: Boolean = false,
)

sealed interface VerifyEmailEvent {
    data object Verified : VerifyEmailEvent
    data object NotVerifiedYet : VerifyEmailEvent
    data object Resent : VerifyEmailEvent
    data object SignedOut : VerifyEmailEvent
    data class ShowError(val error: AppError) : VerifyEmailEvent
}

@HiltViewModel
class VerifyEmailViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifyEmailUiState())
    val uiState: StateFlow<VerifyEmailUiState> = _uiState.asStateFlow()

    private val _events = Channel<VerifyEmailEvent>(Channel.BUFFERED)
    val events: Flow<VerifyEmailEvent> = _events.receiveAsFlow()

    init {
        // Kayıt veya doğrulanmamış girişten sonra oturum açık kalır; mail oradan okunur.
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _uiState.update { it.copy(email = user?.email.orEmpty()) }
            }
        }
    }

    /** "Doğruladım, devam et" */
    fun onVerifiedClick() {
        if (_uiState.value.isChecking) return
        _uiState.update { it.copy(isChecking = true) }
        viewModelScope.launch {
            val result = authRepository.refreshVerificationStatus()
            _uiState.update { it.copy(isChecking = false) }
            _events.send(
                when (result) {
                    is AppResult.Success ->
                        if (result.data) VerifyEmailEvent.Verified else VerifyEmailEvent.NotVerifiedYet
                    is AppResult.Failure -> VerifyEmailEvent.ShowError(result.error)
                },
            )
        }
    }

    /** "Tekrar gönder" */
    fun onResendClick() {
        if (_uiState.value.isResending) return
        _uiState.update { it.copy(isResending = true) }
        viewModelScope.launch {
            val result = authRepository.resendVerificationEmail()
            _uiState.update { it.copy(isResending = false) }
            _events.send(
                when (result) {
                    is AppResult.Success -> VerifyEmailEvent.Resent
                    is AppResult.Failure -> VerifyEmailEvent.ShowError(result.error)
                },
            )
        }
    }

    /** Geri ve "Farklı bir e-posta kullan": doğrulanmamış oturum kapatılır, giriş ekranına dönülür. */
    fun onLeave() {
        viewModelScope.launch {
            authRepository.signOut()
            _events.send(VerifyEmailEvent.SignedOut)
        }
    }
}
