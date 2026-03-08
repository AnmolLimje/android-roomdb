package com.example.testingroomdbapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.copy
import com.example.testingroomdbapp.domain.entity.Note
import com.example.testingroomdbapp.domain.usecase.AddNoteUseCase
import com.example.testingroomdbapp.domain.usecase.DeleteNoteUseCase
import com.example.testingroomdbapp.domain.usecase.GetNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UiState(
    val loading: Boolean = false,
    val notes: List<Note> = emptyList()
)

sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
    object RefreshSuccess : UiEvent()
}

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val getNotesUseCase: GetNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState())
    val uiState = _uiState.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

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
        _uiEvent.send(UiEvent.ShowSnackbar("Note Added Successfully"))
        getNote()
    }

    fun refreshNotes() = viewModelScope.launch {
        getNote()
        _uiEvent.send(UiEvent.RefreshSuccess)
    }

    fun getNote() = viewModelScope.launch {
        _uiState.update {
            it.copy(
                loading = false,
                notes = getNotesUseCase()
            )
        }
    }

    fun deleteNote(note: Note) = viewModelScope.launch {
        _uiState.update { it.copy(loading = true) }
        deleteNoteUseCase(note)
        _uiEvent.send(UiEvent.ShowSnackbar("Note Deleted Successfully"))
        getNote()
    }

}