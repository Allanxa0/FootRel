package com.footrel.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
    /** How many matches the user has predicted. */
    val made: StateFlow<Int>

    suspend fun poll(matchId: String): Poll
    suspend fun vote(matchId: String, pick: Pick): Poll

    /** Forgets the user's votes on sign out. */
    fun clear()
}

/** In-memory stand-in: the community totals are invented. */
class SamplePredictionRepository : PredictionRepository {
    private val mine = mutableMapOf<String, Pick>()
    private val _made = MutableStateFlow(0)
    override val made = _made.asStateFlow()

    override suspend fun poll(matchId: String): Poll {
        val seed = matchId.hashCode().mod(200)
        val pick = mine[matchId]
        fun own(option: Pick) = if (pick == option) 1 else 0
        return Poll(420 + seed + own(Pick.Home), 180 + seed / 2 + own(Pick.Draw), 510 - seed + own(Pick.Away), pick)
    }

    override suspend fun vote(matchId: String, pick: Pick): Poll {
        mine[matchId] = pick
        _made.update { mine.size }
        return poll(matchId)
    }

    override fun clear() {
        mine.clear()
        _made.value = 0
    }
}
