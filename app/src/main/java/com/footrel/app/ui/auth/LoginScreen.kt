package com.footrel.app.ui.auth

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
fun LoginScreen(
    viewModel: LoginViewModel,
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onAuthenticated: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.authenticated) {
        if (state.authenticated) onAuthenticated()
    }

    AuthLayout(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
        onBack = onBack,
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
        AuthSwitch(
            prompt = stringResource(R.string.login_switch_prompt),
            action = stringResource(R.string.action_register),
            onClick = onRegister,
        )
    }
}
