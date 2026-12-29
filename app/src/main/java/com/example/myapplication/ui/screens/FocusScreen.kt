package com.example.myapplication.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.components.TaskPointList
import com.example.myapplication.ui.viewmodel.TaskViewModel
import com.example.myapplication.ui.components.TaskMediaContent

@Composable
fun FocusScreen(
    viewModel: TaskViewModel,
    cycleId: Long,
    onExit: () -> Unit
) {

    val activity = LocalContext.current.findFocusActivity()

    // Echter Vollbildmodus
    DisposableEffect(activity) {

        val controller = activity?.let {

            WindowCompat.getInsetsController(
                it.window,
                it.window.decorView
            )
        }

        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat
                .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        controller?.hide(
            WindowInsetsCompat.Type.systemBars()
        )

        onDispose {

            controller?.show(
                WindowInsetsCompat.Type.systemBars()
            )
        }
    }

    val cycles by viewModel.cycles.collectAsState(
        initial = null
    )

    val selected = cycles?.firstOrNull {
        it.cycle.id == cycleId
    }

    val tasks = selected?.tasks?.sortedWith(

        compareBy<TaskEntity> {
            it.position
        }.thenBy {
            it.id
        }

    ) ?: emptyList()

    val currentTask = tasks.firstOrNull {
        it.isCurrent
    } ?: tasks.firstOrNull()

    val currentIndex = tasks.indexOfFirst {
        it.id == currentTask?.id
    }

    val progress = if (tasks.isNotEmpty()) {

        currentIndex.coerceAtLeast(0).toFloat() / tasks.size

    } else {
        0f
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(10.dp)

    ) {

        // Kopfzeile
        Row(

            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically

        ) {

            Text(

                text = selected?.cycle?.title ?: "Fokusmodus",

                style = MaterialTheme.typography.titleLarge,

                color = MaterialTheme.colorScheme.primary,

                modifier = Modifier.weight(1f)
            )

            val undoCycle = selected?.cycle
            IconButton(
                enabled = undoCycle?.undoTaskId != null,
                modifier = Modifier.semantics { contentDescription = "Rückgängig" },
                onClick = {
                    undoCycle?.let { viewModel.undoLast(it.id, it.actionVersion) }
                }
            ) {
                Text("↶", style = MaterialTheme.typography.headlineSmall)
            }
            FilledTonalButton(
                onClick = onExit
            ) {
                Text("Beenden")
            }
        }

        if (cycles == null) {

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        } else if (currentTask != null && selected != null) {
            val cycle = selected.cycle

            // Fortschritt
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "Aufgabe ${currentIndex + 1} von ${tasks.size}",

                        style = MaterialTheme.typography.labelLarge,

                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${(progress * 100).toInt()} %",

                        color = MaterialTheme.colorScheme.primary,

                        fontWeight = FontWeight.Bold
                    )
                }

                LinearProgressIndicator(

                    progress = { progress },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),

                    color = MaterialTheme.colorScheme.primary,

                    trackColor =
                        MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Aktuelle Aufgabe
            Box(

                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),

                contentAlignment = Alignment.Center

            ) {

                key(currentTask.id) {

                    Column(

                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp)

                    ) {

                        Card(

                            modifier = Modifier.fillMaxWidth(),

                            shape = MaterialTheme.shapes.extraLarge,

                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surface
                            )

                        ) {

                            Column(

                                modifier = Modifier.padding(16.dp),

                                verticalArrangement =
                                    Arrangement.spacedBy(12.dp)

                            ) {

                                Text(
                                    text = currentTask.title,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth().clickable(
                                        role = Role.Button,
                                        onClickLabel = "Nächste Aufgabe"
                                    ) { viewModel.nextTask(cycleId, currentTask.id, cycle.actionVersion) }
                                )
                                TaskPointList(task = currentTask, large = true) { point, checked ->
                                    viewModel.setPointChecked(cycleId, currentTask.id, point, checked, cycle.actionVersion)
                                }
                                TaskMediaContent(
                                    viewModel = viewModel,
                                    taskId = currentTask.id
                                )
                            }
                        }
                    }
                }
            }

            // Weiter-Button
            Button(

                onClick = {
                    viewModel.nextTask(cycleId, currentTask.id, cycle.actionVersion)
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),

                shape = MaterialTheme.shapes.large

            ) {

                Text(

                    text = if (currentIndex == tasks.lastIndex) {
                        "Zyklus abschließen ↻"
                    } else {
                        "Erledigt & weiter →"
                    },

                    style = MaterialTheme.typography.titleMedium
                )
            }

        } else {

            Box(

                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),

                contentAlignment = Alignment.Center

            ) {

                Text("Keine Aufgaben vorhanden")
            }
        }
    }
}

private tailrec fun Context.findFocusActivity(): Activity? {

    return when (this) {

        is Activity -> this

        is ContextWrapper -> baseContext.findFocusActivity()

        else -> null
    }
}