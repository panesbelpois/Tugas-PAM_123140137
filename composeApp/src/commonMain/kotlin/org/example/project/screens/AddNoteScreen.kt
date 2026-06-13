package org.example.project.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.model.Note
import org.example.project.model.NoteColor
import org.example.project.model.sampleNotes
import org.example.project.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoteScreen(onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(NoteColor.PINK) }
    var isFavorite by remember { mutableStateOf(false) }

    val colorOptions = NoteColor.entries.toList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Catatan Baru",
                        color = TextDark,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = PinkDeep)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoseSurface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val newId = (sampleNotes.maxOfOrNull { it.id } ?: 0) + 1
                    sampleNotes.add(Note(newId, title, content, isFavorite, selectedColor))
                    onBack()
                },
                containerColor = PinkDeep,
                contentColor = NeutralWhite,
                shape = CircleShape,
                modifier = Modifier.shadow(8.dp, CircleShape)
            ) {
                Icon(Icons.Default.Check, contentDescription = "Simpan")
            }
        },
        containerColor = RoseSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Color picker
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NeutralCard),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Warna Catatan",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        colorOptions.forEach { color ->
                            val isSelected = color == selectedColor
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(color.hex))
                                    .then(
                                        if (isSelected) Modifier.border(3.dp, PinkDeep, CircleShape)
                                        else Modifier.border(1.dp, Color(0x30000000), CircleShape)
                                    )
                                    .clickable { selectedColor = color },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = PinkDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Title field
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NeutralCard),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Judul",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = {
                            Text("Masukkan judul catatan...", color = TextLight)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = PinkDeep,
                            unfocusedIndicatorColor = Color(0x30F06292),
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark
                        ),
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        singleLine = true
                    )
                }
            }

            // Content field
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NeutralCard),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Isi Catatan",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = content,
                        onValueChange = { content = it },
                        placeholder = {
                            Text("Tulis catatanmu di sini...", color = TextLight)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = PinkDeep,
                            unfocusedIndicatorColor = Color(0x30F06292),
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark
                        ),
                        maxLines = 12
                    )
                }
            }

            // Favorite toggle
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NeutralCard),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Tandai Favorit",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextDark,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Catatan akan muncul di tab Favorit",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextLight
                        )
                    }
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeutralWhite,
                            checkedTrackColor = PinkDeep,
                            uncheckedThumbColor = NeutralWhite,
                            uncheckedTrackColor = Color(0xFFD4A0B5)
                        )
                    )
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}