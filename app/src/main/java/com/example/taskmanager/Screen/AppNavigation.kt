package com.example.taskmanager.Screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.taskmanager.data.TaskViewModel
import java.util.UUID

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val taskViewModel: TaskViewModel = viewModel()

    NavHost(navController = navController, startDestination = "tasks") {
        composable("tasks") {
            val tasks by taskViewModel.allTasks.collectAsState(initial = emptyList())
            TasksScreen(
                navController = navController,
                tasks = tasks,
                onAddTask = { title, time -> taskViewModel.addTask(title, time) },
                onUpdateTask = { task -> taskViewModel.updateTask(task) },
                onDeleteTask = { task -> taskViewModel.deleteTask(task) }
            )
        }
        composable("reminders") {
            RemindersScreen(navController = navController, viewModel = taskViewModel)
        }
        composable("edit_reminder/{taskId}") { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")?.let { UUID.fromString(it) }
            if (taskId != null) {
                EditReminderScreen(
                    navController = navController,
                    taskViewModel = taskViewModel,
                    taskId = taskId
                )
            }
        }
    }
}