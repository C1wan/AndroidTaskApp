package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.data.local.checkedIndices
import com.example.myapplication.data.local.checklistPoints

@Composable
fun TaskPointList(
    task: TaskEntity,
    large: Boolean = false,
    onCheckedChange: (Int, Boolean) -> Unit
) {
    val points = task.checklistPoints()
    val checked = task.checkedIndices()

    if (points.isNotEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)) {
                points.forEachIndexed { index, point ->
                    val done = index in checked
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = done,
                                role = Role.Checkbox,
                                onValueChange = { onCheckedChange(index, it) }
                            )
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(checked = done, onCheckedChange = null)
                        Text(
                            text = point,
                            modifier = Modifier.weight(1f),
                            style = if (large) MaterialTheme.typography.titleLarge
                                else MaterialTheme.typography.bodyLarge,
                            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
