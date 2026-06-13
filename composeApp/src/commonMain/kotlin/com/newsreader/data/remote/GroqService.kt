package com.newsreader.data.remote

import com.newsreader.data.model.*
import com.newsreader.platform.ApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

sealed class GroqReply {
    data class TextReply(val text: String) : GroqReply()
    data class AnimeReply(val message: String, val recommendations: List<AnimeRecommendation>) : GroqReply()
}

class GroqService(private val client: HttpClient) {

    // Raw call — returns the plain text content from Groq
    private suspend fun callGroq(messages: List<GroqMessage>, forceJson: Boolean = false): String {
        val request = GroqRequest(
            model = "llama-3.3-70b-versatile",
            messages = messages,
            response_format = if (forceJson) GroqResponseFormat(type = "json_object") else null
        )
        val httpResponse = client.post("https://api.groq.com/openai/v1/chat/completions") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer ${ApiConfig.groqApiKey}")
            setBody(request)
        }
        val rawBody = httpResponse.bodyAsText()
        if (!httpResponse.status.isSuccess()) {
            throw Exception("API Error ${httpResponse.status.value}: $rawBody")
        }
        val response = Json { ignoreUnknownKeys = true }.decodeFromString<GroqResponse>(rawBody)
        return response.choices?.firstOrNull()?.message?.content
            ?: throw Exception("API tidak mengembalikan respons. Respons: $rawBody")
    }

    // Smart dispatch: AI now always returns a typed JSON object
    suspend fun sendMessage(history: List<ChatMessage>, userText: String): Result<GroqReply> = runCatching {
        val messages = mutableListOf(
            GroqMessage(role = "system", content = SystemPrompts.WIBU_SEPUH)
        )
        // Add last 6 messages to keep context but avoid token explosion
        history.takeLast(6).forEach { msg ->
            // Skip messages that have recommendations to save tokens, only keep text
            if (msg.recommendations.isNullOrEmpty()) {
                val role = if (msg.isUser) "user" else "assistant"
                messages.add(GroqMessage(role = role, content = msg.content))
            }
        }
        messages.add(GroqMessage(role = "user", content = userText))

        // Force JSON response to prevent malformed text output
        val rawText = callGroq(messages, forceJson = true)

        // Try parse as GroqTypedResponse
        val objStart = rawText.indexOf("{")
        val objEnd = rawText.lastIndexOf("}")
        if (objStart != -1 && objEnd != -1 && objEnd > objStart) {
            val rawJson = rawText.substring(objStart, objEnd + 1)
            return@runCatching try {
                val parsed = Json { ignoreUnknownKeys = true }
                    .decodeFromString<GroqTypedResponse>(rawJson)
                
                if (parsed.type == "anime" && !parsed.recommendations.isNullOrEmpty()) {
                    GroqReply.AnimeReply(parsed.message, parsed.recommendations)
                } else {
                    GroqReply.TextReply(parsed.message)
                }
            } catch (e: Exception) {
                GroqReply.TextReply(rawText)
            }
        }

        GroqReply.TextReply(rawText)
    }

    // Legacy kept for ChatRepository compat
    suspend fun getMoodRecommendations(userMood: String): Result<List<AnimeRecommendation>> = runCatching {
        val text = callGroq(
            messages = listOf(
                GroqMessage(role = "system", content = SystemPrompts.WIBU_SEPUH),
                GroqMessage(role = "user", content = userMood)
            ),
            forceJson = true
        )
        val startIndex = text.indexOf("[")
        val endIndex = text.lastIndexOf("]")
        if (startIndex != -1 && endIndex != -1 && endIndex >= startIndex) {
            val rawJson = text.substring(startIndex, endIndex + 1)
            try {
                Json { ignoreUnknownKeys = true }.decodeFromString<List<AnimeRecommendation>>(rawJson)
            } catch (e: Exception) {
                throw Exception("Gagal parse JSON. Teks AI: $text\nError: ${e.message}")
            }
        } else {
            throw Exception("Teks respons kosong atau bukan array JSON. Raw Response: $text")
        }
    }
}
