package org.example.project.navigation

sealed class Screen(val route: String) {
    object NoteList : Screen("note_list")
    object Favorites : Screen("favorites")
    object Profile : Screen("profile")

    object NoteDetail : Screen("note_detail/{noteId}") {
        fun createRoute(noteId: Int) = "note_detail/$noteId"
    }

    object AddNote : Screen("add_note")

    object EditNote : Screen("edit_note/{noteId}") {
        fun createRoute(noteId: Int) = "edit_note/$noteId"
    }
}