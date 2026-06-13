package org.example.project.model

import androidx.compose.runtime.mutableStateListOf

data class Note(
    val id: Int,
    val title: String,
    val content: String,
    val isFavorite: Boolean = false,
    val color: NoteColor = NoteColor.PINK
)

enum class NoteColor(val hex: Long) {
    PINK(0xFFFCE4EC),
    LAVENDER(0xFFF3E5F5),
    PEACH(0xFFFFF3E0),
    MINT(0xFFE8F5E9),
    SKY(0xFFE3F2FD)
}

// Sample data
val sampleNotes = mutableStateListOf(
    Note(1, "Belajar Compose", "Hari ini belajar tentang State Management dan recomposition di Jetpack Compose Multiplatform.", isFavorite = true, color = NoteColor.PINK),
    Note(2, "Resep Kue", "Tepung 200gr, gula 150gr, telur 3 butir, mentega 100gr. Aduk rata lalu panggang 180°C selama 30 menit.", isFavorite = false, color = NoteColor.PEACH),
    Note(3, "Tugas Kuliah", "1. Navigasi antar layar\n2. Bottom Navigation\n3. Passing arguments\n4. Back navigation", isFavorite = true, color = NoteColor.LAVENDER),
    Note(4, "Daftar Belanja", "- Susu UHT\n- Roti gandum\n- Sayuran segar\n- Buah-buahan\n- Yogurt", isFavorite = false, color = NoteColor.MINT),
    Note(5, "Ide Proyek", "Membuat aplikasi manajemen tugas dengan fitur reminder, kategori, dan sinkronisasi cloud.", isFavorite = true, color = NoteColor.SKY),
    Note(6, "Quote Favorit", "\"The only way to do great work is to love what you do.\" - Steve Jobs", isFavorite = true, color = NoteColor.PINK),
)