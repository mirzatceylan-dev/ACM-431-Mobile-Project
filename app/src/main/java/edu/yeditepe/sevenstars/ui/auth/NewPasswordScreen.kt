package edu.yeditepe.sevenstars.ui.auth

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.components.LabeledTextField
import edu.yeditepe.sevenstars.ui.components.PrimaryButton
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

@Immutable
data class NewPasswordUiState(
    val password: String = "",
    val passwordRepeat: String = "",
    val passwordError: AuthFieldError? = null,
    val passwordRepeatError: AuthFieldError? = null,
    val isLoading: Boolean = false,
)

/**
 * Yeni şifre belirleme (Figma "şifre belirleme 2"): sıfırlama bağlantısıyla uygulamaya dönen
 * kullanıcı yeni şifresini iki kez girer.
 *
 * Şimdilik yalnızca görünüm: ViewModel, rota ve Firebase bağlantısı Kişi 1'in uygulama içi
 * şifre sıfırlama fonksiyonu ve bağlantı (deep link) ayarı gelince eklenecek.
 */
@Composable
fun NewPasswordContent(
    uiState: NewPasswordUiState,
    onPasswordChange: (String) -> Unit,
    onPasswordRepeatChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primary,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
    ) { innerPadding ->
        AuthCardLayout(modifier = Modifier.padding(innerPadding)) {
            AuthPanelTitle(text = stringResource(R.string.reset_title), modifier = Modifier.fillMaxWidth())
            LabeledTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.new_password_label),
                placeholder = stringResource(R.string.auth_hint_password),
                supportingText = stringResource(R.string.auth_helper_password),
                errorText = uiState.passwordError?.let { stringResource(it.messageRes) },
                isPassword = true,
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            LabeledTextField(
                value = uiState.passwordRepeat,
                onValueChange = onPasswordRepeatChange,
                label = stringResource(R.string.new_password_repeat_label),
                placeholder = stringResource(R.string.auth_hint_password),
                errorText = uiState.passwordRepeatError?.let { stringResource(it.messageRes) },
                isPassword = true,
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            )
            PrimaryButton(
                text = stringResource(R.string.new_password_button),
                onClick = onSubmit,
                loading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun NewPasswordPreview() {
    SevenStarsTheme {
        NewPasswordContent(
            uiState = NewPasswordUiState(),
            onPasswordChange = {}, onPasswordRepeatChange = {}, onSubmit = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun NewPasswordErrorPreview() {
    SevenStarsTheme {
        NewPasswordContent(
            uiState = NewPasswordUiState(
                password = "1234",
                passwordRepeat = "12345",
                passwordError = AuthFieldError.WEAK_PASSWORD,
                passwordRepeatError = AuthFieldError.PASSWORD_MISMATCH,
            ),
            onPasswordChange = {}, onPasswordRepeatChange = {}, onSubmit = {},
        )
    }
}
