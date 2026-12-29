package com.footrel.app.data

import kotlin.math.roundToInt

/** How many standout players each user can choose per match. */
const val MvpPicks = 3

data class MvpEntry(val key: PlayerKey, val votes: Int)

/** Final count, most voted first. Each voter may back up to [MvpPicks] players. */
data class MvpResults(val entries: List<MvpEntry>, val voters: Int)

enum class BallotResult { Saved, Closed, Invalid }

/**
 * MVP voting: open while the match is live, counted and revealed at the final whistle.
 * Implementations throw [java.io.IOException] when the server cannot be reached.
 *
 * Backend: one ballot per account and match. The server decides with its own clock whether
 * voting is open and never returns tallies before the match ends.
 */
interface MvpRepository {
    /** Null until the match has finished. */
    suspend fun results(matchId: String): MvpResults?

    suspend fun submit(matchId: String, picks: Set<PlayerKey>): BallotResult
}

/** Stand-in: the community votes are invented from the sample ratings. */
class SampleMvpRepository(
    private val matches: MatchRepository,
    private val user: UserRepository,
) : MvpRepository {

    override suspend fun results(matchId: String): MvpResults? {
        val detail = matches.detail(matchId)
        if (detail.match.status !is MatchStatus.Finished) return null
        val mine = user.data.value.ballots[matchId].orEmpty()
        val voters = 1400 + matchId.hashCode().mod(300)
        val entries = detail.playersWhoPlayed().map { player ->
            val rating = detail.ratings[player.key] ?: 0.0
            val strength = ((rating - 5) / 5).coerceAtLeast(0.0)
            val votes = (strength * strength * voters * 0.8).roundToInt()
            MvpEntry(player.key, votes + if (player.key in mine) 1 else 0)
        }.sortedWith(compareByDescending<MvpEntry> { it.votes }.thenByDescending { detail.ratings[it.key] ?: 0.0 })
        return MvpResults(entries, voters + if (mine.isEmpty()) 0 else 1)
    }

    override suspend fun submit(matchId: String, picks: Set<PlayerKey>): BallotResult {
        val detail = matches.detail(matchId)
        if (detail.match.status !is MatchStatus.Live) return BallotResult.Closed
        val eligible = detail.playersWhoPlayed().map { it.key }.toSet()
        if (picks.isEmpty() || picks.size > MvpPicks || !eligible.containsAll(picks)) return BallotResult.Invalid
        user.update { it.copy(ballots = it.ballots + (matchId to picks)) }
        return BallotResult.Saved
    }
}
