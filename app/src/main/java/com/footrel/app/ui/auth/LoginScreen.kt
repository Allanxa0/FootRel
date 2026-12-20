package com.footrel.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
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
import com.footrel.app.ui.components.LabeledDivider
import com.footrel.app.ui.components.PasswordField
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SocialButton
import com.footrel.app.ui.components.SubtleLink
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onGuest: () -> Unit,
    onAuthenticated: () -> Unit,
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

    LaunchedEffect(state.authenticated) {
        if (state.authenticated) onAuthenticated()
    }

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
                label = stringResource(R.string.field_email),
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
        AuthFailure(state.failure)
        PrimaryButton(
            text = stringResource(R.string.action_login),
            onClick = viewModel::submit,
            loading = state.loading,
        )
        LabeledDivider(text = stringResource(R.string.social_divider))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SocialButton(
                text = stringResource(R.string.social_google),
                iconRes = R.drawable.ic_google,
                onClick = ::onSocialClick,
            )
            SocialButton(
                text = stringResource(R.string.social_facebook),
                iconRes = R.drawable.ic_facebook,
                onClick = ::onSocialClick,
            )
        }
        AuthSwitch(
            prompt = stringResource(R.string.login_switch_prompt),
            action = stringResource(R.string.action_register),
            onClick = onRegister,
        )
        SubtleLink(text = stringResource(R.string.action_guest), onClick = onGuest)
    }
}
