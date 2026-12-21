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

data class RegisterState(
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val usernameError: FieldError? = null,
    val password: String = "",
    val confirmation: String = "",
    val nameError: FieldError? = null,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val confirmationError: FieldError? = null,
    val loading: Boolean = false,
    val failure: AuthError? = null,
    val user: String? = null,
)

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    fun onNameChange(value: String) =
        _state.update { it.copy(name = value, nameError = null, failure = null) }

    fun onUsernameChange(value: String) =
        _state.update { it.copy(username = value, usernameError = null, failure = null) }

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value, emailError = null, failure = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, failure = null) }

    fun onConfirmationChange(value: String) =
        _state.update { it.copy(confirmation = value, confirmationError = null, failure = null) }

    fun submit() {
        val current = _state.value
        if (current.loading) return

        val name = current.name.trim()
        val username = current.username.trim()
        val usernameError = Validator.username(username)
        val email = current.email.trim()
        val nameError = Validator.required(name)
        val emailError = Validator.email(email)
        val passwordError = Validator.newPassword(current.password)
        val confirmationError = Validator.confirmation(current.password, current.confirmation)
        if (listOf(nameError, usernameError, emailError, passwordError, confirmationError).any { it != null }) {
            _state.update {
                it.copy(
                    nameError = nameError,
                    usernameError = usernameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmationError = confirmationError,
                )
            }
            return
        }

        _state.update { it.copy(loading = true, failure = null) }
        viewModelScope.launch {
            try {
                repository.register(name, username, email, current.password)
                _state.update { it.copy(loading = false, user = username) }
            } catch (e: AuthException) {
                _state.update { it.copy(loading = false, failure = e.error) }
            }
        }
    }
}
