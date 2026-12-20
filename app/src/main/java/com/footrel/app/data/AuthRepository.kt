package com.footrel.app.data

/** Failure reasons the UI knows how to present to the user. */
enum class AuthError { Unavailable, InvalidCredentials, EmailInUse, Network }

class AuthException(val error: AuthError) : Exception(error.name)

/** Contract for authentication. Implementations throw [AuthException] on expected failures. */
interface AuthRepository {
    suspend fun login(email: String, password: String)
    suspend fun register(name: String, email: String, password: String)
}

/**
 * Stand-in until the authentication backend exists. It always fails with
 * [AuthError.Unavailable] so the UI never reports a success that did not happen.
 */
class UnavailableAuthRepository : AuthRepository {
    override suspend fun login(email: String, password: String) {
        throw AuthException(AuthError.Unavailable)
    }

    override suspend fun register(name: String, email: String, password: String) {
        throw AuthException(AuthError.Unavailable)
    }
}
