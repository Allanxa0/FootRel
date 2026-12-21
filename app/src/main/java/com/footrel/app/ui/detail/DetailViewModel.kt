package com.footrel.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.*
import java.io.IOException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface DetailState {
    data object Loading : DetailState
    data object Error : DetailState
    data class Success(val detail: MatchDetail, val comments: List<String> = emptyList()) : DetailState
}

class DetailViewModel(private val repository: MatchRepository, private val id: String) : ViewModel() {
    private val _state = MutableStateFlow<DetailState>(DetailState.Loading)
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = DetailState.Loading
            _state.value = try {
                DetailState.Success(repository.detail(id))
            } catch (e: IOException) {
                DetailState.Error
            }
        }
    }

    // Backend: send comments to the server and receive other users' comments.
    fun comment(text: String) = edit { it.copy(comments = it.comments + text.trim()) }

    // TEST ONLY: stands in for the live feed so goals can be tried on a live match.
    fun simulateGoal(home: Boolean) = edit { current ->
        val match = current.detail.match
        val live = match.status as? MatchStatus.Live ?: return@edit current
        val score = live.score.run { if (home) copy(home = this.home + 1) else copy(away = away + 1) }
        val team = if (home) current.detail.home else current.detail.away
        val goal = MatchEvent(live.minute, home, EventType.Goal, team.starters[9].name)
        current.copy(
            detail = current.detail.copy(
                match = match.copy(status = live.copy(score = score)),
                events = current.detail.events + goal,
            ),
        )
    }

    private fun edit(change: (DetailState.Success) -> DetailState.Success) =
        _state.update { if (it is DetailState.Success) change(it) else it }
}
