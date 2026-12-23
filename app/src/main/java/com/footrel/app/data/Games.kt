package com.footrel.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Game { Penalties, Trivia, Player }

data class GameScores(val points: Int = 0, val played: Int = 0, val best: Map<Game, Int> = emptyMap())

/** Backend: scores must be computed or verified by the server before they reach any ranking. */
interface GameScoreRepository {
    val scores: StateFlow<GameScores>

    /** Adds the points of a finished game. */
    fun record(game: Game, points: Int)

    fun reset()
}

class SampleGameScoreRepository : GameScoreRepository {
    private val _scores = MutableStateFlow(GameScores())
    override val scores = _scores.asStateFlow()

    override fun record(game: Game, points: Int) = _scores.update {
        GameScores(
            points = it.points + points,
            played = it.played + 1,
            best = it.best + (game to maxOf(points, it.best[game] ?: 0)),
        )
    }

    override fun reset() {
        _scores.value = GameScores()
    }
}
