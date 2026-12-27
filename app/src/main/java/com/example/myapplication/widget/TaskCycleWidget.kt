package com.example.myapplication.widget

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.*
import androidx.glance.action.*
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.layout.*
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.example.myapplication.MainActivity
import com.example.myapplication.data.local.CycleWithTasks
import com.example.myapplication.data.local.TaskDatabase
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.data.repository.TaskRepository
import kotlinx.coroutines.flow.first

const val WIDGET_FOCUS_CYCLE_ID = "widget_focus_cycle_id"

private val widgetCycleKey =
    longPreferencesKey("widget_cycle_id")

private val cycleIdKey =
    ActionParameters.Key<Long>("cycle_id")

private val taskIdKey =
    ActionParameters.Key<Long>("task_id")

private val focusCycleKey =
    ActionParameters.Key<Long>(WIDGET_FOCUS_CYCLE_ID)

private val accentColor = ColorProvider(
    Color(0xFFB8C5FF)
)

private val textColor = ColorProvider(
    Color(0xFFF1F2FA)
)

private val secondaryColor = ColorProvider(
    Color(0xFFA8ADC0)
)

class TaskCycleWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override val stateDefinition =
        PreferencesGlanceStateDefinition

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {

        val repository = TaskRepository(
            TaskDatabase.getDatabase(context)
        )

        val initialCycles = repository.cycles.first()

        provideContent {

            val cycles by repository.cycles.collectAsState(
                initial = initialCycles
            )

            val preferences = currentState<Preferences>()

            val selectedId = preferences[widgetCycleKey]

            val selected = cycles.firstOrNull {
                it.cycle.id == selectedId
            } ?: cycles.firstOrNull()

            WidgetContent(
                cycle = selected,
                multipleCycles = cycles.size > 1
            )
        }
    }
}

@Composable
@GlanceComposable
private fun WidgetContent(
    cycle: CycleWithTasks?,
    multipleCycles: Boolean
) {

    val widgetSize = LocalSize.current

    val largeWidget = widgetSize.height >= 220.dp

    Column(

        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF1B1E2A))
            .cornerRadius(24.dp)
            .padding(14.dp)

    ) {

        if (cycle == null) {

            Text(
                text = "TaskCycle",
                style = TextStyle(
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )

            Spacer(GlanceModifier.height(8.dp))

            Text(
                text = "Noch keine Zyklen vorhanden",
                style = TextStyle(
                    color = textColor
                )
            )

            Spacer(GlanceModifier.defaultWeight())

            Button(
                text = "App öffnen",
                onClick = actionStartActivity<MainActivity>()
            )

        } else {

            val cycleId = cycle.cycle.id

            val tasks = cycle.tasks.sortedWith(
                compareBy<TaskEntity> { it.position }
                    .thenBy { it.id }
            )

            val currentIndex = tasks.indexOfFirst {
                it.isCurrent
            }.coerceAtLeast(0)

            val currentTask = tasks.getOrNull(currentIndex)

            // Zyklusüberschrift
            Row(

                modifier = GlanceModifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically

            ) {

                Text(

                    text = cycle.cycle.title,

                    modifier = GlanceModifier.defaultWeight(),

                    style = TextStyle(
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),

                    maxLines = 1
                )

                if (multipleCycles) {

                    Text(

                        text = "Wechseln",

                        modifier = GlanceModifier
                            .clickable(
                                actionRunCallback<ChangeCycleAction>(
                                    actionParametersOf(
                                        cycleIdKey to cycleId
                                    )
                                )
                            )
                            .padding(4.dp),

                        style = TextStyle(
                            color = secondaryColor,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            Spacer(GlanceModifier.height(6.dp))

            if (currentTask != null) {

                // Aktuelle Aufgabe antippen für Fokusmodus
                Text(

                    text = currentTask.title,

                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .clickable(
                            actionStartActivity<MainActivity>(
                                actionParametersOf(
                                    focusCycleKey to cycleId
                                )
                            )
                        ),

                    style = TextStyle(
                        color = textColor,
                        fontSize = if (largeWidget) 23.sp else 18.sp,
                        fontWeight = FontWeight.Bold
                    ),

                    maxLines = if (largeWidget) 2 else 1
                )

                Spacer(GlanceModifier.height(4.dp))

                Text(

                    text = "Aufgabe ${currentIndex + 1} von ${tasks.size}",

                    style = TextStyle(
                        color = secondaryColor,
                        fontSize = 12.sp
                    )
                )

                // Fortschritt bei ausreichend Platz
                if (widgetSize.height >= 170.dp) {

                    Spacer(GlanceModifier.height(6.dp))

                    LinearProgressIndicator(

                        progress =
                            currentIndex.toFloat() / tasks.size,

                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(5.dp),

                        color = accentColor,

                        backgroundColor = ColorProvider(
                            Color(0xFF383C4D)
                        )
                    )
                }

                // Unterpunkte in größeren Widgets
                if (largeWidget) {

                    Spacer(GlanceModifier.height(10.dp))

                    val maxPoints =
                        if (widgetSize.height >= 270.dp) 3 else 1

                    val points = currentTask.details.lines()
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .take(maxPoints)

                    points.forEach { point ->

                        Text(

                            text = "• $point",

                            style = TextStyle(
                                color = textColor,
                                fontSize = 14.sp
                            ),

                            maxLines = 1
                        )
                    }
                }

                Spacer(GlanceModifier.defaultWeight())

                // Aufgabe abschließen
                Button(

                    text = if (widgetSize.width >= 200.dp) {
                        "Erledigt & weiter →"
                    } else {
                        "Weiter →"
                    },

                    onClick = actionRunCallback<NextTaskAction>(

                        actionParametersOf(
                            cycleIdKey to cycleId,
                            taskIdKey to currentTask.id
                        )
                    ),

                    modifier = GlanceModifier.fillMaxWidth(),

                    maxLines = 1,

                    colors = ButtonDefaults.buttonColors(

                        backgroundColor = accentColor,

                        contentColor = ColorProvider(
                            Color(0xFF192B70)
                        )
                    )
                )

            } else {

                Text(

                    text = "Keine Aufgaben vorhanden",

                    style = TextStyle(
                        color = textColor
                    )
                )

                Spacer(GlanceModifier.defaultWeight())

                Button(
                    text = "App öffnen",
                    onClick = actionStartActivity<MainActivity>()
                )
            }
        }
    }
}

// Aufgabe abschließen
class NextTaskAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        val cycleId = parameters[cycleIdKey] ?: return

        val taskId = parameters[taskIdKey] ?: return

        val repository = TaskRepository(
            TaskDatabase.getDatabase(context)
        )

        repository.nextTask(
            cycleId = cycleId,
            expectedTaskId = taskId
        )

        TaskCycleWidget().updateAll(context)
    }
}

// Zyklus für dieses Widget wechseln
class ChangeCycleAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        val repository = TaskRepository(
            TaskDatabase.getDatabase(context)
        )

        val cycles = repository.cycles.first()

        if (cycles.isEmpty()) return

        val currentId = parameters[cycleIdKey]

        val currentIndex = cycles.indexOfFirst {
            it.cycle.id == currentId
        }

        val nextIndex =
            (currentIndex + 1) % cycles.size

        val nextCycleId =
            cycles[nextIndex].cycle.id

        updateAppWidgetState(
            context,
            glanceId
        ) { preferences ->

            preferences[widgetCycleKey] = nextCycleId
        }

        TaskCycleWidget().update(
            context,
            glanceId
        )
    }
}