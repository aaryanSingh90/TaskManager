package com.example.taskmanager.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<TodoTask>>

    @Query("SELECT * FROM tasks WHERE reminderTime IS NOT NULL ORDER BY reminderTime ASC")
    fun getTasksWithReminders(): Flow<List<TodoTask>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTaskById(id: UUID): Flow<TodoTask?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TodoTask)

    @Update
    suspend fun updateTask(task: TodoTask)

    @Delete
    suspend fun deleteTask(task: TodoTask)
}