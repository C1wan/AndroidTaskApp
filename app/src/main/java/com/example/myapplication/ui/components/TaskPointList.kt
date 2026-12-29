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
import androidx.compose.ui.unit.sp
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
            Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)) {
                points.forEachIndexed { index, point ->
                    val done = index in checked
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .heightIn(min = 36.dp)
                            .toggleable(
                                value = done,
                                role = Role.Checkbox,
                                onValueChange = { onCheckedChange(index, it) }
                            )
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = done,
                            onCheckedChange = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = point,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = if (large) 15.sp else 14.sp,
                            lineHeight = if (large) 19.sp else 18.sp,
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
