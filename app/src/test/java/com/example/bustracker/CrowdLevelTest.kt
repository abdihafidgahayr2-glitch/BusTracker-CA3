package com.example.bustracker

import com.example.bustracker.data.CrowdLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class CrowdLevelTest {

    @Test
    fun emptyBus_isQuiet() {
        assertEquals(CrowdLevel.QUIET, CrowdLevel.from(passengers = 5, capacity = 50, fullAtPercent = 80))
    }

    @Test
    fun halfFullBus_isBusy() {
        assertEquals(CrowdLevel.BUSY, CrowdLevel.from(passengers = 30, capacity = 50, fullAtPercent = 80))
    }

    @Test
    fun almostFullBus_isFull() {
        assertEquals(CrowdLevel.FULL, CrowdLevel.from(passengers = 45, capacity = 50, fullAtPercent = 80))
    }

    @Test
    fun lowerThreshold_marksFullEarlier() {
        assertEquals(CrowdLevel.FULL, CrowdLevel.from(passengers = 35, capacity = 50, fullAtPercent = 70))
    }
}
