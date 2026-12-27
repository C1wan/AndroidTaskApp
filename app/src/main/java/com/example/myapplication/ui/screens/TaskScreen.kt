package com.example.myapplication.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TaskScreen(modifier: Modifier = Modifier) {

    val tasks = listOf(
        "C# lernen",
        "Masterarbeit schreiben",
        "Python lernen",
        "Englisch lernen"
    )

    var currentIndex by rememberSaveable {
        mutableStateOf(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Aufgabe ${currentIndex + 1} von ${tasks.size}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = tasks[currentIndex],
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                currentIndex = (currentIndex + 1) % tasks.size
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Erledigt & weiter")
        }
    }
}
