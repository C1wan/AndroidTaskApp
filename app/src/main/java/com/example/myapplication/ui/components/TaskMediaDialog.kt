package com.example.myapplication.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun TaskMediaDialog(
    viewModel: TaskViewModel,
    taskId: Long,
    onDismiss: () -> Unit
) {

    val scope = rememberCoroutineScope()

    val media by remember(viewModel, taskId) {
        viewModel.observeMedia(taskId)
    }.collectAsState(initial = emptyList())

    var busy by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    val picker = rememberLauncherForActivityResult(

        contract = ActivityResultContracts
            .PickMultipleVisualMedia(maxItems = 10)

    ) { uris ->

        if (uris.isNotEmpty()) {

            busy = true

            scope.launch {

                var successful = 0
                var failed = 0

                try {

                    uris.take(10).forEach { uri ->

                        try {

                            viewModel.importTaskMedia(
                                taskId,
                                uri
                            )

                            successful++

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            failed++
                        }
                    }

                    message = if (failed == 0) {

                        "$successful Dateien hinzugefügt"

                    } else {

                        "$successful hinzugefügt, $failed fehlgeschlagen"
                    }

                } finally {

                    busy = false
                }
            }
        }
    }

    AlertDialog(

        onDismissRequest = {
            if (!busy) onDismiss()
        },

        title = {
            Text("Bilder und Videos")
        },

        text = {

            Column(

                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement = Arrangement.spacedBy(12.dp)

            ) {

                Button(

                    enabled = !busy,

                    modifier = Modifier.fillMaxWidth(),

                    onClick = {

                        picker.launch(

                            PickVisualMediaRequest(

                                ActivityResultContracts
                                    .PickVisualMedia
                                    .ImageAndVideo
                            )
                        )
                    }

                ) {
                    Text("+ Bilder oder Videos hinzufügen")
                }

                if (busy) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Dateien werden verarbeitet …")
                }

                message?.let {

                    Text(

                        text = it,

                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (media.isEmpty() && !busy) {

                    Text("Noch keine Medien vorhanden.")
                }

                media.forEach { item ->

                    key(item.id) {

                        OutlinedCard {

                            Row(

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically

                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(

                                        text = if (
                                            item.mimeType.startsWith("video/")
                                        ) {
                                            "Video"
                                        } else {
                                            "Bild"
                                        },

                                        style =
                                            MaterialTheme.typography.labelLarge,

                                        color =
                                            MaterialTheme.colorScheme.primary
                                    )

                                    Text(

                                        text = item.displayName,

                                        maxLines = 1,

                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                TextButton(

                                    enabled = !busy,

                                    onClick = {

                                        busy = true

                                        scope.launch {

                                            try {

                                                viewModel.removeTaskMedia(
                                                    taskId,
                                                    item.id
                                                )

                                            } catch (
                                                e: CancellationException
                                            ) {

                                                throw e

                                            } catch (e: Exception) {

                                                message =
                                                    "Datei konnte nicht entfernt werden"

                                            } finally {

                                                busy = false
                                            }
                                        }
                                    }

                                ) {
                                    Text("Entfernen")
                                }
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(

                enabled = !busy,

                onClick = onDismiss

            ) {
                Text("Fertig")
            }
        }
    )
}