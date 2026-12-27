
package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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

    var showEditor by rememberSaveable {
        mutableStateOf(false)
    }

    var editingId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var titleInput by rememberSaveable {
        mutableStateOf("")
    }

    var detailsInput by rememberSaveable {
        mutableStateOf("")
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Text(
                text = "TaskCycle",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // Aktuelle Aufgabe
        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    if (tasks.isNotEmpty()) {

                        val currentTask = tasks[currentIndex]

                        Text(
                            "Aufgabe ${currentIndex + 1} von ${tasks.size}"
                        )

                        Text(
                            text = currentTask.title,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        TaskDetails(currentTask.details)

                        Button(
                            onClick = {
                                viewModel.nextTask()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Erledigt & weiter")
                        }

                    } else {
                        Text("Keine Aufgaben vorhanden")
                    }
                }
            }
        }

        item {
            HorizontalDivider()
        }

        item {

            Text(
                text = "Meine Aufgaben",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    editingId = null
                    titleInput = ""
                    detailsInput = ""
                    showEditor = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Neue Aufgabe")
            }
        }

        // Aufgabenliste
        itemsIndexed(
            items = tasks,
            key = { _, task -> task.id }
        ) { index, task ->

            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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

                    TaskDetails(task.details)

                    Row {

                        TextButton(
                            onClick = {

                                editingId = task.id
                                titleInput = task.title
                                detailsInput = task.details

                                showEditor = true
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

    // Dialog zum Erstellen und Bearbeiten
    if (showEditor) {

        AlertDialog(

            onDismissRequest = {
                showEditor = false
            },

            title = {
                Text(
                    if (editingId == null)
                        "Neue Aufgabe"
                    else
                        "Aufgabe bearbeiten"
                )
            },

            text = {

                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Überschrift") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = detailsInput,
                        onValueChange = { detailsInput = it },
                        label = { Text("Unterpunkte") },
                        supportingText = {
                            Text("Ein Unterpunkt pro Zeile")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8
                    )
                }
            },

            confirmButton = {

                TextButton(
                    enabled = titleInput.isNotBlank(),
                    onClick = {

                        val id = editingId

                        if (id == null) {
                            viewModel.addTask(
                                titleInput,
                                detailsInput
                            )
                        } else {
                            viewModel.editTask(
                                id,
                                titleInput,
                                detailsInput
                            )
                        }

                        showEditor = false
                    }
                ) {
                    Text("Speichern")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showEditor = false
                    }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

// Darstellung der Unterpunkte
@Composable
fun TaskDetails(details: String) {

    val points = details.lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }

    if (points.isNotEmpty()) {

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            points.forEach { point ->

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text("•")

                    Text(
                        text = point,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
