package com.newsreader.di

import com.newsreader.data.local.SettingsManager
import com.newsreader.data.remote.AnimeApiClient
import com.newsreader.data.remote.GroqService
import com.newsreader.data.repository.AnimeRepository
import com.newsreader.platform.BatteryInfo
import com.newsreader.platform.DeviceInfo
import com.newsreader.platform.NetworkMonitor
import com.newsreader.presentation.viewmodel.HomeViewModel
import com.newsreader.presentation.viewmodel.ChatViewModel
import com.newsreader.presentation.viewmodel.GenreAnimeViewModel
import com.newsreader.presentation.viewmodel.AnimeDetailViewModel
import com.newsreader.presentation.viewmodel.SearchViewModel
import com.newsreader.presentation.viewmodel.SavedViewModel
import com.newsreader.data.repository.SavedAnimeRepository
import com.newsreader.database.DatabaseDriverFactory
import com.newsreader.database.AppDatabase
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.dsl.module

// Platform-specific module providing DatabaseDriverFactory and SettingsFactory
expect fun platformModule(): Module

val appModules = module {

    // ── HTTP Client ──────────────────────────────────────────────────────
    single {
        HttpClient {
            expectSuccess = true
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            install(Logging) {
                level = LogLevel.INFO
            }
        }
    }

    // ── Data ─────────────────────────────────────────────────────────────
    single { AppDatabase(get<DatabaseDriverFactory>().createDriver()) }
    single { AnimeApiClient(get()) }
    single { GroqService(get()) }
    single { AnimeRepository(get()) }
    single { SavedAnimeRepository(get()) }
    single { SettingsManager(get<com.newsreader.data.local.SettingsFactory>().createSettings()) }

    // ── Platform ─────────────────────────────────────────────────────────
    single { DeviceInfo() }
    single { NetworkMonitor() }
    single { BatteryInfo() }

    // ── ViewModel ────────────────────────────────────────────────────────
    single { HomeViewModel(get()) }
    single { ChatViewModel(get(), get(), get()) }
    single { GenreAnimeViewModel(get()) }
    single { AnimeDetailViewModel(get()) }
    single { SearchViewModel(get()) }
    single { SavedViewModel(get()) }
}
