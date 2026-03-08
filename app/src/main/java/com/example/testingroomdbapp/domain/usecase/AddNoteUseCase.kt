package com.example.testingroomdbapp.domain.usecase

import com.example.testingroomdbapp.domain.entity.Note
import com.example.testingroomdbapp.domain.repository.NoteRepository
import javax.inject.Inject

class AddNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(note: Note) {
        repository.addNote(note)
    }
}