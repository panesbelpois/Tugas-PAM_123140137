package com.newsreader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.newsreader.data.local.SettingsFactory
import com.newsreader.data.local.SettingsManager
import com.newsreader.presentation.components.BottomNavBar
import com.newsreader.presentation.components.BottomNavItem
import com.newsreader.presentation.notes.*
import com.newsreader.presentation.settings.SettingsScreen
import com.newsreader.presentation.viewmodel.AnimeDetailViewModel
import com.newsreader.presentation.viewmodel.ChatViewModel
import com.newsreader.presentation.viewmodel.GenreAnimeViewModel
import com.newsreader.presentation.viewmodel.HomeViewModel
import com.newsreader.presentation.viewmodel.SavedViewModel
import com.newsreader.presentation.viewmodel.SearchViewModel
import com.newsreader.ui.theme.NewsReaderTheme
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun MainApp(
    databaseDriverFactory: com.newsreader.database.DatabaseDriverFactory? = null,
    settingsFactory: SettingsFactory? = null
) {
    // ── All koinInject() MUST be at the top level, never inside if/when ──
    val homeViewModel: HomeViewModel = koinInject()
    val chatViewModel: ChatViewModel = koinInject()
    val searchViewModel: SearchViewModel = koinInject()
    val savedViewModel: SavedViewModel = koinInject()
    val detailViewModel: AnimeDetailViewModel = koinInject()
    val genreViewModel: GenreAnimeViewModel = koinInject()
    val settingsManager: SettingsManager = koinInject()

    val scope = rememberCoroutineScope()

    // Theme must be collected before NewsReaderTheme to apply it
    val currentTheme by settingsManager.getTheme().collectAsStateWithLifecycle(0)
    val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val isDark = when (currentTheme) {
        1 -> false
        2 -> true
        else -> isSystemDark
    }

    NewsReaderTheme(darkTheme = isDark) {
        // ── Collect all state inside the composable scope ──────────────────
        val isNewestFirst by settingsManager.getSortOrder().collectAsStateWithLifecycle(true)
        val top5Anime by homeViewModel.top5Anime.collectAsStateWithLifecycle()
        val animeList by homeViewModel.animeList.collectAsStateWithLifecycle()
        val chatState by chatViewModel.uiState.collectAsStateWithLifecycle()
        val searchQuery by searchViewModel.searchQuery.collectAsStateWithLifecycle()
        val searchResults by searchViewModel.searchResults.collectAsStateWithLifecycle()
        val savedAnimeList by savedViewModel.animeList.collectAsStateWithLifecycle()
        val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
        val genreState by genreViewModel.uiState.collectAsStateWithLifecycle()
        val profileName by settingsManager.getProfileName().collectAsStateWithLifecycle("Anisah Octa Rohila")
        val profileDesc by settingsManager.getProfileDescription().collectAsStateWithLifecycle("NIM: 123140137")
        val profileImagePath by settingsManager.getProfileImagePath().collectAsStateWithLifecycle("")

        var currentRoute by rememberSaveable { mutableStateOf(BottomNavItem.Home.route) }
        var selectedMalId by rememberSaveable { mutableStateOf<Int?>(null) }
        var selectedGenreId by rememberSaveable { mutableStateOf<Int?>(null) }
        var selectedGenreName by rememberSaveable { mutableStateOf<String?>(null) }

        // ── Detail Screen ──────────────────────────────────────────────────
        if (selectedMalId != null) {
            LaunchedEffect(selectedMalId) {
                detailViewModel.loadDetail(selectedMalId!!)
            }
            AnimeDetailScreen(
                uiState = detailState,
                savedViewModel = savedViewModel,
                onBack = { selectedMalId = null }
            )
            return@NewsReaderTheme
        }

        // ── Genre Screen ───────────────────────────────────────────────────
        if (selectedGenreId != null) {
            LaunchedEffect(selectedGenreId) {
                genreViewModel.loadAnimeForGenre(selectedGenreId!!)
            }
            GenreAnimeScreen(
                genreName = selectedGenreName ?: "",
                uiState = genreState,
                onSortChanged = { genreViewModel.setSortOption(it) },
                onAnimeClick = { selectedMalId = it.mal_id },
                onBack = {
                    selectedGenreId = null
                    selectedGenreName = null
                }
            )
            return@NewsReaderTheme
        }

        // ── Main Scaffold ──────────────────────────────────────────────────
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { currentRoute = it }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                // Content Layer
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentRoute) {
                    BottomNavItem.Home.route -> HomeScreen(
                        top5State = top5Anime,
                        gridState = animeList,
                        onAnimeClick = { selectedMalId = it.mal_id },
                        onRefresh = { homeViewModel.loadHomeData() }
                    )

                    BottomNavItem.Search.route -> SearchScreen(
                        searchQuery = searchQuery,
                        onSearchQueryChanged = { searchViewModel.onSearchQueryChanged(it) },
                        searchResults = searchResults,
                        onGenreClick = {
                            selectedGenreId = it.mal_id
                            selectedGenreName = it.name
                        },
                        onAnimeClick = { selectedMalId = it.mal_id }
                    )

                    BottomNavItem.Chatbot.route -> ChatScreen(
                        messages = chatState.messages,
                        isLoading = chatState.isLoading,
                        onSendMessage = { chatViewModel.sendMessage(it) },
                        onAddToPlanning = { chatViewModel.addToPlanning(it) }
                    )

                    BottomNavItem.Saved.route -> SavedScreen(
                        animeList = savedAnimeList,
                        onTabSelected = { savedViewModel.loadAnimeByStatus(it) },
                        onStatusChange = { id, status -> savedViewModel.updateStatus(id, status) },
                        onRatingChange = { id, rating -> savedViewModel.updateRating(id, rating) },
                        onFavoriteToggle = { savedViewModel.toggleFavorite(it) },
                        onRemove = { savedViewModel.removeAnime(it) },
                        onExploreClick = { currentRoute = BottomNavItem.Home.route }
                    )

                    BottomNavItem.Profile.route -> SettingsScreen(
                        currentTheme = currentTheme,
                        isNewestFirst = isNewestFirst,
                        profileName = profileName,
                        profileDescription = profileDesc,
                        profileImagePath = profileImagePath,
                        onThemeChange = { scope.launch { settingsManager.setTheme(it) } },
                        onSortChange = { scope.launch { settingsManager.setSortOrder(it) } },
                        onProfileNameChange = { scope.launch { settingsManager.setProfileName(it) } },
                        onProfileDescChange = { scope.launch { settingsManager.setProfileDescription(it) } },
                        onProfileImageChange = { scope.launch { settingsManager.setProfileImagePath(it) } },
                        onBack = { currentRoute = BottomNavItem.Home.route },
                        onAnimeClick = { selectedMalId = it },
                        savedViewModel = savedViewModel
                    )
                }
                } // End of inner Box
                
                // Fade Overlay right above the navbar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background)
                            )
                        )
                )
            }
        }
    }
}