package com.example.data

import com.example.sync.GoogleCloudSyncManager
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class NoteRepository(
    private val noteDao: NoteDao,
    val cloudSyncManager: GoogleCloudSyncManager
) {

    val allActiveNotes: Flow<List<Note>> = noteDao.getAllActiveNotes()
    val favoriteNotes: Flow<List<Note>> = noteDao.getFavoriteNotes()
    val archivedNotes: Flow<List<Note>> = noteDao.getArchivedNotes()
    val trashedNotes: Flow<List<Note>> = noteDao.getTrashedNotes()
    val syncHistory: Flow<List<SyncHistory>> = noteDao.getSyncHistory()
    val noteCount: Flow<Int> = noteDao.getNoteCountFlow()

    fun getNotesByCategory(category: String): Flow<List<Note>> =
        if (category == "All") noteDao.getAllActiveNotes()
        else if (category == "Favorites") noteDao.getFavoriteNotes()
        else noteDao.getNotesByCategory(category)

    fun searchNotes(query: String): Flow<List<Note>> =
        noteDao.searchNotes(query)

    suspend fun getNoteById(id: Long): Note? =
        noteDao.getNoteById(id)

    suspend fun saveNote(note: Note): Long {
        val updatedNote = note.copy(
            updatedAt = System.currentTimeMillis(),
            syncState = SyncState.PENDING_UPLOAD.name
        )
        return if (updatedNote.id == 0L) {
            noteDao.insertNote(updatedNote)
        } else {
            noteDao.updateNote(updatedNote)
            updatedNote.id
        }
    }

    suspend fun togglePinNote(note: Note) {
        val updated = note.copy(
            isPinned = !note.isPinned,
            updatedAt = System.currentTimeMillis(),
            syncState = SyncState.PENDING_UPLOAD.name
        )
        noteDao.updateNote(updated)
    }

    suspend fun toggleFavoriteNote(note: Note) {
        val updated = note.copy(
            isFavorite = !note.isFavorite,
            updatedAt = System.currentTimeMillis(),
            syncState = SyncState.PENDING_UPLOAD.name
        )
        noteDao.updateNote(updated)
    }

    suspend fun toggleArchiveNote(note: Note) {
        val updated = note.copy(
            isArchived = !note.isArchived,
            updatedAt = System.currentTimeMillis(),
            syncState = SyncState.PENDING_UPLOAD.name
        )
        noteDao.updateNote(updated)
    }

    suspend fun moveNoteToTrash(note: Note) {
        val updated = note.copy(
            isTrashed = true,
            isPinned = false,
            updatedAt = System.currentTimeMillis(),
            syncState = SyncState.PENDING_UPLOAD.name
        )
        noteDao.updateNote(updated)
    }

    suspend fun restoreNoteFromTrash(note: Note) {
        val updated = note.copy(
            isTrashed = false,
            updatedAt = System.currentTimeMillis(),
            syncState = SyncState.PENDING_UPLOAD.name
        )
        noteDao.updateNote(updated)
    }

    suspend fun permanentlyDeleteNote(note: Note) {
        noteDao.deleteNoteById(note.id)
    }

    suspend fun emptyTrash() {
        noteDao.emptyTrash()
    }

    suspend fun triggerSync(): Result<String> {
        return cloudSyncManager.performSync()
    }

    suspend fun populateSampleNotesIfEmpty() {
        // Check if database is empty
        val notes = noteDao.getNoteById(1)
        if (notes == null) {
            val sampleNotes = listOf(
                Note(
                    title = "✨ Welcome to GlassNotes iOS 26",
                    content = """# Translucent Glass Experience
Welcome to **GlassNotes**, engineered with iOS 26 frosted glass aesthetics, light refractions, and real-time **Google Cloud Sync**.

### Key Highlights:
- [x] Translucent frosted cards with glowing borders
- [x] Real-time Google Drive Sync
- [x] Interactive Checklists & Rich Markdown
- [x] Custom Glass Color Tints
- [ ] Voice & Image Notes Support

Tap any note to edit or tap the Cloud icon above to view Google Sync status!""",
                    category = "Ideas",
                    colorHex = "#00BCD4", // Ice Cyan
                    isPinned = true,
                    isFavorite = true,
                    hasChecklist = true,
                    syncState = SyncState.SYNCED.name
                ),
                Note(
                    title = "🚀 Product Launch Checklist",
                    content = """- [x] Finalize UI Glassmorphism polish
- [x] Integrate Google Cloud Sync manager
- [x] Test local Room database persistence
- [ ] Conduct performance & memory profiling
- [ ] Prepare Google Drive backup export test""",
                    category = "Work",
                    colorHex = "#E91E63", // Neon Pink/Magenta
                    isPinned = true,
                    isFavorite = false,
                    hasChecklist = true,
                    syncState = SyncState.SYNCED.name
                ),
                Note(
                    title = "☁️ Google Cloud Sync Instructions",
                    content = """Your notes automatically back up to your connected **Google Drive** storage.

1. Notes marked with a blue check cloud icon are synced.
2. Changes automatically queue for upload when online.
3. Export or restore full JSON backups anytime from the Cloud Dashboard.""",
                    category = "General",
                    colorHex = "#9C27B0", // Deep Purple Glass
                    isPinned = false,
                    isFavorite = true,
                    syncState = SyncState.SYNCED.name
                ),
                Note(
                    title = "🎨 Design System & Color Tints",
                    content = """Choose custom frosted glass tints for your notes:
- Ice Cyan (#00BCD4)
- Neon Pink (#E91E63)
- Violet Glow (#9C27B0)
- Lime Frost (#8BC34A)
- Amber Warmth (#FF9800)
- Crystal Blue (#2196F3)""",
                    category = "Design",
                    colorHex = "#8BC34A", // Lime Frost
                    isPinned = false,
                    isFavorite = false,
                    syncState = SyncState.SYNCED.name
                ),
                Note(
                    title = "📝 Daily Gratitude Journal",
                    content = """1. Grateful for elegant UI design tools.
2. Loved the morning light through translucent window glass.
3. Built an Android app with seamless cloud synchronization!""",
                    category = "Journal",
                    colorHex = "#FF9800", // Amber Warmth
                    isPinned = false,
                    isFavorite = true,
                    syncState = SyncState.SYNCED.name
                )
            )
            noteDao.insertNotes(sampleNotes)
        }
    }
}
