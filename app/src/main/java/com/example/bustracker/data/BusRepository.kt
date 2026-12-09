package com.example.bustracker.data

import android.util.Log
import com.example.bustracker.data.local.BusDao
import com.example.bustracker.data.local.BusEntity
import com.example.bustracker.data.local.CountEventDao
import com.example.bustracker.data.local.CountEventEntity
import com.example.bustracker.data.local.FavouriteDao
import com.example.bustracker.data.local.FavouriteEntity
import com.example.bustracker.data.remote.BusApi
import com.example.bustracker.data.remote.toEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

private const val TAG = "BusRepository"

sealed interface RefreshResult {
    data class Online(val count: Int) : RefreshResult
    data class Offline(val reason: String) : RefreshResult
}

/**
 * The only class that knows where the data comes from:
 * the internet (Retrofit) or the phone (Room). The screens never talk to Retrofit or Room directly.
 */
class BusRepository(
    private val busDao: BusDao,
    private val favouriteDao: FavouriteDao,
    private val countEventDao: CountEventDao,
    private val settingsRepository: SettingsRepository
) {
    val buses: Flow<List<BusEntity>> = busDao.observeBuses()
    val favouriteIds: Flow<List<String>> = favouriteDao.observeIds()

    fun recentEvents(busId: String): Flow<List<CountEventEntity>> = countEventDao.observeRecent(busId)

    /** Try the server first. If that fails, keep the saved data (or use the demo data on first run). */
    suspend fun refresh(): RefreshResult {
        val url = settingsRepository.settings.first().serverUrl
        return try {
            val remote = BusApi.create(url).getBuses()
            busDao.upsertAll(remote.map { it.toEntity() })
            Log.d(TAG, "Loaded ${remote.size} buses from $url")
            RefreshResult.Online(remote.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Could not load buses from $url: ${e.message}")
            if (busDao.count() == 0) {
                busDao.upsertAll(MockData.buses)
                Log.d(TAG, "Saved ${MockData.buses.size} demo buses")
            }
            RefreshResult.Offline(e.message ?: "Server not reachable")
        }
    }

    suspend fun toggleFavourite(busId: String, isFavouriteNow: Boolean) {
        if (isFavouriteNow) favouriteDao.remove(busId) else favouriteDao.add(FavouriteEntity(busId))
        Log.d(TAG, "Favourite $busId -> ${!isFavouriteNow}")
    }

    /** Driver mode: +1 when a passenger boards, -1 when one leaves. The count stays between 0 and capacity. */
    suspend fun changePassengers(busId: String, delta: Int) {
        val bus = busDao.getBus(busId) ?: return
        val newTotal = (bus.passengers + delta).coerceIn(0, bus.capacity)
        if (newTotal == bus.passengers) return
        busDao.setPassengers(busId, newTotal)
        countEventDao.insert(
            CountEventEntity(
                busId = busId,
                delta = newTotal - bus.passengers,
                total = newTotal,
                timestamp = System.currentTimeMillis()
            )
        )
        Log.d(TAG, "Bus $busId passengers: ${bus.passengers} -> $newTotal")
    }

    suspend fun resetBus(busId: String) {
        busDao.setPassengers(busId, 0)
        countEventDao.clear(busId)
        Log.d(TAG, "Bus $busId reset")
    }

    /** Pretends the camera counter sent new numbers (used for the live demo). */
    suspend fun simulateTick() {
        busDao.getAll().forEach { bus ->
            val newTotal = (bus.passengers + Random.nextInt(-3, 4)).coerceIn(0, bus.capacity)
            if (newTotal != bus.passengers) busDao.setPassengers(bus.id, newTotal)
        }
    }
}
