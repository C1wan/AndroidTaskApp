
package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun TaskScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {

    val tasks by viewModel.tasks.collectAsState(
        initial = emptyList()
    )

    val currentIndex = tasks.indexOfFirst {
        it.isCurrent
    }.coerceAtLeast(0)

    var newTask by rememberSaveable {
        mutableStateOf("")
    }

    var editingId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var editedTask by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "TaskCycle",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                if (tasks.isNotEmpty()) {

                    Text(
                        "Aufgabe ${currentIndex + 1} von ${tasks.size}"
                    )

                    Text(
                        text = tasks[currentIndex].title,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Button(
                        onClick = { viewModel.nextTask() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Erledigt & weiter")
                    }

                } else {
                    Text("Keine Aufgaben vorhanden")
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Meine Aufgaben",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = newTask,
            onValueChange = { newTask = it },
            label = { Text("Neue Aufgabe") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                viewModel.addTask(newTask)
                newTask = ""
            },
            enabled = newTask.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Aufgabe hinzufügen")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            itemsIndexed(
                items = tasks,
                key = { _, task -> task.id }
            ) { index, task ->

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "${index + 1}. ${task.title}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (task.isCurrent) {
                            Text(
                                text = "Aktuelle Aufgabe",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row {
                            TextButton(
                                onClick = {
                                    editingId = task.id
                                    editedTask = task.title
                                }
                            ) {
                                Text("Bearbeiten")
                            }

                            TextButton(
                                onClick = {
                                    viewModel.deleteTask(task.id)
                                }
                            ) {
                                Text("Löschen")
                            }
                        }

                        Row {
                            TextButton(
                                onClick = {
                                    viewModel.moveTask(task.id, -1)
                                },
                                enabled = index > 0
                            ) {
                                Text("↑ Nach oben")
                            }

                            TextButton(
                                onClick = {
                                    viewModel.moveTask(task.id, 1)
                                },
                                enabled = index < tasks.lastIndex
                            ) {
                                Text("↓ Nach unten")
                            }
                        }
                    }
                }
            }
        }
    }

    editingId?.let { id ->

        AlertDialog(
            onDismissRequest = {
                editingId = null
            },
            title = {
                Text("Aufgabe bearbeiten")
            },
            text = {
                OutlinedTextField(
                    value = editedTask,
                    onValueChange = { editedTask = it },
                    label = { Text("Aufgabe") }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editedTask.isNotBlank(),
                    onClick = {
                        viewModel.editTask(id, editedTask)
                        editingId = null
                    }
                ) {
                    Text("Speichern")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingId = null }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
