package com.footrel.app.ui.auth

import com.footrel.app.ui.components.SocialOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.ui.components.AuthTextField
import com.footrel.app.ui.components.PasswordField
import com.footrel.app.ui.components.PrimaryButton
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onAuthenticated: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val socialUnavailable = stringResource(R.string.social_unavailable)

    // Frontend only: social sign-in is not connected yet, so tell the user instead of failing silently.
    fun onSocialClick() {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(socialUnavailable)
        }
    }

    LaunchedEffect(state.user) {
        state.user?.let(onAuthenticated)
    }

    state.reset?.let { ResetDialog(it, viewModel) }

    AuthLayout(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
        onBack = onBack,
        snackbarHost = { SnackbarHost(snackbar) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AuthTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.field_identifier),
                error = state.emailError?.message(),
                keyboardType = KeyboardType.Email,
            )
            PasswordField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.field_password),
                error = state.passwordError?.message(),
                imeAction = ImeAction.Done,
                onDone = viewModel::submit,
            )
        }
        TextButton(onClick = viewModel::openReset) { Text(stringResource(R.string.login_forgot)) }
        AuthFailure(state.failure)
        PrimaryButton(
            text = stringResource(R.string.action_login),
            onClick = viewModel::submit,
            loading = state.loading,
        )
        SocialOptions(::onSocialClick)
        AuthSwitch(
            prompt = stringResource(R.string.login_switch_prompt),
            action = stringResource(R.string.action_register),
            onClick = onRegister,
        )
    }
}

@Composable
private fun ResetDialog(state: ResetState, viewModel: LoginViewModel) {
    AlertDialog(
        onDismissRequest = viewModel::closeReset,
        title = { Text(stringResource(R.string.login_forgot)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.sent) {
                    Text(stringResource(R.string.reset_sent))
                } else {
                    Text(stringResource(R.string.reset_about))
                    AuthTextField(
                        value = state.email,
                        onValueChange = viewModel::onResetEmail,
                        label = stringResource(R.string.field_email),
                        error = state.error?.message(),
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done,
                        onDone = viewModel::sendReset,
                    )
                    AuthFailure(state.failure)
                }
            }
        },
        confirmButton = {
            if (state.sent) {
                TextButton(onClick = viewModel::closeReset) { Text(stringResource(R.string.action_ok)) }
            } else {
                TextButton(onClick = viewModel::sendReset, enabled = !state.sending) {
                    Text(stringResource(R.string.reset_send))
                }
            }
        },
        dismissButton = {
            if (!state.sent) {
                TextButton(onClick = viewModel::closeReset) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
