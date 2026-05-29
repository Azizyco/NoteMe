package com.azyzyy.noteme.data.remote

import com.azyzyy.noteme.data.model.Note
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreService {
    private val db = FirebaseFirestore.getInstance()

    private fun userCollection(userId: String) =
        db.collection("users").document(userId).collection("notes")

    fun observeNotes(userId: String): Flow<List<Note>> = callbackFlow {
        val listener = userCollection(userId)
            .orderBy("updatedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val notes = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { mapToNote(it, doc.id) }
                } ?: emptyList()
                trySend(notes)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveNote(note: Note) {
        userCollection(note.userId).document(note.id)
            .set(noteToMap(note), SetOptions.merge()).await()
    }

    suspend fun deleteNote(noteId: String, userId: String) {
        userCollection(userId).document(noteId).delete().await()
    }

    suspend fun syncUnsyncedNotes(notes: List<Note>) {
        notes.forEach { saveNote(it) }
    }

    private fun noteToMap(note: Note) = mapOf(
        "id" to note.id,
        "title" to note.title,
        "content" to note.content,
        "isCompleted" to note.isCompleted,
        "reminderTime" to note.reminderTime,
        "userId" to note.userId,
        "createdAt" to note.createdAt,
        "updatedAt" to note.updatedAt
    )

    private fun mapToNote(map: Map<String, Any?>, docId: String) = Note(
        id = docId,
        title = map["title"] as? String ?: "",
        content = map["content"] as? String ?: "",
        isCompleted = map["isCompleted"] as? Boolean ?: false,
        reminderTime = (map["reminderTime"] as? Long),
        userId = map["userId"] as? String ?: "",
        createdAt = map["createdAt"] as? Long ?: 0L,
        updatedAt = map["updatedAt"] as? Long ?: 0L,
        isSynced = true
    )
}
