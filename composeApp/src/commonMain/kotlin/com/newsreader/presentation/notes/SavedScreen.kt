package com.newsreader.presentation.notes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.newsreader.database.SavedAnimeEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    animeList: List<SavedAnimeEntity>,
    onTabSelected: (String) -> Unit,
    onStatusChange: (Long, String) -> Unit,
    onRatingChange: (Long, Long) -> Unit,
    onFavoriteToggle: (SavedAnimeEntity) -> Unit,
    onRemove: (Long) -> Unit,
    onExploreClick: () -> Unit
) {
    val tabs = listOf("WATCHING", "PLANNING", "FINISHED", "ON_HOLD", "DROPPED")
    var selectedTabIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Bar
        CenterAlignedTopAppBar(
            title = { Text("My Watchlist", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                if (selectedTabIndex < tabPositions.size) {
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = {
                        selectedTabIndex = index
                        onTabSelected(title)
                    },
                    text = { 
                        Text(
                            title.replace("_", " "), 
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium 
                        ) 
                    }
                )
            }
        }

        if (animeList.isEmpty()) {
            EmptyStateCat(onExploreClick)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 100.dp, top = 16.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(animeList, key = { it.id }) { anime ->
                    SavedAnimeCard(
                        anime = anime,
                        onStatusChange = { onStatusChange(anime.id, it) },
                        onRatingChange = { onRatingChange(anime.id, it) },
                        onFavoriteToggle = { onFavoriteToggle(anime) },
                        onRemove = { onRemove(anime.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCat(onExploreClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(140.dp)) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val color = Color(0xC4888888)

            // Body (oval)
            drawOval(
                color = color,
                topLeft = Offset(canvasWidth * 0.15f, canvasHeight * 0.4f),
                size = Size(canvasWidth * 0.7f, canvasHeight * 0.45f)
            )

            // Head (circle)
            drawCircle(
                color = color,
                radius = canvasWidth * 0.22f,
                center = Offset(canvasWidth * 0.35f, canvasHeight * 0.45f)
            )

            // Ears (triangles)
            val path = Path().apply {
                // Left ear
                moveTo(canvasWidth * 0.2f, canvasHeight * 0.3f)
                lineTo(canvasWidth * 0.25f, canvasHeight * 0.15f)
                lineTo(canvasWidth * 0.35f, canvasHeight * 0.25f)
                
                // Right ear
                moveTo(canvasWidth * 0.35f, canvasHeight * 0.25f)
                lineTo(canvasWidth * 0.5f, canvasHeight * 0.15f)
                lineTo(canvasWidth * 0.5f, canvasHeight * 0.35f)
            }
            drawPath(path, color)

            // Tail (curved line)
            val tailPath = Path().apply {
                moveTo(canvasWidth * 0.75f, canvasHeight * 0.6f)
                quadraticBezierTo(
                    canvasWidth * 1.0f, canvasHeight * 0.45f,
                    canvasWidth * 0.65f, canvasHeight * 0.25f
                )
            }
            drawPath(
                path = tailPath,
                color = color,
                style = Stroke(
                    width = canvasWidth * 0.08f,
                    cap = StrokeCap.Round
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Nothing here yet",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Start exploring and add anime to your watchlist!",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onExploreClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B1A1A)),
            shape = RoundedCornerShape(50)
        ) {
            Text("Explore Anime", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SavedAnimeCard(
    anime: SavedAnimeEntity,
    onStatusChange: (String) -> Unit,
    onRatingChange: (Long) -> Unit,
    onFavoriteToggle: () -> Unit,
    onRemove: () -> Unit
) {
    val statusColor = when (anime.status) {
        "WATCHING" -> Color(0xFF4CAF50)
        "PLANNING" -> Color(0xFF2196F3)
        "FINISHED" -> Color(0xFF8B1A1A)
        "ON_HOLD" -> Color(0xFFFF9800)
        "DROPPED" -> Color(0xFF9E9E9E)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left Accent Bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(statusColor)
            )

            // Cover Image
            AsyncImage(
                model = anime.coverUrl,
                contentDescription = anime.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(80.dp)
                    .fillMaxHeight()
            )

            // Info Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Title + Heart
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = anime.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Icon(
                        imageVector = if (anime.isFavorite == 1L) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (anime.isFavorite == 1L) Color(0xFF8B1A1A) else Color.Gray,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) { onFavoriteToggle() }
                    )
                }

                // Middle Row: Status Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = statusColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = anime.status.replace("_", " "),
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Bottom Row: Interactive Stars + 3-dot Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InteractiveStarRating(
                        initialRating = anime.rating?.toInt() ?: 0,
                        onRatingSelected = { onRatingChange(it.toLong()) }
                    )

                    var expanded by remember { mutableStateOf(false) }
                    val statuses = listOf("WATCHING", "PLANNING", "FINISHED", "ON_HOLD", "DROPPED")
                    
                    Box {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable(
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                    indication = null
                                ) { expanded = true }
                        )
                        
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            statuses.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text("Move to ${status.replace("_", " ")}") },
                                    onClick = {
                                        onStatusChange(status)
                                        expanded = false
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Remove from list", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    onRemove()
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveStarRating(initialRating: Int, onRatingSelected: (Int) -> Unit) {
    var localRating by remember(initialRating) { mutableStateOf(initialRating) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            var isTapped by remember { mutableStateOf(false) }
            val scale by androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (isTapped) 1.3f else 1.0f,
                animationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessLow
                ),
                finishedListener = { isTapped = false }
            )

            val isFilled = localRating >= i
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rate $i",
                tint = if (isFilled) Color(0xFFF5C518) else Color(0xFFD3D3D3),
                modifier = Modifier
                    .size(20.dp)
                    .scale(scale)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        isTapped = true
                        localRating = i
                        onRatingSelected(i)
                    }
            )
        }
    }
}
