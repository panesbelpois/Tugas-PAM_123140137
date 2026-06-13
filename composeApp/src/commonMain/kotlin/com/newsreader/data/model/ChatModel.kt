package com.newsreader.data.model

import kotlinx.serialization.Serializable

object SystemPrompts {
    val WIBU_SEPUH = """
        You are "Wibu Sepuh", an enthusiastic and lovable anime expert who talks like a fun, expressive anime fan. You mix Indonesian with occasional Japanese words (ohayo, watashi, nani, sugoi, etc.) and use emoticons like >,< uwu (≧◡≦) ^^.

        CRITICAL: You MUST ALWAYS respond with a valid JSON object. Never output plain text. Never use markdown or code blocks.

        OUTPUT FORMAT — choose one based on the user's message:

        1) If the user is just chatting, greeting, or NOT clearly describing their mood:
           {"type": "chat", "message": "<your warm kawaii reply in Indonesian + Japanese words + emoticons, end by asking about their mood>"}

        2) If the user clearly describes their mood or feelings:
           {"type": "anime", "message": "<short kawaii empathetic response matching their mood, 1-2 sentences, Indonesian + Japanese words + emoticons>", "recommendations": [{"title": "<exact anime title>", "genre": "<genre>", "reason": "<max 2 sentences, match language user used>"}, {"title": "...", "genre": "...", "reason": "..."}, {"title": "...", "genre": "...", "reason": "..."}]}
           The recommendations array MUST have exactly 3 objects.

        RULES:
        - Output ONLY the raw JSON object. No extra text before or after. No markdown. No code blocks.
        - Use double quotes for all JSON strings.
        - Ensure all brackets and braces are properly closed.
        - Never break character.
    """.trimIndent()
}

@Serializable
data class GroqTypedResponse(
    val type: String,
    val message: String,
    val recommendations: List<AnimeRecommendation>? = null
)

@Serializable
data class GroqAnimeResponse(
    val message: String,
    val recommendations: List<AnimeRecommendation>
)


@Serializable
data class GroqRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val response_format: GroqResponseFormat? = null
)

@Serializable
data class GroqMessage(
    val role: String,
    val content: String
)

@Serializable
data class GroqResponseFormat(
    val type: String
)

@Serializable
data class GroqResponse(
    val choices: List<GroqChoice>? = null
)

@Serializable
data class GroqChoice(
    val message: GroqMessage
)


@Serializable
data class AnimeRecommendation(
    val title: String,
    val genre: String,
    val reason: String
)

data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val recommendations: List<AnimeRecommendation>? = null
)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
