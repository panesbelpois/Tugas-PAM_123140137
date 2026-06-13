package com.newsreader.data.repository

import app.cash.turbine.test
import com.newsreader.domain.model.Note
import com.newsreader.test.fake.FakeNoteRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Flow Test untuk [INoteRepository] menggunakan pustaka Turbine.
 *
 * Turbine menyederhanakan pengujian Kotlin Flow dengan menyediakan
 * API yang lebih ekspresif (awaitItem, awaitComplete, dll).
 *
 * Pola test: AAA (Arrange - Act - Assert)
 */
class NoteFlowTest {

    private lateinit var repository: FakeNoteRepository

    @BeforeTest
    fun setUp() {
        repository = FakeNoteRepository()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Flow Test 1: Flow catatan memancarkan data terbaru setelah insert
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun getAllNotes_flow_emitsUpdatedListAfterInsert() = runTest {
        // Arrange: catatan awal kosong
        val newTitle   = "Catatan Flow"
        val newContent = "Isi dari flow test"

        // Act & Assert: subscribe ke flow lalu verifikasi setiap emisi
        repository.getAllNotes(isNewestFirst = true).test {
            // Emisi pertama: list kosong (state awal)
            val initialEmission = awaitItem()
            assertTrue(initialEmission.isEmpty(), "Emisi awal harus berupa list kosong")

            // Act: tambah catatan
            repository.insertNote(title = newTitle, content = newContent)

            // Emisi kedua: list dengan 1 catatan baru
            val afterInsertEmission = awaitItem()
            assertEquals(1, afterInsertEmission.size, "Harus ada 1 catatan setelah insert")
            assertEquals(newTitle, afterInsertEmission.first().title, "Judul catatan harus sesuai")

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Flow Test 2: Flow catatan memancarkan list kosong setelah semua dihapus
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun getAllNotes_flow_emitsEmptyListAfterAllDeleted() = runTest {
        // Arrange: tambahkan 2 catatan ke store
        val note1 = Note(id = 1L, title = "Pertama", content = "Isi 1", createdAt = 1_000L, updatedAt = 1_000L)
        val note2 = Note(id = 2L, title = "Kedua",   content = "Isi 2", createdAt = 2_000L, updatedAt = 2_000L)
        repository.addNotesToStore(note1, note2)

        // Act & Assert
        repository.getAllNotes(isNewestFirst = true).test {
            // Emisi pertama: ada 2 catatan
            val initialList = awaitItem()
            assertEquals(2, initialList.size, "Awalnya harus ada 2 catatan")

            // Act: hapus catatan pertama
            repository.deleteNote(id = note1.id)

            // Emisi kedua: hanya tersisa 1 catatan
            val afterFirstDelete = awaitItem()
            assertEquals(1, afterFirstDelete.size, "Harus tersisa 1 catatan setelah hapus pertama")

            // Act: hapus catatan kedua
            repository.deleteNote(id = note2.id)

            // Emisi ketiga: list kosong
            val afterSecondDelete = awaitItem()
            assertTrue(afterSecondDelete.isEmpty(), "List harus kosong setelah semua catatan dihapus")

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Flow Test 3: searchNotes flow memancarkan hasil terfilter secara reaktif
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun searchNotes_flow_emitsFilteredResultsReactively() = runTest {
        // Arrange: tambahkan catatan dengan konten berbeda
        val kotlinNote = Note(id = 1L, title = "Belajar Kotlin", content = "Coroutines dan Flow", createdAt = 1_000L, updatedAt = 1_000L)
        val javaNote   = Note(id = 2L, title = "Belajar Java",   content = "OOP dan Spring",     createdAt = 2_000L, updatedAt = 2_000L)
        repository.addNotesToStore(kotlinNote, javaNote)

        // Act & Assert: subscribe ke searchNotes flow
        repository.searchNotes(query = "Kotlin").test {
            // Emisi pertama: hanya catatan Kotlin yang cocok
            val searchResult = awaitItem()
            assertEquals(1, searchResult.size, "Hanya 1 catatan yang cocok dengan 'Kotlin'")
            assertEquals(kotlinNote.id, searchResult.first().id, "Catatan Kotlin harus ditemukan")

            // Act: hapus catatan kotlin
            repository.deleteNote(id = kotlinNote.id)

            // Emisi kedua: tidak ada hasil pencarian
            val emptyResult = awaitItem()
            assertTrue(emptyResult.isEmpty(), "Hasil pencarian harus kosong setelah catatan Kotlin dihapus")

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Flow Test 4: getNoteById flow memancarkan null setelah catatan dihapus
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun getNoteById_flow_emitsNullAfterNoteDeletion() = runTest {
        // Arrange
        val targetNote = Note(id = 42L, title = "Catatan Target", content = "Akan dihapus", createdAt = 1_000L, updatedAt = 1_000L)
        repository.addNotesToStore(targetNote)

        // Act & Assert
        repository.getNoteById(id = 42L).test {
            // Emisi pertama: catatan ditemukan
            val found = awaitItem()
            assertEquals(targetNote.title, found?.title, "Catatan harus ditemukan sebelum dihapus")

            // Act: hapus catatan
            repository.deleteNote(id = 42L)

            // Emisi kedua: catatan sudah tidak ada (null)
            val notFound = awaitItem()
            assertEquals(null, notFound, "Catatan harus null setelah dihapus")

            cancelAndIgnoreRemainingEvents()
        }
    }
}
