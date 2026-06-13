package com.newsreader.data.remote

import com.newsreader.data.model.AnimeDetailResponse
import com.newsreader.data.model.AnimeResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AnimeApiClient(private val httpClient: HttpClient) {
    suspend fun getTopAnime(limit: Int = 24): AnimeResponse {
        return retryWithBackoff {
            httpClient.get("https://api.jikan.moe/v4/top/anime") {
                parameter("limit", limit)
            }.body()
        }
    }

    suspend fun getAnimeByGenre(genreId: Int, limit: Int = 24): AnimeResponse {
        return retryWithBackoff {
            httpClient.get("https://api.jikan.moe/v4/anime") {
                parameter("genres", genreId)
                parameter("limit", limit)
            }.body()
        }
    }

    suspend fun getAnimeDetail(malId: Int): AnimeDetailResponse {
        return retryWithBackoff {
            httpClient.get("https://api.jikan.moe/v4/anime/$malId/full").body()
        }
    }

    suspend fun searchAnime(query: String, limit: Int = 24): AnimeResponse {
        return retryWithBackoff {
            httpClient.get("https://api.jikan.moe/v4/anime") {
                parameter("q", query)
                parameter("limit", limit)
            }.body()
        }
    }
}
