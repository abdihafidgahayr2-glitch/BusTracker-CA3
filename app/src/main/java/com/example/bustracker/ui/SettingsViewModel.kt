package com.example.bustracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bustracker.data.AppSettings
import com.example.bustracker.data.DarkMode
import com.example.bustracker.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setDarkMode(mode: DarkMode) {
        viewModelScope.launch { settingsRepository.setDarkMode(mode) }
    }

    fun setFullAtPercent(percent: Int) {
        viewModelScope.launch { settingsRepository.setFullAtPercent(percent) }
    }

    fun setLiveSimulation(on: Boolean) {
        viewModelScope.launch { settingsRepository.setLiveSimulation(on) }
    }
}
