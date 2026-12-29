package com.footrel.app.data

import android.content.SharedPreferences
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Session and account data.
 *
 * Backend: keep this contract and sync [data] with the account, using the local copy as cache.
 * Session tokens must go in Keystore-backed storage, never next to these preferences.
 */
interface UserRepository {
    val session: StateFlow<Session>

    /** Data of the current account, or of the guest. */
    val data: StateFlow<UserData>

    /** A new account inherits the teams and matches followed as a guest. */
    fun signIn(username: String)
    fun continueAsGuest()
    fun signOut()

    fun update(change: (UserData) -> UserData)

    /** Erases what the device keeps about the current account and signs out. */
    fun deleteAccountData()
}

/** Keeps the session and each account's data on the device. Passwords are never stored. */
class LocalUserRepository(
    private val prefs: SharedPreferences,
    private val today: () -> LocalDate = LocalDate::now,
) : UserRepository, GameScoreRepository {
    private val _session = MutableStateFlow(
        Session(prefs.getString(SessionUser, null), prefs.getBoolean(SessionGuest, false)),
    )
    override val session = _session.asStateFlow()

    private val _data = MutableStateFlow(read(_session.value.username))
    override val data = _data.asStateFlow()

    private val _scores = MutableStateFlow(_data.value.scores)
    override val scores = _scores.asStateFlow()

    override fun signIn(username: String) {
        val guest = read(null)
        var account = read(username)
        if (account.profile.joined == null) {
            account = account.copy(
                profile = account.profile.copy(joined = today()),
                followed = account.followed + guest.followed,
                starred = account.starred + guest.starred,
            )
            write(username, account)
            write(null, UserData())
        }
        startSession(Session(username = username), account)
    }

    override fun continueAsGuest() = startSession(Session(guest = true), read(null))

    override fun signOut() = startSession(Session(), read(null))

    override fun update(change: (UserData) -> UserData) {
        val next = change(_data.value)
        publish(next)
        write(_session.value.username, next)
    }

    override fun deleteAccountData() {
        val username = _session.value.username ?: return
        val editor = prefs.edit()
        Keys.forEach { editor.remove(prefix(username) + it) }
        editor.apply()
        signOut()
    }

    override fun record(game: Game, points: Int) = update { it.copy(scores = it.scores.plus(game, points)) }

    private fun startSession(session: Session, data: UserData) {
        prefs.edit()
            .putString(SessionUser, session.username)
            .putBoolean(SessionGuest, session.guest)
            .apply()
        publish(data)
        _session.value = session
    }

    private fun publish(data: UserData) {
        _data.value = data
        _scores.value = data.scores
    }

    // Usernames are case-insensitive.
    private fun prefix(username: String?) = if (username == null) "guest/" else "user/${username.lowercase()}/"

    private fun read(username: String?): UserData {
        val p = prefix(username)
        fun text(key: String) = prefs.getString(p + key, null)
        fun set(key: String) = prefs.getStringSet(p + key, null).orEmpty().toSet()

        /** Entries saved as "id=value". */
        fun pairs(key: String) = set(key).associate { it.substringBefore('=') to it.substringAfter('=') }

        return UserData(
            followed = set(Followed),
            starred = set(Starred),
            favoriteClub = text(Club),
            favoriteNation = text(Nation),
            profile = Profile(
                displayName = text(DisplayName).orEmpty(),
                bio = text(Bio).orEmpty(),
                color = prefs.getInt(p + Color, 0),
                joined = text(Joined)?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            ),
            picks = pairs(Picks).mapNotNull { (id, value) ->
                Pick.entries.find { it.name == value }?.let { id to it }
            }.toMap(),
            ballots = pairs(Ballots).mapValues { (_, value) ->
                value.split(',').mapNotNull(::playerKey).toSet()
            }.filterValues { it.isNotEmpty() },
            blocked = pairs(Blocked),
            scores = GameScores(
                points = prefs.getInt(p + Points, 0),
                played = prefs.getInt(p + Played, 0),
                best = pairs(Best).mapNotNull { (name, value) ->
                    val game = Game.entries.find { it.name == name }
                    val points = value.toIntOrNull()
                    if (game != null && points != null) game to points else null
                }.toMap(),
            ),
        )
    }

    private fun write(username: String?, data: UserData) {
        val p = prefix(username)
        prefs.edit()
            .putStringSet(p + Followed, data.followed)
            .putStringSet(p + Starred, data.starred)
            .putString(p + Club, data.favoriteClub)
            .putString(p + Nation, data.favoriteNation)
            .putString(p + DisplayName, data.profile.displayName)
            .putString(p + Bio, data.profile.bio)
            .putInt(p + Color, data.profile.color)
            .putString(p + Joined, data.profile.joined?.toString())
            .putStringSet(p + Picks, data.picks.map { (id, pick) -> "$id=${pick.name}" }.toSet())
            .putStringSet(
                p + Ballots,
                data.ballots.map { (id, keys) -> "$id=${keys.joinToString(",") { it.encoded() }}" }.toSet(),
            )
            .putStringSet(p + Blocked, data.blocked.map { (id, name) -> "$id=$name" }.toSet())
            .putInt(p + Points, data.scores.points)
            .putInt(p + Played, data.scores.played)
            .putStringSet(p + Best, data.scores.best.map { (game, points) -> "${game.name}=$points" }.toSet())
            .apply()
    }

    private fun PlayerKey.encoded() = (if (home) "h" else "a") + number

    private fun playerKey(text: String): PlayerKey? {
        val number = text.drop(1).toIntOrNull() ?: return null
        return PlayerKey(text.startsWith('h'), number)
    }

    private companion object {
        const val SessionUser = "session_user"
        const val SessionGuest = "session_guest"
        const val Followed = "followed"
        const val Starred = "starred"
        const val Club = "club"
        const val Nation = "nation"
        const val DisplayName = "display_name"
        const val Bio = "bio"
        const val Color = "color"
        const val Joined = "joined"
        const val Picks = "picks"
        const val Ballots = "ballots"
        const val Blocked = "blocked"
        const val Points = "points"
        const val Played = "played"
        const val Best = "best"
        val Keys = listOf(
            Followed, Starred, Club, Nation, DisplayName, Bio, Color, Joined,
            Picks, Ballots, Blocked, Points, Played, Best,
        )
    }
}
