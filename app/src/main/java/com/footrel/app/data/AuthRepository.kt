package com.footrel.app.data

/** Failure reasons the UI knows how to present to the user. */
enum class AuthError { Unavailable, InvalidCredentials, EmailInUse, Network }

class AuthException(val error: AuthError) : Exception(error.name)

/** Contract for authentication. Implementations throw [AuthException] on expected failures. */
interface AuthRepository {
    fun needsPassword(identifier: String): Boolean = true

    /** Accepts a username or email and returns the account's username. */
    suspend fun login(identifier: String, password: String): String
    suspend fun register(name: String, username: String, email: String, password: String)
}

/**
 * Stand-in until the authentication backend exists. It always fails with
 * [AuthError.Unavailable] so the UI never reports a success that did not happen.
 */
class UnavailableAuthRepository : AuthRepository {
    override suspend fun login(identifier: String, password: String): String {
        throw AuthException(AuthError.Unavailable)
    }

    override suspend fun register(name: String, username: String, email: String, password: String) {
        throw AuthException(AuthError.Unavailable)
    }
}

/** TEMPORARY, debug builds only: lets "admin" in without a password. Remove with the real backend. */
class TestAuthRepository(
    private val fallback: AuthRepository = UnavailableAuthRepository(),
) : AuthRepository by fallback {
    override fun needsPassword(identifier: String) = !identifier.equals(ADMIN, ignoreCase = true)

    override suspend fun login(identifier: String, password: String): String =
        if (needsPassword(identifier)) fallback.login(identifier, password) else ADMIN

    private companion object {
        const val ADMIN = "admin"
    }
}
