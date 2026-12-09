package com.example.bustracker.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bustracker.BusTrackerApplication

/** Tells Android how to build our ViewModels (they need a repository). */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val container = busTrackerApplication().container
            BusViewModel(container.busRepository, container.settingsRepository)
        }
        initializer {
            SettingsViewModel(busTrackerApplication().container.settingsRepository)
        }
    }
}

private fun CreationExtras.busTrackerApplication(): BusTrackerApplication =
    this[APPLICATION_KEY] as BusTrackerApplication
