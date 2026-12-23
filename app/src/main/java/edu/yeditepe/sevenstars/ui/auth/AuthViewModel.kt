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

enum class AuthTab { SIGN_IN, SIGN_UP }

data class AuthUiState(
    val tab: AuthTab = AuthTab.SIGN_IN,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: AuthFieldError? = null,
    val emailError: AuthFieldError? = null,
    val passwordError: AuthFieldError? = null,
    val isLoading: Boolean = false,
)

/** Tek seferlik olaylar: gezinme ve snackbar. */
sealed interface AuthEvent {
    data object SignedIn : AuthEvent
    data object NeedsVerification : AuthEvent
    data class ShowError(val error: AppError) : AuthEvent
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    fun onTabSelect(tab: AuthTab) = _uiState.update {
        it.copy(tab = tab, nameError = null, emailError = null, passwordError = null)
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(displayName = value, nameError = null) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, emailError = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, passwordError = null) }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return
        val isSignUp = state.tab == AuthTab.SIGN_UP

        val nameError = if (isSignUp && state.displayName.isBlank()) AuthFieldError.REQUIRED else null
        val emailError = when {
            state.email.isBlank() -> AuthFieldError.REQUIRED
            !EmailRules.isStudentEmail(state.email) -> AuthFieldError.NOT_STUDENT_EMAIL
            else -> null
        }
        val passwordError = when {
            state.password.isEmpty() -> AuthFieldError.REQUIRED
            isSignUp && !EmailRules.isValidPassword(state.password) -> AuthFieldError.WEAK_PASSWORD
            else -> null
        }
        if (nameError != null || emailError != null || passwordError != null) {
            _uiState.update { it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = if (isSignUp) {
                authRepository.signUp(state.displayName, state.email, state.password)
            } else {
                authRepository.signIn(state.email, state.password)
            }
            _uiState.update { it.copy(isLoading = false) }
            when (result) {
                // Kayıttan sonra doğrulama maili gider; kullanıcı doğrulama ekranına geçer.
                is AppResult.Success ->
                    _events.send(if (isSignUp) AuthEvent.NeedsVerification else AuthEvent.SignedIn)
                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    private suspend fun handleError(error: AppError) {
        when (error) {
            // Oturum açık kalır; doğrulama ekranındaki butonlar kullanılabilir (FirebaseAuthRepository).
            AppError.EMAIL_NOT_VERIFIED -> _events.send(AuthEvent.NeedsVerification)
            AppError.NOT_STUDENT_EMAIL -> _uiState.update { it.copy(emailError = AuthFieldError.NOT_STUDENT_EMAIL) }
            AppError.EMAIL_IN_USE -> _uiState.update { it.copy(emailError = AuthFieldError.EMAIL_IN_USE) }
            AppError.WEAK_PASSWORD -> _uiState.update { it.copy(passwordError = AuthFieldError.WEAK_PASSWORD) }
            else -> _events.send(AuthEvent.ShowError(error))
        }
    }
}
