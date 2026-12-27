
package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun HomeScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier,
    onManageCycles: () -> Unit,
    onEnterFocus: (Long) -> Unit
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

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        item {

            Text(
                text = "TaskCycle",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        if (cycles.isEmpty()) {

            item {

                Text("Du hast noch keine Aufgabenzyklen.")

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = onManageCycles) {
                    Text("Zyklus erstellen")
                }
            }

        } else {

            item {

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(
                        items = cycles,
                        key = { it.cycle.id }
                    ) { cycle ->

                        FilterChip(
                            selected =
                                cycle.cycle.id == selected?.cycle?.id,

                            onClick = {
                                viewModel.selectCycle(cycle.cycle.id)
                            },

                            label = {
                                Text(cycle.cycle.title)
                            }
                        )
                    }
                }
            }

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(20.dp)
                    ) {

                        if (currentTask != null && selected != null) {

                            Text(
                                text = "Aufgabe ${currentIndex + 1} von ${tasks.size}",
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text(
                                text = currentTask.title,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            TaskDetails(currentTask.details)

                            LinearProgressIndicator(
                                progress = {
                                    currentIndex.toFloat() / tasks.size
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    viewModel.nextTask(selected.cycle.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                            ) {
                                Text("Erledigt & weiter")
                            }
                            OutlinedButton(
                                onClick = {
                                    onEnterFocus(selected.cycle.id)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Vollbildmodus")
                            }

                        } else {

                            Text("Dieser Zyklus enthält keine Aufgaben.")

                            Button(onClick = onManageCycles) {
                                Text("Aufgaben hinzufügen")
                            }
                        }
                    }
                }
            }
        }
    }
}
