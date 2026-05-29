package com.azyzyy.noteme.data.repository

import com.azyzyy.noteme.data.local.NoteDao
import com.azyzyy.noteme.data.local.NoteEntity
import com.azyzyy.noteme.data.model.Note
import com.azyzyy.noteme.data.remote.FirestoreService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class NoteRepository(
    private val dao: NoteDao,
    private val firestoreService: FirestoreService
) {
    fun getAllNotes(userId: String): Flow<List<Note>> =
        dao.getAllNotes(userId).map { list -> list.map { it.toNote() } }

    fun searchNotes(userId: String, query: String): Flow<List<Note>> =
        dao.searchNotes(userId, query).map { list -> list.map { it.toNote() } }

    suspend fun getNoteById(id: String): Note? = dao.getNoteById(id)?.toNote()

    suspend fun saveNote(note: Note, isOnline: Boolean) {
        val noteToSave = if (note.id.isEmpty()) note.copy(id = UUID.randomUUID().toString()) else note
        dao.insertNote(NoteEntity.fromNote(noteToSave.copy(isSynced = isOnline)))
        if (isOnline) {
            runCatching { firestoreService.saveNote(noteToSave.copy(isSynced = true)) }
        }
    }

    suspend fun deleteNote(note: Note, isOnline: Boolean) {
        dao.deleteNote(NoteEntity.fromNote(note))
        if (isOnline) {
            runCatching { firestoreService.deleteNote(note.id, note.userId) }
        }
    }

    suspend fun syncWithFirestore(userId: String) {
        val unsynced = dao.getUnsyncedNotes(userId)
        if (unsynced.isNotEmpty()) {
            runCatching { firestoreService.syncUnsyncedNotes(unsynced.map { it.toNote() }) }
                .onSuccess {
                    unsynced.forEach { dao.insertNote(it.copy(isSynced = true)) }
                }
        }
    }

    fun observeFirestoreNotes(userId: String) = firestoreService.observeNotes(userId)
}
