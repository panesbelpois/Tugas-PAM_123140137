package com.newsreader.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsreader.data.model.AnimeItem
import com.newsreader.data.model.UiState
import com.newsreader.data.repository.AnimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: AnimeRepository
) : ViewModel() {
    private val _top5Anime = MutableStateFlow<UiState<List<AnimeItem>>>(UiState.Loading)
    val top5Anime = _top5Anime.asStateFlow()

    private val _animeList = MutableStateFlow<UiState<List<AnimeItem>>>(UiState.Loading)
    val animeList = _animeList.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        _top5Anime.value = UiState.Loading
        _animeList.value = UiState.Loading
        viewModelScope.launch {
            try {
                repository.getTopAnime(limit = 5).collect { list ->
                    _top5Anime.value = UiState.Success(list)
                }
            } catch (e: Exception) {
                _top5Anime.value = UiState.Error(e.message ?: "Failed to load top 5")
            }
        }
        viewModelScope.launch {
            try {
                // Beri sedikit jeda agar tidak terkena rate-limit Jikan API (maks 3 req/sec)
                kotlinx.coroutines.delay(500)
                repository.getTopAnime(limit = 24).collect { list ->
                    _animeList.value = UiState.Success(list)
                }
            } catch (e: Exception) {
                _animeList.value = UiState.Error(e.message ?: "Failed to load anime list")
            }
        }
    }
}
