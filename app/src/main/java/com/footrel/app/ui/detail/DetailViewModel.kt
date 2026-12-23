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

sealed interface PollState {
    data object Loading : PollState
    data object Error : PollState
    data class Success(val poll: Poll) : PollState
}

class DetailViewModel(
    private val repository: MatchRepository,
    private val chatRepository: ChatRepository,
    private val predictions: PredictionRepository,
    private val id: String,
) : ViewModel() {
    private val _state = MutableStateFlow<DetailState>(DetailState.Loading)
    val state = _state.asStateFlow()

    private val _chat = MutableStateFlow(ChatState())
    val chat = _chat.asStateFlow()

    private val _poll = MutableStateFlow<PollState>(PollState.Loading)
    val poll = _poll.asStateFlow()

    init {
        load()
        loadPoll()
        viewModelScope.launch {
            chatRepository.messages(id).collect { messages -> _chat.update { it.copy(messages = messages) } }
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
        }
    }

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
