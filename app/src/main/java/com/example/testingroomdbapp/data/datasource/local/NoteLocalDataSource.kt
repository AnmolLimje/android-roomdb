package com.example.testingroomdbapp.data.datasource.local

import com.example.testingroomdbapp.data.datasource.local.dao.NoteDao
import com.example.testingroomdbapp.data.datasource.local.entity.NoteDaoEntity
import javax.inject.Inject

class NoteLocalDataSource @Inject constructor(
    private val noteDao: NoteDao
) {
    suspend fun getNotes() = noteDao.getNotes()
    suspend fun addNote(noteDaoEntity: NoteDaoEntity) = noteDao.addNote(noteDaoEntity)
}