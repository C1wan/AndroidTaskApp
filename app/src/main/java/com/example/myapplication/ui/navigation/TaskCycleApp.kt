
package com.example.myapplication.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.myapplication.R
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.TaskScreen
import com.example.myapplication.ui.screens.SettingsScreen
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun TaskCycleApp(viewModel: TaskViewModel) {

    var currentScreen by rememberSaveable {
        mutableStateOf(0)
    }

    val stateHolder = rememberSaveableStateHolder()

    val labels = listOf(
        "Start",
        "Zyklen",
        "Einstellungen"
    )

    val icons = listOf(
        R.drawable.ic_home,
        R.drawable.ic_cycles,
        R.drawable.ic_settings
    )

    BackHandler(enabled = currentScreen != 0) {
        currentScreen = 0
    }

    Scaffold(

        bottomBar = {

            NavigationBar {

                labels.forEachIndexed { index, label ->

                    NavigationBarItem(

                        selected = currentScreen == index,

                        onClick = {
                            currentScreen = index
                        },

                        icon = {
                            Icon(
                                painter = painterResource(icons[index]),
                                contentDescription = null
                            )
                        },

                        label = {
                            Text(label)
                        }
                    )
                }
            }
        }

    ) { innerPadding ->

        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        stateHolder.SaveableStateProvider(currentScreen) {

            when (currentScreen) {

                0 -> HomeScreen(
                    viewModel = viewModel,
                    modifier = modifier,
                    onManageCycles = {
                        currentScreen = 1
                    }
                )

                1 -> TaskScreen(
                    viewModel = viewModel,
                    modifier = modifier
                )

                2 -> SettingsScreen(
                    viewModel = viewModel,
                    modifier = modifier
                )
            }
        }
    }
}
