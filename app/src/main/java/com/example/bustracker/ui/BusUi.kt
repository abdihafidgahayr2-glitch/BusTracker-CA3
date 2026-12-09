package com.example.bustracker.ui

import com.example.bustracker.data.CrowdLevel
import com.example.bustracker.data.local.BusEntity

/** A bus plus the extra things the screen needs to show it. */
data class BusUi(
    val bus: BusEntity,
    val isFavourite: Boolean,
    val level: CrowdLevel
) {
    /** 0f (empty) to 1f (full) */
    val occupancy: Float
        get() = (bus.passengers.toFloat() / bus.capacity.coerceAtLeast(1)).coerceIn(0f, 1f)
}
