package com.footrel.app.ui.home

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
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
    data class Success(
        val featured: List<Match>,
        val mine: List<Match>,
        val others: List<Match>,
    ) : HomeContent
}

/** A null [league] is the "following" feed. */
data class HomeState(
    val league: League? = null,
    val content: HomeContent = HomeContent.Loading,
    val starred: Set<String> = emptySet(),
)

private const val FeaturedLimit = 3

class HomeViewModel(
    private val repository: MatchRepository,
    private val followed: StateFlow<Set<String>>,
    private val starred: StateFlow<Set<String>>,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var loaded: List<Match>? = null

    init {
        load()
        viewModelScope.launch {
            combine(followed, starred) { _, ids -> ids }.collect { ids ->
                _state.update { it.copy(starred = ids, content = loaded?.let(::toContent) ?: it.content) }
            }
        }
    }

    fun onLeagueSelected(league: League?) {
        if (league == _state.value.league) return
        _state.update { it.copy(league = league) }
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        loaded = null
        _state.update { it.copy(content = HomeContent.Loading) }
        val league = _state.value.league
        loadJob = viewModelScope.launch {
            val content = try {
                val all = if (league != null) repository.matches(league) else allUpcoming()
                loaded = all
                toContent(all)
            } catch (e: IOException) {
                HomeContent.Error
            }
            _state.update { it.copy(content = content) }
        }
    }

    // Next matches of the five major leagues and of national teams.
    private suspend fun allUpcoming(): List<Match> = coroutineScope {
        val leagues = League.entries.map { async { repository.matches(it) } }
        (leagues.awaitAll().flatten() + repository.nationalMatches())
            .filterNot { it.status is MatchStatus.Finished }
    }

    // Priority rule (sample data for now; the backend should apply it): starred matches and matches
    // of followed teams go first. Without any, upcoming matches are ordered by kickoff only.
    private fun toContent(all: List<Match>): HomeContent {
        if (all.isEmpty()) return HomeContent.Empty
        val teams = followed.value
        val ids = starred.value
        fun isMine(m: Match) = m.id in ids || m.home.code in teams || m.away.code in teams

        val ordered = all.sortedWith(compareBy<Match> { !isMine(it) }.thenBy { it.kickoff })
        val live = ordered.filter { it.status is MatchStatus.Live }
        val upcoming = ordered.filter { it.status is MatchStatus.Upcoming }
        val finished = ordered.filter { it.status is MatchStatus.Finished }
        val featured = live.ifEmpty { upcoming }.take(FeaturedLimit)
        val (mine, others) = (upcoming + live + finished).filterNot { it in featured }.partition(::isMine)
        return HomeContent.Success(featured, mine, others)
    }
}
