package com.newsreader.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsreader.data.model.AnimeItem
import com.newsreader.data.repository.AnimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SortOption { BY_RATING, BY_YEAR, ALPHABETICAL }

data class GenreAnimeUiState(
    val animeList: List<AnimeItem> = emptyList(),
    val sortedList: List<AnimeItem> = emptyList(),
    val currentSort: SortOption = SortOption.BY_RATING,
    val isLoading: Boolean = false,
    val error: String? = null
)

class GenreAnimeViewModel(
    private val repository: AnimeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GenreAnimeUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    fun loadAnimeForGenre(genreId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                repository.getAnimeByGenre(genreId).collect { list ->
                    val sorted = sortList(list, _uiState.value.currentSort)
                    _uiState.value = _uiState.value.copy(
                        animeList = list,
                        sortedList = sorted,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message ?: "Failed to load")
            }
        }
    }

    fun setSortOption(sort: SortOption) {
        val sorted = sortList(_uiState.value.animeList, sort)
        _uiState.value = _uiState.value.copy(
            currentSort = sort,
            sortedList = sorted
        )
    }

    private fun sortList(list: List<AnimeItem>, sort: SortOption): List<AnimeItem> = when (sort) {
        SortOption.BY_RATING -> list.sortedByDescending { it.score ?: 0.0 }
        SortOption.BY_YEAR -> list.sortedByDescending { it.year ?: 0 }
        SortOption.ALPHABETICAL -> list.sortedBy { it.title }
    }
}
