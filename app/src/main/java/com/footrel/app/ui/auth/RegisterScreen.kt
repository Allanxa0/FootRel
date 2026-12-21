package com.footrel.app.ui.auth

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.footrel.app.ui.components.SocialOptions
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.ui.components.AuthTextField
import com.footrel.app.ui.components.PasswordField
import com.footrel.app.ui.components.PrimaryButton

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onAuthenticated: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.user) {
        state.user?.let(onAuthenticated)
    }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val socialUnavailable = stringResource(R.string.social_unavailable)

    AuthLayout(
        snackbarHost = { SnackbarHost(snackbar) },
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        onBack = onBack,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AuthTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = stringResource(R.string.field_name),
                error = state.nameError?.message(),
            )
            AuthTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                label = stringResource(R.string.field_username),
                error = state.usernameError?.message(),
            )
            AuthTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.field_email),
                error = state.emailError?.message(),
                keyboardType = KeyboardType.Email,
            )
            PasswordField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.field_password),
                error = state.passwordError?.message(),
            )
            PasswordField(
                value = state.confirmation,
                onValueChange = viewModel::onConfirmationChange,
                label = stringResource(R.string.field_confirm_password),
                error = state.confirmationError?.message(),
                imeAction = ImeAction.Done,
                onDone = viewModel::submit,
            )
        }
        AuthFailure(state.failure)
        PrimaryButton(
            text = stringResource(R.string.action_register),
            onClick = viewModel::submit,
            loading = state.loading,
        )
        SocialOptions {
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(socialUnavailable)
            }
        }
        AuthSwitch(
            prompt = stringResource(R.string.register_switch_prompt),
            action = stringResource(R.string.action_login),
            onClick = onLogin,
        )
    }
}
