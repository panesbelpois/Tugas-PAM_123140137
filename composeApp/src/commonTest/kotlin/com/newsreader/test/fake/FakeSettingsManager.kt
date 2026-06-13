package com.newsreader.test.fake

import com.russhwolf.settings.MapSettings
import com.newsreader.data.local.SettingsManager

/**
 * Membuat [SettingsManager] palsu menggunakan [MapSettings] (in-memory).
 * Cocok untuk penggunaan di unit test tanpa platform dependency.
 */
fun createFakeSettingsManager(): SettingsManager {
    return SettingsManager(MapSettings())
}
