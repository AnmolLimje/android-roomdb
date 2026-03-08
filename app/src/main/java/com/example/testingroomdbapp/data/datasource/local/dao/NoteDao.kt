package com.example.testingroomdbapp.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.testingroomdbapp.data.datasource.local.entity.NoteDaoEntity

@Dao
interface NoteDao {
    @Query("Select * from notes")
    suspend fun getNotes(): List<NoteDaoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addNote(noteDaoEntity: NoteDaoEntity): Unit

    @Delete
    suspend fun deleteNote(noteDaoEntity: NoteDaoEntity): Unit
}