package com.example.bustracker.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bustracker.ui.BusFilter
import com.example.bustracker.ui.BusUi
import com.example.bustracker.ui.BusUiState
import com.example.bustracker.ui.components.BusCard

/**
 * Adaptive layout: on a phone this is just the list (tapping opens a detail screen).
 * On a wide screen (tablet) the list and the detail are shown side by side.
 */
@Composable
fun BusesRoute(
    state: BusUiState,
    widthSizeClass: WindowWidthSizeClass,
    onFilterSelected: (BusFilter) -> Unit,
    onRefresh: () -> Unit,
    onToggleFavourite: (BusUi) -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (widthSizeClass == WindowWidthSizeClass.Expanded) {
        var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
        val selectedBus = state.allBuses.firstOrNull { it.bus.id == selectedId } ?: state.allBuses.firstOrNull()

        Row(modifier = modifier.fillMaxSize()) {
            BusListScreen(
                state = state,
                selectedId = selectedBus?.bus?.id,
                onFilterSelected = onFilterSelected,
                onRefresh = onRefresh,
                onToggleFavourite = onToggleFavourite,
                onBusClick = { selectedId = it },
                modifier = Modifier.weight(0.45f)
            )
            Box(modifier = Modifier.weight(0.55f)) {
                if (selectedBus != null) {
                    BusDetailContent(
                        ui = selectedBus,
                        onToggleFavourite = { onToggleFavourite(selectedBus) }
                    )
                }
            }
        }
    } else {
        BusListScreen(
            state = state,
            selectedId = null,
            onFilterSelected = onFilterSelected,
            onRefresh = onRefresh,
            onToggleFavourite = onToggleFavourite,
            onBusClick = onOpenDetail,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusListScreen(
    state: BusUiState,
    selectedId: String?,
    onFilterSelected: (BusFilter) -> Unit,
    onRefresh: () -> Unit,
    onToggleFavourite: (BusUi) -> Unit,
    onBusClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Bus Tracker") },
            actions = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh buses")
                }
            }
        )
        if (state.isRefreshing) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BusFilter.entries.forEach { option ->
                FilterChip(
                    selected = state.filter == option,
                    onClick = { onFilterSelected(option) },
                    label = { Text(option.label) }
                )
            }
        }

        if (state.buses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (state.filter == BusFilter.FAVOURITES) {
                        "No favourites yet. Tap the heart on a bus to save it."
                    } else {
                        "No buses to show."
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = state.buses, key = { it.bus.id }) { ui ->
                    BusCard(
                        ui = ui,
                        selected = ui.bus.id == selectedId,
                        onClick = { onBusClick(ui.bus.id) },
                        onToggleFavourite = { onToggleFavourite(ui) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}
