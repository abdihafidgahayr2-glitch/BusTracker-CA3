package com.example.bustracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bustracker.data.CrowdLevel

/** Green, amber, red. Darker shades in light mode and lighter shades in dark mode keep the contrast good. */
@Composable
fun CrowdLevel.color(): Color {
    val darkMode = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return when (this) {
        CrowdLevel.QUIET -> if (darkMode) Color(0xFF7BD88F) else Color(0xFF1B7A33)
        CrowdLevel.BUSY -> if (darkMode) Color(0xFFFFC857) else Color(0xFF9A5B00)
        CrowdLevel.FULL -> if (darkMode) Color(0xFFFF8A80) else Color(0xFFB3261E)
    }
}

/** Small coloured label with the route number, for example "100". */
@Composable
fun RouteBadge(route: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = route,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/** A bar that slides to the new value and fades to the new colour (Animation topic). */
@Composable
fun CrowdBar(occupancy: Float, level: CrowdLevel, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(
        targetValue = occupancy,
        animationSpec = tween(durationMillis = 600),
        label = "occupancy"
    )
    val targetColor = level.color()
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 600),
        label = "crowdColor"
    )
    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp)),
        color = animatedColor,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
}

/** Round gauge drawn with Canvas. The arc grows when passengers board. */
@Composable
fun CrowdGauge(
    passengers: Int,
    capacity: Int,
    occupancy: Float,
    level: CrowdLevel,
    modifier: Modifier = Modifier
) {
    val sweep by animateFloatAsState(
        targetValue = occupancy * 270f,
        animationSpec = tween(durationMillis = 800),
        label = "sweep"
    )
    val targetColor = level.color()
    val gaugeColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 800),
        label = "gaugeColor"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .size(200.dp)
            .semantics { contentDescription = "$passengers of $capacity passengers. ${level.label}" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 22.dp.toPx()
            val inset = strokeWidth / 2
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = gaugeColor,
                startAngle = 135f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$passengers",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "of $capacity",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
