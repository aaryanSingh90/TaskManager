package com.example.taskmanager.Screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.taskmanager.data.TaskViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditReminderScreen(
    navController: NavController,
    taskViewModel: TaskViewModel,
    taskId: UUID
) {
    val task by taskViewModel.getTaskById(taskId).collectAsState(initial = null)
    var selectedDateTime by remember { mutableStateOf<LocalDateTime?>(null) }

    LaunchedEffect(task) {
        if (task != null) {
            selectedDateTime = task?.reminderTime
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDateTime?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
            ?: System.currentTimeMillis()
    )

    var showTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(
        initialHour = selectedDateTime?.hour ?: LocalTime.now().hour,
        initialMinute = selectedDateTime?.minute ?: LocalTime.now().minute
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Edit Reminder", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(task?.title ?: "Loading task...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))

        Button(onClick = { showDatePicker = true }) {
            val buttonText = selectedDateTime?.format(DateTimeFormatter.ofPattern("MMM d, yyyy")) ?: "Select Date"
            Text(buttonText)
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { showTimePicker = true }) {
            val buttonText = selectedDateTime?.format(DateTimeFormatter.ofPattern("h:mm a")) ?: "Select Time"
            Text(buttonText)
        }
        Spacer(Modifier.height(32.dp))

        Row {
            Button(
                enabled = task != null,
                onClick = {
                    task?.let {
                        val updatedTask = it.copy(reminderTime = selectedDateTime)
                        taskViewModel.updateTask(updatedTask)
                        navController.popBackStack()
                    }
                }) {
                Text("Save")
            }
            Spacer(Modifier.width(16.dp))
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Cancel")
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        selectedDateTime = selectedDateTime?.with(selectedDate) ?: selectedDate.atStartOfDay()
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
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TimePicker(state = timePickerState)
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    selectedDateTime = selectedDateTime?.withHour(timePickerState.hour)?.withMinute(timePickerState.minute)
                        ?: LocalDate.now().atTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Confirm Time")
                }
            }
        }
    }
}