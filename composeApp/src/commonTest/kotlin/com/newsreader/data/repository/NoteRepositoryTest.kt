package com.newsreader.data.repository

import com.newsreader.database.NoteEntity
import com.newsreader.domain.model.Note
import com.newsreader.test.fake.FakeNoteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Unit Test untuk [NoteRepository] / [INoteRepository].
 *
 * Menggunakan pola AAA (Arrange - Act - Assert).
 * Test berjalan di commonTest menggunakan [FakeNoteRepository] sebagai implementasi palsu.
 */
class NoteRepositoryTest {

    private lateinit var repository: FakeNoteRepository

    @BeforeTest
    fun setUp() {
        // Arrange (setup global): inisialisasi fake repository bersih sebelum tiap test
        repository = FakeNoteRepository()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 1: getAllNotes dengan urutan terbaru (isNewestFirst = true)
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun getAllNotes_newestFirst_returnsNotesInDescendingOrder() = runTest {
        // Arrange
        val oldNote = Note(id = 1L, title = "Catatan Lama", content = "Isi lama", createdAt = 1_000L, updatedAt = 1_000L)
        val newNote = Note(id = 2L, title = "Catatan Baru", content = "Isi baru", createdAt = 2_000L, updatedAt = 2_000L)
        repository.addNotesToStore(oldNote, newNote)

        // Act
        val result = repository.getAllNotes(isNewestFirst = true).first()

        // Assert
        assertEquals(2, result.size, "Harus ada 2 catatan")
        assertEquals(newNote.id, result.first().id, "Catatan terbaru harus berada di posisi pertama")
        assertEquals(oldNote.id, result.last().id, "Catatan terlama harus berada di posisi terakhir")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 2: getAllNotes dengan urutan terlama (isNewestFirst = false)
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun getAllNotes_oldestFirst_returnsNotesInAscendingOrder() = runTest {
        // Arrange
        val oldNote = Note(id = 1L, title = "Catatan Lama", content = "Isi lama", createdAt = 1_000L, updatedAt = 1_000L)
        val newNote = Note(id = 2L, title = "Catatan Baru", content = "Isi baru", createdAt = 2_000L, updatedAt = 2_000L)
        repository.addNotesToStore(newNote, oldNote) // Tambah dalam urutan terbalik

        // Act
        val result = repository.getAllNotes(isNewestFirst = false).first()

        // Assert
        assertEquals(2, result.size, "Harus ada 2 catatan")
        assertEquals(oldNote.id, result.first().id, "Catatan terlama harus berada di posisi pertama")
        assertEquals(newNote.id, result.last().id, "Catatan terbaru harus berada di posisi terakhir")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 3: searchNotes menemukan catatan sesuai query
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun searchNotes_withMatchingQuery_returnsFilteredResults() = runTest {
        // Arrange
        val noteA = Note(id = 1L, title = "Belanja Bulanan", content = "Susu, telur, roti", createdAt = 1_000L, updatedAt = 1_000L)
        val noteB = Note(id = 2L, title = "Jadwal Meeting", content = "Rapat jam 9 pagi", createdAt = 2_000L, updatedAt = 2_000L)
        val noteC = Note(id = 3L, title = "Resep Masakan", content = "Bahan: susu dan gula", createdAt = 3_000L, updatedAt = 3_000L)
        repository.addNotesToStore(noteA, noteB, noteC)

        // Act
        val result = repository.searchNotes(query = "susu").first()

        // Assert
        assertEquals(2, result.size, "Harus ditemukan 2 catatan yang mengandung 'susu'")
        assertTrue(result.any { it.id == noteA.id }, "Catatan belanja harus ditemukan")
        assertTrue(result.any { it.id == noteC.id }, "Catatan resep harus ditemukan")
        assertFalse(result.any { it.id == noteB.id }, "Catatan meeting tidak boleh ditemukan")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 4: searchNotes dengan query yang tidak cocok mengembalikan list kosong
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun searchNotes_withNoMatchingQuery_returnsEmptyList() = runTest {
        // Arrange
        val note = Note(id = 1L, title = "Belajar Kotlin", content = "Coroutines dan Flow", createdAt = 1_000L, updatedAt = 1_000L)
        repository.addNotesToStore(note)

        // Act
        val result = repository.searchNotes(query = "Python").first()

        // Assert
        assertTrue(result.isEmpty(), "Hasil pencarian harus kosong karena tidak ada yang cocok")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 5: insertNote memanggil dataSource dengan data yang benar
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun insertNote_addsNewNoteToStore() = runTest {
        // Arrange
        val expectedTitle = "Judul Test"
        val expectedContent = "Konten Test"

        // Act
        repository.insertNote(title = expectedTitle, content = expectedContent)

        // Assert
        assertEquals(1, repository.insertCallCount, "insertNote harus dipanggil tepat 1 kali")
        assertEquals(expectedTitle, repository.lastInsertedTitle, "Judul yang disimpan harus sesuai")
        assertEquals(expectedContent, repository.lastInsertedContent, "Konten yang disimpan harus sesuai")
        val notesAfterInsert = repository.getAllNotes(isNewestFirst = true).first()
        assertEquals(1, notesAfterInsert.size, "Store harus berisi 1 catatan setelah insert")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 6: deleteNote menghapus catatan dengan ID yang benar
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun deleteNote_removesNoteFromStore() = runTest {
        // Arrange
        val note = Note(id = 5L, title = "Akan Dihapus", content = "Isi catatan", createdAt = 1_000L, updatedAt = 1_000L)
        repository.addNotesToStore(note)

        // Act
        repository.deleteNote(id = 5L)

        // Assert
        assertEquals(1, repository.deleteCallCount, "deleteNote harus dipanggil tepat 1 kali")
        assertEquals(5L, repository.lastDeletedId, "ID yang dihapus harus sesuai")
        val notesAfterDelete = repository.getAllNotes(isNewestFirst = true).first()
        assertTrue(notesAfterDelete.isEmpty(), "Store harus kosong setelah note dihapus")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 7: getNoteById mengembalikan catatan yang benar
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun getNoteById_existingId_returnsCorrectNote() = runTest {
        // Arrange
        val noteA = Note(id = 10L, title = "Catatan A", content = "Isi A", createdAt = 1_000L, updatedAt = 1_000L)
        val noteB = Note(id = 20L, title = "Catatan B", content = "Isi B", createdAt = 2_000L, updatedAt = 2_000L)
        repository.addNotesToStore(noteA, noteB)

        // Act
        val result = repository.getNoteById(id = 10L).first()

        // Assert
        assertNotNull(result, "Catatan dengan ID 10 harus ditemukan")
        assertEquals(noteA.title, result.title, "Judul catatan harus sesuai")
        assertEquals(noteA.content, result.content, "Konten catatan harus sesuai")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 8: getNoteById dengan ID tidak valid mengembalikan null
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun getNoteById_nonExistingId_returnsNull() = runTest {
        // Arrange
        val note = Note(id = 1L, title = "Ada", content = "Isi ada", createdAt = 1_000L, updatedAt = 1_000L)
        repository.addNotesToStore(note)

        // Act
        val result = repository.getNoteById(id = 999L).first()

        // Assert
        assertNull(result, "Catatan dengan ID 999 tidak ada, harus mengembalikan null")
    }
}
