package com.example.bustracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A bus. This table is the local copy (cache) of what the server sends. */
@Entity(tableName = "buses")
data class BusEntity(
    @PrimaryKey val id: String,
    val route: String,
    val destination: String,
    val nextStop: String,
    val etaMinutes: Int,
    val capacity: Int,
    val passengers: Int,
    val imageUrl: String
)

/** A bus the passenger has saved. */
@Entity(tableName = "favourites")
data class FavouriteEntity(
    @PrimaryKey val busId: String
)

/** One boarding / leaving event logged in Driver mode. */
@Entity(tableName = "count_events")
data class CountEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val busId: String,
    val delta: Int,
    val total: Int,
    val timestamp: Long
)
