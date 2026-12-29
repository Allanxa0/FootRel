package com.footrel.app.ui.team

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.FollowSamples
import com.footrel.app.data.FormMatch
import com.footrel.app.data.League
import com.footrel.app.data.Match
import com.footrel.app.data.MatchRepository
import com.footrel.app.data.MatchStatus
import com.footrel.app.data.StandingRow
import com.footrel.app.data.Team
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TeamState {
    data object Loading : TeamState
    data object Error : TeamState
    data class Success(
        val team: Team,
        /** Null for national teams. */
        val league: League?,
        /** Live and upcoming, soonest first. */
        val fixtures: List<Match>,
        /** Finished, latest first. */
        val results: List<Match>,
        val form: List<FormMatch>,
        val standings: List<StandingRow>,
    ) : TeamState
}

class TeamViewModel(private val repository: MatchRepository, private val code: String) : ViewModel() {
    private val _state = MutableStateFlow<TeamState>(TeamState.Loading)
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = TeamState.Loading
            _state.value = try {
                content()
            } catch (e: IOException) {
                TeamState.Error
            }
        }
    }

    private suspend fun content(): TeamState {
        val team = (FollowSamples.clubs + FollowSamples.nations).find { it.code == code } ?: return TeamState.Error
        val league = FollowSamples.leagues.entries.find { team in it.value }?.key
        val matches = repository.allMatches()
            .filter { it.home.code == code || it.away.code == code }
            .sortedBy { it.kickoff }
        val (results, fixtures) = matches.partition { it.status is MatchStatus.Finished }
        return TeamState.Success(
            team = team,
            league = league,
            fixtures = fixtures,
            results = results.reversed(),
            form = repository.form(team),
            standings = league?.let { repository.standings(it) }.orEmpty(),
        )
    }
}
