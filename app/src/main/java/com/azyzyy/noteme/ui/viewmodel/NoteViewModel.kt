package com.azyzyy.noteme.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.azyzyy.noteme.data.local.NoteDatabase
import com.azyzyy.noteme.data.model.Note
import com.azyzyy.noteme.data.remote.FirestoreService
import com.azyzyy.noteme.data.repository.NoteRepository
import com.azyzyy.noteme.service.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NoteDatabase.getDatabase(application)
    private val repository = NoteRepository(db.noteDao(), FirestoreService())

    private val _userId = MutableStateFlow("")
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<Note>> = combine(_userId, _searchQuery) { uid, q -> uid to q }
        .flatMapLatest { (uid, query) ->
            if (uid.isEmpty()) flowOf(emptyList())
            else if (query.isBlank()) repository.getAllNotes(uid)
            else repository.searchNotes(uid, query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setUser(userId: String, isOnline: Boolean) {
        _userId.value = userId
        _isOnline.value = isOnline
        if (isOnline && userId.isNotEmpty()) {
            viewModelScope.launch { repository.syncWithFirestore(userId) }
            observeFirestore(userId)
        }
    }

    private fun observeFirestore(userId: String) {
        viewModelScope.launch {
            repository.observeFirestoreNotes(userId).collect { remoteNotes ->
                remoteNotes.forEach {
                    repository.saveNote(it.copy(isSynced = true), false)
                }
            }
        }
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    suspend fun getNoteById(id: String): Note? = repository.getNoteById(id)

    fun saveNote(note: Note) = viewModelScope.launch {
        repository.saveNote(note.copy(userId = _userId.value, updatedAt = System.currentTimeMillis()), _isOnline.value)
    }

    fun deleteNote(note: Note) = viewModelScope.launch {
        ReminderScheduler.cancel(getApplication(), note.id)
        repository.deleteNote(note, _isOnline.value)
    }

    fun scheduleReminder(note: Note) {
        ReminderScheduler.schedule(getApplication(), note)
    }

    fun snoozeReminder(note: Note) {
        ReminderScheduler.snooze(getApplication(), note)
    }

    fun markCompleted(note: Note) = viewModelScope.launch {
        repository.saveNote(note.copy(isCompleted = true, updatedAt = System.currentTimeMillis()), _isOnline.value)
    }
}
