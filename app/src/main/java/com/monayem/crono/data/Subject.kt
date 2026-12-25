package com.monayem.crono.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = Schedule::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val scheduleId: Int,
    val name: String,
    val code: String,
    val color: Int,
    val instructor: String = "",
    val roomNumber: String = "",
    val note: String = "",
    val presentCount: Int = 0,
    val absentCount: Int = 0
)
