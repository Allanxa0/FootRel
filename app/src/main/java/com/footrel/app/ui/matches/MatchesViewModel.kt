package com.footrel.app.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.League
import com.footrel.app.data.Match
import com.footrel.app.data.MatchRepository
import com.footrel.app.data.MatchStatus
import java.io.IOException
import java.text.Normalizer
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MatchFilter { All, Live, Upcoming, Finished, Favorites }

sealed interface MatchesContent {
    data object Loading : MatchesContent
    data object Error : MatchesContent
    data object Empty : MatchesContent
    data class Success(val live: List<Match>, val upcoming: List<Match>, val finished: List<Match>) : MatchesContent
}

data class MatchesState(
    val query: String = "",
    val filter: MatchFilter = MatchFilter.All,
    val content: MatchesContent = MatchesContent.Loading,
    val starred: Set<String> = emptySet(),
)

private val Accents = Regex("\\p{Mn}+")

private fun String.plain(): String = Normalizer.normalize(this, Normalizer.Form.NFD).replace(Accents, "").lowercase()

/** Every match, searchable by team or competition. Backend: move the search to the server. */
class MatchesViewModel(
    private val repository: MatchRepository,
    private val starred: StateFlow<Set<String>>,
) : ViewModel() {
    private val _state = MutableStateFlow(MatchesState())
    val state = _state.asStateFlow()

    private var all: List<Match>? = null

    init {
        load()
        viewModelScope.launch {
            starred.collect { ids -> refresh { it.copy(starred = ids) } }
        }
    }

    fun load() {
        _state.update { it.copy(content = MatchesContent.Loading) }
        viewModelScope.launch {
            try {
                all = coroutineScope {
                    val leagues = League.entries.map { async { repository.matches(it) } }
                    leagues.awaitAll().flatten() + repository.nationalMatches()
                }
                refresh { it }
            } catch (e: IOException) {
                _state.update { it.copy(content = MatchesContent.Error) }
            }
        }
    }

    fun onQuery(query: String) = refresh { it.copy(query = query) }

    fun onFilter(filter: MatchFilter) = refresh { it.copy(filter = filter) }

    private fun refresh(change: (MatchesState) -> MatchesState) = _state.update {
        val next = change(it)
        val loaded = all ?: return@update next
        next.copy(content = filtered(loaded, next))
    }

    private fun filtered(matches: List<Match>, state: MatchesState): MatchesContent {
        val query = state.query.trim().plain()
        val found = matches.filter { match ->
            val inQuery = query.isEmpty() ||
                listOfNotNull(match.home.name, match.away.name, match.league?.displayName)
                    .any { query in it.plain() }
            val inFilter = when (state.filter) {
                MatchFilter.All -> true
                MatchFilter.Live -> match.status is MatchStatus.Live
                MatchFilter.Upcoming -> match.status == MatchStatus.Upcoming
                MatchFilter.Finished -> match.status is MatchStatus.Finished
                MatchFilter.Favorites -> match.id in state.starred
            }
            inQuery && inFilter
        }.sortedBy { it.kickoff }
        if (found.isEmpty()) return MatchesContent.Empty
        return MatchesContent.Success(
            live = found.filter { it.status is MatchStatus.Live },
            upcoming = found.filter { it.status == MatchStatus.Upcoming },
            finished = found.filter { it.status is MatchStatus.Finished }.reversed(),
        )
    }
}
