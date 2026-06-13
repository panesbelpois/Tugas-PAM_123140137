package com.newsreader.data.local

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager(private val settings: Settings) {

    private val _theme = MutableStateFlow(settings.getInt("THEME_PREF", 0))
    private val _sortOrder = MutableStateFlow(settings.getBoolean("SORT_ORDER", true))
    private val _profileName = MutableStateFlow(settings.getString("PROFILE_NAME", "Anisah Octa Rohila"))
    private val _profileDesc = MutableStateFlow(settings.getString("PROFILE_DESC", "NIM: 123140137"))
    private val _profileImagePath = MutableStateFlow(settings.getString("PROFILE_IMAGE_PATH", ""))

    suspend fun setTheme(themeIndex: Int) {
        settings.putInt("THEME_PREF", themeIndex)
        _theme.value = themeIndex
    }

    fun getTheme(): StateFlow<Int> {
        return _theme.asStateFlow()
    }

    suspend fun setSortOrder(isNewestFirst: Boolean) {
        settings.putBoolean("SORT_ORDER", isNewestFirst)
        _sortOrder.value = isNewestFirst
    }

    fun getSortOrder(): StateFlow<Boolean> {
        return _sortOrder.asStateFlow()
    }

    suspend fun setProfileName(name: String) {
        settings.putString("PROFILE_NAME", name)
        _profileName.value = name
    }

    fun getProfileName(): StateFlow<String> = _profileName.asStateFlow()

    suspend fun setProfileDescription(desc: String) {
        settings.putString("PROFILE_DESC", desc)
        _profileDesc.value = desc
    }

    fun getProfileDescription(): StateFlow<String> = _profileDesc.asStateFlow()

    suspend fun setProfileImagePath(path: String) {
        settings.putString("PROFILE_IMAGE_PATH", path)
        _profileImagePath.value = path
    }

    fun getProfileImagePath(): StateFlow<String> = _profileImagePath.asStateFlow()
}
