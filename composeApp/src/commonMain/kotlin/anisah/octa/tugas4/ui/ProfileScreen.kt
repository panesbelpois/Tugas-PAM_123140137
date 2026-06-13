package anisah.octa.tugas4.ui // Pastikan nama foldernya sesuai (tugas1 atau tugas4)

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anisah.octa.tugas4.data.ProfileUiState
import anisah.octa.tugas4.viewmodel.ProfileViewModel

// Warna Aksen
val SoftGreen = Color(0xFFA8E6CF)
val Pink = Color(0xFFFFC0CB)

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    viewModel: ProfileViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Switch Dark Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Dark Mode", fontFamily = FontFamily.SansSerif)
            Switch(
                checked = uiState.isDarkMode,
                onCheckedChange = { viewModel.toggleDarkMode(it) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // AVATAR INISIAL (Pengganti Icon yang error)
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(if (uiState.isDarkMode) SoftGreen else Pink),
            contentAlignment = Alignment.Center
        ) {
            // Menggunakan inisial "A" ala Google Account
            Text(
                text = "A",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontFamily.SansSerif
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.isEditing) {
            // TAMPILAN MODE EDIT
            LabeledTextField(label = "Nama", value = uiState.name, onValueChange = { viewModel.updateName(it) })
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(label = "Bio", value = uiState.bio, onValueChange = { viewModel.updateBio(it) })

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.toggleEditMode() },
                colors = ButtonDefaults.buttonColors(containerColor = SoftGreen)
            ) {
                Text("Simpan Perubahan", color = Color.Black, fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold)
            }
        } else {
            // TAMPILAN PROFIL NORMAL (Menggunakan Card agar lulus Rubrik)
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = if (uiState.isDarkMode) Color.DarkGray else Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(uiState.name, style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(uiState.bio, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.SansSerif, textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.toggleEditMode() },
                colors = ButtonDefaults.buttonColors(containerColor = Pink)
            ) {
                Text("Edit Profil", color = Color.Black, fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Komponen Stateless TextField
@Composable
fun LabeledTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = FontFamily.SansSerif) },
        modifier = Modifier.fillMaxWidth()
    )
}