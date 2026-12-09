package com.example.bustracker.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bustracker.data.CrowdLevel
import com.example.bustracker.data.local.CountEventEntity
import com.example.bustracker.ui.BusUiState
import com.example.bustracker.ui.components.CrowdGauge
import com.example.bustracker.ui.components.color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The driver taps + when a passenger boards and - when one leaves. Passengers see the result live. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverScreen(
    state: BusUiState,
    events: List<CountEventEntity>,
    onSelectBus: (String) -> Unit,
    onChange: (Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val current = state.allBuses.firstOrNull { it.bus.id == state.driverBusId }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Driver mode") })

        if (current == null) {
            Text(text = "No buses loaded yet.", modifier = Modifier.padding(16.dp))
            return@Column
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Choose your bus", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.allBuses.forEach { option ->
                        FilterChip(
                            selected = option.bus.id == current.bus.id,
                            onClick = { onSelectBus(option.bus.id) },
                            label = { Text("Route ${option.bus.route}") }
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Route ${current.bus.route} to ${current.bus.destination}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        CrowdGauge(
                            passengers = current.bus.passengers,
                            capacity = current.bus.capacity,
                            occupancy = current.occupancy,
                            level = current.level
                        )
                        Text(
                            text = current.level.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = current.level.color(),
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(32.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                FilledTonalIconButton(
                                    onClick = { onChange(-1) },
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "A passenger left the bus")
                                }
                                Text("Left", modifier = Modifier.padding(top = 4.dp))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                FilledIconButton(
                                    onClick = { onChange(1) },
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "A passenger boarded the bus")
                                }
                                Text("Boarded", modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                        if (current.level == CrowdLevel.FULL) {
                            Text(
                                text = "Bus is almost full. Passengers can see this.",
                                color = current.level.color(),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent activity", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onReset) { Text("Reset bus") }
                }
            }

            if (events.isEmpty()) {
                item {
                    Text(
                        text = "Nothing yet. Tap Boarded or Left.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                items(items = events, key = { it.id }) { event ->
                    ListItem(
                        headlineContent = {
                            Text(if (event.delta > 0) "+${event.delta} boarded" else "${event.delta} left")
                        },
                        supportingContent = {
                            Text("Total ${event.total} at ${formatTime(event.timestamp)}")
                        },
                        leadingContent = {
                            Icon(
                                imageVector = if (event.delta > 0) Icons.Filled.Add else Icons.Filled.Remove,
                                contentDescription = null
                            )
                        }
                    )
                }
            }
        }
    }
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
