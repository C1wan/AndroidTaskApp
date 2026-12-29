package com.example.myapplication.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupSection(viewModel: TaskViewModel) {

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var busy by remember { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf(false) }
    var importUri by rememberSaveable { mutableStateOf<String?>(null) }

    val exportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null && !busy) {
            busy = true
            message = null
            scope.launch {
                try {
                    val counts = viewModel.exportBackup(uri)
                    error = false
                    message = "Backup gespeichert: ${counts.cycles} Zyklen, " +
                        "${counts.tasks} Aufgaben, ${counts.media} Medien."
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = true
                    message = "Export fehlgeschlagen: ${e.message ?: "Unbekannter Fehler"}. " +
                        "Eine eventuell angelegte unvollständige ZIP-Datei bitte löschen."
                } finally {
                    busy = false
                }
            }
        }
    }

    val importPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && !busy) importUri = uri.toString()
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Datensicherung", style = MaterialTheme.typography.titleLarge)

            Text(
                "Sichere deine Zyklen, Aufgaben, Einstellungen, Bilder und Videos in einer ZIP-Datei.",
                style = MaterialTheme.typography.bodyMedium
            )

            Button(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val date = SimpleDateFormat(
                        "yyyy-MM-dd_HHmm", Locale.GERMANY
                    ).format(Date())
                    exportPicker.launch("TaskCycle_$date.zip")
                }
            ) {
                Text("Backup exportieren")
            }

            OutlinedButton(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = { importPicker.launch(arrayOf("*/*")) }
            ) {
                Text("Backup importieren")
            }

            if (busy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                    "Bitte bleibe auf dieser Seite. Große Videos können länger dauern.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            message?.let {
                Text(
                    text = it,
                    color = if (error) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                "Die ZIP-Datei ist nicht verschlüsselt. Bewahre sie an einem sicheren Ort auf.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    val pendingUri = importUri

    if (pendingUri != null) {
        AlertDialog(
            onDismissRequest = { importUri = null },
            title = { Text("Backup importieren?") },
            text = {
                Text(
                    "Die gesicherten Zyklen werden hinzugefügt. " +
                        "Bereits vorhandene Zyklen bleiben erhalten. " +
                        "Ein erneuter Import derselben Datei erzeugt Kopien. " +
                        "Auf einem leeren Gerät werden auch die Einstellungen wiederhergestellt."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        importUri = null
                        busy = true
                        message = null

                        scope.launch {
                            try {
                                val counts = viewModel.importBackup(Uri.parse(pendingUri))
                                val result = "${counts.cycles} Zyklen, " +
                                    "${counts.tasks} Aufgaben und ${counts.media} Medien importiert."
                                error = false
                                message = result
                                Toast.makeText(context, result, Toast.LENGTH_LONG).show()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                error = true
                                message = "Import fehlgeschlagen: ${e.message ?: "Ungültiges Backup"}"
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) {
                    Text("Importieren")
                }
            },
            dismissButton = {
                TextButton(onClick = { importUri = null }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
