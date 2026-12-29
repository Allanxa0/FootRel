package com.footrel.app.ui.follow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.UserData
import com.footrel.app.data.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Followed team codes, favorite club and nation, and starred match ids of the current user or guest. */
class FollowViewModel(private val user: UserRepository) : ViewModel() {
    val followed = observe { it.followed }
    val starred = observe { it.starred }
    val favoriteClub = observe { it.favoriteClub }
    val favoriteNation = observe { it.favoriteNation }

    fun setFavoriteClub(code: String) = user.update { it.copy(favoriteClub = code) }

    fun setFavoriteNation(code: String) = user.update { it.copy(favoriteNation = code) }

    fun toggleStar(id: String) = user.update { it.copy(starred = it.starred.toggle(id)) }

    fun toggle(code: String) = user.update { it.copy(followed = it.followed.toggle(code)) }

    private fun Set<String>.toggle(value: String) = if (value in this) this - value else this + value

    private fun <T> observe(select: (UserData) -> T): StateFlow<T> =
        user.data.map(select).stateIn(viewModelScope, SharingStarted.Eagerly, select(user.data.value))
}
