package edu.yeditepe.sevenstars.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.yeditepe.sevenstars.domain.model.AppError
import edu.yeditepe.sevenstars.domain.model.AppResult
import edu.yeditepe.sevenstars.domain.model.EmailRules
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

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: AuthFieldError? = null,
    val isLoading: Boolean = false,
)

sealed interface ForgotPasswordEvent {
    data object Sent : ForgotPasswordEvent
    data class ShowError(val error: AppError) : ForgotPasswordEvent
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val _events = Channel<ForgotPasswordEvent>(Channel.BUFFERED)
    val events: Flow<ForgotPasswordEvent> = _events.receiveAsFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, emailError = null) }

    /** "E-posta Gönder". Kayıtlı olmayan mail için de başarılı döner (FirebaseAuthRepository). */
    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return
        val emailError = when {
            state.email.isBlank() -> AuthFieldError.REQUIRED
            !EmailRules.isStudentEmail(state.email) -> AuthFieldError.NOT_STUDENT_EMAIL
            else -> null
        }
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = authRepository.sendPasswordReset(state.email)
            _uiState.update { it.copy(isLoading = false) }
            when (result) {
                is AppResult.Success -> _events.send(ForgotPasswordEvent.Sent)
                is AppResult.Failure ->
                    if (result.error == AppError.NOT_STUDENT_EMAIL) {
                        _uiState.update { it.copy(emailError = AuthFieldError.NOT_STUDENT_EMAIL) }
                    } else {
                        _events.send(ForgotPasswordEvent.ShowError(result.error))
                    }
            }
        }
    }
}
