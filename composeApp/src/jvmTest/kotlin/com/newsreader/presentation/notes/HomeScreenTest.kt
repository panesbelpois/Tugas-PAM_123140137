package com.newsreader.presentation.notes

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.newsreader.data.model.UiState
import com.newsreader.domain.model.Note
import org.junit.Rule
import org.junit.Test

/**
 * UI Test untuk [HomeScreenContent] menggunakan Compose Desktop Test framework.
 *
 * Menggunakan [HomeScreenContent] (bukan [HomeScreen]) agar tidak membutuhkan
 * Koin injection untuk NetworkMonitor. Semua state diinjeksikan secara eksplisit.
 *
 * Menggunakan semantic [testTag] untuk seleksi elemen UI secara deterministik.
 * Pola test: AAA (Arrange - Act - Assert)
 */
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // ─────────────────────────────────────────────────────────────────────────
    // UI Test 1: Menampilkan loading indicator saat state Loading
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun homeScreen_showsLoadingIndicator_whenStateIsLoading() {
        // Arrange: set state ke Loading
        composeTestRule.setContent {
            HomeScreenContent(
                uiState     = UiState.Loading,
                onNoteClick = {},
                onSearch    = {},
                isOnline    = true
            )
        }

        // Assert: verifikasi loading container ada dengan test tag
        composeTestRule
            .onNodeWithTag(HomeScreenTestTags.LOADING)
            .assertExists("Loading container harus ada saat state Loading")
            .assertIsDisplayed()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI Test 2: Menampilkan empty state saat tidak ada catatan
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun homeScreen_showsEmptyState_whenStateIsEmpty() {
        // Arrange & Act
        composeTestRule.setContent {
            HomeScreenContent(
                uiState     = UiState.Empty,
                onNoteClick = {},
                onSearch    = {},
                isOnline    = true
            )
        }

        // Assert
        composeTestRule
            .onNodeWithTag(HomeScreenTestTags.EMPTY)
            .assertExists("Empty state container harus ada saat tidak ada catatan")
            .assertIsDisplayed()

        // Verifikasi note list TIDAK ditampilkan
        composeTestRule
            .onNodeWithTag(HomeScreenTestTags.NOTE_LIST)
            .assertDoesNotExist()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI Test 3: Search bar ditampilkan di header
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun homeScreen_searchBar_isVisibleInHeader() {
        // Arrange & Act
        composeTestRule.setContent {
            HomeScreenContent(
                uiState     = UiState.Loading,
                onNoteClick = {},
                onSearch    = {},
                isOnline    = true
            )
        }

        // Assert: search bar selalu ada di header terlepas dari state
        composeTestRule
            .onNodeWithTag(HomeScreenTestTags.SEARCH_BAR)
            .assertExists("Search bar harus selalu ada di header")
            .assertIsDisplayed()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI Test 4: Error state ditampilkan saat UiState.Error
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    fun homeScreen_showsErrorContainer_whenStateIsError() {
        // Arrange & Act
        composeTestRule.setContent {
            HomeScreenContent(
                uiState     = UiState.Error("Gagal memuat data"),
                onNoteClick = {},
                onSearch    = {},
                isOnline    = true
            )
        }

        // Assert: error container ada
        composeTestRule
            .onNodeWithTag(HomeScreenTestTags.ERROR)
            .assertExists("Error state container harus ada saat state Error")
            .assertIsDisplayed()

        // Verifikasi note list tidak ada
        composeTestRule
            .onNodeWithTag(HomeScreenTestTags.NOTE_LIST)
            .assertDoesNotExist()
    }
}
