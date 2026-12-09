package com.example.bustracker.data

import android.content.Context
import com.example.bustracker.data.local.BusDatabase

/** Manual dependency injection: creates the objects the app needs, once. */
class AppContainer(context: Context) {
    private val database = BusDatabase.create(context)

    val settingsRepository = SettingsRepository(context.settingsDataStore)

    val busRepository = BusRepository(
        busDao = database.busDao(),
        favouriteDao = database.favouriteDao(),
        countEventDao = database.countEventDao(),
        settingsRepository = settingsRepository
    )
}
