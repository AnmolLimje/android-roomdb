package com.example.testingroomdbapp.data.datasource.local.repository

import com.example.testingroomdbapp.data.datasource.local.dao.NoteDao
import com.example.testingroomdbapp.domain.entity.Note
import com.example.testingroomdbapp.domain.repository.NoteRepository
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao
) : NoteRepository {
    override fun getNotes(): List<Note> {
        return noteDao.getNotes().map { it.toNote() }
    }

    override fun getNoteById(id: Int): Note? {
        TODO("Not yet implemented")
    }

    override suspend fun addNote(note: Note) {
        noteDao.addNote(note.toNoteDaoEntity())
    }

    override fun updateNote(note: Note) {
        TODO("Not yet implemented")
    }

    override fun deleteNote(note: Note) {
        TODO("Not yet implemented")
    }
}