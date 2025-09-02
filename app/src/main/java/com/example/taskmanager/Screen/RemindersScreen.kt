package com.example.taskmanager.Screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.taskmanager.data.TaskViewModel
import com.example.taskmanager.data.TodoTask
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RemindersScreen(navController: NavController, viewModel: TaskViewModel) {
    val tasksWithReminders by viewModel.tasksWithReminders.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .padding(24.dp)
    ) {
        PlannerHeader(dateTime = LocalDateTime.now())
        Spacer(Modifier.height(24.dp))
        ReminderListSection(
            tasks = tasksWithReminders,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.height(16.dp))
        PlannerBottomNav(navController = navController)
    }
}

@Composable
fun ReminderListSection(
    tasks: List<TodoTask>,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AppColors.cardHeader,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                    .padding(vertical = 12.dp, horizontal = 20.dp)
            ) {
                Text(
                    text = "Upcoming Reminders",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No reminders set yet.", color = AppColors.textGray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        ReminderItem(task = task)
                    }
                }
            }
        }
    }
}

@Composable
fun ReminderItem(task: TodoTask) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontWeight = FontWeight.Bold,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                color = if (task.isCompleted) AppColors.textGray else AppColors.textBlack
            )
            task.reminderTime?.let {
                Text(
                    text = "Due: ${it.format(DateTimeFormatter.ofPattern("MMM d, h:mm a"))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.textGray
                )
            }
        }
    }
}