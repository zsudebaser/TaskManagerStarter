package edu.yeditepe.acm431.taskmanager.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.yeditepe.acm431.taskmanager.data.Task
import edu.yeditepe.acm431.taskmanager.ui.theme.TaskManagerTheme
import edu.yeditepe.acm431.taskmanager.viewmodel.TaskUiState
import edu.yeditepe.acm431.taskmanager.viewmodel.TaskViewModel

@Composable
fun TaskScreen(viewModel: TaskViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TaskScreenContent(
        uiState = uiState,
        onAddTask = { title -> viewModel.addTask(title) },
        onTaskCompletionChange = { taskId, isCompleted ->
            viewModel.updateTaskCompletion(taskId, isCompleted)
        }
    )
}

/**
 * UI-only screen. Keeping the UI separate from the ViewModel makes it possible
 * to preview the screen in Android Studio with sample data.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreenContent(
    uiState: TaskUiState,
    onAddTask: (String) -> Unit,
    onTaskCompletionChange: (Int, Boolean) -> Unit
) {
    var taskTitle by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Task Manager") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("New task title") },
                    singleLine = true
                )

                Button(
                    onClick = {
                        // TODO Q2-1: Trim and validate taskTitle.
                        // If it is not blank, call onAddTask(...) and clear the field.
                        val trimmedTitle = taskTitle.trim()
                        if (trimmedTitle.isNotBlank()) {
                            onAddTask(trimmedTitle)
                            taskTitle = ""
                        }

                    }
                ) {
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    // TODO Q5-1: Display a CircularProgressIndicator.
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }


                uiState.tasks.isEmpty() -> {
                    // TODO Q5-2: Display a helpful message that there are no tasks.
                    Text(
                        text = "No tasks yet. " ,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                }

                else -> {
                    // TODO Q1-1: Display uiState.tasks in a LazyColumn.
                    // Reuse TaskItem for every row.
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.tasks,
                            key = { task -> task.id }
                        ) { task ->
                            TaskItem(
                                task = task,
                                onCompletionChanged = { isCompleted ->
                                    onTaskCompletionChange(task.id, isCompleted)
                                }
                            )
                        }
                    }

                    // TODO Q2-2: Pass a callback that calls
                    // onTaskCompletionChange(task.id, newCompletionValue).
                    //onCompletionChanged = { isCompleted ->
                        //onTaskCompletionChange(task.id, isCompleted)
                   // }


                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Task Manager - Sample Tasks")
@Composable
fun TaskScreenPreview() {
    val previewTasks = listOf(
        Task(
            id = 1,
            title = "Prepare lecture slides",
            description = "Review the Compose material for next week",
            isCompleted = false
        ),
        Task(
            id = 2,
            title = "Complete programming assignment",
            description = "Implement the repository and ViewModel methods",
            isCompleted = true
        ),
        Task(
            id = 3,
            title = "Submit project",
            description = "Push the final version to GitHub",
            isCompleted = false
        )
    )

    TaskManagerTheme {
        TaskScreenContent(
            uiState = TaskUiState(tasks = previewTasks, isLoading = false),
            onAddTask = {},
            onTaskCompletionChange = { _, _ -> }
        )
    }
}
