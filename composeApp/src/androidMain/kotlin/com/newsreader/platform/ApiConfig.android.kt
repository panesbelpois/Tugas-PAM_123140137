package com.newsreader.platform

import org.example.project.BuildConfig

actual object ApiConfig {
    actual val groqApiKey: String = BuildConfig.GROQ_API_KEY
}
