package com.example.testingroomdbapp.data.datasource.local

import com.example.testingroomdbapp.data.datasource.local.dao.NoteDao
import com.example.testingroomdbapp.data.datasource.local.entity.NoteDaoEntity
import javax.inject.Inject

class NoteLocalDataSource @Inject constructor(
    private val noteDao: NoteDao
) {
    fun getNotes() = noteDao.getNotes()
    fun addNote(noteDaoEntity: NoteDaoEntity) = noteDao.addNote(noteDaoEntity)
}