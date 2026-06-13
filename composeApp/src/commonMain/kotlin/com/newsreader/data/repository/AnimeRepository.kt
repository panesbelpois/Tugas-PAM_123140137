package com.newsreader.data.repository

import com.newsreader.data.model.AnimeDetail
import com.newsreader.data.model.AnimeItem
import com.newsreader.data.remote.AnimeApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AnimeRepository(private val apiClient: AnimeApiClient) {
    fun getTopAnime(limit: Int = 24): Flow<List<AnimeItem>> = flow {
        val response = apiClient.getTopAnime(limit)
        emit(response.data)
    }

    fun getAnimeByGenre(genreId: Int, limit: Int = 24): Flow<List<AnimeItem>> = flow {
        val response = apiClient.getAnimeByGenre(genreId, limit)
        emit(response.data)
    }

    fun getAnimeDetail(malId: Int): Flow<AnimeDetail> = flow {
        val response = apiClient.getAnimeDetail(malId)
        emit(response.data)
    }

    fun searchAnime(query: String, limit: Int = 24): Flow<List<AnimeItem>> = flow {
        val response = apiClient.searchAnime(query, limit)
        emit(response.data)
    }
}
