package com.example.testingroomdbapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.copy
import com.example.testingroomdbapp.domain.entity.Note
import com.example.testingroomdbapp.domain.usecase.AddNoteUseCase
import com.example.testingroomdbapp.domain.usecase.GetNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UiState(
    val loading: Boolean = false,
    val notes: List<Note> = emptyList()
)

sealed class UiEvent {
    object GetNotes : UiEvent()
    data class AddNote(val note: Note) : UiEvent()
}

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val getNotesUseCase: GetNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = false,
                    notes = getNotesUseCase()
                )
            }
        }
    }

    fun addNote(note: Note) = viewModelScope.launch {
        _uiState.update { it.copy(loading = true) }

        addNoteUseCase(note)

        _uiState.update {
            it.copy(
                loading = false,
                notes = getNotesUseCase()
            )
        }
    }

}