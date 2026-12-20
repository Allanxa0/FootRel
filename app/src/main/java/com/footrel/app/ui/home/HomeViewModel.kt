package com.footrel.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.League
import com.footrel.app.data.Match
import com.footrel.app.data.MatchRepository
import com.footrel.app.data.MatchStatus
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface HomeContent {
    data object Loading : HomeContent
    data object Empty : HomeContent
    data object Error : HomeContent
    data class Success(val featured: List<Match>, val matches: List<Match>) : HomeContent
}

data class HomeState(
    val league: League = League.entries.first(),
    val content: HomeContent = HomeContent.Loading,
)

private const val FeaturedLimit = 3

class HomeViewModel(private val repository: MatchRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onLeagueSelected(league: League) {
        if (league == _state.value.league) return
        _state.update { it.copy(league = league) }
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        _state.update { it.copy(content = HomeContent.Loading) }
        val league = _state.value.league
        loadJob = viewModelScope.launch {
            val content = try {
                toContent(repository.matches(league))
            } catch (e: IOException) {
                HomeContent.Error
            }
            _state.update { it.copy(content = content) }
        }
    }

    // Live matches are featured; when none is live, the next kickoffs take their place.
    private fun toContent(all: List<Match>): HomeContent {
        if (all.isEmpty()) return HomeContent.Empty
        val live = all.filter { it.status is MatchStatus.Live }
        val upcoming = all.filter { it.status is MatchStatus.Upcoming }.sortedBy { it.kickoff }
        val finished = all.filter { it.status is MatchStatus.Finished }.sortedByDescending { it.kickoff }
        val featured = live.ifEmpty { upcoming }.take(FeaturedLimit)
        val rest = (live + upcoming + finished).filterNot { it in featured }
        return HomeContent.Success(featured = featured, matches = rest)
    }
}
