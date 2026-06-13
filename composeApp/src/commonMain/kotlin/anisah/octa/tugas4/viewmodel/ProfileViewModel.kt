package anisah.octa.tugas4.viewmodel

import androidx.lifecycle.ViewModel
import anisah.octa.tugas4.data.ProfileUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProfileViewModel : ViewModel() {
    // State internal yang bisa diubah
    private val _uiState = MutableStateFlow(ProfileUiState())
    // State publik yang hanya bisa dibaca oleh View
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // Fungsi-fungsi untuk mengubah state (Event Handlers)
    fun updateName(newName: String) {
        _uiState.update { it.copy(name = newName) }
    }

    fun updateBio(newBio: String) {
        _uiState.update { it.copy(bio = newBio) }
    }

    fun toggleEditMode() {
        _uiState.update { it.copy(isEditing = !it.isEditing) }
    }

    fun toggleDarkMode(isDark: Boolean) {
        _uiState.update { it.copy(isDarkMode = isDark) }
    }
}