package com.footrel.app.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.AuthError
import com.footrel.app.data.AuthException
import com.footrel.app.data.AuthRepository
import com.footrel.app.data.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DeleteState(val deleting: Boolean = false, val deleted: Boolean = false, val failure: AuthError? = null)

class DeleteAccountViewModel(private val auth: AuthRepository, private val user: UserRepository) : ViewModel() {
    private val _state = MutableStateFlow(DeleteState())
    val state = _state.asStateFlow()

    fun delete() {
        val username = user.session.value.username ?: return
        if (_state.value.deleting) return
        _state.value = DeleteState(deleting = true)
        viewModelScope.launch {
            _state.value = try {
                auth.deleteAccount(username)
                // Local data is only erased once the server has accepted the request.
                user.deleteAccountData()
                DeleteState(deleted = true)
            } catch (e: AuthException) {
                DeleteState(failure = e.error)
            }
        }
    }

    fun dismiss() {
        _state.value = DeleteState()
    }
}
