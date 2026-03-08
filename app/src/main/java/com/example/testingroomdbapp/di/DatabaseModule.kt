package com.example.testingroomdbapp.di

import android.content.Context
import androidx.room.Room
import com.example.testingroomdbapp.data.datasource.local.dao.NoteDao
import com.example.testingroomdbapp.data.datasource.local.db.NoteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideNoteDatabase(@ApplicationContext context: Context): NoteDatabase =
        Room.databaseBuilder(
            context,
            NoteDatabase::class.java,
            "note_db"
        ).build()

    @Provides
    @Singleton
    fun provideNoteDao(database: NoteDatabase): NoteDao {
        return database.noteDao // Ensure your NoteDatabase class has a 'noteDao()' function
    }
}