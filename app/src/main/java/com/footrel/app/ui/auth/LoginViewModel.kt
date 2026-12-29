package com.footrel.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.AuthError
import com.footrel.app.data.AuthException
import com.footrel.app.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val loading: Boolean = false,
    val failure: AuthError? = null,
    val user: String? = null,
    /** Null while the password recovery dialog is closed. */
    val reset: ResetState? = null,
)

data class ResetState(
    val email: String = "",
    val error: FieldError? = null,
    val sending: Boolean = false,
    val sent: Boolean = false,
    val failure: AuthError? = null,
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value, emailError = null, failure = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, failure = null) }

    fun submit() {
        val current = _state.value
        if (current.loading) return

        val email = current.email.trim()
        val emailError = Validator.identifier(email)
        val passwordError =
            if (repository.needsPassword(email)) Validator.required(current.password) else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _state.update { it.copy(loading = true, failure = null) }
        viewModelScope.launch {
            try {
                val user = repository.login(email, current.password)
                _state.update { it.copy(loading = false, user = user) }
            } catch (e: AuthException) {
                _state.update { it.copy(loading = false, failure = e.error) }
            }
        }
    }

    fun openReset() = _state.update {
        // Carries over what was typed when it already looks like an email.
        it.copy(reset = ResetState(email = it.email.takeIf { typed -> '@' in typed }.orEmpty()))
    }

    fun closeReset() = _state.update { it.copy(reset = null) }

    fun onResetEmail(value: String) = updateReset { it.copy(email = value, error = null, failure = null) }

    fun sendReset() {
        val reset = _state.value.reset ?: return
        if (reset.sending) return
        val email = reset.email.trim()
        val error = Validator.email(email)
        if (error != null) {
            updateReset { it.copy(error = error) }
            return
        }
        updateReset { it.copy(sending = true, failure = null) }
        viewModelScope.launch {
            try {
                repository.requestPasswordReset(email)
                updateReset { it.copy(sending = false, sent = true) }
            } catch (e: AuthException) {
                updateReset { it.copy(sending = false, failure = e.error) }
            }
        }
    }

    private fun updateReset(change: (ResetState) -> ResetState) =
        _state.update { state -> state.copy(reset = state.reset?.let(change)) }
}
