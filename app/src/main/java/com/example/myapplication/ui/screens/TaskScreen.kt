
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

@Composable
fun TaskScreen(modifier: Modifier = Modifier) {

    var tasks by rememberSaveable {
        mutableStateOf(arrayListOf<String>())
    }

    var currentIndex by rememberSaveable {
        mutableStateOf(0)
    }

    var newTask by rememberSaveable {
        mutableStateOf("")
    }

    var editingIndex by remember {
        mutableStateOf<Int?>(null)
    }

    var editedTask by remember {
        mutableStateOf("")
    }

    fun moveTask(fromIndex: Int, toIndex: Int) {

        if (fromIndex !in tasks.indices ||
            toIndex !in tasks.indices
        ) return

        val updatedTasks = ArrayList(tasks)

        val movedTask = updatedTasks.removeAt(fromIndex)
        updatedTasks.add(toIndex, movedTask)

        currentIndex = when {
            currentIndex == fromIndex -> toIndex
            fromIndex < currentIndex &&
                    toIndex >= currentIndex -> currentIndex - 1
            fromIndex > currentIndex &&
                    toIndex <= currentIndex -> currentIndex + 1
            else -> currentIndex
        }

        tasks = updatedTasks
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

        // Aktuelle Aufgabe
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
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
                        text = tasks[currentIndex],
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Button(
                        onClick = {
                            currentIndex =
                                (currentIndex + 1) % tasks.size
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

        HorizontalDivider()

        Text(
            text = "Meine Aufgaben",
            style = MaterialTheme.typography.titleLarge
        )

        // Neue Aufgabe erstellen
        OutlinedTextField(
            value = newTask,
            onValueChange = { newTask = it },
            label = { Text("Neue Aufgabe") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                tasks = ArrayList(tasks).apply {
                    add(newTask.trim())
                }
                newTask = ""
            },
            enabled = newTask.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Aufgabe hinzufügen")
        }

        // Aufgabenliste
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(tasks) { index, task ->

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "${index + 1}. $task",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row {
                            TextButton(
                                onClick = {
                                    editingIndex = index
                                    editedTask = task
                                }
                            ) {
                                Text("Bearbeiten")
                            }

                            TextButton(
                                onClick = {

                                    tasks = ArrayList(tasks).apply {
                                        removeAt(index)
                                    }

                                    currentIndex = when {
                                        tasks.isEmpty() -> 0
                                        index < currentIndex ->
                                            currentIndex - 1

                                        currentIndex >= tasks.size -> 0
                                        else -> currentIndex
                                    }
                                }
                            ) {
                                Text("Löschen")
                            }
                        }
                    }
                }

                Row {
                    TextButton(
                        onClick = {
                            moveTask(index, index - 1)
                        },
                        enabled = index > 0
                    ) {
                        Text("↑ Nach oben")
                    }

                    TextButton(
                        onClick = {
                            moveTask(index, index + 1)
                        },
                        enabled = index < tasks.lastIndex
                    ) {
                        Text("↓ Nach unten")
                    }
                }
            }

        }
    }

    // Bearbeitungsdialog
    editingIndex?.let { index ->

        AlertDialog(
            onDismissRequest = {
                editingIndex = null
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
                        tasks = ArrayList(tasks).apply {
                            set(index, editedTask.trim())
                        }
                        editingIndex = null
                    }
                ) {
                    Text("Speichern")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingIndex = null }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
