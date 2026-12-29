
package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.myapplication.ui.components.BackupSection
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun SettingsScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {

    val themeMode by viewModel.themeMode.collectAsState()

    val options = listOf(
        "system" to "Systemdesign",
        "light" to "Helles Design",
        "dark" to "Dunkles Design"
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = "Einstellungen",
            style = MaterialTheme.typography.headlineLarge
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .selectableGroup()
            ) {

                Text(
                    text = "Erscheinungsbild",
                    style = MaterialTheme.typography.titleLarge
                )

                options.forEach { (value, label) ->

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = themeMode == value,
                                onClick = {
                                    viewModel.setThemeMode(value)
                                },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 12.dp),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = themeMode == value,
                            onClick = null
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(label)
                    }
                }
            }
        }

        BackupSection(viewModel)
    }
}
