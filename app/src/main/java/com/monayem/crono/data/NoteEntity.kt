package com.monayem.crono.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val subjectId: Int? = null,
    val subjectCode: String? = null,
    val subjectName: String? = null,
    val subjectColor: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)
