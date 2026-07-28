package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Note
import com.example.data.NoteRepository
import com.example.data.SyncHistory
import com.example.sync.CloudStatus
import com.example.sync.GoogleCloudSyncManager
import com.example.sync.SyncSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ViewMode {
    GRID,
    LIST
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val syncManager = GoogleCloudSyncManager(db.noteDao())
    val repository = NoteRepository(db.noteDao(), syncManager)

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.GRID)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    // Note Editor / Selected Note state
    private val _currentEditingNote = MutableStateFlow<Note?>(null)
    val currentEditingNote: StateFlow<Note?> = _currentEditingNote.asStateFlow()

    private val _snackMessage = MutableStateFlow<String?>(null)
    val snackMessage: StateFlow<String?> = _snackMessage.asStateFlow()

    val cloudStatus: StateFlow<CloudStatus> = syncManager.cloudStatus
    val syncProgress: StateFlow<Float> = syncManager.syncProgress
    val syncMessage: StateFlow<String> = syncManager.syncMessage
    val syncSettings: StateFlow<SyncSettings> = syncManager.syncSettings

    val syncHistoryList: StateFlow<List<SyncHistory>> = repository.syncHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalNoteCount: StateFlow<Int> = repository.noteCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val archivedNotesList: StateFlow<List<Note>> = repository.archivedNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedNotesList: StateFlow<List<Note>> = repository.trashedNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val notesList: StateFlow<List<Note>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isNotBlank()) {
                repository.searchNotes(query)
            } else {
                _selectedCategory.flatMapLatest { cat ->
                    repository.getNotesByCategory(cat)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.populateSampleNotesIfEmpty()
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleViewMode() {
        _viewMode.value = if (_viewMode.value == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
    }

    fun openNoteForEditing(note: Note?) {
        _currentEditingNote.value = note ?: Note(
            title = "",
            content = "",
            category = if (_selectedCategory.value in listOf("All", "Favorites")) "General" else _selectedCategory.value
        )
    }

    fun closeNoteEditor() {
        _currentEditingNote.value = null
    }

    fun updateCurrentNoteTitle(title: String) {
        _currentEditingNote.value = _currentEditingNote.value?.copy(title = title)
    }

    fun updateCurrentNoteContent(content: String) {
        _currentEditingNote.value = _currentEditingNote.value?.copy(content = content)
    }

    fun updateCurrentNoteCategory(category: String) {
        _currentEditingNote.value = _currentEditingNote.value?.copy(category = category)
    }

    fun updateCurrentNoteColor(colorHex: String) {
        _currentEditingNote.value = _currentEditingNote.value?.copy(colorHex = colorHex)
    }

    fun toggleCurrentNoteChecklist() {
        val current = _currentEditingNote.value ?: return
        val newHasChecklist = !current.hasChecklist
        var newContent = current.content
        if (newHasChecklist && !newContent.contains("- [ ]") && !newContent.contains("- [x]")) {
            val lines = newContent.split("\n")
            newContent = lines.joinToString("\n") { line ->
                if (line.isBlank()) line else "- [ ] $line"
            }
        }
        _currentEditingNote.value = current.copy(hasChecklist = newHasChecklist, content = newContent)
    }

    fun saveCurrentNote() {
        val note = _currentEditingNote.value ?: return
        if (note.title.isBlank() && note.content.isBlank()) {
            closeNoteEditor()
            return
        }
        viewModelScope.launch {
            repository.saveNote(note)
            showSnack("Note saved & queued for Cloud Sync")
            closeNoteEditor()
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.togglePinNote(note)
            if (_currentEditingNote.value?.id == note.id) {
                _currentEditingNote.value = _currentEditingNote.value?.copy(isPinned = !note.isPinned)
            }
        }
    }

    fun toggleFavorite(note: Note) {
        viewModelScope.launch {
            repository.toggleFavoriteNote(note)
            if (_currentEditingNote.value?.id == note.id) {
                _currentEditingNote.value = _currentEditingNote.value?.copy(isFavorite = !note.isFavorite)
            }
        }
    }

    fun archiveNote(note: Note) {
        viewModelScope.launch {
            repository.toggleArchiveNote(note)
            showSnack(if (note.isArchived) "Note unarchived" else "Note moved to Archive")
            closeNoteEditor()
        }
    }

    fun moveNoteToTrash(note: Note) {
        viewModelScope.launch {
            repository.moveNoteToTrash(note)
            showSnack("Note moved to Trash")
            closeNoteEditor()
        }
    }

    fun restoreNoteFromTrash(note: Note) {
        viewModelScope.launch {
            repository.restoreNoteFromTrash(note)
            showSnack("Note restored")
        }
    }

    fun deletePermanently(note: Note) {
        viewModelScope.launch {
            repository.permanentlyDeleteNote(note)
            showSnack("Note permanently deleted")
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
            showSnack("Trash emptied")
        }
    }

    fun triggerGoogleCloudSync() {
        viewModelScope.launch {
            val result = repository.triggerSync()
            result.onSuccess { msg ->
                showSnack(msg)
            }.onFailure { err ->
                showSnack("Sync failed: ${err.message}")
            }
        }
    }

    fun updateSyncSettings(newSettings: SyncSettings) {
        syncManager.updateSettings(newSettings)
        showSnack("Cloud Sync settings updated")
    }

    fun exportBackupJson(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val notes = notesList.value
            val json = repository.cloudSyncManager.exportBackupJson(notes)
            onResult(json)
            showSnack("Backup JSON generated (${notes.size} notes)")
        }
    }

    fun restoreFromBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.cloudSyncManager.restoreFromBackupJson(json)
            res.onSuccess { count ->
                showSnack("Restored $count notes from backup!")
            }.onFailure { err ->
                showSnack("Restore failed: ${err.message}")
            }
        }
    }

    fun clearSnackMessage() {
        _snackMessage.value = null
    }

    private fun showSnack(message: String) {
        _snackMessage.value = message
    }
}
