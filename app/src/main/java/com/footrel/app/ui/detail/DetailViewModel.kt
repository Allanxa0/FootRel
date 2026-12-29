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
    data class Success(val detail: MatchDetail) : DetailState
}

data class ChatState(
    val messages: List<ChatMessage> = emptyList(),
    val draft: String = "",
    val sending: Boolean = false,
    val failed: Boolean = false,
)

/** MVP ballot while the match is live, and the count once it has finished. */
data class MvpState(
    val selection: Set<PlayerKey> = emptySet(),
    /** The ballot already stored. */
    val saved: Set<PlayerKey> = emptySet(),
    val results: MvpResults? = null,
    val saving: Boolean = false,
    val failed: Boolean = false,
)

sealed interface PollState {
    data object Loading : PollState
    data object Error : PollState
    data class Success(val poll: Poll) : PollState
}

class DetailViewModel(
    private val repository: MatchRepository,
    private val chatRepository: ChatRepository,
    private val predictions: PredictionRepository,
    private val mvpRepository: MvpRepository,
    private val user: UserRepository,
    private val id: String,
) : ViewModel() {
    private val _state = MutableStateFlow<DetailState>(DetailState.Loading)
    val state = _state.asStateFlow()

    private val _chat = MutableStateFlow(ChatState())
    val chat = _chat.asStateFlow()

    private val _poll = MutableStateFlow<PollState>(PollState.Loading)
    val poll = _poll.asStateFlow()

    private val _mvp = MutableStateFlow(MvpState())
    val mvp = _mvp.asStateFlow()

    init {
        load()
        // Signing in or out while the screen is open changes whose votes are shown.
        viewModelScope.launch { user.session.collect { loadPoll() } }
        viewModelScope.launch {
            user.data.map { it.ballots[id].orEmpty() }.distinctUntilChanged()
                .collect { stored -> _mvp.update { it.copy(selection = stored, saved = stored) } }
        }
        viewModelScope.launch {
            val blocked = user.data.map { it.blocked }.distinctUntilChanged()
            combine(chatRepository.messages(id), blocked) { messages, hidden ->
                messages.filterNot { it.author.id in hidden }
            }.collect { messages -> _chat.update { it.copy(messages = messages) } }
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.value = DetailState.Loading
            _state.value = try {
                DetailState.Success(repository.detail(id))
            } catch (e: IOException) {
                DetailState.Error
            }
            loadResults()
        }
    }

    /** Updates a live match in place. A failed attempt keeps what is on screen. */
    fun refresh() {
        val match = (_state.value as? DetailState.Success)?.detail?.match ?: return
        if (match.status !is MatchStatus.Live) return
        viewModelScope.launch {
            try {
                _state.value = DetailState.Success(repository.detail(id))
            } catch (e: IOException) {
                return@launch
            }
            loadResults()
        }
    }

    fun loadResults() {
        val match = (_state.value as? DetailState.Success)?.detail?.match ?: return
        if (match.status !is MatchStatus.Finished) return
        viewModelScope.launch {
            try {
                val results = mvpRepository.results(id)
                _mvp.update { it.copy(results = results, failed = false) }
            } catch (e: IOException) {
                _mvp.update { it.copy(failed = true) }
            }
        }
    }

    /** Adds or removes a player from the ballot; extra choices beyond the limit are ignored. */
    fun togglePick(player: PlayerKey) = _mvp.update {
        val selection = when {
            player in it.selection -> it.selection - player
            it.selection.size < MvpPicks -> it.selection + player
            else -> it.selection
        }
        it.copy(selection = selection, failed = false)
    }

    fun submitBallot() {
        val picks = _mvp.value.selection
        if (picks.isEmpty() || _mvp.value.saving || user.session.value.username == null) return
        _mvp.update { it.copy(saving = true, failed = false) }
        viewModelScope.launch {
            try {
                when (mvpRepository.submit(id, picks)) {
                    BallotResult.Saved -> _mvp.update { it.copy(saving = false, saved = picks) }
                    // The final whistle beat the ballot: show the count instead.
                    BallotResult.Closed -> {
                        _mvp.update { it.copy(saving = false, selection = it.saved) }
                        _state.value = DetailState.Success(repository.detail(id))
                        loadResults()
                    }
                    BallotResult.Invalid -> _mvp.update { it.copy(saving = false, failed = true) }
                }
            } catch (e: IOException) {
                _mvp.update { it.copy(saving = false, failed = true) }
            }
        }
    }

    fun report(messageId: String, reason: ReportReason) {
        viewModelScope.launch {
            try {
                chatRepository.report(id, messageId, reason)
            } catch (e: IOException) {
                _chat.update { it.copy(failed = true) }
            }
        }
    }

    /** Hides everything this author writes, in every match. */
    fun block(author: ChatAuthor) = user.update { it.copy(blocked = it.blocked + (author.id to author.username)) }

    fun loadPoll() = updatePoll { predictions.poll(id) }

    fun vote(pick: Pick) {
        // Voting closes at kickoff. Backend: the server has to enforce this too.
        val match = (_state.value as? DetailState.Success)?.detail?.match ?: return
        if (match.status == MatchStatus.Upcoming) updatePoll { predictions.vote(id, pick) }
    }

    fun onDraft(text: String) = _chat.update { it.copy(draft = text.take(ChatMessageLimit), failed = false) }

    fun send(author: ChatAuthor) {
        val draft = _chat.value.draft
        if (draft.isBlank() || _chat.value.sending) return
        _chat.update { it.copy(sending = true, failed = false) }
        viewModelScope.launch {
            try {
                chatRepository.send(id, author, draft.trim())
                // Keeps anything typed while the message was on its way.
                _chat.update { it.copy(sending = false, draft = if (it.draft == draft) "" else it.draft) }
            } catch (e: IOException) {
                _chat.update { it.copy(sending = false, failed = true) }
            }
        }
    }

    private fun updatePoll(request: suspend () -> Poll) {
        viewModelScope.launch {
            _poll.value = try {
                PollState.Success(request())
            } catch (e: IOException) {
                PollState.Error
            }
        }
    }
}
