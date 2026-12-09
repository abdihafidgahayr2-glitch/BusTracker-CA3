package com.example.bustracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.bustracker.data.AppSettings
import com.example.bustracker.data.DarkMode

/** Everything on this screen is saved with DataStore, so it is still there next time the app opens. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onDarkMode: (DarkMode) -> Unit,
    onFullAtPercent: (Int) -> Unit,
    onLiveSimulation: (Boolean) -> Unit,
    onSaveServerUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var url by rememberSaveable(settings.serverUrl) { mutableStateOf(settings.serverUrl) }
    var sliderValue by remember(settings.fullAtPercent) { mutableFloatStateOf(settings.fullAtPercent.toFloat()) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Settings") })
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
            DarkMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = settings.darkMode == mode,
                            onClick = { onDarkMode(mode) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.darkMode == mode, onClick = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                }
            }

            HorizontalDivider()

            Text("When is a bus almost full?", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Almost full at ${sliderValue.toInt()}% of capacity",
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { onFullAtPercent(sliderValue.toInt()) },
                valueRange = 60f..100f,
                steps = 7
            )

            HorizontalDivider()

            Text("Server", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Address of the folder that contains buses.json. If it cannot be reached, " +
                    "the app shows the saved data.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Server address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { onSaveServerUrl(url) }) {
                Text("Save and refresh")
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live demo numbers", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Pretends the passenger counter is sending new numbers every few seconds.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Switch(
                    checked = settings.liveSimulation,
                    onCheckedChange = onLiveSimulation
                )
            }
        }
    }
}
