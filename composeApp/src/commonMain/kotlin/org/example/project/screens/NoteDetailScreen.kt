package org.example.project.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.sampleNotes
import org.example.project.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    noteId: Int,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val note = sampleNotes.find { it.id == noteId }

    if (note == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Catatan tidak ditemukan", color = TextMedium)
        }
        return
    }

    val bgColor = Color(note.color.hex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Catatan", color = TextDark, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = PinkDeep)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val index = sampleNotes.indexOfFirst { it.id == noteId }
                        if (index != -1) {
                            sampleNotes[index] = sampleNotes[index].copy(isFavorite = !sampleNotes[index].isFavorite)
                        }
                    }) {
                        Icon(
                            if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = PinkDeep
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEditClick(noteId) },
                containerColor = PinkDeep,
                contentColor = NeutralWhite,
                shape = CircleShape,
                modifier = Modifier.shadow(8.dp, CircleShape)
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit catatan")
            }
        },
        containerColor = RoseSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Color header strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(bgColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(PinkDeep)
                            )
                            Text(
                                text = "Judul",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLight,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    }
                }

                // Content card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NeutralCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(LavenderSecondary)
                            )
                            Text(
                                text = "Isi Catatan",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLight,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextDark,
                            lineHeight = 26.sp
                        )
                    }
                }

                // Meta info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Note ID badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PinkLight,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("ID Catatan", style = MaterialTheme.typography.labelSmall, color = TextLight)
                            Text("#${note.id}", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold, color = PinkDeep)
                        }
                    }

                    // Favorite status badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (note.isFavorite) Color(0xFFFCE4EC) else LavenderLight,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Status", style = MaterialTheme.typography.labelSmall, color = TextLight)
                            Text(
                                if (note.isFavorite) "Favorit" else "Normal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (note.isFavorite) PinkDeep else LavenderSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}