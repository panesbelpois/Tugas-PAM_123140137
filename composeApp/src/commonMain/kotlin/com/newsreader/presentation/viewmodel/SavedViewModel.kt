package com.newsreader.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsreader.data.repository.SavedAnimeRepository
import com.newsreader.database.SavedAnimeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import com.newsreader.data.model.AnimeDetail

class SavedViewModel(
    private val repository: SavedAnimeRepository
) : ViewModel() {

    private val _animeList = MutableStateFlow<List<SavedAnimeEntity>>(emptyList())
    val animeList: StateFlow<List<SavedAnimeEntity>> = _animeList.asStateFlow()

    private val _favorites = MutableStateFlow<List<SavedAnimeEntity>>(emptyList())
    val favorites: StateFlow<List<SavedAnimeEntity>> = _favorites.asStateFlow()

    // Stats
    private val _watchingCount = MutableStateFlow(0L)
    val watchingCount = _watchingCount.asStateFlow()

    private val _planningCount = MutableStateFlow(0L)
    val planningCount = _planningCount.asStateFlow()

    private val _finishedCount = MutableStateFlow(0L)
    val finishedCount = _finishedCount.asStateFlow()

    private val _favoritesCount = MutableStateFlow(0L)
    val favoritesCount = _favoritesCount.asStateFlow()

    init {
        loadAnimeByStatus("WATCHING") // Default tab
        loadFavorites()
        loadStats()
    }

    private var animeJob: kotlinx.coroutines.Job? = null

    fun loadAnimeByStatus(status: String) {
        animeJob?.cancel()
        animeJob = viewModelScope.launch {
            repository.getAnimeByStatus(status)
                .catch { }
                .collect { list ->
                    _animeList.value = list
                }
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            repository.getFavorites()
                .catch { }
                .collect { list ->
                    _favorites.value = list
                }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            repository.countByStatus("WATCHING").collect { _watchingCount.value = it }
        }
        viewModelScope.launch {
            repository.countByStatus("PLANNING").collect { _planningCount.value = it }
        }
        viewModelScope.launch {
            repository.countByStatus("FINISHED").collect { _finishedCount.value = it }
        }
        viewModelScope.launch {
            repository.countFavorites().collect { _favoritesCount.value = it }
        }
    }

    fun updateStatus(id: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateStatus(id, newStatus)
        }
    }

    fun updateRating(id: Long, rating: Long?) {
        viewModelScope.launch {
            repository.updateRating(id, rating)
        }
    }

    fun toggleFavorite(anime: SavedAnimeEntity) {
        viewModelScope.launch {
            val currentlyFavorite = anime.isFavorite == 1L
            repository.updateFavorite(anime.id, !currentlyFavorite)
        }
    }

    fun getSavedAnimeFlow(id: Long): Flow<SavedAnimeEntity?> {
        return repository.getAnimeById(id)
    }

    fun saveAnime(anime: AnimeDetail, status: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.insertOrUpdateAnime(
                id = anime.mal_id.toLong(),
                title = anime.title,
                coverUrl = anime.images.jpg.large_image_url ?: anime.images.jpg.image_url,
                status = status,
                rating = null,
                isFavorite = isFavorite
            )
        }
    }

    fun removeAnime(id: Long) {
        viewModelScope.launch {
            repository.deleteAnime(id)
        }
    }
}
