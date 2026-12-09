package com.example.bustracker.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bustracker.data.BusRepository
import com.example.bustracker.data.CrowdLevel
import com.example.bustracker.data.RefreshResult
import com.example.bustracker.data.SettingsRepository
import com.example.bustracker.data.local.CountEventEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "BusViewModel"

enum class BusFilter(val label: String) {
    ALL("All"),
    FAVOURITES("Favourites"),
    SPACE("Space available")
}

/** Everything the screens need, in one object. The screens only read it. */
data class BusUiState(
    val allBuses: List<BusUi> = emptyList(),
    val buses: List<BusUi> = emptyList(),
    val filter: BusFilter = BusFilter.ALL,
    val isRefreshing: Boolean = false,
    val message: String? = null,
    val driverBusId: String? = null
)

class BusViewModel(
    private val repository: BusRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val filter = MutableStateFlow(BusFilter.ALL)
    private val refreshing = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)
    private val chosenDriverBusId = MutableStateFlow<String?>(null)

    /** Buses from Room + favourites from Room + threshold from DataStore, joined into one list. */
    private val busUiList = combine(
        repository.buses,
        repository.favouriteIds,
        settingsRepository.settings
    ) { buses, favouriteIds, settings ->
        buses.map { bus ->
            BusUi(
                bus = bus,
                isFavourite = bus.id in favouriteIds,
                level = CrowdLevel.from(bus.passengers, bus.capacity, settings.fullAtPercent)
            )
        }
    }

    /** The driver's bus: the one chosen, or the first bus in the list. */
    private val driverBusId = combine(repository.buses, chosenDriverBusId) { buses, chosen ->
        chosen ?: buses.firstOrNull()?.id
    }.distinctUntilChanged()

    val uiState: StateFlow<BusUiState> = combine(
        busUiList, driverBusId, filter, refreshing, message
    ) { all, driverId, selectedFilter, isRefreshing, msg ->
        val visible = when (selectedFilter) {
            BusFilter.ALL -> all
            BusFilter.FAVOURITES -> all.filter { it.isFavourite }
            BusFilter.SPACE -> all.filter { it.level != CrowdLevel.FULL }
        }
        BusUiState(
            allBuses = all,
            buses = visible,
            filter = selectedFilter,
            isRefreshing = isRefreshing,
            message = msg,
            driverBusId = driverId
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BusUiState())

    @OptIn(ExperimentalCoroutinesApi::class)
    val driverEvents: StateFlow<List<CountEventEntity>> = driverBusId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.recentEvents(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        refresh()
        // Live demo: while the switch in Settings is on, the numbers change every few seconds.
        viewModelScope.launch {
            settingsRepository.settings.map { it.liveSimulation }.distinctUntilChanged().collectLatest { on ->
                Log.d(TAG, "Live simulation: $on")
                while (on) {
                    delay(3_000)
                    repository.simulateTick()
                }
            }
        }
    }

    fun setFilter(newFilter: BusFilter) {
        filter.value = newFilter
    }

    fun refresh() {
        viewModelScope.launch { refreshNow() }
    }

    private suspend fun refreshNow() {
        refreshing.value = true
        message.value = when (val result = repository.refresh()) {
            is RefreshResult.Online -> "Updated: ${result.count} buses from the server"
            is RefreshResult.Offline -> "Server not reachable, showing saved data"
        }
        refreshing.value = false
    }

    fun saveServerUrlAndRefresh(url: String) {
        viewModelScope.launch {
            settingsRepository.setServerUrl(url)
            refreshNow()
        }
    }

    fun dismissMessage() {
        message.value = null
    }

    fun toggleFavourite(bus: BusUi) {
        viewModelScope.launch { repository.toggleFavourite(bus.bus.id, bus.isFavourite) }
    }

    fun selectDriverBus(busId: String) {
        chosenDriverBusId.value = busId
    }

    fun changePassengers(delta: Int) {
        val busId = uiState.value.driverBusId ?: return
        viewModelScope.launch { repository.changePassengers(busId, delta) }
    }

    fun resetDriverBus() {
        val busId = uiState.value.driverBusId ?: return
        viewModelScope.launch { repository.resetBus(busId) }
    }
}
