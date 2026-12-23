package com.footrel.app.ui.games

import androidx.lifecycle.ViewModel
import com.footrel.app.data.Game
import com.footrel.app.data.GameSamples
import com.footrel.app.data.GameScoreRepository
import com.footrel.app.data.PlayerRiddle
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val Rounds = 5
private const val PointsPerClue = 10

/** [order] lists the option indexes as shown; index 0 of a riddle is the player. */
data class RiddleRound(val riddle: PlayerRiddle, val order: List<Int>)

data class PlayerState(
    val rounds: List<RiddleRound>,
    val index: Int = 0,
    val clues: Int = 1,
    val picked: Int? = null,
    val points: Int = 0,
    val finished: Boolean = false,
) {
    /** What a right answer is worth now: fewer clues, more points. */
    val reward: Int get() = (rounds[index].riddle.clues.size - clues + 1) * PointsPerClue
}

class PlayerViewModel(
    private val scores: GameScoreRepository,
    private val random: Random = Random.Default,
) : ViewModel() {
    private val _state = MutableStateFlow(newGame())
    val state = _state.asStateFlow()

    fun hint() {
        val current = _state.value
        if (current.picked != null || current.clues >= current.rounds[current.index].riddle.clues.size) return
        _state.value = current.copy(clues = current.clues + 1)
    }

    fun guess(option: Int) {
        val current = _state.value
        if (current.picked != null || current.finished) return
        _state.value = current.copy(picked = option, points = current.points + if (option == 0) current.reward else 0)
    }

    fun next() {
        val current = _state.value
        if (current.picked == null || current.finished) return
        if (current.index < current.rounds.lastIndex) {
            _state.value = current.copy(index = current.index + 1, clues = 1, picked = null)
        } else {
            scores.record(Game.Player, current.points)
            _state.value = current.copy(finished = true)
        }
    }

    fun restart() {
        _state.value = newGame()
    }

    private fun newGame() = PlayerState(
        GameSamples.players.shuffled(random).take(Rounds).map {
            RiddleRound(it, it.options.indices.shuffled(random))
        },
    )
}
