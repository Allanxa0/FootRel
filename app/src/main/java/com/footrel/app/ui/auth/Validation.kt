package com.footrel.app.ui.auth

import android.util.Patterns
import java.text.Normalizer

enum class FieldError {
    Required, InvalidEmail, ShortPassword, CommonPassword, PersonalPassword,
    InvalidUsername, UsernameStart, UsernameDots, UsernameReserved, UsernameTaken,
    ShortName, TermsRequired,
}

object Validator {
    const val MIN_PASSWORD = 8
    const val MAX_USERNAME = 20
    const val MAX_NAME = 40

    fun required(value: String): FieldError? =
        if (value.isBlank()) FieldError.Required else null

    fun email(value: String): FieldError? = when {
        value.isBlank() -> FieldError.Required
        !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> FieldError.InvalidEmail
        else -> null
    }

    private val usernameRegex = Regex("[A-Za-z0-9._]{3,20}")

    /** Lenient rule used to sign in. New accounts follow [newUsername]. */
    fun username(value: String): FieldError? = when {
        value.isBlank() -> FieldError.Required
        !usernameRegex.matches(value) -> FieldError.InvalidUsername
        else -> null
    }

    private val reserved = setOf("admin", "footrel", "soporte", "support", "moderador", "moderator", "root", "invitado", "guest")

    fun newUsername(value: String): FieldError? = username(value) ?: when {
        !value.first().isLetter() -> FieldError.UsernameStart
        ".." in value || value.endsWith('.') -> FieldError.UsernameDots
        value.lowercase() in reserved -> FieldError.UsernameReserved
        else -> null
    }

    /** Login accepts either a username or an email. */
    fun identifier(value: String): FieldError? =
        if ('@' in value) email(value) else username(value)

    // A short local list catches the worst choices. Backend: check against a breached-password list.
    private val common = setOf(
        "12345678", "123456789", "1234567890", "password", "password1", "contraseña", "contrasena",
        "qwerty123", "qwertyuiop", "11111111", "00000000", "abc12345", "iloveyou", "footrel123",
        "futbol123", "football", "barcelona", "realmadrid", "liverpool",
    )

    /** Length and a blocklist instead of composition rules, as NIST SP 800-63B recommends. */
    fun newPassword(value: String, email: String = ""): FieldError? {
        val local = email.substringBefore('@').lowercase()
        return when {
            value.isEmpty() -> FieldError.Required
            value.length < MIN_PASSWORD -> FieldError.ShortPassword
            value.lowercase() in common || value.toSet().size < 3 -> FieldError.CommonPassword
            local.length >= 4 && local in value.lowercase() -> FieldError.PersonalPassword
            else -> null
        }
    }

    /** 0 (not acceptable) to 3 (strong). Length weighs more than symbol variety. */
    fun strength(value: String, email: String = ""): Int {
        if (newPassword(value, email) != null) return 0
        val kinds = listOf(
            value.any { it.isLowerCase() },
            value.any { it.isUpperCase() },
            value.any { it.isDigit() },
            value.any { !it.isLetterOrDigit() },
        ).count { it }
        return when {
            value.length >= 15 || (value.length >= 12 && kinds >= 3) -> 3
            value.length >= 12 || kinds >= 3 -> 2
            else -> 1
        }
    }

    private val marks = Regex("\\p{Mn}+")
    private val notAllowed = Regex("[^a-z0-9 ]")

    /** Valid usernames derived from a person's name, best first. */
    fun usernameSuggestions(name: String): List<String> {
        val words = Normalizer.normalize(name.lowercase(), Normalizer.Form.NFD)
            .replace(marks, "").replace(notAllowed, "").split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        val first = words.first()
        val last = words.drop(1).lastOrNull()
        val number = name.trim().lowercase().hashCode().mod(90) + 10
        return listOfNotNull(
            last?.let { "$first.$it" },
            last?.let { "$first$it" },
            first,
            "${first}_$number",
            "$first$number",
        ).map { it.take(MAX_USERNAME).trimEnd('.') }.distinct().filter { newUsername(it) == null }
    }
}
