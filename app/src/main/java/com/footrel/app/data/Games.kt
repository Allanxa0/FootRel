package com.footrel.app.data

import kotlinx.coroutines.flow.StateFlow

enum class Game { Penalties, Trivia, Player }

data class GameScores(val points: Int = 0, val played: Int = 0, val best: Map<Game, Int> = emptyMap()) {
    /** Totals after one more finished game. */
    fun plus(game: Game, earned: Int) = GameScores(
        points = points + earned,
        played = played + 1,
        best = best + (game to maxOf(earned, best[game] ?: 0)),
    )
}

/** Backend: scores must be computed or verified by the server before they reach any ranking. */
interface GameScoreRepository {
    val scores: StateFlow<GameScores>

    /** Adds the points of a finished game. */
    fun record(game: Game, points: Int)
}
