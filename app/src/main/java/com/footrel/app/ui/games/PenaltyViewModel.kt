package com.footrel.app.ui.games

import androidx.lifecycle.ViewModel
import com.footrel.app.data.Game
import com.footrel.app.data.GameScoreRepository
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val Kicks = 5
private const val WinPoints = 50
private const val GoalPoints = 5

enum class Side { Left, Center, Right }

/** One taken penalty. [byPlayer] is false when the player was the goalkeeper. */
data class Kick(val shot: Side, val keeper: Side, val byPlayer: Boolean) {
    val goal: Boolean get() = shot != keeper
}

data class PenaltyState(
    val mine: List<Boolean> = emptyList(),
    val rival: List<Boolean> = emptyList(),
    val last: Kick? = null,
    /** Null while the shootout is still open. */
    val won: Boolean? = null,
) {
    /** The player shoots and saves in turns. */
    val shooting: Boolean get() = mine.size == rival.size
    val points: Int get() = mine.count { it } * GoalPoints + if (won == true) WinPoints else 0
}

/** True if the player has won, false if lost, null while it can still go either way. */
fun shootoutWinner(mine: List<Boolean>, rival: List<Boolean>): Boolean? {
    val scored = mine.count { it }
    val conceded = rival.count { it }
    if (mine.size < Kicks || rival.size < Kicks) {
        return when {
            scored > conceded + (Kicks - rival.size).coerceAtLeast(0) -> true
            conceded > scored + (Kicks - mine.size).coerceAtLeast(0) -> false
            else -> null
        }
    }
    // Sudden death is only settled once both sides have taken the same number.
    return if (mine.size == rival.size && scored != conceded) scored > conceded else null
}

class PenaltyViewModel(
    private val scores: GameScoreRepository,
    private val random: Random = Random.Default,
) : ViewModel() {
    private val _state = MutableStateFlow(PenaltyState())
    val state = _state.asStateFlow()

    /** Where to shoot, or where to dive when the rival is shooting. */
    fun pick(side: Side) {
        val current = _state.value
        if (current.won != null) return
        val other = Side.entries.random(random)
        val kick = if (current.shooting) Kick(side, other, true) else Kick(other, side, false)
        val mine = if (kick.byPlayer) current.mine + kick.goal else current.mine
        val rival = if (kick.byPlayer) current.rival else current.rival + kick.goal
        val next = PenaltyState(mine, rival, kick, shootoutWinner(mine, rival))
        _state.value = next
        if (next.won != null) scores.record(Game.Penalties, next.points)
    }

    fun restart() {
        _state.value = PenaltyState()
    }
}
