package anisah.octa.tugas4 // Sesuaikan package

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import anisah.octa.tugas4.ui.ProfileScreen
import anisah.octa.tugas4.viewmodel.ProfileViewModel

@Composable
fun App() {
    // Inisialisasi ViewModel
    val profileViewModel: ProfileViewModel = viewModel { ProfileViewModel() }

    // Collect UI State dari ViewModel
    val uiState by profileViewModel.uiState.collectAsState()

    // Menyiapkan tema gelap/terang (Bonus +10%)
    val colors = if (uiState.isDarkMode) {
        darkColorScheme()
    } else {
        lightColorScheme()
    }

    MaterialTheme(colorScheme = colors) {
        Surface {
            ProfileScreen(
                uiState = uiState,
                viewModel = profileViewModel
            )
        }
    }
}