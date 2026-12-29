package com.footrel.app.data

import java.time.LocalDate

/** A player inside one match: the side plus the shirt number. */
data class PlayerKey(val home: Boolean, val number: Int)

/** What the user can edit about themselves besides the unique username. */
data class Profile(
    val displayName: String = "",
    val bio: String = "",
    /** Index into the avatar color choices. */
    val color: Int = 0,
    val joined: LocalDate? = null,
)

/** Everything that belongs to one account, or to the guest. */
data class UserData(
    val followed: Set<String> = emptySet(),
    val starred: Set<String> = emptySet(),
    val favoriteClub: String? = null,
    val favoriteNation: String? = null,
    val profile: Profile = Profile(),
    /** Winner predictions by match id. */
    val picks: Map<String, Pick> = emptyMap(),
    /** MVP ballot by match id. */
    val ballots: Map<String, Set<PlayerKey>> = emptyMap(),
    /** Chat users this account does not want to read: ID to username. */
    val blocked: Map<String, String> = emptyMap(),
    val scores: GameScores = GameScores(),
)

/** Who is using the app. A null [username] with [guest] false means nobody has chosen yet. */
data class Session(val username: String? = null, val guest: Boolean = false)
