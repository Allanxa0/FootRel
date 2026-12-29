package com.footrel.app.data

/** Failure reasons the UI knows how to present to the user. */
enum class AuthError { Unavailable, InvalidCredentials, EmailInUse, UsernameTaken, Network }

class AuthException(val error: AuthError) : Exception(error.name)

/** Contract for authentication. Implementations throw [AuthException] on expected failures. */
interface AuthRepository {
    fun needsPassword(identifier: String): Boolean = true

    /** Accepts a username or email and returns the account's username. */
    suspend fun login(identifier: String, password: String): String

    /** Backend: usernames are unique ignoring case, and the server checks them again here. */
    suspend fun register(name: String, username: String, email: String, password: String)

    /** Used while the user types. Backend: rate limit it. */
    suspend fun isUsernameAvailable(username: String): Boolean

    /** Backend: answer the same whether or not the email has an account. */
    suspend fun requestPasswordReset(email: String)

    /** Backend: require a recent sign-in, then erase the account and its data. */
    suspend fun deleteAccount(username: String)
}

/**
 * Stand-in until the authentication backend exists. It always fails with
 * [AuthError.Unavailable] so the UI never reports a success that did not happen.
 */
class UnavailableAuthRepository : AuthRepository {
    private fun unavailable(): Nothing = throw AuthException(AuthError.Unavailable)

    override suspend fun login(identifier: String, password: String): String = unavailable()
    override suspend fun register(name: String, username: String, email: String, password: String): Unit = unavailable()
    override suspend fun isUsernameAvailable(username: String): Boolean = unavailable()
    override suspend fun requestPasswordReset(email: String): Unit = unavailable()
    override suspend fun deleteAccount(username: String): Unit = unavailable()
}

/**
 * TEMPORARY, debug builds only, so account screens can be tried without a server: "admin" signs
 * in without a password, registration and account deletion succeed on the device, and a few
 * usernames count as taken. Remove with the real backend.
 */
class TestAuthRepository(
    private val fallback: AuthRepository = UnavailableAuthRepository(),
) : AuthRepository by fallback {
    override fun needsPassword(identifier: String) = !identifier.equals(ADMIN, ignoreCase = true)

    override suspend fun login(identifier: String, password: String): String =
        if (needsPassword(identifier)) fallback.login(identifier, password) else ADMIN

    override suspend fun register(name: String, username: String, email: String, password: String) {
        if (!isUsernameAvailable(username)) throw AuthException(AuthError.UsernameTaken)
    }

    override suspend fun isUsernameAvailable(username: String): Boolean = username.lowercase() !in Taken

    override suspend fun deleteAccount(username: String) = Unit

    private companion object {
        const val ADMIN = "admin"
        val Taken = setOf(ADMIN, "hincha504", "golazo_10", "la_pulga", "muro_azul", "tiki_taka")
    }
}
