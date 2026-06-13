package com.newsreader.data.remote

import com.newsreader.data.model.GroqRequest
import com.newsreader.data.model.GroqResponse
import com.newsreader.platform.ApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType

class GroqApiClient(private val httpClient: HttpClient) {
    suspend fun generateContent(request: GroqRequest): GroqResponse {
        val apiKey = ApiConfig.groqApiKey
        return httpClient.post("https://api.groq.com/openai/v1/chat/completions") {
            header("Authorization", "Bearer ${apiKey}")
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }
}
