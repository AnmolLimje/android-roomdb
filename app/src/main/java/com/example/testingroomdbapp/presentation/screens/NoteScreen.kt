package com.example.testingroomdbapp.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.testingroomdbapp.domain.entity.Note
import com.example.testingroomdbapp.presentation.viewmodel.NoteViewModel
import com.example.testingroomdbapp.ui.theme.TestingRoomDBAppTheme

@Composable
fun NoteScreen(
    viewModel: NoteViewModel = hiltViewModel()
) {
    // Collect the UI state from ViewModel
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var noteTitle by remember { mutableStateOf("") }
    var noteContent by rememberSaveable { mutableStateOf("") }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp) // Added extra padding for better UI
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
                        viewModel.addNote(
                            Note(
                                title = noteTitle.trim(), content = noteContent.trim(),
                                date = java.util.Date()
                            )
                        )
                        // Clear fields after saving
                        noteTitle = ""
                        noteContent = ""
                    }
                }
            ) {
                Text(if (state.loading) "Saving..." else "Save Note")
            }

            // Display List of Notes
            LazyColumn {
                items(state.notes) { note ->
                    NoteItem(note)
                }
            }
        }
    }
}

@Composable
fun NoteItem(note: Note) {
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


//@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NoteScreenPreview() {
    TestingRoomDBAppTheme {
        NoteScreen()
    }
}