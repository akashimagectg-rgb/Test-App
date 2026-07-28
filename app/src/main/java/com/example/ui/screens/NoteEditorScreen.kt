package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Note
import com.example.ui.NoteViewModel
import com.example.ui.glass.GlassBadge
import com.example.ui.glass.GlassBox
import com.example.ui.glass.GlassCard
import com.example.ui.glass.GlassChip
import com.example.ui.theme.GlassAccentAmber
import com.example.ui.theme.GlassAccentBlue
import com.example.ui.theme.GlassAccentCyan
import com.example.ui.theme.GlassAccentLime
import com.example.ui.theme.GlassAccentPink
import com.example.ui.theme.GlassAccentPurple

@Composable
fun NoteEditorScreen(
    viewModel: NoteViewModel,
    note: Note,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var showColorPicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    val categories = listOf("General", "Work", "Ideas", "Journal", "Design", "Personal")
    val colorOptions = listOf(
        "#00BCD4" to "Ice Cyan",
        "#E91E63" to "Neon Pink",
        "#9C27B0" to "Violet Glow",
        "#8BC34A" to "Lime Frost",
        "#FF9800" to "Amber Warmth",
        "#2196F3" to "Crystal Blue"
    )

    val wordCount = if (note.content.isBlank()) 0 else note.content.trim().split("\\s+".toRegex()).size
    val charCount = note.content.length
    val readingTimeMin = (wordCount / 200).coerceAtLeast(1)

    val currentTintColor = try {
        Color(android.graphics.Color.parseColor(note.colorHex))
    } catch (e: Exception) {
        GlassAccentCyan
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Mesh Gradient Wallpaper
        Image(
            painter = painterResource(id = R.drawable.glass_wallpaper_mesh_1785242588191),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = if (isDark) 0.65f else 0.45f
        )

        // Translucent overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDark) Color(0x99000000) else Color(0x66FFFFFF))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Glass Header Bar
            GlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                viewModel.saveCurrentNote()
                                onBack()
                            },
                            modifier = Modifier.testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Category Badge
                        GlassChip(
                            text = note.category,
                            isSelected = false,
                            onClick = { showCategoryPicker = true }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Color theme picker button
                        IconButton(onClick = { showColorPicker = !showColorPicker }) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Choose Color",
                                tint = currentTintColor
                            )
                        }

                        // Checklist Mode toggle
                        IconButton(
                            onClick = { viewModel.toggleCurrentNoteChecklist() },
                            modifier = Modifier.testTag("toggle_checklist_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Checklist,
                                contentDescription = "Checklist Mode",
                                tint = if (note.hasChecklist) GlassAccentCyan else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }

                        // Pin toggle
                        IconButton(onClick = { viewModel.togglePin(note) }) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pin",
                                tint = if (note.isPinned) GlassAccentCyan else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }

                        // Favorite toggle
                        IconButton(onClick = { viewModel.toggleFavorite(note) }) {
                            Icon(
                                imageVector = if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (note.isFavorite) GlassAccentPink else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }

                        // Info / Details
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Info",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Expandable Glass Color Theme Row
            if (showColorPicker) {
                Spacer(modifier = Modifier.height(8.dp))
                GlassBox(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    LazyRow(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(colorOptions) { (hex, name) ->
                            val color = Color(android.graphics.Color.parseColor(hex))
                            val isSelected = note.colorHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        2.dp,
                                        if (isSelected) Color.White else Color.Transparent,
                                        CircleShape
                                    )
                                    .clickable {
                                        viewModel.updateCurrentNoteColor(hex)
                                        showColorPicker = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = name,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Editor Glass Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                tintColor = currentTintColor
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Note Title TextField
                    OutlinedTextField(
                        value = note.title,
                        onValueChange = { viewModel.updateCurrentNoteTitle(it) },
                        placeholder = {
                            Text(
                                text = "Note Title...",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        },
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Note Body TextField
                    OutlinedTextField(
                        value = note.content,
                        onValueChange = { viewModel.updateCurrentNoteContent(it) },
                        placeholder = {
                            Text(
                                text = if (note.hasChecklist) "- [ ] Task item 1\n- [ ] Task item 2" else "Type your note here with markdown support...",
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("note_content_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Formatting & Glass Action Bar
            GlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            viewModel.updateCurrentNoteContent(note.content + "\n**bold text**")
                        }) {
                            Icon(Icons.Default.FormatBold, contentDescription = "Bold", tint = MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = {
                            viewModel.updateCurrentNoteContent(note.content + "\n*italic text*")
                        }) {
                            Icon(Icons.Default.FormatItalic, contentDescription = "Italic", tint = MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = {
                            viewModel.updateCurrentNoteContent(note.content + "\n- ")
                        }) {
                            Icon(Icons.Default.FormatListBulleted, contentDescription = "Bullet List", tint = MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = {
                            viewModel.updateCurrentNoteContent(note.content + "\n- [ ] ")
                        }) {
                            Icon(Icons.Default.Checklist, contentDescription = "Checklist Item", tint = GlassAccentCyan)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.archiveNote(note) }) {
                            Icon(
                                imageVector = Icons.Default.Archive,
                                contentDescription = "Archive",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        IconButton(onClick = { viewModel.moveNoteToTrash(note) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Trash",
                                tint = GlassAccentPink
                            )
                        }
                    }
                }
            }
        }
    }

    // Category Selection Dialog
    if (showCategoryPicker) {
        AlertDialog(
            onDismissRequest = { showCategoryPicker = false },
            title = { Text("Select Category") },
            text = {
                Column {
                    categories.forEach { cat ->
                        TextButton(
                            onClick = {
                                viewModel.updateCurrentNoteCategory(cat)
                                showCategoryPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cat,
                                fontSize = 16.sp,
                                fontWeight = if (note.category == cat) FontWeight.Bold else FontWeight.Normal,
                                color = if (note.category == cat) GlassAccentCyan else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Info Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Note Metadata") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Word Count: $wordCount words")
                    Text("Character Count: $charCount characters")
                    Text("Estimated Reading Time: ~$readingTimeMin min")
                    Text("Category: ${note.category}")
                    Text("Cloud Sync Status: ${note.syncState}")
                    Text("Cloud ID: ${note.cloudId.take(12)}...")
                    Text("Created: " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(note.createdAt))
                    Text("Updated: " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(note.updatedAt))
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
