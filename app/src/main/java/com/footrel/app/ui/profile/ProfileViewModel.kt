package com.footrel.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.Match
import com.footrel.app.data.MatchRepository
import com.footrel.app.data.MatchStatus
import com.footrel.app.data.Pick
import com.footrel.app.data.UserData
import com.footrel.app.data.UserRepository
import com.footrel.app.data.participant
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [correct] stays null until the match has finished. */
data class PredictionEntry(val match: Match, val pick: Pick, val correct: Boolean?)

data class BallotEntry(val match: Match, val players: List<String>)

enum class Badge { FirstPrediction, Forecaster, Sharp, Voter, Supporter, Player }

data class Activity(val predictions: List<PredictionEntry> = emptyList(), val ballots: List<BallotEntry> = emptyList()) {
    val settled: Int get() = predictions.count { it.correct != null }
    val hits: Int get() = predictions.count { it.correct == true }
}

private const val ForecasterPicks = 5
private const val SharpHits = 3
private const val SupporterTeams = 3
private const val PlayerPoints = 100

/** Badges come only from things the user really did. */
fun badges(data: UserData, hits: Int): Set<Badge> = buildSet {
    if (data.picks.isNotEmpty()) add(Badge.FirstPrediction)
    if (data.picks.size >= ForecasterPicks) add(Badge.Forecaster)
    if (hits >= SharpHits) add(Badge.Sharp)
    if (data.ballots.isNotEmpty()) add(Badge.Voter)
    if (data.followed.size >= SupporterTeams) add(Badge.Supporter)
    if (data.scores.points >= PlayerPoints) add(Badge.Player)
}

data class ProfileState(
    val activity: Activity = Activity(),
    val loading: Boolean = true,
    val failed: Boolean = false,
)

/**
 * The signed-in user's history.
 * Backend: the server should return predictions and ballots already joined with their matches.
 */
class ProfileViewModel(private val matches: MatchRepository, private val user: UserRepository) : ViewModel() {
    val data = user.data

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, failed = false) }
            try {
                _state.value = ProfileState(activity(user.data.value), loading = false)
            } catch (e: IOException) {
                _state.update { it.copy(loading = false, failed = true) }
            }
        }
    }

    fun save(displayName: String, bio: String, color: Int) = user.update {
        it.copy(profile = it.profile.copy(displayName = displayName.trim(), bio = bio.trim(), color = color))
    }

    private suspend fun activity(data: UserData): Activity {
        val all = matches.allMatches().associateBy { it.id }
        val predictions = data.picks.mapNotNull { (id, pick) ->
            val match = all[id] ?: return@mapNotNull null
            PredictionEntry(match, pick, outcome(match)?.let { it == pick })
        }.sortedByDescending { it.match.kickoff }
        val ballots = data.ballots.mapNotNull { (id, keys) ->
            val match = all[id] ?: return@mapNotNull null
            val detail = matches.detail(id)
            BallotEntry(match, keys.mapNotNull { detail.participant(it)?.player?.name })
        }.sortedByDescending { it.match.kickoff }
        return Activity(predictions, ballots)
    }

    private fun outcome(match: Match): Pick? {
        val score = (match.status as? MatchStatus.Finished)?.score ?: return null
        return when {
            score.home > score.away -> Pick.Home
            score.home < score.away -> Pick.Away
            else -> Pick.Draw
        }
    }
}
