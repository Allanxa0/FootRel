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
    val authenticated: Boolean = false,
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
        val emailError = Validator.email(email)
        val passwordError = Validator.required(current.password)
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _state.update { it.copy(loading = true, failure = null) }
        viewModelScope.launch {
            try {
                repository.login(email, current.password)
                _state.update { it.copy(loading = false, authenticated = true) }
            } catch (e: AuthException) {
                _state.update { it.copy(loading = false, failure = e.error) }
            }
        }
    }
}
