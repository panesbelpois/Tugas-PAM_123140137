package com.newsreader.platform

import java.io.File
import java.util.Properties

actual object ApiConfig {
    actual val groqApiKey: String by lazy {
        val properties = Properties()
        val file = File("local.properties")
        if (file.exists()) {
            properties.load(file.inputStream())
        }
        properties.getProperty("groq.api.key") ?: ""
    }
}
