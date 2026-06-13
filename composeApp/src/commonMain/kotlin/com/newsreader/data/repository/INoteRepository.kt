package com.newsreader.data.repository

import com.newsreader.domain.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Interface abstraksi untuk NoteRepository.
 * Memungkinkan dependency injection dan mocking pada unit test.
 */
interface INoteRepository {

    /**
     * Mengambil semua catatan, diurutkan berdasarkan parameter [isNewestFirst].
     * @param isNewestFirst true jika urutan terbaru-ke-terlama, false sebaliknya.
     */
    fun getAllNotes(isNewestFirst: Boolean): Flow<List<Note>>

    /**
     * Mengambil catatan berdasarkan ID.
     * @param id ID catatan yang dicari.
     */
    fun getNoteById(id: Long): Flow<Note?>

    /**
     * Mencari catatan berdasarkan query teks.
     * @param query kata kunci pencarian.
     */
    fun searchNotes(query: String): Flow<List<Note>>

    /**
     * Menyimpan catatan baru.
     * @param title judul catatan.
     * @param content isi catatan.
     */
    suspend fun insertNote(title: String, content: String)

    /**
     * Memperbarui catatan yang sudah ada.
     * @param id ID catatan yang akan diperbarui.
     * @param title judul baru.
     * @param content isi baru.
     */
    suspend fun updateNote(id: Long, title: String, content: String)

    /**
     * Menghapus catatan berdasarkan ID.
     * @param id ID catatan yang akan dihapus.
     */
    suspend fun deleteNote(id: Long)
}
