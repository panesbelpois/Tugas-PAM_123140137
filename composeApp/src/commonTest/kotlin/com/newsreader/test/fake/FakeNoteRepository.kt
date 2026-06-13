package com.newsreader.test.fake

import com.newsreader.data.repository.INoteRepository
import com.newsreader.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Fake implementation of [INoteRepository] untuk keperluan unit test.
 * Menggunakan in-memory list sebagai pengganti database.
 */
class FakeNoteRepository : INoteRepository {

    /** Data store in-memory untuk catatan */
    private val _notes = MutableStateFlow<List<Note>>(emptyList())

    /** Akses langsung ke data untuk keperluan verifikasi di test */
    val notes: List<Note> get() = _notes.value

    /** Flag untuk simulasi error */
    var shouldThrowError: Boolean = false

    /** Counter untuk tracking pemanggilan method */
    var insertCallCount: Int = 0
    var updateCallCount: Int = 0
    var deleteCallCount: Int = 0
    var lastInsertedTitle: String = ""
    var lastInsertedContent: String = ""
    var lastDeletedId: Long = -1L
    var lastUpdatedId: Long = -1L

    /**
     * Reset semua state ke kondisi awal.
     */
    fun reset() {
        _notes.value = emptyList()
        shouldThrowError = false
        insertCallCount = 0
        updateCallCount = 0
        deleteCallCount = 0
        lastInsertedTitle = ""
        lastInsertedContent = ""
        lastDeletedId = -1L
        lastUpdatedId = -1L
    }

    /**
     * Menambahkan catatan langsung ke in-memory store (untuk setup test).
     */
    fun addNotesToStore(vararg note: Note) {
        _notes.update { current -> current + note.toList() }
    }

    override fun getAllNotes(isNewestFirst: Boolean): Flow<List<Note>> {
        return _notes.map { list ->
            if (isNewestFirst) {
                list.sortedByDescending { it.createdAt }
            } else {
                list.sortedBy { it.createdAt }
            }
        }
    }

    override fun getNoteById(id: Long): Flow<Note?> {
        return _notes.map { list -> list.find { it.id == id } }
    }

    override fun searchNotes(query: String): Flow<List<Note>> {
        return _notes.map { list ->
            list.filter { note ->
                note.title.contains(query, ignoreCase = true) ||
                    note.content.contains(query, ignoreCase = true)
            }
        }
    }

    override suspend fun insertNote(title: String, content: String) {
        if (shouldThrowError) throw RuntimeException("Simulated insert error")
        insertCallCount++
        lastInsertedTitle = title
        lastInsertedContent = content
        val newId = (_notes.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val timestamp = 1_700_000_000_000L + newId * 1000
        _notes.update { current ->
            current + Note(
                id = newId,
                title = title,
                content = content,
                createdAt = timestamp,
                updatedAt = timestamp
            )
        }
    }

    override suspend fun updateNote(id: Long, title: String, content: String) {
        if (shouldThrowError) throw RuntimeException("Simulated update error")
        updateCallCount++
        lastUpdatedId = id
        _notes.update { current ->
            current.map { note ->
                if (note.id == id) note.copy(title = title, content = content) else note
            }
        }
    }

    override suspend fun deleteNote(id: Long) {
        if (shouldThrowError) throw RuntimeException("Simulated delete error")
        deleteCallCount++
        lastDeletedId = id
        _notes.update { current -> current.filter { it.id != id } }
    }
}
