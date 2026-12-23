package com.footrel.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** [sample] marks invented users so the UI can label them. */
data class Friend(
    val id: String,
    val username: String,
    val favoriteTeam: Team?,
    val online: Boolean,
    val points: Int,
    val sample: Boolean = false,
)

enum class RequestResult { Sent, InvalidId, OwnId, AlreadyFriend, AlreadySent }

private val UserId = Regex("FR-\\d{6}")

/**
 * Friend list and outgoing requests. Implementations throw [java.io.IOException] when the server
 * cannot be reached.
 *
 * Backend: the server must validate requests again and take the sender from the session.
 */
interface FriendRepository {
    val friends: StateFlow<List<Friend>>

    /** IDs of the requests still waiting for an answer. */
    val requests: StateFlow<List<String>>

    suspend fun sendRequest(id: String, ownId: String): RequestResult
    suspend fun cancelRequest(id: String)
    suspend fun remove(id: String)

    /** Forgets the account data on sign out. */
    fun reset()
}

/** In-memory stand-in with one example friend; nothing is sent. */
class SampleFriendRepository : FriendRepository {
    private val example = Friend(
        id = sampleUserId("hincha504"),
        username = "hincha504",
        favoriteTeam = Team("Real Madrid", "RMA"),
        online = true,
        points = 120,
        sample = true,
    )
    private val _friends = MutableStateFlow(listOf(example))
    override val friends = _friends.asStateFlow()

    private val _requests = MutableStateFlow(emptyList<String>())
    override val requests = _requests.asStateFlow()

    override suspend fun sendRequest(id: String, ownId: String): RequestResult {
        val clean = id.trim().uppercase()
        return when {
            !UserId.matches(clean) -> RequestResult.InvalidId
            clean == ownId -> RequestResult.OwnId
            _friends.value.any { it.id == clean } -> RequestResult.AlreadyFriend
            clean in _requests.value -> RequestResult.AlreadySent
            else -> RequestResult.Sent.also { _requests.update { it + clean } }
        }
    }

    override suspend fun cancelRequest(id: String) = _requests.update { it - id }

    override suspend fun remove(id: String) = _friends.update { all -> all.filterNot { it.id == id } }

    override fun reset() {
        _friends.value = listOf(example)
        _requests.value = emptyList()
    }
}
