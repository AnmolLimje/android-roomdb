package com.example.testingroomdbapp.domain.repository

import com.example.testingroomdbapp.domain.entity.Note

interface NoteRepository {
    suspend fun getNotes(): List<Note>
    fun getNoteById(id: Int): Note?
    suspend fun addNote(note: Note)
    fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
}