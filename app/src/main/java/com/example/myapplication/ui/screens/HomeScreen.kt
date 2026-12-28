
package com.example.myapplication.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.components.TaskPointList
import com.example.myapplication.ui.viewmodel.TaskViewModel
import com.example.myapplication.ui.components.TaskMediaContent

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

    val themeMode by viewModel.themeMode.collectAsState()

    val darkMode = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // App-Überschrift und Designwechsel
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "TaskCycle",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = {
                        viewModel.setThemeMode(
                            if (darkMode) "light" else "dark"
                        )
                    }
                ) {
                    Text(if (darkMode) "Hell" else "Dunkel")
                }
            }
        }

        // Zyklusauswahl
        if (cycles.isNotEmpty()) {

            item {

                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(
                        items = cycles,
                        key = { it.cycle.id }
                    ) { item ->

                        FilterChip(

                            selected =
                                item.cycle.id == selected?.cycle?.id,

                            onClick = {
                                viewModel.selectCycle(item.cycle.id)
                            },

                            label = {
                                Text(item.cycle.title)
                            },

                            shape = RoundedCornerShape(24.dp),

                            colors = FilterChipDefaults.filterChipColors(

                                selectedContainerColor =
                                    MaterialTheme.colorScheme.primaryContainer,

                                selectedLabelColor =
                                    MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // Aktuelle Aufgabe
        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = MaterialTheme.shapes.extraLarge,

                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )

            ) {

                Column(

                    modifier = Modifier.padding(24.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(24.dp)

                ) {

                    if (currentTask != null && selected != null) {

                        // Aufgabennummer
                        Text(
                            text = "Aufgabe ${currentIndex + 1} von ${tasks.size}",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )

                        // Überschrift
                        Text(
                            text = currentTask.title,
                            style = MaterialTheme.typography.headlineMedium
                        )

                        // Unterpunkte
                        TaskPointList(
                            details = currentTask.details
                        )
                        TaskMediaContent(
                            viewModel = viewModel,
                            taskId = currentTask.id
                        )

                        // Fortschrittsanzeige
                        LinearProgressIndicator(

                            progress = {
                                currentIndex.toFloat() / tasks.size
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),

                            color =
                                MaterialTheme.colorScheme.primary,

                            trackColor =
                                MaterialTheme.colorScheme.surfaceVariant
                        )

                        // Aktionsbuttons
                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            // Fokusmodus als Hauptaktion
                            Button(

                                onClick = {
                                    onEnterFocus(selected.cycle.id)
                                },

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp),

                                shape = MaterialTheme.shapes.large

                            ) {

                                Text(
                                    text = "Fokusmodus starten",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            // Nächste Aufgabe ohne Fokusmodus
                            OutlinedButton(

                                onClick = {
                                    viewModel.nextTask(selected.cycle.id)
                                },

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp),

                                shape = MaterialTheme.shapes.large

                            ) {

                                Text(
                                    text = "Erledigt & weiter →",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                    } else {

                        // Leerer Zyklus
                        Text(

                            text = if (cycles.isEmpty())
                                "Noch keine Zyklen vorhanden"
                            else
                                "Keine Aufgaben vorhanden",

                            style = MaterialTheme.typography.titleLarge
                        )

                        Button(
                            onClick = onManageCycles,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp),
                            shape = MaterialTheme.shapes.large
                        ) {

                            Text(
                                if (cycles.isEmpty())
                                    "Zyklus erstellen"
                                else
                                    "Aufgaben hinzufügen"
                            )
                        }
                    }
                }
            }
        }
    }
}
