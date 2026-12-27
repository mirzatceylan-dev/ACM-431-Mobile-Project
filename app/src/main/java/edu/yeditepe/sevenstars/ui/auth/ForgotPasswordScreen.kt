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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.components.LabeledTextField
import edu.yeditepe.sevenstars.ui.components.PrimaryButton
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/**
 * Şifre sıfırlama: e-posta girilir, sıfırlama bağlantısı gönderilir.
 * Yeni şifre Firebase'in tarayıcıda açılan sayfasında belirlenir; bağlantı gidince
 * [onEmailSent] ile giriş ekranına dönülür, bilgi mesajını giriş ekranı gösterir.
 * Tasarım: Figma "şifre belirleme" çerçevesi.
 */
@Composable
fun ForgotPasswordScreen(
    onEmailSent: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ForgotPasswordEvent.Sent -> onEmailSent()
                is ForgotPasswordEvent.ShowError ->
                    snackbarHostState.showSnackbar(resources.getString(event.error.toAuthMessageRes()))
            }
        }
    }

    ForgotPasswordContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onSubmit = viewModel::onSubmit,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun ForgotPasswordContent(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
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
                value = uiState.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.reset_label_email),
                errorText = uiState.emailError?.let { stringResource(it.messageRes) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            )
            PrimaryButton(
                text = stringResource(R.string.reset_button_send),
                onClick = onSubmit,
                loading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun ForgotPasswordPreview() {
    SevenStarsTheme {
        ForgotPasswordContent(uiState = ForgotPasswordUiState(), onEmailChange = {}, onSubmit = {})
    }
}
