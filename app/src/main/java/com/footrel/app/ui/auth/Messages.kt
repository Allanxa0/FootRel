package com.footrel.app.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.footrel.app.R
import com.footrel.app.data.AuthError

@Composable
fun FieldError.message(): String = when (this) {
    FieldError.Required -> stringResource(R.string.error_required)
    FieldError.InvalidEmail -> stringResource(R.string.error_email)
    FieldError.ShortPassword -> stringResource(R.string.error_password_short, Validator.MIN_PASSWORD)
    FieldError.CommonPassword -> stringResource(R.string.error_password_common)
    FieldError.PersonalPassword -> stringResource(R.string.error_password_personal)
    FieldError.InvalidUsername -> stringResource(R.string.error_username)
    FieldError.UsernameStart -> stringResource(R.string.error_username_start)
    FieldError.UsernameDots -> stringResource(R.string.error_username_dots)
    FieldError.UsernameReserved -> stringResource(R.string.error_username_reserved)
    FieldError.UsernameTaken -> stringResource(R.string.username_taken)
    FieldError.ShortName -> stringResource(R.string.error_name_short)
    FieldError.TermsRequired -> stringResource(R.string.error_terms)
}

@Composable
fun AuthError.message(): String = when (this) {
    AuthError.Unavailable -> stringResource(R.string.error_unavailable)
    AuthError.InvalidCredentials -> stringResource(R.string.error_credentials)
    AuthError.EmailInUse -> stringResource(R.string.error_email_in_use)
    AuthError.UsernameTaken -> stringResource(R.string.username_taken)
    AuthError.Network -> stringResource(R.string.error_network)
}
