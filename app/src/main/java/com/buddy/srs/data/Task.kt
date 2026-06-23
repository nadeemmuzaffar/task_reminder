package com.buddy.srs.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val dueDateTime: Long,   // <-- Long instead of String
    val priority: String,
    val status: String,
    val createdAt: Long       // <-- Long instead of String
)
