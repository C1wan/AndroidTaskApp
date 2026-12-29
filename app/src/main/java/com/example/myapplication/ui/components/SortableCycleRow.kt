package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.CycleWithTasks
import kotlinx.coroutines.delay
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun SortableCycleRow(
    cycles: List<CycleWithTasks>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onReorder: (List<Long>, List<Long>) -> Unit
) {
    val databaseOrder = cycles.map { it.cycle.id }
    val byId = cycles.associateBy { it.cycle.id }
    var dragOrder by remember { mutableStateOf<List<Long>?>(null) }
    var dragStart by remember { mutableStateOf<List<Long>?>(null) }
    var pendingOrder by remember { mutableStateOf<List<Long>?>(null) }

    val shownOrder = (dragOrder ?: pendingOrder ?: databaseOrder).let {
        if (it.toSet() == databaseOrder.toSet()) it else databaseOrder
    }

    LaunchedEffect(databaseOrder, pendingOrder) {
        val pending = pendingOrder ?: return@LaunchedEffect
        if (pending == databaseOrder || pending.toSet() != databaseOrder.toSet()) {
            pendingOrder = null
        } else {
            delay(2500)
            pendingOrder = null
        }
    }

    val state = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val reorderable = rememberReorderableLazyListState(state) { from, to ->
        val order = dragOrder ?: return@rememberReorderableLazyListState
        val fromId = from.key as? Long ?: return@rememberReorderableLazyListState
        val toId = to.key as? Long ?: return@rememberReorderableLazyListState
        val a = order.indexOf(fromId)
        val b = order.indexOf(toId)
        if (a >= 0 && b >= 0 && a != b) {
            dragOrder = order.toMutableList().apply { add(b, removeAt(a)) }
        }
    }

    LazyRow(state = state, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(shownOrder.mapNotNull { byId[it] }, key = { it.cycle.id }) { item ->
            ReorderableItem(reorderable, item.cycle.id) { isDragging ->
                FilterChip(
                    selected = item.cycle.id == selectedId,
                    onClick = {
                        if (dragOrder == null) onSelect(item.cycle.id)
                    },
                    label = { Text(item.cycle.title) },
                    leadingIcon = { if (cycles.size > 1) Text("⠿") },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.longPressDraggableHandle(
                        enabled = cycles.size > 1 && pendingOrder == null,
                        onDragStarted = {
                            dragStart = databaseOrder
                            dragOrder = databaseOrder
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDragStopped = {
                            val before = dragStart
                            val after = dragOrder
                            dragStart = null
                            dragOrder = null
                            if (before != null && after != null &&
                                before == databaseOrder && after != before &&
                                after.toSet() == before.toSet()
                            ) {
                                pendingOrder = after
                                onReorder(before, after)
                            }
                        }
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = if (isDragging) MaterialTheme.colorScheme.surfaceVariant
                            else MaterialTheme.colorScheme.surface
                    )
                )
            }
        }
    }
}
