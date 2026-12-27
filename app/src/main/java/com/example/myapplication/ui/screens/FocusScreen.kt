
package com.example.myapplication.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.ui.components.TaskPointList
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun FocusScreen(
    viewModel: TaskViewModel,
    cycleId: Long,
    onExit: () -> Unit
) {

    val activity = LocalContext.current.findActivity()

    // Vollbildmodus aktivieren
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
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(
                horizontal = 24.dp,
                vertical = 16.dp
            ),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Dezente Kopfzeile
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = selected?.cycle?.title ?: "",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            TextButton(onClick = onExit) {

                Text(
                    text = "Beenden",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (currentTask != null) {

            val progress =
                currentIndex.toFloat() / tasks.size

            // Fortschrittsanzeige
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Aufgabe ${currentIndex + 1} von ${tasks.size}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${(progress * 100).toInt()} %",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),

                    color = MaterialTheme.colorScheme.primary,

                    trackColor =
                        MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Zentrierter Aufgabeninhalt
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {

                val viewportHeight = maxHeight

                key(currentTask.id) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = viewportHeight)
                            .padding(vertical = 24.dp),

                        verticalArrangement = Arrangement.spacedBy(
                            28.dp,
                            Alignment.CenterVertically
                        )
                    ) {

                        Text(
                            text = currentTask.title,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 38.sp,
                                lineHeight = 46.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        TaskPointList(
                            details = currentTask.details,
                            large = true
                        )
                    }
                }
            }

            // Weiter-Button bleibt immer unten
            Button(
                onClick = {
                    viewModel.nextTask(cycleId)
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp),

                shape = MaterialTheme.shapes.large
            ) {

                Text(
                    text = "Erledigt & weiter →",
                    style = MaterialTheme.typography.titleLarge
                )
            }

        } else {

            Text("Keine Aufgabe vorhanden.")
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
