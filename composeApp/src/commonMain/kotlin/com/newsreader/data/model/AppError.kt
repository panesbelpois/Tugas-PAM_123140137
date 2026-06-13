package com.newsreader.data.model

sealed class AppError : Exception() {
    data class RateLimited(val retryAfter: Int = 60) : AppError()
    data class Unauthorized(override val message: String) : AppError()
    data class ServerError(override val message: String) : AppError()
    data class NetworkError(override val message: String) : AppError()
    data class ParseError(override val message: String) : AppError()
}
