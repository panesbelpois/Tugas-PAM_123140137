package org.example.project.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
) {
    object Notes : BottomNavItem(
        screen = Screen.NoteList,
        icon = Icons.Default.Home,
        label = "Notes"
    )

    object Favorites : BottomNavItem(
        screen = Screen.Favorites,
        icon = Icons.Default.Favorite,
        label = "Favorites"
    )

    object Profile : BottomNavItem(
        screen = Screen.Profile,
        icon = Icons.Default.Person,
        label = "Profile"
    )

    companion object {
        val items = listOf(Notes, Favorites, Profile)
    }
}