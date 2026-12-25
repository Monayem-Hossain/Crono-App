package com.monayem.crono.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val dueDate: String,
    val priority: String = "Medium", // High, Medium, Low
    val isCompleted: Boolean = false,
    val courseCode: String = "",
    val type: String = "Assignment", // Assignment, Project, Quiz
    val time: String = "",
    val note: String = ""
)
