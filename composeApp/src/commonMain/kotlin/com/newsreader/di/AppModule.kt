package com.newsreader.di

import com.newsreader.data.local.SettingsManager
import com.newsreader.data.local.datasource.NoteLocalDataSource
import com.newsreader.data.repository.INoteRepository
import com.newsreader.data.repository.NoteRepository
import com.newsreader.database.AppDatabase
import com.newsreader.platform.BatteryInfo
import com.newsreader.platform.DeviceInfo
import com.newsreader.platform.NetworkMonitor
import com.newsreader.presentation.viewmodel.NotesViewModel
import org.koin.core.module.Module
import org.koin.dsl.module

// Platform-specific module providing DatabaseDriverFactory and SettingsFactory
expect fun platformModule(): Module

/**
 * Module data: menyediakan semua dependency lapisan data (database, datasource,
 * repository, settings). Dipisah agar mudah di-override saat testing.
 */
val dataModule = module {

    // ── Database ──────────────────────────────────────────────────────────
    single { AppDatabase(get<com.newsreader.database.DatabaseDriverFactory>().createDriver()) }
    single { NoteLocalDataSource(get()) }

    // ── Repository ────────────────────────────────────────────────────────
    single<INoteRepository> { NoteRepository(get()) }

    // ── Settings ──────────────────────────────────────────────────────────
    single { SettingsManager(get<com.newsreader.data.local.SettingsFactory>().createSettings()) }

    // ── Platform services ─────────────────────────────────────────────────
    single { DeviceInfo() }
    single { NetworkMonitor() }
    single { BatteryInfo() }
}

/**
 * Module ViewModel: menyediakan semua ViewModel.
 * Menggunakan [factory] agar setiap composable mendapat instance segar.
 */
val viewModelModule = module {

    // ── ViewModel ─────────────────────────────────────────────────────────
    factory { NotesViewModel(get(), get()) }
}

/**
 * Daftar semua module yang digunakan aplikasi.
 * Digunakan oleh [MyApplication] saat menginisialisasi Koin.
 */
val appModules = listOf(dataModule, viewModelModule)

