package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.components.SortableCycleRow
import com.example.myapplication.ui.components.TaskMediaContent
import com.example.myapplication.ui.components.TaskPointList
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun HomeScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier,
    onManageCycles: () -> Unit,
    onEnterFocus: (Long) -> Unit
) {
    val cycles by viewModel.cycles.collectAsState(initial = emptyList())
    val selectedId by viewModel.selectedCycleId.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val darkMode = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val selected = cycles.firstOrNull { it.cycle.id == selectedId } ?: cycles.firstOrNull()
    val tasks = selected?.tasks?.sortedWith(compareBy<TaskEntity> { it.position }.thenBy { it.id })
        ?: emptyList()
    val current = tasks.firstOrNull { it.isCurrent } ?: tasks.firstOrNull()
    val index = tasks.indexOfFirst { it.id == current?.id }
    val listState = rememberLazyListState()

    LaunchedEffect(current?.id) { listState.scrollToItem(0) }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TaskCycle", style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.setThemeMode(if (darkMode) "light" else "dark") }) {
                        Text(if (darkMode) "Hell" else "Dunkel")
                    }
                }
            }
            if (cycles.isNotEmpty()) {
                item {
                    SortableCycleRow(
                        cycles = cycles,
                        selectedId = selected?.cycle?.id,
                        onSelect = viewModel::selectCycle,
                        onReorder = viewModel::reorderCycles
                    )
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        if (current != null && selected != null) {
                            val cycle = selected.cycle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Aufgabe ${index + 1} von ${tasks.size}",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.weight(1f))
                                TextButton(
                                    enabled = cycle.undoTaskId != null,
                                    onClick = { viewModel.undoLast(cycle.id, cycle.actionVersion) }
                                ) { Text("↶ Rückgängig") }
                            }
                            // Nur der Titel wechselt weiter – Checklisten und Medien nicht.
                            Text(
                                text = current.title,
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.fillMaxWidth().clickable(
                                    role = Role.Button, onClickLabel = "Nächste Aufgabe"
                                ) { viewModel.nextTask(cycle.id, current.id, cycle.actionVersion) }
                            )
                            TaskPointList(task = current) { point, checked ->
                                viewModel.setPointChecked(cycle.id, current.id, point, checked, cycle.actionVersion)
                            }
                            key(current.id) { TaskMediaContent(viewModel = viewModel, taskId = current.id) }
                            LinearProgressIndicator(
                                progress = { index.toFloat() / tasks.size },
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                        } else {
                            Text(if (cycles.isEmpty()) "Noch keine Zyklen vorhanden" else "Keine Aufgaben vorhanden",
                                style = MaterialTheme.typography.titleLarge)
                            Button(onClick = onManageCycles, modifier = Modifier.fillMaxWidth()) {
                                Text(if (cycles.isEmpty()) "Zyklus erstellen" else "Aufgaben hinzufügen")
                            }
                        }
                    }
                }
            }
        }
        // Feste Fußzeile; Änderungen an der Textlänge verschieben die Buttons nicht.
        if (selected != null && current != null) {
            val cycle = selected.cycle
            Surface(modifier = Modifier.fillMaxWidth(), tonalElevation = 2.dp) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onEnterFocus(cycle.id) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = MaterialTheme.shapes.large
                    ) { Text("Fokusmodus starten") }
                    Button(
                        onClick = { viewModel.nextTask(cycle.id, current.id, cycle.actionVersion) },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        shape = MaterialTheme.shapes.large
                    ) { Text("Erledigt & weiter →", style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
}
