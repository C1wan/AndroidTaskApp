package com.example.myapplication.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.*
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.myapplication.MainActivity
import com.example.myapplication.data.local.CycleWithTasks
import com.example.myapplication.data.local.TaskDatabase
import com.example.myapplication.data.local.TaskEntity
import com.example.myapplication.data.repository.TaskRepository

const val WIDGET_FOCUS_CYCLE_ID = "widget_focus_cycle_id"

private val widgetCycleKey =
    longPreferencesKey("widget_cycle_id")

private val choosingCycleKey =
    booleanPreferencesKey("choosing_cycle")

private val cycleParam =
    ActionParameters.Key<Long>("cycleId")

private val taskParam =
    ActionParameters.Key<Long>("taskId")

private val openCycleParam =
    ActionParameters.Key<Long>(WIDGET_FOCUS_CYCLE_ID)

// Farben

private val backgroundColor = ColorProvider(
    day = Color(0xFF151621),
    night = Color(0xFF151621)
)

private val primaryColor = ColorProvider(
    day = Color(0xFFB7C3FF),
    night = Color(0xFFB7C3FF)
)

private val textColor = ColorProvider(
    day = Color(0xFFF1F1FA),
    night = Color(0xFFF1F1FA)
)

private val secondaryColor = ColorProvider(
    day = Color(0xFFC1C3D0),
    night = Color(0xFFC1C3D0)
)

class TaskCycleWidget : GlanceAppWidget() {

    override val stateDefinition =
        PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {

        val repository = TaskRepository(
            TaskDatabase.getDatabase(
                context.applicationContext
            )
        )

        provideContent {

            val cycles by repository.cycles.collectAsState(
                initial = emptyList()
            )

            val prefs = currentState<Preferences>()

            val selected = cycles.firstOrNull {
                it.cycle.id == prefs[widgetCycleKey]
            } ?: cycles.firstOrNull()

            WidgetContent(
                cycles = cycles,
                selected = selected,
                choosing = prefs[choosingCycleKey] == true
            )
        }
    }
}

@Composable
private fun WidgetContent(
    cycles: List<CycleWithTasks>,
    selected: CycleWithTasks?,
    choosing: Boolean
) {

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(12.dp)
    ) {

        // Kopfzeile

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (choosing) {

                Text(
                    text = "Zyklus wählen",
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(
                        color = primaryColor,
                        fontSize = 14.sp
                    )
                )

            } else {

                Spacer(
                    modifier = GlanceModifier.defaultWeight()
                )
            }

            // App öffnen

            Text(
                text = "App ↗",

                modifier = GlanceModifier
                    .clickable(
                        actionStartActivity<MainActivity>(
                            actionParametersOf(
                                openCycleParam to
                                        (selected?.cycle?.id ?: -1L)
                            )
                        )
                    )
                    .padding(6.dp),

                style = TextStyle(
                    color = primaryColor,
                    fontSize = 12.sp
                )
            )

            // Einstellungen für das Widget

            Text(
                text = if (choosing) "✕" else "⋮",

                modifier = GlanceModifier
                    .clickable(
                        actionRunCallback<
                                ToggleWidgetCycleSelection
                                >()
                    )
                    .padding(6.dp),

                style = TextStyle(
                    color = primaryColor,
                    fontSize = 18.sp
                )
            )
        }

        // Zyklusauswahl

        if (choosing) {

            if (cycles.isEmpty()) {

                Text(
                    text = "Erstelle zuerst einen Zyklus in der App.",

                    style = TextStyle(
                        color = secondaryColor,
                        fontSize = 14.sp
                    )
                )

            } else {

                LazyColumn(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxWidth()
                ) {

                    items(
                        items = cycles,
                        itemId = { it.cycle.id }
                    ) { cycle ->

                        Text(
                            text = if (
                                cycle.cycle.id == selected?.cycle?.id
                            ) {
                                "✓ ${cycle.cycle.title}"
                            } else {
                                cycle.cycle.title
                            },

                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .clickable(
                                    actionRunCallback<
                                            SelectWidgetCycle
                                            >(
                                        actionParametersOf(
                                            cycleParam to cycle.cycle.id
                                        )
                                    )
                                )
                                .padding(
                                    vertical = 10.dp,
                                    horizontal = 4.dp
                                ),

                            style = TextStyle(
                                color = textColor,
                                fontSize = 16.sp
                            )
                        )
                    }
                }
            }

        } else if (selected == null) {

            Text(
                text = "Noch keine Zyklen vorhanden.",

                style = TextStyle(
                    color = textColor,
                    fontSize = 14.sp
                )
            )

        } else {

            val tasks = selected.tasks.sortedWith(
                compareBy<TaskEntity> {
                    it.position
                }.thenBy {
                    it.id
                }
            )

            val current = tasks.firstOrNull {
                it.isCurrent
            } ?: tasks.firstOrNull()

            if (current == null) {

                Text(
                    text = "Keine Aufgaben vorhanden.",

                    style = TextStyle(
                        color = secondaryColor,
                        fontSize = 14.sp
                    )
                )

            } else {

                val next =
                    actionRunCallback<CompleteWidgetTask>(
                        actionParametersOf(
                            cycleParam to selected.cycle.id,
                            taskParam to current.id
                        )
                    )

                // Aktuelle Aufgabe

                Text(
                    text = current.title,

                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .clickable(next)
                        .padding(
                            top = 6.dp,
                            bottom = 8.dp
                        ),

                    style = TextStyle(
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),

                    maxLines = 3
                )

                // Unterpunkte

                val points = current.details
                    .lines()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }

                if (points.isEmpty()) {

                    Spacer(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .fillMaxWidth()
                            .clickable(next)
                    )

                } else {

                    LazyColumn(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .fillMaxWidth()
                    ) {

                        items(points) { point ->

                            Text(
                                text = "• $point",

                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .clickable(next)
                                    .padding(vertical = 4.dp),

                                style = TextStyle(
                                    color = textColor,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// Zyklusauswahl öffnen oder schließen

class ToggleWidgetCycleSelection : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        updateAppWidgetState(context, glanceId) { prefs ->

            prefs[choosingCycleKey] =
                !(prefs[choosingCycleKey] ?: false)
        }

        TaskCycleWidget().update(context, glanceId)
    }
}

// Zyklus speichern

class SelectWidgetCycle : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        val id = parameters[cycleParam] ?: return

        updateAppWidgetState(context, glanceId) { prefs ->

            prefs[widgetCycleKey] = id
            prefs[choosingCycleKey] = false
        }

        TaskCycleWidget().update(context, glanceId)
    }
}

// Nächste Aufgabe

class CompleteWidgetTask : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        val cycleId = parameters[cycleParam] ?: return
        val taskId = parameters[taskParam] ?: return

        val repository = TaskRepository(
            TaskDatabase.getDatabase(
                context.applicationContext
            )
        )

        repository.nextTask(
            cycleId,
            expectedTaskId = taskId
        )

        TaskCycleWidget().updateAll(context)
    }
}