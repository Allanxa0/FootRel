package com.footrel.app.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.footrel.app.data.NewsCategory
import com.footrel.app.data.NewsItem
import com.footrel.app.data.NewsRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface NewsContent {
    data object Loading : NewsContent
    data object Empty : NewsContent
    data object Error : NewsContent
    data class Success(val items: List<NewsItem>) : NewsContent
}

/** A null [category] shows every story. */
data class NewsState(val category: NewsCategory? = null, val content: NewsContent = NewsContent.Loading)

class NewsViewModel(private val repository: NewsRepository) : ViewModel() {
    private val _state = MutableStateFlow(NewsState())
    val state = _state.asStateFlow()

    private var all = emptyList<NewsItem>()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(content = NewsContent.Loading) }
            try {
                all = repository.latest()
                _state.update { it.copy(content = contentFor(it.category)) }
            } catch (e: IOException) {
                _state.update { it.copy(content = NewsContent.Error) }
            }
        }
    }

    fun onCategory(category: NewsCategory?) = _state.update {
        if (it.content is NewsContent.Loading || it.content is NewsContent.Error) it.copy(category = category)
        else NewsState(category, contentFor(category))
    }

    private fun contentFor(category: NewsCategory?): NewsContent {
        val items = all.filter { category == null || it.category == category }
        return if (items.isEmpty()) NewsContent.Empty else NewsContent.Success(items)
    }
}
