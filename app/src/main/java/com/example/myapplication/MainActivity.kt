
package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.ui.navigation.TaskCycleApp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.TaskViewModel
import android.content.Intent
import com.example.myapplication.widget.WIDGET_FOCUS_CYCLE_ID
class MainActivity : ComponentActivity() {
    private lateinit var widgetViewModel: TaskViewModel
    override fun onNewIntent(intent: Intent) {

        super.onNewIntent(intent)

        setIntent(intent)

        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent?) {

        val cycleId = intent?.getLongExtra(
            WIDGET_FOCUS_CYCLE_ID,
            0L
        ) ?: 0L

        if (cycleId > 0L) {

            widgetViewModel.selectCycle(cycleId)

            widgetViewModel.startFocus(cycleId)

            intent?.removeExtra(
                WIDGET_FOCUS_CYCLE_ID
            )
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val viewModel = ViewModelProvider(this)[
            TaskViewModel::class.java
        ]
        widgetViewModel = viewModel

        handleWidgetIntent(intent)
        setContent {

            val themeMode by viewModel.themeMode.collectAsState()

            val darkTheme = when (themeMode) {

                "dark" -> true

                "light" -> false

                else -> isSystemInDarkTheme()
            }

            SideEffect {

                val style = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        Color.TRANSPARENT,
                        Color.BLACK
                    )
                }

                enableEdgeToEdge(
                    statusBarStyle = style,
                    navigationBarStyle = style
                )
            }

            MyApplicationTheme(darkTheme = darkTheme) {

                TaskCycleApp(viewModel)
            }
        }
    }
}
