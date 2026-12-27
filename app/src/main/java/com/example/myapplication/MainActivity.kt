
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

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val viewModel = ViewModelProvider(this)[
            TaskViewModel::class.java
        ]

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
