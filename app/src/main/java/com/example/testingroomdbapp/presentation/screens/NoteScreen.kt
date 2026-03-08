package com.example.testingroomdbapp.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.testingroomdbapp.domain.entity.Note
import com.example.testingroomdbapp.presentation.viewmodel.NoteViewModel
import com.example.testingroomdbapp.presentation.viewmodel.UiEvent
import com.example.testingroomdbapp.presentation.viewmodel.UiState
import com.example.testingroomdbapp.ui.theme.TestingRoomDBAppTheme

@Composable
fun NoteScreen(
    viewModel: NoteViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var noteToDelete by remember { mutableStateOf<Note?>(null) }

    // 1. Separate Event Handling
    NoteUiEventsHandler(viewModel, context)

    // 2. Separate Dialog Logic
    DeleteConfirmationDialog(
        note = noteToDelete,
        onConfirm = {
            viewModel.deleteNote(it)
            noteToDelete = null
        },
        onDismiss = { noteToDelete = null }
    )

    Scaffold { innerPadding ->
        NoteScreenContent(
            modifier = Modifier.padding(innerPadding),
            state = state,
            onAddNote = { title, content ->
                viewModel.addNote(Note(title = title, content = content, date = java.util.Date()))
            },
            onRefresh = { viewModel.refreshNotes() },
            onDeleteSwipe = { noteToDelete = it }
        )
    }
}

/**
 * Handles one-time UI events like Toasts and specific navigation/refresh logic.
 */
@Composable
private fun NoteUiEventsHandler(viewModel: NoteViewModel, context: android.content.Context) {
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is UiEvent.RefreshSuccess -> {
                    viewModel.getNote()
                }
            }
        }
    }
}

/**
 * Decoupled Delete Dialog
 */
@Composable
private fun DeleteConfirmationDialog(
    note: Note?,
    onConfirm: (Note) -> Unit,
    onDismiss: () -> Unit
) {
    if (note != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Delete Note") },
            text = { Text("Are you sure you want to delete '${note.title}'?") },
            confirmButton = {
                Button(onClick = { onConfirm(note) }) { Text("Delete") }
            },
            dismissButton = {
                Button(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}

/**
 * The actual UI layout, making it easier to read and preview.
 */
@Composable
private fun NoteScreenContent(
    modifier: Modifier = Modifier,
    state: UiState, // Assuming your state class name
    onAddNote: (String, String) -> Unit,
    onRefresh: () -> Unit,
    onDeleteSwipe: (Note) -> Unit
) {
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Notes", style = MaterialTheme.typography.headlineMedium)

        TextField(
            value = noteTitle,
            onValueChange = { noteTitle = it },
            label = { Text("Note Title") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = noteContent,
            onValueChange = { noteContent = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (noteTitle.isNotBlank()) {
                    onAddNote(noteTitle.trim(), noteContent.trim())
                    noteTitle = ""
                    noteContent = ""
                }
            }
        ) {
            Text(if (state.loading) "Saving..." else "Save Note")
        }

        if (state.notes.isEmpty()) {
            Text("No Notes Found")
        } else {
            PullToRefreshBox(
                isRefreshing = state.loading,
                onRefresh = onRefresh,
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.notes, key = { it.id }) { note ->
                        NoteItem(note, onRemove = { onDeleteSwipe(note) })
                    }
                }
            }
        }
    }
}

@Composable
fun NoteItem(note: Note, onRemove: () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onRemove()
            }
            false // Always return false to let the ViewModel handle the list update
        }
    )

    // Reset swipe state if the dialog was canceled or note wasn't deleted
    LaunchedEffect(note.id) {
        dismissState.reset()
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false, // Only allow swiping left
        backgroundContent = {
            // This is what shows behind the card when swiping
            val color = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.EndToStart -> Color.Red.copy(alpha = 0.8f)
                else -> Color.Transparent
            }

            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color, shape = MaterialTheme.shapes.medium),
                contentAlignment = androidx.compose.ui.Alignment.CenterEnd
            ) {
                Text(
                    "Delete",
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        content = {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Cyan
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        note.title, style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                        )
                    )
                    Text(note.content)
                }
            }
        }
    )

}