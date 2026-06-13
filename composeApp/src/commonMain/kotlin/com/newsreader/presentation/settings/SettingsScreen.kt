package com.newsreader.presentation.settings

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.layout.ContentScale
import anisahpam6.composeapp.generated.resources.Res
import anisahpam6.composeapp.generated.resources.profile
import org.jetbrains.compose.resources.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Battery5Bar
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newsreader.platform.BatteryInfo
import com.newsreader.platform.DeviceInfo
import com.newsreader.ui.theme.*
import org.koin.compose.koinInject

import com.newsreader.presentation.viewmodel.SavedViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage

@Composable
fun SettingsScreen(
    currentTheme: Int,
    isNewestFirst: Boolean,
    profileName: String,
    profileDescription: String,
    profileImagePath: String,
    onBack: () -> Unit,
    onThemeChange: (Int) -> Unit,
    onSortChange: (Boolean) -> Unit,
    onProfileNameChange: (String) -> Unit,
    onProfileDescChange: (String) -> Unit,
    onProfileImageChange: (String) -> Unit,
    onAnimeClick: (Int) -> Unit,
    savedViewModel: SavedViewModel
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember(profileName) { mutableStateOf(profileName) }
    var editDesc by remember(profileDescription) { mutableStateOf(profileDescription) }
    var editImageUrl by remember(profileImagePath) { mutableStateOf(profileImagePath) }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profil", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nama") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Deskripsi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editImageUrl,
                        onValueChange = { editImageUrl = it },
                        label = { Text("URL Foto Profil") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://contoh.com/foto.jpg") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onProfileNameChange(editName)
                        onProfileDescChange(editDesc)
                        onProfileImageChange(editImageUrl)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B1A1A))
                ) { Text("Simpan", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Batal") }
            }
        )
    }

    val deviceInfo: DeviceInfo = koinInject()
    val batteryInfo: BatteryInfo = koinInject()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // ── TOP HEADER WITH PROFILE ───────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(bottomStart = 56.dp, bottomEnd = 56.dp),
                    clip = true
                )
                .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.scrim, MaterialTheme.colorScheme.primary)))
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .offset(x = 220.dp, y = (-60).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
            )
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .offset(x = (-30).dp, y = 120.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Back button at the top left
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f))
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("←", color = Color.White, fontSize = 18.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Profile Image (tappable to edit)
                Box(
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .clickable { showEditDialog = true }
                ) {
                    CatEarProfileImage(
                        imagePath = profileImagePath,
                        size = 100.dp
                    )
                    // Edit badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF8B1A1A))
                            .clickable { showEditDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📷", fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Name and details (tappable to edit)
                Text(
                    text = profileName,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showEditDialog = true }
                )
                Text(
                    text = profileDescription,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { showEditDialog = true }
                )
                Spacer(Modifier.height(8.dp))
                // Edit profile button
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                        .clickable { showEditDialog = true }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✏️ Edit Profil",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── [ADDED] PROFILE STATS ROW ───────────────────────────────────────────
        val watchingCount by savedViewModel.watchingCount.collectAsStateWithLifecycle()
        val planningCount by savedViewModel.planningCount.collectAsStateWithLifecycle()
        val finishedCount by savedViewModel.finishedCount.collectAsStateWithLifecycle()
        val favoritesCount by savedViewModel.favoritesCount.collectAsStateWithLifecycle()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), title = "Watching", count = watchingCount.toString())
            StatCard(modifier = Modifier.weight(1f), title = "Planning", count = planningCount.toString())
            StatCard(modifier = Modifier.weight(1f), title = "Finished", count = finishedCount.toString())
            StatCard(modifier = Modifier.weight(1f), title = "Favorites", count = favoritesCount.toString())
        }

        Spacer(Modifier.height(24.dp))

        // ── [ADDED] FAVORITES ROW ─────────────────────────────────────────────
        Text(
            text = "MY FAVORITES",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 36.dp, bottom = 8.dp)
        )

        val favorites by savedViewModel.favorites.collectAsStateWithLifecycle()
        
        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No favorites yet. Mark anime as ❤ in your saved list.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(favorites, key = { it.id }) { anime ->
                    Column(
                        modifier = Modifier
                            .width(100.dp)
                            .clickable { onAnimeClick(anime.id.toInt()) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = anime.coverUrl,
                            contentDescription = anime.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = anime.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Text(
                    text = "TEMA APLIKASI",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onThemeChange(0) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("System Default", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    RadioButton(selected = currentTheme == 0, onClick = { onThemeChange(0) })
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onThemeChange(1) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mode Terang (Light)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    RadioButton(selected = currentTheme == 1, onClick = { onThemeChange(1) })
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onThemeChange(2) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mode Gelap (Dark)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    RadioButton(selected = currentTheme == 2, onClick = { onThemeChange(2) })
                }
            }
        }

        // ── [ADDED] Informasi Perangkat Card ─────────────────────────────────
        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Text(
                    text = "INFORMASI PERANGKAT",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                )

                DeviceInfoRow(label = "Nama Perangkat", value = deviceInfo.getDeviceName())
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                DeviceInfoRow(label = "Versi OS", value = deviceInfo.getOsVersion())
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                DeviceInfoRow(label = "Versi Aplikasi", value = deviceInfo.getAppVersion())
            }
        }

        // ── [ADDED] Battery Card ──────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))

        BatteryCard(batteryInfo = batteryInfo)

        Spacer(Modifier.height(32.dp))
    }
}

// ── [ADDED] Helper composables ────────────────────────────────────────────────

@Composable
private fun StatCard(modifier: Modifier, title: String, count: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DeviceInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun BatteryCard(batteryInfo: BatteryInfo) {
    val level = batteryInfo.getBatteryLevel()
    val charging = batteryInfo.isCharging()
    val iconColor = if (level < 20) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Text(
                text = "BATERAI",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (charging) Icons.Default.BatteryChargingFull else Icons.Default.Battery5Bar,
                        contentDescription = "Battery Icon",
                        tint = iconColor,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "$level%",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (charging) "Sedang mengisi daya" else "Tidak mengisi daya",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CatEarProfileImage(
    modifier: Modifier = Modifier,
    imagePath: String = "",
    size: androidx.compose.ui.unit.Dp = 100.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = this.size.width
            val outerColor = Color(0xFF8B1A1A)
            val innerColor = Color(0xFFF5C518)

            // Left Ear
            val leftOuterPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(canvasSize * 0.15f, canvasSize * 0.25f)
                lineTo(canvasSize * 0.05f, -canvasSize * 0.2f)
                lineTo(canvasSize * 0.4f, canvasSize * 0.05f)
                close()
            }
            drawPath(leftOuterPath, outerColor)
            
            val leftInnerPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(canvasSize * 0.18f, canvasSize * 0.2f)
                lineTo(canvasSize * 0.10f, -canvasSize * 0.1f)
                lineTo(canvasSize * 0.35f, canvasSize * 0.1f)
                close()
            }
            drawPath(leftInnerPath, innerColor)

            // Right Ear
            val rightOuterPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(canvasSize * 0.85f, canvasSize * 0.25f)
                lineTo(canvasSize * 0.95f, -canvasSize * 0.2f)
                lineTo(canvasSize * 0.6f, canvasSize * 0.05f)
                close()
            }
            drawPath(rightOuterPath, outerColor)

            val rightInnerPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(canvasSize * 0.82f, canvasSize * 0.2f)
                lineTo(canvasSize * 0.90f, -canvasSize * 0.1f)
                lineTo(canvasSize * 0.65f, canvasSize * 0.1f)
                close()
            }
            drawPath(rightInnerPath, innerColor)
        }

        if (imagePath.isNotBlank()) {
            AsyncImage(
                model = imagePath,
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(3.dp, Color(0xFF8B1A1A), CircleShape)
            )
        } else {
            Image(
                painter = org.jetbrains.compose.resources.painterResource(anisahpam6.composeapp.generated.resources.Res.drawable.profile),
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(3.dp, Color(0xFF8B1A1A), CircleShape)
            )
        }
    }
}
