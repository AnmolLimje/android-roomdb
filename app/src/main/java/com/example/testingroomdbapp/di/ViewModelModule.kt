package com.example.testingroomdbapp.di

import com.example.testingroomdbapp.domain.repository.NoteRepository
import com.example.testingroomdbapp.domain.usecase.AddNoteUseCase
import com.example.testingroomdbapp.domain.usecase.GetNotesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {
    @Provides
    @ViewModelScoped
    fun provideGetNotesUseCase(repository: NoteRepository): GetNotesUseCase =
        GetNotesUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideAddNoteUseCase(
        repository: NoteRepository
    ): AddNoteUseCase = AddNoteUseCase(repository)
}