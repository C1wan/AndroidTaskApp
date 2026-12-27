
package com.example.myapplication.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun FocusScreen(
    viewModel: TaskViewModel,
    cycleId: Long,
    onExit: () -> Unit
) {

    val activity = LocalContext.current.findActivity()

    // Android-Systemleisten ausblenden
    DisposableEffect(activity) {

        val controller = activity?.let {
            WindowCompat.getInsetsController(
                it.window,
                it.window.decorView
            )
        }

        val previousBehavior = controller?.systemBarsBehavior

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

            if (previousBehavior != null) {
                controller?.systemBarsBehavior = previousBehavior
            }
        }
    }

    val cycles by viewModel.cycles.collectAsState(
        initial = emptyList()
    )

    val selected = cycles.firstOrNull {
        it.cycle.id == cycleId
    }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        // Kopfzeile mit Beenden-Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = selected?.cycle?.title ?: "",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            TextButton(onClick = onExit) {
                Text("Vollbild beenden")
            }
        }

        if (currentTask != null) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),

                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                Text(
                    text = "Aufgabe ${currentIndex + 1} von ${tasks.size}",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = currentTask.title,
                    style = MaterialTheme.typography.headlineLarge
                )

                HorizontalDivider()

                val points = currentTask.details.lines()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }

                points.forEach { point ->

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "•",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = point,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = {
                    currentIndex.toFloat() / tasks.size
                },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    viewModel.nextTask(cycleId)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
            ) {

                Text(
                    text = "Erledigt & weiter",
                    style = MaterialTheme.typography.titleMedium
                )
            }

        } else {

            Text("Keine Aufgabe vorhanden")
        }
    }
}

private tailrec fun Context.findActivity(): Activity? {

    return when (this) {

        is Activity -> this

        is ContextWrapper -> baseContext.findActivity()

        else -> null
    }
}
