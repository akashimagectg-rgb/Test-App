package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Note
import com.example.ui.NoteViewModel
import com.example.ui.glass.GlassBox
import com.example.ui.glass.GlassChip
import com.example.ui.screens.ArchiveTrashScreen
import com.example.ui.screens.CloudSyncScreen
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.screens.NotesListScreen
import com.example.ui.theme.GlassAccentCyan
import com.example.ui.theme.MyApplicationTheme

enum class AppDestination {
    NOTES_LIST,
    NOTE_EDITOR,
    CLOUD_SYNC,
    ARCHIVE_TRASH
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent()
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: NoteViewModel = viewModel()) {
    var currentDestination by remember { mutableStateOf(AppDestination.NOTES_LIST) }

    val notes by viewModel.notesList.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()
    val cloudStatus by viewModel.cloudStatus.collectAsStateWithLifecycle()
    val syncProgress by viewModel.syncProgress.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val syncSettings by viewModel.syncSettings.collectAsStateWithLifecycle()
    val syncHistory by viewModel.syncHistoryList.collectAsStateWithLifecycle()
    val currentNote by viewModel.currentEditingNote.collectAsStateWithLifecycle()
    val archivedNotes by viewModel.archivedNotesList.collectAsStateWithLifecycle()
    val trashedNotes by viewModel.trashedNotesList.collectAsStateWithLifecycle()
    val snackMessage by viewModel.snackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackMessage) {
        snackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentDestination != AppDestination.NOTE_EDITOR) {
                GlassBottomNavBar(
                    currentDestination = currentDestination,
                    onNavigate = { currentDestination = it }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentDestination, label = "screenTransition") { destination ->
                when (destination) {
                    AppDestination.NOTES_LIST -> {
                        NotesListScreen(
                            viewModel = viewModel,
                            notes = notes,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            viewMode = viewMode,
                            cloudStatus = cloudStatus,
                            onNoteClick = { note ->
                                viewModel.openNoteForEditing(note)
                                currentDestination = AppDestination.NOTE_EDITOR
                            },
                            onNewNoteClick = {
                                viewModel.openNoteForEditing(null)
                                currentDestination = AppDestination.NOTE_EDITOR
                            },
                            onOpenCloudDashboard = {
                                currentDestination = AppDestination.CLOUD_SYNC
                            }
                        )
                    }

                    AppDestination.NOTE_EDITOR -> {
                        currentNote?.let { note ->
                            NoteEditorScreen(
                                viewModel = viewModel,
                                note = note,
                                onBack = {
                                    currentDestination = AppDestination.NOTES_LIST
                                }
                            )
                        } ?: run {
                            LaunchedEffect(Unit) {
                                currentDestination = AppDestination.NOTES_LIST
                            }
                        }
                    }

                    AppDestination.CLOUD_SYNC -> {
                        CloudSyncScreen(
                            viewModel = viewModel,
                            cloudStatus = cloudStatus,
                            syncProgress = syncProgress,
                            syncMessage = syncMessage,
                            syncSettings = syncSettings,
                            syncHistory = syncHistory,
                            onBack = {
                                currentDestination = AppDestination.NOTES_LIST
                            }
                        )
                    }

                    AppDestination.ARCHIVE_TRASH -> {
                        ArchiveTrashScreen(
                            viewModel = viewModel,
                            archivedNotes = archivedNotes,
                            trashedNotes = trashedNotes,
                            onBack = {
                                currentDestination = AppDestination.NOTES_LIST
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlassBottomNavBar(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit
) {
    GlassBox(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassChip(
                text = "Notes",
                isSelected = currentDestination == AppDestination.NOTES_LIST,
                onClick = { onNavigate(AppDestination.NOTES_LIST) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Notes",
                        tint = if (currentDestination == AppDestination.NOTES_LIST) androidx.compose.ui.graphics.Color.Black else MaterialTheme.colorScheme.onSurface
                    )
                }
            )

            GlassChip(
                text = "Cloud Sync",
                isSelected = currentDestination == AppDestination.CLOUD_SYNC,
                onClick = { onNavigate(AppDestination.CLOUD_SYNC) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = "Cloud Sync",
                        tint = if (currentDestination == AppDestination.CLOUD_SYNC) androidx.compose.ui.graphics.Color.Black else MaterialTheme.colorScheme.onSurface
                    )
                }
            )

            GlassChip(
                text = "Archive",
                isSelected = currentDestination == AppDestination.ARCHIVE_TRASH,
                onClick = { onNavigate(AppDestination.ARCHIVE_TRASH) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Archive,
                        contentDescription = "Archive",
                        tint = if (currentDestination == AppDestination.ARCHIVE_TRASH) androidx.compose.ui.graphics.Color.Black else MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
    }
}
