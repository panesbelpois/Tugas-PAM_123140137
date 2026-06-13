package com.newsreader.data.remote.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.Serializable

@Serializable
data class RemoteNoteDto(
    val id: Long,
    val userId: Long,
    val title: String,
    val body: String
)

class NoteRemoteDataSource(
    private val httpClient: HttpClient
) {
    suspend fun fetchRemoteNotes(): List<RemoteNoteDto> {
        return try {
            httpClient.get("https://jsonplaceholder.typicode.com/posts").body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
