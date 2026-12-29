package com.footrel.app.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.ui.components.AuthTextField
import com.footrel.app.ui.components.BrandChip
import com.footrel.app.ui.components.InfoDialog
import com.footrel.app.ui.components.PasswordField
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SocialOptions
import kotlinx.coroutines.launch

/** Two short steps: credentials, then name and username. */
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
    val identity = state.step == RegisterStep.Identity
    BackHandler(enabled = identity) { viewModel.back() }

    AuthLayout(
        snackbarHost = { SnackbarHost(snackbar) },
        title = stringResource(R.string.register_title),
        subtitle = stringResource(if (identity) R.string.register_identity else R.string.register_subtitle),
        onBack = if (identity) viewModel::back else onBack,
    ) {
        Text(
            stringResource(R.string.follow_step_hint, if (identity) 2 else 1),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
        )
        if (identity) {
            IdentityStep(state, viewModel)
        } else {
            AccountStep(state, viewModel)
            SocialOptions {
                scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    snackbar.showSnackbar(socialUnavailable)
                }
            }
        }
        AuthSwitch(
            prompt = stringResource(R.string.register_switch_prompt),
            action = stringResource(R.string.action_login),
            onClick = onLogin,
        )
    }
}

@Composable
private fun AccountStep(state: RegisterState, viewModel: RegisterViewModel) {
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
            onDone = viewModel::next,
        )
        Strength(state.password, state.email)
    }
    AuthFailure(state.failure)
    PrimaryButton(text = stringResource(R.string.action_continue), onClick = viewModel::next)
}

/** The level is written next to the bar, so it does not depend on length or color alone. */
@Composable
private fun Strength(password: String, email: String) {
    if (password.isEmpty()) {
        Text(
            stringResource(R.string.password_rule, Validator.MIN_PASSWORD),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val level = Validator.strength(password, email.trim())
    val label = listOf(
        R.string.strength_weak, R.string.strength_fair, R.string.strength_good, R.string.strength_strong,
    )[level]
    LinearProgressIndicator(
        progress = { (level + 1) / 4f },
        modifier = Modifier.fillMaxWidth(),
        color = if (level == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        drawStopIndicator = {},
    )
    Text(stringResource(label), style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun IdentityStep(state: RegisterState, viewModel: RegisterViewModel) {
    var terms by rememberSaveable { mutableStateOf(false) }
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
            error = state.usernameError?.message()
                ?: if (state.availability == Availability.Taken) stringResource(R.string.username_taken) else null,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
            onDone = viewModel::submit,
        )
        val status = when (state.availability) {
            Availability.Unknown, Availability.Taken -> null
            Availability.Checking -> R.string.username_checking
            Availability.Available -> R.string.username_available
            Availability.Unverified -> R.string.username_unverified
        }
        Text(
            status?.let { stringResource(it) } ?: stringResource(R.string.error_username),
            style = MaterialTheme.typography.bodySmall,
            color = if (state.availability == Availability.Available) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val others = state.suggestions.filterNot { it == state.username }
        if (others.isNotEmpty()) {
            Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                others.forEach { BrandChip(false, "@$it", { viewModel.onUsernameChange(it) }) }
            }
        }
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(state.accepted, role = Role.Checkbox, onValueChange = viewModel::onAcceptedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Checkbox(checked = state.accepted, onCheckedChange = null)
        Text(stringResource(R.string.terms_accept), Modifier.weight(1f))
    }
    state.termsError?.let { Text(it.message(), color = MaterialTheme.colorScheme.error) }
    TextButton(onClick = { terms = true }) { Text(stringResource(R.string.terms_read)) }
    AuthFailure(state.failure)
    PrimaryButton(
        text = stringResource(R.string.action_register),
        onClick = viewModel::submit,
        loading = state.loading,
    )
    if (terms) {
        InfoDialog(stringResource(R.string.terms_read), stringResource(R.string.terms_pending)) { terms = false }
    }
}
