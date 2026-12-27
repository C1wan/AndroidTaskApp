
package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.CycleWithTasks
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun CycleSelector(
    cycles: List<CycleWithTasks>,
    selectedId: Long?,
    viewModel: TaskViewModel
) {

    var mode by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var nameInput by rememberSaveable {
        mutableStateOf("")
    }

    var targetId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val selected = cycles.firstOrNull {
        it.cycle.id == selectedId
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            items(
                items = cycles,
                key = { it.cycle.id }
            ) { item ->

                FilterChip(
                    selected = item.cycle.id == selectedId,
                    onClick = {
                        viewModel.selectCycle(item.cycle.id)
                    },
                    label = {
                        Text(item.cycle.title)
                    }
                )
            }
        }

        OutlinedButton(
            onClick = {
                nameInput = ""
                targetId = null
                mode = "new"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Neuer Zyklus")
        }

        if (selected != null) {

            Row {

                TextButton(
                    onClick = {
                        nameInput = selected.cycle.title
                        targetId = selected.cycle.id
                        mode = "rename"
                    }
                ) {
                    Text("Zyklus umbenennen")
                }

                TextButton(
                    onClick = {
                        targetId = selected.cycle.id
                        mode = "delete"
                    }
                ) {
                    Text("Löschen")
                }
            }
        }
    }

    if (mode != null) {

        AlertDialog(

            onDismissRequest = {
                mode = null
            },

            title = {
                Text(
                    when (mode) {
                        "new" -> "Neuer Zyklus"
                        "rename" -> "Zyklus umbenennen"
                        else -> "Zyklus löschen?"
                    }
                )
            },

            text = {

                if (mode == "delete") {

                    Text(
                        "Alle Aufgaben und der Fortschritt " +
                                "dieses Zyklus werden gelöscht."
                    )

                } else {

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Name des Zyklus") },
                        singleLine = true
                    )
                }
            },

            confirmButton = {

                TextButton(
                    enabled = mode == "delete" ||
                            nameInput.isNotBlank(),

                    onClick = {

                        when (mode) {

                            "new" -> viewModel.addCycle(nameInput)

                            "rename" -> targetId?.let {
                                viewModel.renameCycle(it, nameInput)
                            }

                            "delete" -> targetId?.let {
                                viewModel.deleteCycle(it)
                            }
                        }

                        mode = null
                    }
                ) {
                    Text(
                        if (mode == "delete")
                            "Löschen"
                        else
                            "Speichern"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = { mode = null }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
