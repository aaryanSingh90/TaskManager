package com.example.taskmanager.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.storage.TaskDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val taskDao = TaskDatabase.getDatabase(application).taskDao()
    private val alarmScheduler: AlarmScheduler = AlarmSchedulerImpl(application)

    val allTasks: Flow<List<TodoTask>> = taskDao.getAllTasks()
    val tasksWithReminders: Flow<List<TodoTask>> = taskDao.getTasksWithReminders()

    fun getTaskById(id: UUID): Flow<TodoTask?> {
        return taskDao.getTaskById(id)
    }

    fun addTask(title: String, reminderTime: LocalDateTime?) {
        viewModelScope.launch(Dispatchers.IO) {
            val newTask = TodoTask(title = title, reminderTime = reminderTime)
            taskDao.insertTask(newTask)
            if (newTask.reminderTime != null) {
                alarmScheduler.schedule(newTask)
            }
        }
    }

    fun updateTask(task: TodoTask) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(task)
            if (task.reminderTime != null) {
                alarmScheduler.schedule(task)
            } else {
                alarmScheduler.cancel(task)
            }
        }
    }

    fun deleteTask(task: TodoTask) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.deleteTask(task)
            alarmScheduler.cancel(task)
        }
    }
}