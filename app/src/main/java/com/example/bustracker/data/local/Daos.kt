package com.example.bustracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BusDao {
    @Query("SELECT * FROM buses ORDER BY route")
    fun observeBuses(): Flow<List<BusEntity>>

    @Query("SELECT * FROM buses")
    suspend fun getAll(): List<BusEntity>

    @Query("SELECT * FROM buses WHERE id = :busId")
    suspend fun getBus(busId: String): BusEntity?

    @Query("SELECT COUNT(*) FROM buses")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(buses: List<BusEntity>)

    @Query("UPDATE buses SET passengers = :passengers WHERE id = :busId")
    suspend fun setPassengers(busId: String, passengers: Int)
}

@Dao
interface FavouriteDao {
    @Query("SELECT busId FROM favourites")
    fun observeIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(favourite: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE busId = :busId")
    suspend fun remove(busId: String)
}

@Dao
interface CountEventDao {
    @Insert
    suspend fun insert(event: CountEventEntity)

    @Query("SELECT * FROM count_events WHERE busId = :busId ORDER BY timestamp DESC LIMIT 20")
    fun observeRecent(busId: String): Flow<List<CountEventEntity>>

    @Query("DELETE FROM count_events WHERE busId = :busId")
    suspend fun clear(busId: String)
}
