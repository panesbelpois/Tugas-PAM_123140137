package org.example.project

import androidx.compose.runtime.Composable
import org.example.project.navigation.AppNavigation
import org.example.project.ui.theme.NotesAppTheme

@Composable
fun App() {
    NotesAppTheme {
        AppNavigation()
    }
}