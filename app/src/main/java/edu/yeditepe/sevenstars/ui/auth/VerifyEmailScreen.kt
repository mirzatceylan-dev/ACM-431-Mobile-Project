package edu.yeditepe.sevenstars.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.yeditepe.sevenstars.R
import edu.yeditepe.sevenstars.ui.components.CircleBackButton
import edu.yeditepe.sevenstars.ui.components.InfoBanner
import edu.yeditepe.sevenstars.ui.components.PrimaryButton
import edu.yeditepe.sevenstars.ui.components.SecondaryButton
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

/** E-posta doğrulama ekranı (7stars-tasarim/02-eposta-dogrula). */
@Composable
fun VerifyEmailScreen(
    onVerified: () -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VerifyEmailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    BackHandler(onBack = viewModel::onLeave)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                VerifyEmailEvent.Verified -> onVerified()
                VerifyEmailEvent.SignedOut -> onSignedOut()
                VerifyEmailEvent.NotVerifiedYet ->
                    snackbarHostState.showSnackbar(resources.getString(R.string.verify_not_verified_yet))
                VerifyEmailEvent.Resent ->
                    snackbarHostState.showSnackbar(resources.getString(R.string.verify_resent))
                is VerifyEmailEvent.ShowError ->
                    snackbarHostState.showSnackbar(resources.getString(event.error.toAuthMessageRes()))
            }
        }
    }

    VerifyEmailContent(
        uiState = uiState,
        onBack = viewModel::onLeave,
        onVerifiedClick = viewModel::onVerifiedClick,
        onResendClick = viewModel::onResendClick,
        onUseDifferentEmail = viewModel::onLeave,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun VerifyEmailContent(
    uiState: VerifyEmailUiState,
    onBack: () -> Unit,
    onVerifiedClick: () -> Unit,
    onResendClick: () -> Unit,
    onUseDifferentEmail: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val busy = uiState.isChecking || uiState.isResending

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            CircleBackButton(onClick = onBack, modifier = Modifier.align(Alignment.Start))
            Spacer(Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mail),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(36.dp),
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.verify_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.verify_body, uiState.email),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            InfoBanner(text = stringResource(R.string.verify_spam_hint), modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.verify_button_done),
                onClick = onVerifiedClick,
                loading = uiState.isChecking,
                enabled = !uiState.isResending,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            SecondaryButton(
                text = stringResource(R.string.verify_button_resend),
                onClick = onResendClick,
                loading = uiState.isResending,
                enabled = !uiState.isChecking,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onUseDifferentEmail, enabled = !busy) {
                Text(
                    text = stringResource(R.string.verify_use_different_email),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun VerifyEmailPreview() {
    SevenStarsTheme {
        VerifyEmailContent(
            uiState = VerifyEmailUiState(email = "ad.soyad@std.yeditepe.edu.tr"),
            onBack = {}, onVerifiedClick = {}, onResendClick = {}, onUseDifferentEmail = {},
        )
    }
}
