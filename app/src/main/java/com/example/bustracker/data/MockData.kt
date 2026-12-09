package com.example.bustracker.data

import com.example.bustracker.data.local.BusEntity

/** Demo data used when the server cannot be reached. It stands in for the Bus Tracker passenger counter. */
object MockData {
    val buses: List<BusEntity> = listOf(
        BusEntity(
            id = "b1", route = "100", destination = "Drogheda", nextStop = "Dundalk Bus Station",
            etaMinutes = 4, capacity = 50, passengers = 18, imageUrl = "https://picsum.photos/seed/bustracker1/600/360"
        ),
        BusEntity(
            id = "b2", route = "101", destination = "Dublin Airport", nextStop = "Castlebellingham",
            etaMinutes = 9, capacity = 52, passengers = 44, imageUrl = "https://picsum.photos/seed/bustracker2/600/360"
        ),
        BusEntity(
            id = "b3", route = "168", destination = "Dundalk Town Loop", nextStop = "Dundalk Retail Park",
            etaMinutes = 12, capacity = 40, passengers = 36, imageUrl = "https://picsum.photos/seed/bustracker3/600/360"
        ),
        BusEntity(
            id = "b4", route = "DK1", destination = "DkIT Campus", nextStop = "Dundalk Bus Station",
            etaMinutes = 6, capacity = 35, passengers = 14, imageUrl = "https://picsum.photos/seed/bustracker4/600/360"
        ),
        BusEntity(
            id = "b5", route = "DK2", destination = "Blackrock", nextStop = "Clanbrassil Street",
            etaMinutes = 15, capacity = 35, passengers = 29, imageUrl = "https://picsum.photos/seed/bustracker5/600/360"
        ),
        BusEntity(
            id = "b6", route = "X1", destination = "Newry", nextStop = "Dundalk Bus Station",
            etaMinutes = 21, capacity = 48, passengers = 9, imageUrl = "https://picsum.photos/seed/bustracker6/600/360"
        )
    )
}
