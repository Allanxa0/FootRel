package com.footrel.app.data

enum class Pick { Home, Draw, Away }

/** Community votes on who wins a match. [mine] is the signed-in user's vote, already counted. */
data class Poll(val home: Int, val draw: Int, val away: Int, val mine: Pick? = null) {
    val total: Int get() = home + draw + away

    fun votes(pick: Pick): Int = when (pick) {
        Pick.Home -> home
        Pick.Draw -> draw
        Pick.Away -> away
    }
}

/**
 * Match predictions. Implementations throw [java.io.IOException] when the server cannot be reached.
 *
 * Backend: one vote per account and match, editable until kickoff. The server must reject late
 * votes using its own clock, not the device's.
 */
interface PredictionRepository {
    suspend fun poll(matchId: String): Poll
    suspend fun vote(matchId: String, pick: Pick): Poll
}

/** Stand-in: the community totals are invented; the user's own picks are saved with the account. */
class SamplePredictionRepository(private val user: UserRepository) : PredictionRepository {
    override suspend fun poll(matchId: String): Poll {
        val seed = matchId.hashCode().mod(200)
        val pick = user.data.value.picks[matchId]
        fun own(option: Pick) = if (pick == option) 1 else 0
        return Poll(420 + seed + own(Pick.Home), 180 + seed / 2 + own(Pick.Draw), 510 - seed + own(Pick.Away), pick)
    }

    override suspend fun vote(matchId: String, pick: Pick): Poll {
        user.update { it.copy(picks = it.picks + (matchId to pick)) }
        return poll(matchId)
    }
}
