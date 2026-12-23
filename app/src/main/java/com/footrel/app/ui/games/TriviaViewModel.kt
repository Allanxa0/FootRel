package com.footrel.app.ui.games

import androidx.lifecycle.ViewModel
import com.footrel.app.data.Game
import com.footrel.app.data.GameSamples
import com.footrel.app.data.GameScoreRepository
import com.footrel.app.data.TriviaQuestion
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val Rounds = 5
private const val Points = 10

/** [order] lists the option indexes as shown; index 0 of a question is the right one. */
data class TriviaRound(val question: TriviaQuestion, val order: List<Int>)

data class TriviaState(
    val rounds: List<TriviaRound>,
    val index: Int = 0,
    val picked: Int? = null,
    val correct: Int = 0,
    val finished: Boolean = false,
) {
    val points: Int get() = correct * Points
}

class TriviaViewModel(
    private val scores: GameScoreRepository,
    private val random: Random = Random.Default,
) : ViewModel() {
    private val _state = MutableStateFlow(newGame())
    val state = _state.asStateFlow()

    /** [option] is the index inside the question, not the position on screen. */
    fun answer(option: Int) {
        val current = _state.value
        if (current.picked != null || current.finished) return
        _state.value = current.copy(picked = option, correct = current.correct + if (option == 0) 1 else 0)
    }

    fun next() {
        val current = _state.value
        if (current.picked == null || current.finished) return
        if (current.index < current.rounds.lastIndex) {
            _state.value = current.copy(index = current.index + 1, picked = null)
        } else {
            scores.record(Game.Trivia, current.points)
            _state.value = current.copy(finished = true)
        }
    }

    fun restart() {
        _state.value = newGame()
    }

    private fun newGame() = TriviaState(
        GameSamples.trivia.shuffled(random).take(Rounds).map {
            TriviaRound(it, it.options.indices.shuffled(random))
        },
    )
}
