package com.newsreader.data.repository

import com.newsreader.data.model.*
import com.newsreader.data.remote.GroqApiClient

class ChatRepository(private val apiClient: GroqApiClient) {
    suspend fun getAnimeRecommendation(mood: String): String {
        val prompt = "You are an anime recommender. The user says their mood is: \"$mood\". " +
            "Recommend 3 anime titles that match this mood. Return only the titles and a short reason for each, formatted nicely."
            
        val request = GroqRequest(
            model = "llama-3.3-70b-versatile",
            messages = listOf(
                GroqMessage(role = "user", content = prompt)
            )
        )
        
        val response = apiClient.generateContent(request)
        
        return response.choices?.firstOrNull()?.message?.content ?: "Sorry, I couldn't find any recommendations right now."
    }
}
