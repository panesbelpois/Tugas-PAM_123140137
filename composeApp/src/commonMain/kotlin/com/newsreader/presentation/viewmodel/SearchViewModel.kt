package com.newsreader.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsreader.data.model.AnimeItem
import com.newsreader.data.model.UiState
import com.newsreader.data.repository.AnimeRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class SearchViewModel(private val repository: AnimeRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<UiState<List<AnimeItem>>>(UiState.Success(emptyList()))
    val searchResults = _searchResults.asStateFlow()

    init {
        viewModelScope.launch {
            @OptIn(FlowPreview::class)
            _searchQuery
                .debounce(500)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        _searchResults.value = UiState.Success(emptyList())
                    } else {
                        searchAnime(query)
                    }
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        // Immediately show loading so the debounce window never shows "No anime found"
        if (query.isNotBlank()) {
            _searchResults.value = UiState.Loading
        } else {
            _searchResults.value = UiState.Success(emptyList())
        }
    }

    private fun searchAnime(query: String) {
        viewModelScope.launch {
            _searchResults.value = UiState.Loading
            try {
                repository.searchAnime(query).collect { animeList ->
                    _searchResults.value = UiState.Success(animeList)
                }
            } catch (e: Exception) {
                _searchResults.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
