package com.newsreader.presentation.notes

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.composed
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.newsreader.data.model.AnimeItem
import com.newsreader.data.model.UiState
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    top5State: UiState<List<AnimeItem>>,
    gridState: UiState<List<AnimeItem>>,
    onAnimeClick: (AnimeItem) -> Unit,
    onRefresh: () -> Unit = {}
) {
    val lazyGridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    val scrollOffset = lazyGridState.firstVisibleItemScrollOffset.toFloat()
    val firstIndex = lazyGridState.firstVisibleItemIndex
    val scrollFraction = if (firstIndex > 0) 1f else (scrollOffset / 300f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── MODERN ANIMATED HEADER ───────────────────────────────────────
        ModernHeader(scrollFraction = scrollFraction)

        // Main Content Scrollable (we can use Column + weight or let the grid take remaining space)
        // Since we have a carousel at the top, we can use a LazyColumn or just put Carousel and Grid in Column.
        // Wait, Grid doesn't scroll together with Column easily. We'll use LazyVerticalGrid with a GridItemSpan for the carousel.
        
        LazyVerticalGrid(
            state = lazyGridState,
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(bottom = 100.dp, top = 16.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // CAROUSEL SECTION
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Column {
                    SectionHeader(title = "Trending", subtitle = "Top 5 this season")
                    Spacer(Modifier.height(12.dp))
                    
                    if (top5State is UiState.Success) {
                        val top5 = top5State.data
                        if (top5.isNotEmpty()) {
                            HeroCarousel(animeList = top5, onAnimeClick = onAnimeClick)
                            Spacer(Modifier.height(24.dp))
                        }
                    } else if (top5State is UiState.Loading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .shimmerEffect()
                        )
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }

            // GRID SECTION
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Column {
                    SectionHeader(title = "Top Charts", subtitle = "Most popular right now")
                    Spacer(Modifier.height(12.dp))
                }
            }
            
            if (gridState is UiState.Success) {
                val animeList = gridState.data
                items(animeList, key = { it.mal_id }) { anime ->
                    AnimeGridCard(anime = anime, onClick = { onAnimeClick(anime) })
                }
            } else if (gridState is UiState.Loading) {
                items(12) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .shimmerEffect()
                    )
                }
            } else if (gridState is UiState.Error) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorStateCat(onRefresh = onRefresh)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// UI COMPONENTS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, subtitle: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

fun Modifier.shimmerEffect(): Modifier = composed {
    var shimmerSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val transition = rememberInfiniteTransition(label = "")
    val startOffsetX by transition.animateFloat(
        initialValue = -2 * shimmerSize.width.toFloat(),
        targetValue = 2 * shimmerSize.width.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1000)
        ), label = ""
    )
    
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.primaryContainer

    background(
        brush = Brush.linearGradient(
            colors = listOf(baseColor, highlightColor, baseColor),
            start = androidx.compose.ui.geometry.Offset(startOffsetX, 0f),
            end = androidx.compose.ui.geometry.Offset(startOffsetX + shimmerSize.width.toFloat(), shimmerSize.height.toFloat())
        )
    ).onGloballyPositioned { shimmerSize = it.size }
}

@Composable
fun HeroCarousel(animeList: List<AnimeItem>, onAnimeClick: (AnimeItem) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { animeList.size })
    
    // Auto-scroll logic
    LaunchedEffect(pagerState) {
        while (true) {
            delay(4000)
            val nextPage = (pagerState.currentPage + 1) % animeList.size
            pagerState.animateScrollToPage(nextPage, animationSpec = tween(800))
        }
    }

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(16.dp))
        ) { page ->
            val anime = animeList[page]
            Box(modifier = Modifier.fillMaxSize().clickable { onAnimeClick(anime) }) {
                AsyncImage(
                    model = anime.images.jpg.large_image_url ?: anime.images.jpg.image_url,
                    contentDescription = anime.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Stronger Gradient for text readability
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f))))
                        .padding(16.dp)
                ) {
                    Text(
                        text = anime.title,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Rank Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(bottomEnd = 16.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "#${page + 1}",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        // Dot indicators
        Row(
            Modifier
                .wrapContentHeight()
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(animeList.size) { iteration ->
                val isSelected = pagerState.currentPage == iteration
                val color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                val width by animateDpAsState(targetValue = if (isSelected) 24.dp else 8.dp, label = "dot_width")
                
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .clip(CircleShape)
                        .background(color)
                        .size(width = width, height = 8.dp)
                )
            }
        }
    }
}

@Composable
fun AnimeGridCard(anime: AnimeItem, onClick: () -> Unit) {
    // Premium Poster Style (Image IS the card)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = anime.images.jpg.image_url,
            contentDescription = anime.title,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop
        )
        
        // Vertical gradient from transparent to dark
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))))
        )
        
        // Title directly on the image
        Text(
            text = anime.title,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        )
        
        // Rating Badge (Top-Right Pill)
        if (anime.score != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "⭐ ${anime.score}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// MODERN ANIMATED HEADER
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ModernHeader(scrollFraction: Float = 0f) {
    val infiniteTransition = rememberInfiniteTransition(label = "header_anim")

    // Slow breathing gradient shift
    val gradientShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient_shift"
    )

    // Floating offset for decorative blobs
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    val primary = MaterialTheme.colorScheme.primary
    val scrim   = MaterialTheme.colorScheme.scrim

    val color1 = Color(
        red   = lerp(scrim.red,    primary.red,    gradientShift),
        green = lerp(scrim.green,  primary.green,  gradientShift),
        blue  = lerp(scrim.blue,   primary.blue,   gradientShift),
        alpha = 1f
    )
    val color2 = Color(
        red   = lerp(primary.red,   scrim.red,    gradientShift),
        green = lerp(primary.green, scrim.green,  gradientShift),
        blue  = lerp(primary.blue,  scrim.blue,   gradientShift),
        alpha = 1f
    )

    // Dynamic dimensions based on scroll
    val headerHeight = androidx.compose.ui.unit.lerp(180.dp, 72.dp, scrollFraction)
    val cornerRadius = androidx.compose.ui.unit.lerp(36.dp, 0.dp, scrollFraction)
    val contentAlpha = 1f - scrollFraction

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .shadow(
                elevation = androidx.compose.ui.unit.lerp(12.dp, 4.dp, scrollFraction),
                shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius),
                clip = true
            )
            .background(Brush.linearGradient(listOf(color1, color2, color1)))
    ) {
        // ── Decorative floating blobs (background layer) ──────────────────
        // Large blob — top-right, floats upward
        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-45 + floatY).dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape)
        )
        // Medium blob — middle-right, floats downward
        Box(
            modifier = Modifier
                .size(85.dp)
                .align(Alignment.TopEnd)
                .offset(x = 8.dp, y = (38 - floatY * 0.6f).dp)
                .background(Color.White.copy(alpha = 0.06f), CircleShape)
        )
        // Small blob — bottom-left, floats upward
        Box(
            modifier = Modifier
                .size(55.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-15).dp, y = (15 - floatY * 0.4f).dp)
                .background(Color.White.copy(alpha = 0.09f), CircleShape)
        )
        // Tiny accent blob
        Box(
            modifier = Modifier
                .size(30.dp)
                .align(Alignment.TopStart)
                .offset(x = 140.dp, y = (8 + floatY * 0.5f).dp)
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
        )

        // ── Foreground content ────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = androidx.compose.ui.unit.lerp(32.dp, 16.dp, scrollFraction), bottom = 14.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            // Tagline pill
            if (contentAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.16f * contentAlpha), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "🎌 Your Anime Journey Starts Here",
                        color = Color.White.copy(alpha = contentAlpha),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            // Main title — Mood (white) · -To- (dim) · Anime (yellow)
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)) {
                        append("Mood-To-")
                    }
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFF5C518), // Vibrant yellow matching star rating
                            fontSize = 26.sp, 
                            fontWeight = FontWeight.Black,
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.4f), 
                                offset = androidx.compose.ui.geometry.Offset(2f, 4f), 
                                blurRadius = 8f
                            )
                        )
                    ) {
                        append("Anime")
                    }
                }
            )

            if (contentAlpha > 0f) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Discover your next favorite anime",
                    color = Color.White.copy(alpha = 0.85f * contentAlpha),
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic
                )
                
                Spacer(Modifier.height(8.dp))
                
                // Thin gradient divider using maroon
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(2.dp)
                        .background(Brush.horizontalGradient(listOf(primary.copy(alpha = contentAlpha), Color.Transparent)))
                )

                Spacer(Modifier.height(12.dp))

                // Subtle accent row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⛩️ Explore",  color = Color.White.copy(alpha = 0.9f * contentAlpha), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("·", color = Color.White.copy(alpha = 0.5f * contentAlpha), fontSize = 12.sp)
                    Text("🌸 Discover", color = Color.White.copy(alpha = 0.9f * contentAlpha), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("·", color = Color.White.copy(alpha = 0.5f * contentAlpha), fontSize = 12.sp)
                    Text("⭐ Enjoy",    color = Color.White.copy(alpha = 0.9f * contentAlpha), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

@Composable
fun ErrorStateCat(onRefresh: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(120.dp)) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val color = Color(0xFF8B1A1A).copy(alpha = 0.8f) // Maroon Cat for Error

            // Body (oval)
            drawOval(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(canvasWidth * 0.15f, canvasHeight * 0.4f),
                size = androidx.compose.ui.geometry.Size(canvasWidth * 0.7f, canvasHeight * 0.45f)
            )

            // Head (circle)
            drawCircle(
                color = color,
                radius = canvasWidth * 0.22f,
                center = androidx.compose.ui.geometry.Offset(canvasWidth * 0.35f, canvasHeight * 0.45f)
            )

            // Ears (triangles)
            val path = androidx.compose.ui.graphics.Path().apply {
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
            val tailPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(canvasWidth * 0.75f, canvasHeight * 0.6f)
                quadraticBezierTo(
                    canvasWidth * 1.0f, canvasHeight * 0.45f,
                    canvasWidth * 0.65f, canvasHeight * 0.25f
                )
            }
            drawPath(
                path = tailPath,
                color = color,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = canvasWidth * 0.08f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Hontoni?! Error!",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Watashi rasa kamu perlu cek internet kamu ( >_< )",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onRefresh,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B1A1A)),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
        ) {
            Text("Refresh 🔄", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
