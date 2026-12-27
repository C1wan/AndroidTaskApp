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
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.viewmodel.TaskViewModel

@Composable
fun TaskCycleApp(viewModel: TaskViewModel) {

    var currentScreen by rememberSaveable {
        mutableStateOf(0)
    }

    val focusedCycleId by viewModel.focusedCycleId.collectAsState()

    val stateHolder = rememberSaveableStateHolder()

    val labels = listOf(
        "Start",
        "Zyklen",
        "Einstellungen"
    )

    val icons = listOf(
        R.drawable.home_24px,
        R.drawable.cycle_24px,
        R.drawable.settings_24px
    )

    BackHandler(
        enabled = focusedCycleId == null && currentScreen != 0
    ) {
        currentScreen = 0
    }

    val focusId = focusedCycleId

    if (focusId != null) {

        Surface(
            modifier = Modifier.fillMaxSize()
        ) {

            FocusScreen(
                viewModel = viewModel,
                cycleId = focusId,
                onExit = {
                    viewModel.exitFocus()
                }
            )
        }

    } else {

        Scaffold(

            bottomBar = {

                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {

                    labels.forEachIndexed { index, label ->

                        NavigationBarItem(

                            selected = currentScreen == index,

                            onClick = {
                                currentScreen = index
                            },

                            colors = NavigationBarItemDefaults.colors(

                                selectedIconColor =
                                    MaterialTheme.colorScheme.primary,

                                selectedTextColor =
                                    MaterialTheme.colorScheme.primary,

                                indicatorColor =
                                    MaterialTheme.colorScheme.primaryContainer,

                                unselectedIconColor =
                                    MaterialTheme.colorScheme.onSurfaceVariant,

                                unselectedTextColor =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            ),

                            icon = {

                                Icon(
                                    painter = painterResource(
                                        icons[index]
                                    ),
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
                        },

                        onEnterFocus = { cycleId ->
                            viewModel.startFocus(cycleId)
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
}