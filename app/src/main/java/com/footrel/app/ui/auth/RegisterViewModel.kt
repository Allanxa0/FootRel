package com.footrel.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.AuthError
import com.footrel.app.data.AuthException
import com.footrel.app.data.AuthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Credentials first, then who the user is. */
enum class RegisterStep { Account, Identity }

/** [Unverified] means the server could not be asked; it checks again on submit. */
enum class Availability { Unknown, Checking, Available, Taken, Unverified }

data class RegisterState(
    val step: RegisterStep = RegisterStep.Account,
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val username: String = "",
    val availability: Availability = Availability.Unknown,
    val suggestions: List<String> = emptyList(),
    val accepted: Boolean = false,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val nameError: FieldError? = null,
    val usernameError: FieldError? = null,
    val termsError: FieldError? = null,
    val loading: Boolean = false,
    val failure: AuthError? = null,
    val user: String? = null,
)

private const val TypingPauseMillis = 400L

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    /** Once the user types a username, the name no longer overwrites it. */
    private var usernameEdited = false
    private var check: Job? = null

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value, emailError = null, failure = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, failure = null) }

    fun onAcceptedChange(value: Boolean) = _state.update { it.copy(accepted = value, termsError = null) }

    fun onNameChange(value: String) {
        val name = value.take(Validator.MAX_NAME)
        val suggestions = Validator.usernameSuggestions(name)
        _state.update { it.copy(name = name, nameError = null, suggestions = suggestions, failure = null) }
        if (!usernameEdited) setUsername(suggestions.firstOrNull().orEmpty())
    }

    fun onUsernameChange(value: String) {
        usernameEdited = value.isNotEmpty()
        setUsername(value.lowercase().filterNot { it.isWhitespace() }.take(Validator.MAX_USERNAME))
    }

    private fun setUsername(username: String) {
        check?.cancel()
        val valid = Validator.newUsername(username) == null
        _state.update {
            it.copy(
                username = username,
                // Format problems show while typing; an empty field waits for submit.
                usernameError = if (username.length < 3) null else Validator.newUsername(username),
                availability = if (valid) Availability.Checking else Availability.Unknown,
                failure = null,
            )
        }
        if (!valid) return
        check = viewModelScope.launch {
            delay(TypingPauseMillis)
            val availability = try {
                if (repository.isUsernameAvailable(username)) Availability.Available else Availability.Taken
            } catch (e: AuthException) {
                Availability.Unverified
            }
            _state.update { it.copy(availability = availability) }
        }
    }

    fun next() {
        val current = _state.value
        val emailError = Validator.email(current.email.trim())
        val passwordError = Validator.newPassword(current.password, current.email.trim())
        _state.update {
            if (emailError == null && passwordError == null) it.copy(step = RegisterStep.Identity, failure = null)
            else it.copy(emailError = emailError, passwordError = passwordError)
        }
    }

    fun back() = _state.update { it.copy(step = RegisterStep.Account, failure = null) }

    fun submit() {
        val current = _state.value
        if (current.loading) return

        val name = current.name.trim()
        val nameError = Validator.required(name) ?: if (name.length < 2) FieldError.ShortName else null
        val usernameError = Validator.newUsername(current.username)
            ?: if (current.availability == Availability.Taken) FieldError.UsernameTaken else null
        val termsError = if (current.accepted) null else FieldError.TermsRequired
        if (nameError != null || usernameError != null || termsError != null) {
            _state.update { it.copy(nameError = nameError, usernameError = usernameError, termsError = termsError) }
            return
        }

        _state.update { it.copy(loading = true, failure = null) }
        viewModelScope.launch {
            try {
                repository.register(name, current.username, current.email.trim(), current.password)
                _state.update { it.copy(loading = false, user = current.username) }
            } catch (e: AuthException) {
                _state.update {
                    when (e.error) {
                        AuthError.UsernameTaken ->
                            it.copy(loading = false, availability = Availability.Taken)
                        // The email lives on the first step, so the user is taken back to fix it.
                        AuthError.EmailInUse ->
                            it.copy(loading = false, step = RegisterStep.Account, failure = e.error)
                        else -> it.copy(loading = false, failure = e.error)
                    }
                }
            }
        }
    }
}
