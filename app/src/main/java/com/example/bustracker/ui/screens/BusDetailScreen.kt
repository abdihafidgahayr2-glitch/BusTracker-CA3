package com.example.bustracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.bustracker.R
import com.example.bustracker.ui.BusUi
import com.example.bustracker.ui.components.CrowdGauge
import com.example.bustracker.ui.components.RouteBadge
import com.example.bustracker.ui.components.color

/** Detail screen used on phones (has a back arrow). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusDetailScreen(
    ui: BusUi?,
    onBack: () -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(if (ui != null) "Route ${ui.bus.route}" else "Bus") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
        if (ui == null) {
            Text(
                text = "This bus could not be found.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            BusDetailContent(ui = ui, onToggleFavourite = onToggleFavourite)
        }
    }
}

/** The detail content. It is also reused as the right-hand pane on tablets. */
@Composable
fun BusDetailContent(
    ui: BusUi,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = ui.bus.imageUrl,
            contentDescription = "Photo for route ${ui.bus.route}",
            placeholder = painterResource(R.drawable.bus_placeholder),
            error = painterResource(R.drawable.bus_placeholder),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RouteBadge(route = ui.bus.route)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = ui.bus.destination,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        CrowdGauge(
            passengers = ui.bus.passengers,
            capacity = ui.bus.capacity,
            occupancy = ui.occupancy,
            level = ui.level
        )

        Text(
            text = ui.level.label,
            style = MaterialTheme.typography.titleLarge,
            color = ui.level.color(),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = ui.level.advice,
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider()
        InfoRow(label = "Next stop", value = ui.bus.nextStop)
        InfoRow(label = "Arrives in", value = "${ui.bus.etaMinutes} min")
        InfoRow(label = "Seats and standing room", value = "${ui.bus.capacity}")
        HorizontalDivider()

        FilledTonalButton(onClick = onToggleFavourite) {
            Icon(
                imageVector = if (ui.isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (ui.isFavourite) "Saved to favourites" else "Save to favourites")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}
