package com.example.myapplication.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.CheckboxDefaults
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
import com.example.myapplication.data.local.checkedIndices
import com.example.myapplication.data.local.checklistPoints
import com.example.myapplication.data.repository.TaskRepository

const val WIDGET_FOCUS_CYCLE_ID = "widget_focus_cycle_id"

private val widgetCycleKey = longPreferencesKey("widget_cycle_id")
private val legacyChoosingKey = booleanPreferencesKey("choosing_cycle")
private val menuKey = stringPreferencesKey("widget_menu")
private val paletteKey = stringPreferencesKey("widget_palette")
private val opacityKey = intPreferencesKey("widget_opacity")
private val fontKey = intPreferencesKey("widget_font")
private val showAppKey = booleanPreferencesKey("widget_show_app")
private val showPointsKey = booleanPreferencesKey("widget_show_points")

private val cycleParam = ActionParameters.Key<Long>("cycleId")
private val taskParam = ActionParameters.Key<Long>("taskId")
private val versionParam = ActionParameters.Key<Long>("actionVersion")
private val pointParam = ActionParameters.Key<Int>("pointIndex")
private val optionParam = ActionParameters.Key<String>("option")
private val openCycleParam = ActionParameters.Key<Long>(WIDGET_FOCUS_CYCLE_ID)

private val palettes = listOf("Dunkel", "Hell", "Grün", "Blau", "Schwarz")
private val opacities = listOf(100, 80, 60, 35, 0)
private val fontSizes = listOf(0, 1, 2)

private data class Palette(
    val background: Color,
    val accent: Color,
    val text: Color
)

private fun palette(name: String): Palette = when (name) {
    "Hell" -> Palette(Color(0xFFE7EBF5), Color(0xFF344C89), Color(0xFF20243A))
    "Grün" -> Palette(Color(0xFF253A31), Color(0xFFBDEACD), Color(0xFFE5F4E7))
    "Blau" -> Palette(Color(0xFF182B48), Color(0xFFB3D0FF), Color(0xFFE4EDFF))
    "Schwarz" -> Palette(Color(0xFF000000), Color(0xFFD8D8D8), Color(0xFFFFFFFF))
    else -> Palette(Color(0xFF151621), Color(0xFFB7C3FF), Color(0xFFF1F1FA))
}

// Diese öffentliche API funktioniert mit der Glance-Version aus deinem Projekt.
private fun fixedColor(color: Color) = ColorProvider(day = color, night = color)

private data class WidgetAppearance(
    val name: String,
    val opacity: Int,
    val font: Int,
    val showApp: Boolean,
    val showPoints: Boolean
) {
    val colors get() = palette(name)
    val titleSize get() = when (font) { 0 -> 17.sp; 2 -> 24.sp; else -> 20.sp }
    val pointSize get() = when (font) { 0 -> 11.sp; 2 -> 16.sp; else -> 13.sp }
}

class TaskCycleWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = TaskRepository(TaskDatabase.getDatabase(context.applicationContext))

        provideContent {
            val cycles by repository.cycles.collectAsState(initial = emptyList())
            val prefs = currentState<Preferences>()
            val selected = cycles.firstOrNull { it.cycle.id == prefs[widgetCycleKey] }
                ?: cycles.firstOrNull()

            val appearance = WidgetAppearance(
                name = prefs[paletteKey]?.takeIf { it in palettes } ?: "Dunkel",
                opacity = prefs[opacityKey]?.takeIf { it in opacities } ?: 100,
                font = prefs[fontKey]?.takeIf { it in fontSizes } ?: 1,
                showApp = prefs[showAppKey] ?: true,
                showPoints = prefs[showPointsKey] ?: true
            )
            val menu = prefs[menuKey] ?: if (prefs[legacyChoosingKey] == true) "cycles" else ""

            WidgetContent(cycles, selected, menu, appearance)
        }
    }
}

private fun option(name: String): Action = actionRunCallback<WidgetOptionAction>(
    actionParametersOf(optionParam to name)
)

@Composable
private fun WidgetContent(
    cycles: List<CycleWithTasks>,
    selected: CycleWithTasks?,
    menu: String,
    appearance: WidgetAppearance
) {
    val size = LocalSize.current
    // Der Launcher übermittelt Dp, nicht die Anzahl seiner Rasterzellen.
    // 2x2 auf typischen Handy-Rastern sowie sehr schmale/flache Widgets.
    val compact = (size.width <= 210.dp && size.height <= 210.dp) ||
        size.width <= 115.dp || size.height <= 100.dp
    if (compact) {
        CompactWidgetContent(selected, appearance, size)
        return
    }

    val colors = appearance.colors
    val accent = fixedColor(colors.accent)
    val textColor = fixedColor(colors.text)
    val background = fixedColor(colors.background.copy(alpha = appearance.opacity / 100f))
    val cycle = selected?.cycle

    Column(
        modifier = GlanceModifier.fillMaxSize().background(background).padding(10.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (menu.isNotEmpty()) {
                Text(
                    text = when (menu) {
                        "cycles" -> "Zyklus wählen"
                        "style" -> "Design"
                        else -> "Widget"
                    },
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (menu == "main") "✕" else "←",
                    modifier = GlanceModifier.clickable(option(if (menu == "main") "close" else "main"))
                        .padding(6.dp),
                    style = TextStyle(color = accent, fontSize = 17.sp)
                )
            } else {
                if (cycle?.undoTaskId != null) {
                    Text(
                        text = "↶",
                        modifier = GlanceModifier.clickable(
                            actionRunCallback<UndoWidgetAction>(
                                actionParametersOf(cycleParam to cycle.id, versionParam to cycle.actionVersion)
                            )
                        ).padding(horizontal = 8.dp, vertical = 4.dp),
                        style = TextStyle(color = accent, fontSize = 20.sp)
                    )
                }
                Spacer(GlanceModifier.defaultWeight())
                if (appearance.showApp) {
                    Text(
                        text = "App ↗",
                        modifier = GlanceModifier.clickable(
                            actionStartActivity<MainActivity>(
                                actionParametersOf(openCycleParam to (cycle?.id ?: -1L))
                            )
                        ).padding(6.dp),
                        style = TextStyle(color = accent, fontSize = 12.sp)
                    )
                }
                Text(
                    text = "⋮",
                    modifier = GlanceModifier.clickable(actionRunCallback<ToggleWidgetCycleSelection>())
                        .padding(6.dp),
                    style = TextStyle(color = accent, fontSize = 18.sp)
                )
            }
        }

        when (menu) {
            "main" -> {
                LazyColumn(GlanceModifier.defaultWeight().fillMaxWidth()) {
                    item {
                        SettingRow("Zyklus", selected?.cycle?.title ?: "Auswählen", option("cycles"), colors)
                    }
                    item {
                        SettingRow("Design", appearance.name, option("style"), colors)
                    }
                }
            }

            "cycles" -> {
                if (cycles.isEmpty()) {
                    Text("Erstelle zuerst einen Zyklus in der App.", style = TextStyle(color = textColor))
                } else {
                    LazyColumn(GlanceModifier.defaultWeight().fillMaxWidth()) {
                        items(cycles, itemId = { it.cycle.id }) { item ->
                            SettingRow(
                                title = item.cycle.title,
                                value = if (item.cycle.id == cycle?.id) "✓" else "",
                                action = actionRunCallback<SelectWidgetCycle>(
                                    actionParametersOf(cycleParam to item.cycle.id)
                                ),
                                colors = colors
                            )
                        }
                    }
                }
            }

            "style" -> {
                LazyColumn(GlanceModifier.defaultWeight().fillMaxWidth()) {
                    item {
                        SettingRow("Farbe", appearance.name, option("palette"), colors)
                    }
                    item {
                        SettingRow("Deckkraft", "${appearance.opacity} %", option("opacity"), colors)
                    }
                    item {
                        val fontLabel = when (appearance.font) { 0 -> "Klein"; 2 -> "Groß"; else -> "Normal" }
                        SettingRow("Schrift", fontLabel, option("font"), colors)
                    }
                    item {
                        SettingRow("App-Button", if (appearance.showApp) "An" else "Aus", option("app"), colors)
                    }
                    item {
                        SettingRow("Unterpunkte", if (appearance.showPoints) "An" else "Aus", option("points"), colors)
                    }
                }
            }

            else -> {
                if (selected == null || cycle == null) {
                    Text("Noch keine Zyklen vorhanden.", style = TextStyle(color = textColor))
                } else {
                    val tasks = selected.tasks.sortedWith(
                        compareBy<TaskEntity> { it.position }.thenBy { it.id }
                    )
                    val current = tasks.firstOrNull { it.isCurrent } ?: tasks.firstOrNull()
                    if (current == null) {
                        Text("Keine Aufgaben vorhanden.", style = TextStyle(color = textColor))
                    } else {
                        val next = actionRunCallback<CompleteWidgetTask>(
                            actionParametersOf(
                                cycleParam to cycle.id,
                                taskParam to current.id,
                                versionParam to cycle.actionVersion
                            )
                        )
                        val points = current.checklistPoints()
                        val checked = current.checkedIndices()
                        val openPoint = points.indices.firstOrNull { it !in checked }

                        // Kleines Widget: Titel und nur der nächste offene Unterpunkt.
                        // Beide sind scrollbar, damit auch lange Zeilen erreichbar bleiben.
                        LazyColumn(
                            modifier = GlanceModifier.defaultWeight().fillMaxWidth()
                        ) {
                            item {
                                Text(
                                    text = current.title,
                                    modifier = GlanceModifier.fillMaxWidth().clickable(next)
                                        .padding(top = 3.dp, bottom = 8.dp),
                                    style = TextStyle(
                                        color = textColor,
                                        fontSize = appearance.titleSize,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            if (appearance.showPoints && points.isNotEmpty()) {
                                if (openPoint != null) {
                                    item {
                                        CheckBox(
                                            checked = false,
                                            onCheckedChange = actionRunCallback<CompleteWidgetPoint>(
                                                actionParametersOf(
                                                    cycleParam to cycle.id,
                                                    taskParam to current.id,
                                                    pointParam to openPoint,
                                                    versionParam to cycle.actionVersion
                                                )
                                            ),
                                            text = points[openPoint],
                                            modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp),
                                            style = TextStyle(color = textColor, fontSize = appearance.pointSize),
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = accent,
                                                uncheckedColor = accent
                                            )
                                        )
                                    }
                                } else {
                                    // In der App wurden bereits alle Punkte abgehakt.
                                    item {
                                        Text(
                                            "✓ Alle Unterpunkte erledigt",
                                            modifier = GlanceModifier.fillMaxWidth().clickable(next)
                                                .padding(vertical = 4.dp),
                                            style = TextStyle(color = accent, fontSize = appearance.pointSize)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Kompakte Ansicht: kein Menü, kein App-Link, kein Rückgängig-Button.
 * Eine einzige Aktion auf der gesamten Fläche. Kein separater Titel-Klick.
 */
@Composable
private fun CompactWidgetContent(
    selected: CycleWithTasks?,
    appearance: WidgetAppearance,
    size: DpSize
) {
    val colors = appearance.colors
    val accent = fixedColor(colors.accent)
    val textColor = fixedColor(colors.text)
    val background = fixedColor(colors.background.copy(alpha = appearance.opacity / 100f))
    val cycle = selected?.cycle
    val ordered = selected?.tasks?.sortedWith(
        compareBy<TaskEntity> { it.position }.thenBy { it.id }
    ).orEmpty()
    val current = ordered.firstOrNull { it.isCurrent } ?: ordered.firstOrNull()
    val points = current?.checklistPoints().orEmpty()
    val checked = current?.checkedIndices().orEmpty()
    val openPoint = points.indices.firstOrNull { it !in checked }

    val action: Action? = if (cycle == null || current == null) {
        null
    } else if (openPoint != null) {
        // Dasselbe Callback wie beim Anklicken der Checkbox im großen Widget:
        // nur dieser Unterpunkt wird abgehakt, nicht die ganze Aufgabe.
        actionRunCallback<CompleteWidgetPoint>(
            actionParametersOf(
                cycleParam to cycle.id,
                taskParam to current.id,
                pointParam to openPoint,
                versionParam to cycle.actionVersion
            )
        )
    } else {
        // Aufgaben ohne offene Unterpunkte sollen nicht im Widget stecken bleiben.
        actionRunCallback<CompleteWidgetTask>(
            actionParametersOf(
                cycleParam to cycle.id,
                taskParam to current.id,
                versionParam to cycle.actionVersion
            )
        )
    }

    val tiny = size.height <= 95.dp || size.width <= 95.dp
    val padding = if (tiny) 4.dp else 8.dp
    val spacing = if (tiny) 1.dp else 4.dp
    val base = GlanceModifier.fillMaxSize().background(background)
    val modifier = if (action == null) base else base.clickable(action)

    val titleFont = if (tiny) 12.sp else if (appearance.font == 0) 14.sp else 16.sp
    val pointFont = if (tiny) 10.sp else if (appearance.font == 0) 12.sp else 13.sp

    Column(
        modifier = modifier.padding(padding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = cycle?.title ?: "TaskCycle",
            style = TextStyle(
                color = accent,
                fontSize = if (tiny) 9.sp else 11.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )

        Spacer(GlanceModifier.height(spacing))

        Text(
            text = current?.title ?: if (cycle == null) "Kein Zyklus" else "Keine Aufgabe",
            style = TextStyle(
                color = textColor,
                fontSize = titleFont,
                fontWeight = FontWeight.Bold
            ),
            maxLines = if (size.height >= 135.dp && !tiny) 2 else 1
        )

        if (current != null) {
            Spacer(GlanceModifier.height(spacing))
            Text(
                text = when {
                    openPoint != null -> "☐ ${points[openPoint]}"
                    points.isEmpty() -> "☐ Aufgabe erledigen"
                    else -> "✓ Alle erledigt"
                },
                style = TextStyle(color = textColor, fontSize = pointFont),
                maxLines = when {
                    tiny -> 1
                    size.height >= 160.dp -> 3
                    size.height >= 112.dp -> 2
                    else -> 1
                }
            )
        }
    }
}

@Composable
private fun SettingRow(title: String, value: String, action: Action, colors: Palette) {
    Row(
        modifier = GlanceModifier.fillMaxWidth().clickable(action).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = GlanceModifier.defaultWeight(),
            style = TextStyle(color = fixedColor(colors.text), fontSize = 14.sp))
        Text(value, style = TextStyle(color = fixedColor(colors.accent), fontSize = 13.sp),
            maxLines = 1)
    }
}

private fun <T> nextValue(current: T, values: List<T>): T =
    values[(values.indexOf(current) + 1) % values.size]

class ToggleWidgetCycleSelection : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[menuKey] = if (prefs[menuKey].isNullOrEmpty()) "main" else ""
            prefs[legacyChoosingKey] = false
        }
        TaskCycleWidget().update(context, glanceId)
    }
}

class WidgetOptionAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val selected = parameters[optionParam] ?: return
        updateAppWidgetState(context, glanceId) { prefs ->
            when (selected) {
                "main", "cycles", "style" -> prefs[menuKey] = selected
                "close" -> prefs[menuKey] = ""
                "palette" -> prefs[paletteKey] = nextValue(prefs[paletteKey] ?: "Dunkel", palettes)
                "opacity" -> prefs[opacityKey] = nextValue(prefs[opacityKey] ?: 100, opacities)
                "font" -> prefs[fontKey] = nextValue(prefs[fontKey] ?: 1, fontSizes)
                "app" -> prefs[showAppKey] = !(prefs[showAppKey] ?: true)
                "points" -> prefs[showPointsKey] = !(prefs[showPointsKey] ?: true)
            }
            prefs[legacyChoosingKey] = false
        }
        TaskCycleWidget().update(context, glanceId)
    }
}

class SelectWidgetCycle : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[cycleParam] ?: return
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[widgetCycleKey] = id
            prefs[menuKey] = ""
            prefs[legacyChoosingKey] = false
        }
        TaskCycleWidget().update(context, glanceId)
    }
}

class CompleteWidgetTask : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val cycleId = parameters[cycleParam] ?: return
        val taskId = parameters[taskParam] ?: return
        val version = parameters[versionParam] ?: return
        val repository = TaskRepository(TaskDatabase.getDatabase(context.applicationContext))
        repository.nextTask(cycleId, expectedTaskId = taskId, expectedVersion = version)
        TaskCycleWidget().updateAll(context)
    }
}

class CompleteWidgetPoint : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val cycleId = parameters[cycleParam] ?: return
        val taskId = parameters[taskParam] ?: return
        val index = parameters[pointParam] ?: return
        val version = parameters[versionParam] ?: return
        val repository = TaskRepository(TaskDatabase.getDatabase(context.applicationContext))
        repository.setPointChecked(
            cycleId, taskId, index, checked = true,
            expectedVersion = version, advanceWhenDone = true
        )
        TaskCycleWidget().updateAll(context)
    }
}

class UndoWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val cycleId = parameters[cycleParam] ?: return
        val version = parameters[versionParam] ?: return
        val repository = TaskRepository(TaskDatabase.getDatabase(context.applicationContext))
        repository.undoLast(cycleId, version)
        TaskCycleWidget().updateAll(context)
    }
}
