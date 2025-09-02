package com.example.taskmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime
import java.util.UUID

@Entity(tableName = "tasks")
data class TodoTask(
    @PrimaryKey
    val id: UUID = UUID.randomUUID(),
    val title: String,
    val isCompleted: Boolean = false,
    val reminderTime: LocalDateTime? = null,
    val createdAt: LocalDateTime = LocalDateTime.now() // <-- ADD THIS NEW FIELD

)