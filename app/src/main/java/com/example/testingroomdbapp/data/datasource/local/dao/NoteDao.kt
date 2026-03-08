package com.example.testingroomdbapp.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.testingroomdbapp.data.datasource.local.entity.NoteDaoEntity

@Dao
interface NoteDao {
    @Query("Select * from notes")
    fun getNotes(): List<NoteDaoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addNote(noteDaoEntity: NoteDaoEntity): Unit
}