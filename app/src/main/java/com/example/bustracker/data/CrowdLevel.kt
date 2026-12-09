package com.example.bustracker.data

/** How crowded a bus is. The text is always shown, so colour is never the only clue. */
enum class CrowdLevel(val label: String, val advice: String) {
    QUIET("Plenty of seats", "There should be seats free. A good bus to catch."),
    BUSY("Getting busy", "Seats are filling up. You may have to stand."),
    FULL("Almost full", "Very crowded. Think about waiting for the next bus.");

    companion object {
        /** [fullAtPercent] comes from the Settings screen (saved with DataStore). */
        fun from(passengers: Int, capacity: Int, fullAtPercent: Int): CrowdLevel {
            val percent = passengers * 100 / capacity.coerceAtLeast(1)
            return when {
                percent >= fullAtPercent -> FULL
                percent >= 50 -> BUSY
                else -> QUIET
            }
        }
    }
}
