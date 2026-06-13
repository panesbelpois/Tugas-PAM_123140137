package anisah.octa.tugas4.data

data class ProfileUiState(
    val name: String = "Anisah Octa Rohila",
    val bio: String = "Mahasiswa Teknik Informatika ITERA (NIM: 123140137). Sedang mendalami Artificial Intelligence.",
    val email: String = "anisah.123140137@student.itera.ac.id",
    val phone: String = "+62 812-3456-7890",
    val isDarkMode: Boolean = false,
    val isEditing: Boolean = false
)