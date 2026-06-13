package com.newsreader.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.newsreader.database.AppDatabase
import com.newsreader.database.SavedAnimeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

class SavedAnimeRepository(private val database: AppDatabase) {
    private val queries = database.savedAnimeQueries

    fun getAllSavedAnime(): Flow<List<SavedAnimeEntity>> {
        return queries.selectAll().asFlow().mapToList(Dispatchers.IO)
    }

    fun getFavorites(): Flow<List<SavedAnimeEntity>> {
        return queries.selectFavorites().asFlow().mapToList(Dispatchers.IO)
    }

    fun getAnimeByStatus(status: String): Flow<List<SavedAnimeEntity>> {
        return queries.selectByStatus(status).asFlow().mapToList(Dispatchers.IO)
    }

    fun countByStatus(status: String): Flow<Long> {
        return queries.countByStatus(status).asFlow().mapToOne(Dispatchers.IO)
    }

    fun countFavorites(): Flow<Long> {
        return queries.countFavorites().asFlow().mapToOne(Dispatchers.IO)
    }

    fun getAnimeById(id: Long): Flow<SavedAnimeEntity?> {
        // mapToOneOrNull is not standard in some versions, so mapToList and take first
        return queries.selectById(id).asFlow().mapToList(Dispatchers.IO)
            .map { it.firstOrNull() }
    }

    suspend fun insertOrUpdateAnime(
        id: Long,
        title: String,
        coverUrl: String,
        status: String,
        rating: Long?,
        isFavorite: Boolean
    ) {
        val now = Clock.System.now().toEpochMilliseconds()
        queries.insertOrReplace(
            id = id,
            title = title,
            coverUrl = coverUrl,
            status = status,
            rating = rating,
            isFavorite = if (isFavorite) 1L else 0L,
            addedAt = now
        )
    }

    suspend fun updateStatus(id: Long, status: String) {
        queries.updateStatus(status, id)
    }

    suspend fun updateRating(id: Long, rating: Long?) {
        queries.updateRating(rating, id)
    }

    suspend fun updateFavorite(id: Long, isFavorite: Boolean) {
        queries.updateFavorite(if (isFavorite) 1L else 0L, id)
    }

    suspend fun deleteAnime(id: Long) {
        queries.delete(id)
    }
}
