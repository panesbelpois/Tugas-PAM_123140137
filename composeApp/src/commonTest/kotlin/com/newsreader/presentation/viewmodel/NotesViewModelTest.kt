package com.newsreader.presentation.viewmodel

import app.cash.turbine.test
import com.newsreader.data.model.UiState
import com.newsreader.domain.model.Note
import com.newsreader.test.fake.FakeNoteRepository
import com.newsreader.test.fake.createFakeSettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Unit Test untuk [NotesViewModel].
 *
 * Menggunakan [FakeNoteRepository] dan fake [SettingsManager] agar
 * test berjalan secara terisolasi tanpa dependency platform.
 *
 * Pola test: AAA (Arrange - Act - Assert)
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    private lateinit var fakeRepository: FakeNoteRepository
    private lateinit var viewModel: NotesViewModel

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        // Setup test dispatcher agar coroutine berjalan secara terkontrol
        Dispatchers.setMain(testDispatcher)

        // Arrange (global): buat dependency palsu
        fakeRepository = FakeNoteRepository()
        val fakeSettingsManager = createFakeSettingsManager()

        // Buat ViewModel dengan dependency palsu
        viewModel = NotesViewModel(
            repository      = fakeRepository,
            settingsManager = fakeSettingsManager
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 1: State awal adalah Loading
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun notesState_initialState_isLoading() = runTest {
        // Arrange: ViewModel baru dibuat di setUp

        // Act: ambil nilai state saat ini (sebelum ada update)
        val currentState = viewModel.notesState.value

        // Assert
        assertIs<UiState.Loading>(currentState, "State awal harus berupa UiState.Loading")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 2: State menjadi Success ketika ada catatan
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun notesState_whenNotesExist_emitsSuccessState() = runTest {
        // Arrange: tambahkan catatan ke fake repository
        val note1 = Note(id = 1L, title = "Catatan 1", content = "Isi 1", createdAt = 1_000L, updatedAt = 1_000L)
        val note2 = Note(id = 2L, title = "Catatan 2", content = "Isi 2", createdAt = 2_000L, updatedAt = 2_000L)
        fakeRepository.addNotesToStore(note1, note2)

        // Act & Assert: observasi flow state
        viewModel.notesState.test {
            // Konsumsi state Loading awal
            awaitItem() // Loading

            // Tunggu state berikutnya
            val state = awaitItem()

            // Assert
            assertIs<UiState.Success<List<Note>>>(state, "State harus berupa UiState.Success saat ada catatan")
            assertEquals(2, state.data.size, "Harus ada 2 catatan dalam state Success")

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 3: State menjadi Empty ketika tidak ada catatan
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun notesState_whenNoNotes_emitsEmptyState() = runTest {
        // Arrange: fake repository kosong (default)

        // Act & Assert
        viewModel.notesState.test {
            awaitItem() // Loading

            val state = awaitItem()

            // Assert
            assertIs<UiState.Empty>(state, "State harus berupa UiState.Empty ketika tidak ada catatan")

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 4: searchQuery diperbarui saat searchNotes dipanggil
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun searchNotes_updatesSearchQueryState() = runTest {
        // Arrange
        val expectedQuery = "kotlin multiplatform"

        // Act
        viewModel.searchNotes(query = expectedQuery)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(
            expectedQuery,
            viewModel.searchQuery.value,
            "searchQuery harus diperbarui dengan query yang diberikan"
        )
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 5: addNote memanggil repository.insertNote
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun addNote_callsRepositoryInsert_withCorrectData() = runTest {
        // Arrange
        val title   = "Judul Catatan Baru"
        val content = "Isi catatan yang baru"

        // Act
        viewModel.addNote(title = title, content = content)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(1, fakeRepository.insertCallCount, "insertNote harus dipanggil tepat 1 kali")
        assertEquals(title,   fakeRepository.lastInsertedTitle,   "Judul harus sesuai")
        assertEquals(content, fakeRepository.lastInsertedContent, "Konten harus sesuai")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 6: deleteNote memanggil repository.deleteNote
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun deleteNote_callsRepositoryDelete_withCorrectId() = runTest {
        // Arrange
        val targetId = 99L
        val note = Note(id = targetId, title = "Hapus Ini", content = "Isi", createdAt = 1_000L, updatedAt = 1_000L)
        fakeRepository.addNotesToStore(note)

        // Act
        viewModel.deleteNote(id = targetId)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(1,        fakeRepository.deleteCallCount, "deleteNote harus dipanggil tepat 1 kali")
        assertEquals(targetId, fakeRepository.lastDeletedId,   "ID yang dihapus harus sesuai")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 7: updateNote memanggil repository.updateNote
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun updateNote_callsRepositoryUpdate_withCorrectData() = runTest {
        // Arrange
        val noteId     = 5L
        val newTitle   = "Judul Diperbarui"
        val newContent = "Konten diperbarui"
        val existingNote = Note(id = noteId, title = "Lama", content = "Lama", createdAt = 1_000L, updatedAt = 1_000L)
        fakeRepository.addNotesToStore(existingNote)

        // Act
        viewModel.updateNote(id = noteId, title = newTitle, content = newContent)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(1,        fakeRepository.updateCallCount, "updateNote harus dipanggil tepat 1 kali")
        assertEquals(noteId,   fakeRepository.lastUpdatedId,   "ID yang diperbarui harus sesuai")
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 8: State berubah ke Success lalu Empty setelah catatan dihapus
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun notesState_afterDeletingLastNote_transitionsToEmpty() = runTest {
        // Arrange: satu catatan di store
        val note = Note(id = 1L, title = "Satu-satunya", content = "Isi", createdAt = 1_000L, updatedAt = 1_000L)
        fakeRepository.addNotesToStore(note)

        // Act & Assert
        viewModel.notesState.test {
            awaitItem() // Loading

            val successState = awaitItem()
            assertIs<UiState.Success<List<Note>>>(successState, "Harus Success setelah ada catatan")
            assertEquals(1, successState.data.size)

            // Act: hapus satu-satunya catatan
            viewModel.deleteNote(id = note.id)
            testDispatcher.scheduler.advanceUntilIdle()

            val emptyState = awaitItem()
            assertIs<UiState.Empty>(emptyState, "Harus transisi ke Empty setelah catatan terakhir dihapus")

            cancelAndIgnoreRemainingEvents()
        }
    }
}
