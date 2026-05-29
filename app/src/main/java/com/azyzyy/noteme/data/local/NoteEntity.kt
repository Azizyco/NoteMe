package com.azyzyy.noteme.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.azyzyy.noteme.data.model.Note

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val isCompleted: Boolean,
    val reminderTime: Long?,
    val userId: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean
) {
    fun toNote() = Note(id, title, content, isCompleted, reminderTime, userId, createdAt, updatedAt, isSynced)

    companion object {
        fun fromNote(note: Note) = NoteEntity(
            id = note.id,
            title = note.title,
            content = note.content,
            isCompleted = note.isCompleted,
            reminderTime = note.reminderTime,
            userId = note.userId,
            createdAt = note.createdAt,
            updatedAt = note.updatedAt,
            isSynced = note.isSynced
        )
    }
}
