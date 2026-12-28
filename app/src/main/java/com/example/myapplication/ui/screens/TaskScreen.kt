package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.myapplication.ui.components.TaskMediaDialog
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.delay
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun TaskScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier

) {

    val cycles by viewModel.cycles.collectAsState(
        initial = emptyList()
    )

    var mediaTaskId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }
    val selectedId by viewModel.selectedCycleId.collectAsState()

    val selected = cycles.firstOrNull {
        it.cycle.id == selectedId
    } ?: cycles.firstOrNull()

    val tasks = selected?.tasks?.sortedWith(
        compareBy<TaskEntity> { it.position }
            .thenBy { it.id }
    ) ?: emptyList()

    val databaseOrder = tasks.map { it.id }

    val haptic = LocalHapticFeedback.current

    // Temporäre Reihenfolge während des Ziehens
    var dragOrder by remember(selected?.cycle?.id) {
        mutableStateOf<List<Long>?>(null)
    }

    // Reihenfolge, die gerade gespeichert wird
    var pendingOrder by remember(selected?.cycle?.id) {
        mutableStateOf<List<Long>?>(null)
    }

    val displayedOrder =
        dragOrder ?: pendingOrder ?: databaseOrder

    val tasksById = tasks.associateBy { it.id }

    val displayedTasks =
        if (displayedOrder.toSet() == databaseOrder.toSet()) {
            displayedOrder.mapNotNull { tasksById[it] }
        } else {
            tasks
        }

    // Auf Aktualisierung durch Room warten
    LaunchedEffect(databaseOrder, pendingOrder) {

        val expected = pendingOrder
            ?: return@LaunchedEffect

        if (
            databaseOrder == expected ||
            databaseOrder.toSet() != expected.toSet()
        ) {
            pendingOrder = null
        } else {

            // Verhindert eine dauerhaft blockierte Oberfläche
            delay(2500)
            pendingOrder = null
        }
    }

    // Reihenfolge dauerhaft speichern
    fun saveOrder(
        cycleId: Long,
        taskId: Long,
        newOrder: List<Long>
    ) {

        if (pendingOrder != null) return

        if (newOrder.toSet() != databaseOrder.toSet()) {
            return
        }

        val from = databaseOrder.indexOf(taskId)
        val to = newOrder.indexOf(taskId)

        if (from < 0 || to < 0 || from == to) return

        pendingOrder = newOrder

        viewModel.moveTask(
            cycleId,
            taskId,
            to - from
        )
    }

    val lazyListState = rememberLazyListState()

    // Drag-and-drop-Logik
    val reorderableState = rememberReorderableLazyListState(
        lazyListState
    ) { from, to ->

        val currentOrder = dragOrder

        if (currentOrder != null) {

            val fromIndex = currentOrder.indexOf(from.key)
            val toIndex = currentOrder.indexOf(to.key)

            if (
                fromIndex >= 0 &&
                toIndex >= 0 &&
                fromIndex != toIndex
            ) {

                dragOrder = currentOrder.toMutableList().apply {
                    add(toIndex, removeAt(fromIndex))
                }
            }
        }
    }

    // Dialog-Zustände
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

    var deletingCycleId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var deletingTaskId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    LazyColumn(

        state = lazyListState,

        modifier = modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement = Arrangement.spacedBy(14.dp)

    ) {

        item(key = "header") {

            Text(
                text = "Zyklen",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        item(key = "cycle_selector") {

            CycleSelector(
                cycles = cycles,
                selectedId = selected?.cycle?.id,
                viewModel = viewModel
            )
        }

        if (selected == null) {

            item(key = "empty_cycles") {

                Text(
                    text = "Erstelle deinen ersten Aufgabenzyklus."
                )
            }

        } else {

            val cycleId = selected.cycle.id

            item(key = "task_header") {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment = Alignment.CenterVertically

                ) {

                    Text(

                        text = "Aufgaben",

                        style = MaterialTheme.typography.titleLarge,

                        modifier = Modifier.weight(1f)
                    )

                    Text(

                        text = "${tasks.size} Aufgaben",

                        style = MaterialTheme.typography.bodyMedium,

                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Aufgabenliste
            itemsIndexed(

                items = displayedTasks,

                key = { _, task -> task.id }

            ) { index, task ->

                ReorderableItem(

                    state = reorderableState,

                    key = task.id

                ) { isDragging ->

                    var menuExpanded by remember {
                        mutableStateOf(false)
                    }

                    OutlinedCard(

                        modifier = Modifier.fillMaxWidth(),

                        shape = MaterialTheme.shapes.large,

                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isDragging || task.isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),

                        colors = CardDefaults.outlinedCardColors(

                            containerColor = if (isDragging || task.isCurrent) {

                                MaterialTheme.colorScheme.primaryContainer
                                    .copy(alpha = 0.35f)

                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),

                        elevation = CardDefaults.outlinedCardElevation(
                            defaultElevation = if (isDragging) 8.dp else 0.dp
                        )

                    ) {

                        Row(

                            modifier = Modifier.padding(12.dp),

                            verticalAlignment = Alignment.Top

                        ) {

                            // Ziehgriff
                            Box(

                                modifier = Modifier

                                    .size(44.dp)

                                    .longPressDraggableHandle(

                                        enabled = pendingOrder == null,

                                        onDragStarted = {

                                            dragOrder = databaseOrder

                                            haptic.performHapticFeedback(
                                                HapticFeedbackType.LongPress
                                            )
                                        },

                                        onDragStopped = {

                                            val newOrder = dragOrder

                                            dragOrder = null

                                            if (newOrder != null) {

                                                saveOrder(
                                                    cycleId = cycleId,
                                                    taskId = task.id,
                                                    newOrder = newOrder
                                                )
                                            }
                                        }
                                    )

                                    .semantics {
                                        contentDescription =
                                            "Aufgabe verschieben"
                                    },

                                contentAlignment = Alignment.Center

                            ) {
                                TaskDotsIcon(grip = true)
                            }

                            // Aufgabeninhalt
                            Column(

                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp),

                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)

                            ) {

                                Text(

                                    text = task.title,

                                    style =
                                        MaterialTheme.typography.titleMedium
                                )

                                if (task.isCurrent) {

                                    Text(

                                        text = "Aktuelle Aufgabe",

                                        style =
                                            MaterialTheme.typography.labelMedium,

                                        color =
                                            MaterialTheme.colorScheme.primary
                                    )
                                }

                                TaskDetails(task.details)
                            }

                            // Drei-Punkte-Menü
                            Box {

                                IconButton(

                                    enabled =
                                        dragOrder == null &&
                                                pendingOrder == null,

                                    modifier = Modifier.semantics {
                                        contentDescription = "Aufgabenoptionen"
                                    },

                                    onClick = {
                                        menuExpanded = true
                                    }

                                ) {
                                    TaskDotsIcon(grip = false)
                                }

                                DropdownMenu(

                                    expanded = menuExpanded,

                                    onDismissRequest = {
                                        menuExpanded = false
                                    }

                                ) {

                                    DropdownMenuItem(

                                        text = {
                                            Text("Bearbeiten")
                                        },

                                        onClick = {

                                            menuExpanded = false

                                            editingTaskId = task.id
                                            titleInput = task.title
                                            detailsInput = task.details
                                            editingCycleId = cycleId
                                        }
                                    )
                                    DropdownMenuItem(

                                        text = {
                                            Text("Bilder und Videos")
                                        },

                                        onClick = {

                                            menuExpanded = false

                                            mediaTaskId = task.id
                                        }
                                    )

                                    DropdownMenuItem(

                                        enabled = index > 0,

                                        text = {
                                            Text("Nach oben verschieben")
                                        },

                                        onClick = {

                                            menuExpanded = false

                                            val newOrder =
                                                databaseOrder.toMutableList()
                                                    .apply {
                                                        add(
                                                            index - 1,
                                                            removeAt(index)
                                                        )
                                                    }

                                            saveOrder(
                                                cycleId,
                                                task.id,
                                                newOrder
                                            )
                                        }
                                    )

                                    DropdownMenuItem(

                                        enabled = index < displayedTasks.lastIndex,

                                        text = {
                                            Text("Nach unten verschieben")
                                        },

                                        onClick = {

                                            menuExpanded = false

                                            val newOrder =
                                                databaseOrder.toMutableList()
                                                    .apply {
                                                        add(
                                                            index + 1,
                                                            removeAt(index)
                                                        )
                                                    }

                                            saveOrder(
                                                cycleId,
                                                task.id,
                                                newOrder
                                            )
                                        }
                                    )

                                    HorizontalDivider()

                                    DropdownMenuItem(

                                        text = {

                                            Text(
                                                text = "Löschen",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        },

                                        onClick = {

                                            menuExpanded = false

                                            deletingCycleId = cycleId
                                            deletingTaskId = task.id
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "add_task") {

                Button(

                    onClick = {

                        editingTaskId = null
                        titleInput = ""
                        detailsInput = ""
                        editingCycleId = cycleId
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),

                    shape = MaterialTheme.shapes.large

                ) {
                    Text("+ Neue Aufgabe")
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
                    if (editingTaskId == null) {
                        "Neue Aufgabe"
                    } else {
                        "Aufgabe bearbeiten"
                    }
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

                        onValueChange = {
                            titleInput = it
                        },

                        label = {
                            Text("Überschrift")
                        },

                        modifier = Modifier.fillMaxWidth(),

                        singleLine = true
                    )

                    OutlinedTextField(

                        value = detailsInput,

                        onValueChange = {
                            detailsInput = it
                        },

                        modifier = Modifier.fillMaxWidth(),

                        label = {
                            Text("Unterpunkte")
                        },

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

    // Sicherheitsabfrage beim Löschen
    val deleteCycleId = deletingCycleId
    val deleteTaskId = deletingTaskId

    if (deleteCycleId != null && deleteTaskId != null) {

        AlertDialog(

            onDismissRequest = {
                deletingCycleId = null
                deletingTaskId = null
            },

            title = {
                Text("Aufgabe löschen?")
            },

            text = {
                Text("Diese Aufgabe wird dauerhaft gelöscht.")
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        viewModel.deleteTask(
                            deleteCycleId,
                            deleteTaskId
                        )

                        deletingCycleId = null
                        deletingTaskId = null
                    }

                ) {

                    Text(
                        text = "Löschen",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        deletingCycleId = null
                        deletingTaskId = null
                    }

                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
    mediaTaskId?.let { taskId ->

        TaskMediaDialog(

            viewModel = viewModel,

            taskId = taskId,

            onDismiss = {
                mediaTaskId = null
            }
        )
    }

}

// Icons direkt mit Compose zeichnen
@Composable
private fun TaskDotsIcon(grip: Boolean) {

    val color = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {

        val columns = if (grip) {
            listOf(0.375f, 0.625f)
        } else {
            listOf(0.5f)
        }

        val rows = listOf(0.25f, 0.5f, 0.75f)

        columns.forEach { x ->

            rows.forEach { y ->

                drawCircle(

                    color = color,

                    radius = 1.8.dp.toPx(),

                    center = Offset(
                        size.width * x,
                        size.height * y
                    )
                )
            }
        }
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

                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(

                        text = point,

                        style = MaterialTheme.typography.bodyMedium,

                        color = MaterialTheme.colorScheme.onSurfaceVariant,

                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}