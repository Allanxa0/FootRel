package com.footrel.app.ui.auth

import android.util.Patterns
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.footrel.app.R
import com.footrel.app.data.AuthError

enum class FieldError { Required, InvalidEmail, ShortPassword, PasswordMismatch, InvalidUsername }

object Validator {
    const val MIN_PASSWORD = 8

    fun required(value: String): FieldError? =
        if (value.isBlank()) FieldError.Required else null

    fun email(value: String): FieldError? = when {
        value.isBlank() -> FieldError.Required
        !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> FieldError.InvalidEmail
        else -> null
    }

    private val usernameRegex = Regex("[A-Za-z0-9._]{3,20}")

    fun username(value: String): FieldError? = when {
        value.isBlank() -> FieldError.Required
        !usernameRegex.matches(value) -> FieldError.InvalidUsername
        else -> null
    }

    /** Login accepts either a username or an email. */
    fun identifier(value: String): FieldError? =
        if ('@' in value) email(value) else username(value)

    fun newPassword(value: String): FieldError? = when {
        value.isEmpty() -> FieldError.Required
        value.length < MIN_PASSWORD -> FieldError.ShortPassword
        else -> null
    }

    fun confirmation(password: String, confirm: String): FieldError? = when {
        confirm.isEmpty() -> FieldError.Required
        confirm != password -> FieldError.PasswordMismatch
        else -> null
    }
}

@Composable
fun FieldError.message(): String = when (this) {
    FieldError.Required -> stringResource(R.string.error_required)
    FieldError.InvalidEmail -> stringResource(R.string.error_email)
    FieldError.ShortPassword -> stringResource(R.string.error_password_short, Validator.MIN_PASSWORD)
    FieldError.PasswordMismatch -> stringResource(R.string.error_password_mismatch)
    FieldError.InvalidUsername -> stringResource(R.string.error_username)
}

@Composable
fun AuthError.message(): String = when (this) {
    AuthError.Unavailable -> stringResource(R.string.error_unavailable)
    AuthError.InvalidCredentials -> stringResource(R.string.error_credentials)
    AuthError.EmailInUse -> stringResource(R.string.error_email_in_use)
    AuthError.Network -> stringResource(R.string.error_network)
}
