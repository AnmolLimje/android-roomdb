package com.example.testingroomdbapp.domain.entity

import com.example.testingroomdbapp.data.datasource.local.entity.NoteDaoEntity
import java.util.Date

data class Note(
    val id: Int = 0,
    val title: String,
    val content: String,
    val date: Date
) {
    fun toNoteDaoEntity(): NoteDaoEntity {
        return NoteDaoEntity(
//            id = if (this.id == -1) 0 else this.id,
            id,
            title, content, date
        )
    }
}