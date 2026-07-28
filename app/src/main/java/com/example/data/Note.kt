package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val category: String = "General",
    val colorHex: String = "#00BCD4", // Default Cyan glass tint
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val isTrashed: Boolean = false,
    val hasChecklist: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val cloudId: String = UUID.randomUUID().toString(),
    val syncState: String = SyncState.SYNCED.name, // SYNCED, PENDING_UPLOAD, PENDING_DELETE
    val lastSyncedAt: Long = System.currentTimeMillis()
)

enum class SyncState {
    SYNCED,
    PENDING_UPLOAD,
    PENDING_DELETE,
    LOCAL_ONLY
}

@Entity(tableName = "sync_history")
data class SyncHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS", // SUCCESS, FAILED, IN_PROGRESS
    val action: String = "SYNC_ALL", // AUTO_SYNC, MANUAL_BACKUP, RESTORE
    val itemsSynced: Int = 0,
    val message: String = "",
    val bytesTransferred: Long = 0
)
