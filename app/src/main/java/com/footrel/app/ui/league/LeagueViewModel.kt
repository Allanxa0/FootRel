package com.footrel.app.ui.league

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.League
import com.footrel.app.data.Match
import com.footrel.app.data.MatchRepository
import com.footrel.app.data.StandingRow
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface LeagueContent {
    data object Loading : LeagueContent
    data object Error : LeagueContent
    data class Success(val standings: List<StandingRow>, val matches: List<Match>) : LeagueContent
}

data class LeagueState(val league: League, val content: LeagueContent = LeagueContent.Loading)

/** Table and fixtures of one competition; the user can move between competitions. */
class LeagueViewModel(private val repository: MatchRepository, start: League) : ViewModel() {
    private val _state = MutableStateFlow(LeagueState(start))
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun onLeague(league: League) {
        if (league == _state.value.league) return
        _state.value = LeagueState(league)
        load()
    }

    fun load() {
        val league = _state.value.league
        _state.update { it.copy(content = LeagueContent.Loading) }
        viewModelScope.launch {
            val content = try {
                LeagueContent.Success(
                    repository.standings(league),
                    repository.matches(league).sortedBy { it.kickoff },
                )
            } catch (e: IOException) {
                LeagueContent.Error
            }
            // A slow answer for a previous competition is dropped.
            _state.update { if (it.league == league) it.copy(content = content) else it }
        }
    }
}
