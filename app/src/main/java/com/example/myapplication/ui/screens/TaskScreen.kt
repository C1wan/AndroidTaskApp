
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
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun TaskScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {

    val cycles by viewModel.cycles.collectAsState(
        initial = emptyList()
    )

    val selectedId by viewModel.selectedCycleId.collectAsState()

    val selected = cycles.firstOrNull {
        it.cycle.id == selectedId
    } ?: cycles.firstOrNull()

    val tasks = selected?.tasks?.sortedWith(
        compareBy<TaskEntity> { it.position }
            .thenBy { it.id }
    ) ?: emptyList()

    val currentTask = tasks.firstOrNull {
        it.isCurrent
    } ?: tasks.firstOrNull()

    val currentIndex = tasks.indexOfFirst {
        it.id == currentTask?.id
    }

    var editingCycleId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var editingTaskId by rememberSaveable {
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

        item {

            CycleSelector(
                cycles = cycles,
                selectedId = selected?.cycle?.id,
                viewModel = viewModel
            )
        }

        if (selected == null) {

            item {
                Text("Erstelle deinen ersten Aufgabenzyklus.")
            }

        } else {

            val cycleId = selected.cycle.id

            item {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Text(
                            text = selected.cycle.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (currentTask != null) {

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
                                    viewModel.nextTask(cycleId)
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

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Aufgaben",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        editingTaskId = null
                        titleInput = ""
                        detailsInput = ""
                        editingCycleId = cycleId
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Neue Aufgabe")
                }
            }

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
                                    editingTaskId = task.id
                                    titleInput = task.title
                                    detailsInput = task.details
                                    editingCycleId = cycleId
                                }
                            ) {
                                Text("Bearbeiten")
                            }

                            TextButton(
                                onClick = {
                                    viewModel.deleteTask(
                                        cycleId,
                                        task.id
                                    )
                                }
                            ) {
                                Text("Löschen")
                            }
                        }

                        Row {

                            TextButton(
                                enabled = index > 0,
                                onClick = {
                                    viewModel.moveTask(
                                        cycleId,
                                        task.id,
                                        -1
                                    )
                                }
                            ) {
                                Text("↑ Nach oben")
                            }

                            TextButton(
                                enabled = index < tasks.lastIndex,
                                onClick = {
                                    viewModel.moveTask(
                                        cycleId,
                                        task.id,
                                        1
                                    )
                                }
                            ) {
                                Text("↓ Nach unten")
                            }
                        }
                    }
                }
            }
        }
    }

    // Aufgabe erstellen oder bearbeiten
    editingCycleId?.let { cycleId ->

        AlertDialog(

            onDismissRequest = {
                editingCycleId = null
            },

            title = {
                Text(
                    if (editingTaskId == null)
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
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Unterpunkte") },
                        supportingText = {
                            Text("Ein Unterpunkt pro Zeile")
                        },
                        minLines = 4,
                        maxLines = 8
                    )
                }
            },

            confirmButton = {

                TextButton(
                    enabled = titleInput.isNotBlank(),
                    onClick = {

                        val taskId = editingTaskId

                        if (taskId == null) {

                            viewModel.addTask(
                                cycleId,
                                titleInput,
                                detailsInput
                            )

                        } else {

                            viewModel.editTask(
                                cycleId,
                                taskId,
                                titleInput,
                                detailsInput
                            )
                        }

                        editingCycleId = null
                    }
                ) {
                    Text("Speichern")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        editingCycleId = null
                    }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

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
