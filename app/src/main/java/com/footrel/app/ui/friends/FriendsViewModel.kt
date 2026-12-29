package com.footrel.app.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.FriendRepository
import com.footrel.app.data.RequestResult
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The add-by-ID form. [failed] means the server could not be reached. */
data class RequestForm(
    val id: String = "",
    val result: RequestResult? = null,
    val sending: Boolean = false,
    val failed: Boolean = false,
)

class FriendsViewModel(private val repository: FriendRepository) : ViewModel() {
    val friends = repository.friends
    val requests = repository.requests
    val incoming = repository.incoming

    private val _form = MutableStateFlow(RequestForm())
    val form = _form.asStateFlow()

    fun onId(text: String) = _form.update { RequestForm(id = text.take(12)) }

    fun send(ownId: String) {
        val id = _form.value.id
        if (id.isBlank() || _form.value.sending) return
        _form.update { it.copy(sending = true, result = null, failed = false) }
        attempt {
            val result = repository.sendRequest(id, ownId)
            _form.value = RequestForm(id = if (result == RequestResult.Sent) "" else id, result = result)
        }
    }

    fun cancel(id: String) = attempt { repository.cancelRequest(id) }

    fun remove(id: String) = attempt { repository.remove(id) }

    fun answer(id: String, accept: Boolean) = attempt { repository.answer(id, accept) }

    private fun attempt(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: IOException) {
                _form.update { it.copy(sending = false, failed = true) }
            }
        }
    }
}
