package com.example.testingroomdbapp.data.datasource.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.testingroomdbapp.data.datasource.local.dao.NoteDao
import com.example.testingroomdbapp.data.datasource.local.entity.NoteDaoEntity

@Database(
    entities = [NoteDaoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NoteDatabase : RoomDatabase(){
    abstract val noteDao: NoteDao
}