package com.newsreader.data.remote

import com.newsreader.data.model.AppError
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.delay

suspend fun <T> retryWithBackoff(
    times: Int = 3,
    initialDelay: Long = 1000L,
    maxDelay: Long = 10000L,
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    var attempt = 0
    while (true) {
        try {
            return block()
        } catch (e: Exception) {
            val appError = when (e) {
                is ClientRequestException -> {
                    when (e.response.status.value) {
                        429 -> AppError.RateLimited()
                        401, 403 -> AppError.Unauthorized(e.message ?: "Unauthorized")
                        in 500..599 -> AppError.ServerError(e.message ?: "Server Error")
                        else -> AppError.NetworkError(e.message ?: "Network Error")
                    }
                }
                is kotlinx.serialization.SerializationException -> AppError.ParseError(e.message ?: "Parse error")
                else -> AppError.NetworkError(e.message ?: "Unknown Error")
            }

            if (appError is AppError.RateLimited || appError is AppError.ServerError) {
                attempt++
                if (attempt >= times) throw appError
                delay(currentDelay)
                currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
            } else {
                throw appError
            }
        }
    }
}
