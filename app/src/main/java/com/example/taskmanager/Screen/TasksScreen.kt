package com.example.taskmanager.Screen

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.taskmanager.data.TodoTask
import com.example.taskmanager.ui.theme.TaskManagerTheme
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object AppColors {
    val background = Color(0xFFF8F9FA)
    val cardHeader = Color(0xFFFFF3C2)
    val textGray = Color.Gray
    val textBlack = Color.Black
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TasksScreen(
    navController: NavController,
    tasks: List<TodoTask>,
    onAddTask: (String, LocalDateTime?) -> Unit,
    onUpdateTask: (TodoTask) -> Unit,
    onDeleteTask: (TodoTask) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var currentDateTime by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentDateTime = LocalDateTime.now()
        }
    }

    if (showDialog) {
        AddTaskDialog(
            onDismissRequest = { showDialog = false },
            onTaskAdd = { taskTitle, reminderTime ->
                onAddTask(taskTitle, reminderTime)
                showDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .padding(24.dp)
    ) {
        PlannerHeader(dateTime = currentDateTime)
        Spacer(Modifier.height(24.dp))
        TodoListSection(
            navController = navController,
            tasks = tasks,
            onTaskCheckedChange = { task, isChecked ->
                onUpdateTask(task.copy(isCompleted = isChecked))
            },
            onTaskDelete = { task ->
                onDeleteTask(task)
            },
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.height(24.dp))
        QuickAddTask(onClick = { showDialog = true })
        Spacer(Modifier.height(16.dp))
        PlannerBottomNav(navController = navController)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(onDismissRequest: () -> Unit, onTaskAdd: (String, LocalDateTime?) -> Unit) {
    var text by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf<LocalDateTime?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    var showTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(
        initialHour = LocalTime.now().hour,
        initialMinute = LocalTime.now().minute
    )
    val context = LocalContext.current
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val selectedDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                        reminderTime = selectedDate.atStartOfDay()
                    }
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        TimePickerDialog(onDismissRequest = { showTimePicker = false }) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TimePicker(state = timePickerState)
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    reminderTime = reminderTime?.withHour(timePickerState.hour)?.withMinute(timePickerState.minute)
                    showTimePicker = false
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Confirm Time")
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Add a New Task") },
        text = {
            Column {
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Enter task description...") }
                )
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (alarmManager.canScheduleExactAlarms()) {
                            showDatePicker = true
                        } else {
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).also {
                                context.startActivity(it)
                            }
                        }
                    } else {
                        showDatePicker = true
                    }
                }) {
                    Text(
                        if (reminderTime == null) "Set Reminder"
                        else reminderTime!!.format(DateTimeFormatter.ofPattern("MMM d, h:mm a"))
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onTaskAdd(text, reminderTime) }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text("Cancel") }
        }
    )
}

@Composable
fun TimePickerDialog(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.widthIn(max = 320.dp),
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                content()
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}

@Composable
fun QuickAddTask(onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(AppColors.cardHeader, CircleShape)
                    .size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task Icon", tint = AppColors.textBlack)
            }
            Spacer(Modifier.width(12.dp))
            Text("Quick Add Task", fontSize = 18.sp)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PlannerHeader(dateTime: LocalDateTime) {
    val formatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d, h:mm a") }
    Text(
        text = "Personalized\nDaily Planner",
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 36.sp
    )
    Spacer(Modifier.height(16.dp))
    Text(
        text = dateTime.format(formatter),
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp
    )
}

@Composable
fun TodoListSection(
    navController: NavController,
    tasks: List<TodoTask>,
    onTaskCheckedChange: (TodoTask, Boolean) -> Unit,
    onTaskDelete: (TodoTask) -> Unit,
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
                    text = "Daily Agenda",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TodoTaskItem(
                        navController = navController,
                        task = task,
                        onCheckedChange = { isChecked -> onTaskCheckedChange(task, isChecked) },
                        onDelete = { onTaskDelete(task) }
                    )
                }
            }
        }
    }
}

@Composable
fun TodoTaskItem(
    navController: NavController,
    task: TodoTask,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = task.title,
            fontSize = 16.sp,
            color = if (task.isCompleted) AppColors.textGray else AppColors.textBlack,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { navController.navigate("edit_reminder/${task.id}") }) {
            Icon(Icons.Default.Notifications, contentDescription = "Set Reminder", tint = AppColors.textGray)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete Task", tint = AppColors.textGray)
        }
    }
}

@Composable
fun PlannerBottomNav(navController: NavController) {
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Tasks", "Reminders", "Settings")
    val icons = listOf(Icons.Default.CheckCircle, Icons.Default.Notifications, Icons.Rounded.Settings)
    val routes = listOf("tasks", "reminders", "settings")

    NavigationBar {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = { Icon(icons[index], contentDescription = item) },
                label = { Text(item) },
                selected = selectedItem == index,
                onClick = {
                    selectedItem = index
                    navController.navigate(routes[index]) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun TasksScreenPreview() {
    val navController = rememberNavController()
    val previewTasks = listOf(
        TodoTask(title = "Team Meeting"),
        TodoTask(title = "Design Review", isCompleted = true),
        TodoTask(title = "Read new book")
    )
    TaskManagerTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            TasksScreen(
                navController = navController,
                tasks = previewTasks,
                onAddTask = { _, _ -> },
                onUpdateTask = {},
                onDeleteTask = {}
            )
        }
    }
}