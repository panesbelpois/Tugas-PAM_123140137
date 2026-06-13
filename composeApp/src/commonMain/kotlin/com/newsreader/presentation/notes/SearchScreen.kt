package com.newsreader.presentation.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.newsreader.data.model.AnimeItem
import com.newsreader.data.model.Genre
import com.newsreader.data.model.UiState

val hardcodedGenres = listOf(
    Genre(1, "Anime", "Action", "https://cdn.myanimelist.net/images/anime/13/17405.jpg"),
    Genre(2, "Anime", "Adventure", "https://cdn.myanimelist.net/images/anime/6/73245.jpg"),
    Genre(4, "Anime", "Comedy", "https://cdn.myanimelist.net/images/anime/10/73274.jpg"),
    Genre(8, "Anime", "Drama", "https://cdn.myanimelist.net/images/anime/3/67177.jpg"),
    Genre(10, "Anime", "Fantasy", "https://cdn.myanimelist.net/images/anime/1015/138006.jpg"),
    Genre(14, "Anime", "Horror", "https://cdn.myanimelist.net/images/anime/11/33657.jpg"),
    Genre(22, "Anime", "Romance", "https://cdn.myanimelist.net/images/anime/1295/106551.jpg"),
    Genre(24, "Anime", "Sci-Fi", "https://cdn.myanimelist.net/images/anime/5/73199.jpg"),
    Genre(36, "Anime", "Slice of Life", "https://cdn.myanimelist.net/images/anime/10/76120.jpg"),
    Genre(37, "Anime", "Supernatural", "https://cdn.myanimelist.net/images/anime/1171/109222.jpg"),
    Genre(7, "Anime", "Mystery", "https://cdn.myanimelist.net/images/anime/9/9453.jpg"),
    Genre(30, "Anime", "Sports", "https://cdn.myanimelist.net/images/anime/7/76014.jpg")
)

@Composable
fun SearchScreen(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    searchResults: UiState<List<AnimeItem>>,
    onGenreClick: (Genre) -> Unit,
    onAnimeClick: (AnimeItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                placeholder = { Text("Search anime...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = Color(0xFF8B1A1A),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
        }

        if (searchQuery.isBlank()) {
            val popularSearches = listOf("Naruto", "One Piece", "Frieren", "Attack on Titan", "Demon Slayer")
            Text(
                text = "Popular Searches",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                items(popularSearches) { tag ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF5E6E6),
                        modifier = Modifier.clickable { onSearchQueryChanged(tag) }
                    ) {
                        Text(
                            text = tag,
                            color = Color(0xFF8B1A1A),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 100.dp, start = 20.dp, end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(hardcodedGenres, key = { it.mal_id }) { genre ->
                    GenreCard(genre = genre, onClick = { onGenreClick(genre) })
                }
            }
        } else {
            when (searchResults) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                is UiState.Success -> {
                    val animes = searchResults.data
                    if (animes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No anime found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(bottom = 100.dp, start = 8.dp, end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(animes, key = { it.mal_id }) { anime ->
                                AnimeGridCard(anime = anime, onClick = { onAnimeClick(anime) })
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(searchResults.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is UiState.Empty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No anime found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun GenreCard(genre: Genre, onClick: () -> Unit) {
    val bgColors = listOf(
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer,
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer,
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    )
    val colorPair = bgColors[genre.mal_id % bgColors.size]
    val bgColor = colorPair.first
    val textColor = colorPair.second
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomStart
        ) {
            if (genre.url.isNotBlank()) {
                AsyncImage(
                    model = genre.url,
                    contentDescription = genre.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Dark gradient overlay at the bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.6f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC000000))
                        )
                    )
            )
            
            Text(
                text = genre.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
