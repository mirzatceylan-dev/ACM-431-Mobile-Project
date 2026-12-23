package edu.yeditepe.sevenstars.ui.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.components.LabeledTextField
import edu.yeditepe.sevenstars.ui.components.PrimaryButton
import edu.yeditepe.sevenstars.ui.components.SegmentedTabs
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/** Giriş / Kayıt ekranı (7stars-tasarim/01-giris, 01-1-kayit). */
@Composable
fun AuthScreen(
    onSignedIn: () -> Unit,
    onNeedsVerification: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AuthEvent.SignedIn -> onSignedIn()
                AuthEvent.NeedsVerification -> onNeedsVerification()
                is AuthEvent.ShowError ->
                    snackbarHostState.showSnackbar(resources.getString(event.error.toAuthMessageRes()))
            }
        }
    }

    AuthContent(
        uiState = uiState,
        onTabSelect = viewModel::onTabSelect,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::onSubmit,
        onForgotPassword = onForgotPassword,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun AuthContent(
    uiState: AuthUiState,
    onTabSelect: (AuthTab) -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val isSignUp = uiState.tab == AuthTab.SIGN_UP

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primary,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
    ) { innerPadding ->
        AuthCardLayout(modifier = Modifier.padding(innerPadding)) {
            Text(
                text = stringResource(if (isSignUp) R.string.auth_title_sign_up else R.string.auth_title_sign_in),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(20.dp))
            SegmentedTabs(
                options = listOf(stringResource(R.string.auth_tab_sign_in), stringResource(R.string.auth_tab_sign_up)),
                selectedIndex = uiState.tab.ordinal,
                onSelect = { onTabSelect(AuthTab.entries[it]) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))

            if (isSignUp) {
                LabeledTextField(
                    value = uiState.displayName,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.auth_label_name),
                    errorText = uiState.nameError?.let { stringResource(it.messageRes) },
                    enabled = !uiState.isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )
                Spacer(Modifier.height(20.dp))
            }

            LabeledTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.auth_label_email),
                placeholder = stringResource(R.string.auth_hint_email),
                supportingText = stringResource(R.string.auth_helper_email),
                errorText = uiState.emailError?.let { stringResource(it.messageRes) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(20.dp))
            LabeledTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.auth_label_password),
                placeholder = stringResource(R.string.auth_hint_password),
                supportingText = stringResource(R.string.auth_helper_password),
                errorText = uiState.passwordError?.let { stringResource(it.messageRes) },
                isPassword = true,
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(if (isSignUp) R.string.auth_button_sign_up else R.string.auth_button_sign_in),
                onClick = onSubmit,
                loading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )

            if (!isSignUp) {
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(onClick = onForgotPassword, enabled = !uiState.isLoading) {
                        Text(
                            text = stringResource(R.string.auth_forgot_password),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Spacer(Modifier.height(20.dp))
            }

            Text(
                text = stringResource(R.string.auth_domain_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun AuthSignInPreview() {
    SevenStarsTheme {
        AuthContent(
            uiState = AuthUiState(),
            onTabSelect = {}, onNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onSubmit = {}, onForgotPassword = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AuthSignUpPreview() {
    SevenStarsTheme {
        AuthContent(
            uiState = AuthUiState(tab = AuthTab.SIGN_UP, emailError = AuthFieldError.NOT_STUDENT_EMAIL),
            onTabSelect = {}, onNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onSubmit = {}, onForgotPassword = {},
        )
    }
}
