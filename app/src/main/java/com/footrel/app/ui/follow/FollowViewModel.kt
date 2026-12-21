package com.footrel.app.ui.follow

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Followed team codes and starred match ids, kept in memory only. */
class FollowViewModel : ViewModel() {
    private val _followed = MutableStateFlow(emptySet<String>())
    val followed = _followed.asStateFlow()

    private val _starred = MutableStateFlow(emptySet<String>())
    val starred = _starred.asStateFlow()

    // Backend: persist starred matches; they must rank first among upcoming matches.
    fun toggleStar(id: String) = _starred.update { if (id in it) it - id else it + id }

    fun toggle(code: String) = _followed.update { if (code in it) it - code else it + code }

    fun clear() {
        _followed.value = emptySet()
        _starred.value = emptySet()
    }
}
