package com.newsreader.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsreader.data.model.AnimeRecommendation
import com.newsreader.data.model.ChatMessage
import com.newsreader.data.model.ChatUiState
import com.newsreader.data.remote.GroqReply
import com.newsreader.data.remote.GroqService
import com.newsreader.data.repository.AnimeRepository
import com.newsreader.data.repository.SavedAnimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class ChatViewModel(
    private val groqService: GroqService,
    private val savedAnimeRepository: SavedAnimeRepository,
    private val animeRepository: AnimeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChatUiState(
            messages = listOf(
                ChatMessage(
                    content = "Ohayooo! Onii-chan bagaimanaa kabar onii-chan hari ini?? >,< mau cerita tentang mood kamu biar watashi rekomendasiin 3 anime yang pas buat keadaan kamu sekarang! (≧◡≦)",
                    isUser = false
                )
            )
        )
    )
    val uiState = _uiState.asStateFlow()

    fun sendMessage(userText: String) {
        if (userText.isBlank()) return
        
        val currentMessages = _uiState.value.messages
        val userMsg = ChatMessage(content = userText, isUser = true)
        
        _uiState.value = _uiState.value.copy(
            messages = currentMessages + userMsg,
            isLoading = true,
            error = null
        )
        
        viewModelScope.launch {
            // Pass the current messages (history) to the service
            val result = groqService.sendMessage(currentMessages, userText)
            
            result.onSuccess { reply ->
                val aiMsg = when (reply) {
                    is GroqReply.AnimeReply -> ChatMessage(
                        content = reply.message,
                        isUser = false,
                        recommendations = reply.recommendations
                    )
                    is GroqReply.TextReply -> ChatMessage(
                        content = reply.text,
                        isUser = false
                    )
                }
                _uiState.value = _uiState.value.copy(
                    messages = _uiState.value.messages + aiMsg,
                    isLoading = false
                )
            }.onFailure { error ->
                val errorMsg = ChatMessage(
                    content = "Nani?! Terjadi kesalahan: ${error.message ?: "Gagal mendapatkan respons"} (>_<)",
                    isUser = false
                )
                _uiState.value = _uiState.value.copy(
                    messages = _uiState.value.messages + errorMsg,
                    error = error.message,
                    isLoading = false
                )
            }
        }
    }

    fun addToPlanning(anime: AnimeRecommendation) {
        viewModelScope.launch {
            try {
                // Try to find the real anime from Jikan API to get the poster and real ID
                val searchResult = animeRepository.searchAnime(anime.title, limit = 1).firstOrNull()?.firstOrNull()
                
                val idToSave = searchResult?.mal_id?.toLong() ?: anime.title.hashCode().toLong().let { if (it < 0) -it else it }
                val coverToSave = searchResult?.images?.jpg?.image_url ?: "https://cdn.myanimelist.net/images/anime/10/78745.jpg" // fallback placeholder
                val titleToSave = searchResult?.title ?: anime.title

                savedAnimeRepository.insertOrUpdateAnime(
                    id = idToSave,
                    title = titleToSave,
                    coverUrl = coverToSave,
                    status = "PLANNING",
                    rating = null,
                    isFavorite = false
                )
            } catch (e: Exception) {
                // Fallback if API call fails
                val fakeId = anime.title.hashCode().toLong().let { if (it < 0) -it else it }
                savedAnimeRepository.insertOrUpdateAnime(
                    id = fakeId,
                    title = anime.title,
                    coverUrl = "https://cdn.myanimelist.net/images/anime/10/78745.jpg", // fallback placeholder
                    status = "PLANNING",
                    rating = null,
                    isFavorite = false
                )
            }
        }
    }
}
