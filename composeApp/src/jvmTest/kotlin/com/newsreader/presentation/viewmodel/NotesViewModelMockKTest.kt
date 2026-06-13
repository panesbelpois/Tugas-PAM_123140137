package com.newsreader.presentation.viewmodel

import app.cash.turbine.test
import com.newsreader.data.model.UiState
import com.newsreader.data.repository.INoteRepository
import com.newsreader.domain.model.Note
import com.newsreader.test.fake.createFakeSettingsManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * Unit Test untuk [NotesViewModel] menggunakan MockK (JVM).
 *
 * MockK menyediakan kemampuan mocking yang powerful untuk Kotlin.
 * Setiap test menggunakan pola AAA (Arrange - Act - Assert).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelMockKTest {

    private lateinit var mockRepository: INoteRepository
    private lateinit var viewModel: NotesViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        // Arrange (global): buat mock repository dengan MockK
        mockRepository = mockk<INoteRepository>(relaxed = true)

        // Setup default behavior: kembalikan flow kosong untuk getAllNotes
        every { mockRepository.getAllNotes(any()) } returns flowOf(emptyList())
        every { mockRepository.searchNotes(any()) } returns flowOf(emptyList())

        val fakeSettingsManager = createFakeSettingsManager()

        viewModel = NotesViewModel(
            repository      = mockRepository,
            settingsManager = fakeSettingsManager
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 1 (MockK): getAllNotes dipanggil saat sortOrder default
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun notesState_onInit_callsGetAllNotesOnRepository() = runTest {
        // Arrange: sudah di-setup di setUp()

        // Act: subscribe ke flow agar SharingStarted.WhileSubscribed aktif
        viewModel.notesState.test {
            awaitItem() // Loading
            testDispatcher.scheduler.advanceUntilIdle()

            // Assert: verifikasi getAllNotes dipanggil di repository
            verify(atLeast = 1) { mockRepository.getAllNotes(any()) }

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 2 (MockK): State Success ketika repository mengembalikan catatan
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun notesState_whenRepositoryReturnsNotes_emitsSuccess() = runTest {
        // Arrange: configure mock untuk mengembalikan catatan
        val mockNotes = listOf(
            Note(id = 1L, title = "Mock Note 1", content = "Content 1", createdAt = 1_000L, updatedAt = 1_000L),
            Note(id = 2L, title = "Mock Note 2", content = "Content 2", createdAt = 2_000L, updatedAt = 2_000L)
        )
        every { mockRepository.getAllNotes(true) } returns flowOf(mockNotes)

        // Recreate ViewModel dengan mock yang sudah diupdate
        val fakeSettings = createFakeSettingsManager()
        val vm = NotesViewModel(repository = mockRepository, settingsManager = fakeSettings)

        // Act & Assert
        vm.notesState.test {
            awaitItem() // Loading

            val state = awaitItem()
            assertIs<UiState.Success<List<Note>>>(state, "Harus Success saat repository mengembalikan data")
            assertEquals(2, state.data.size, "Harus ada 2 catatan")

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 3 (MockK): addNote memanggil repository.insertNote dengan parameter benar
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun addNote_invokesRepositoryInsertNote_withCorrectParameters() = runTest {
        // Arrange
        val title   = "Judul MockK"
        val content = "Konten MockK"
        coEvery { mockRepository.insertNote(any(), any()) } returns Unit

        // Act
        viewModel.addNote(title = title, content = content)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert: verifikasi mock dipanggil dengan parameter yang benar
        coVerify(exactly = 1) { mockRepository.insertNote(title = title, content = content) }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 4 (MockK): deleteNote memanggil repository.deleteNote dengan ID benar
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun deleteNote_invokesRepositoryDeleteNote_withCorrectId() = runTest {
        // Arrange
        val targetId = 42L
        coEvery { mockRepository.deleteNote(any()) } returns Unit

        // Act
        viewModel.deleteNote(id = targetId)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { mockRepository.deleteNote(id = targetId) }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 5 (MockK): updateNote memanggil repository.updateNote
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun updateNote_invokesRepositoryUpdateNote_withCorrectParameters() = runTest {
        // Arrange
        val noteId     = 10L
        val newTitle   = "Update MockK"
        val newContent = "Konten update"
        coEvery { mockRepository.updateNote(any(), any(), any()) } returns Unit

        // Act
        viewModel.updateNote(id = noteId, title = newTitle, content = newContent)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) {
            mockRepository.updateNote(id = noteId, title = newTitle, content = newContent)
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test Case 6 (MockK): searchNotes menggunakan searchNotes repository saat query tidak kosong
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun searchNotes_withNonBlankQuery_callsRepositorySearchNotes() = runTest {
        // Arrange
        val searchQuery = "kotlin"
        val searchResults = listOf(
            Note(id = 1L, title = "Kotlin Course", content = "Belajar Kotlin", createdAt = 1_000L, updatedAt = 1_000L)
        )
        every { mockRepository.searchNotes(searchQuery) } returns flowOf(searchResults)

        // Act & Assert: subscribe ke notesState agar flow aktif
        viewModel.notesState.test {
            awaitItem() // Loading / initial

            viewModel.searchNotes(query = searchQuery)
            testDispatcher.scheduler.advanceUntilIdle()

            awaitItem() // state setelah search

            // Assert: searchNotes repository dipanggil (bukan getAllNotes)
            verify { mockRepository.searchNotes(searchQuery) }

            cancelAndIgnoreRemainingEvents()
        }
    }
}
