package com.example.testingroomdbapp.data.datasource.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.testingroomdbapp.data.datasource.local.converter.DateConverter
import com.example.testingroomdbapp.domain.entity.Note
import java.util.Date

@Entity("notes")
@TypeConverters(DateConverter::class)
data class NoteDaoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, //Ensure default is 0 not other like -1. Else Room will not autogenerate value
    val title: String,
    val content: String,
    val date: Date
) {
    fun toNote(): Note {
        return Note(id, title, content, date)
    }
}