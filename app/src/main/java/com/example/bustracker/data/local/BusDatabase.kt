package com.example.bustracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BusEntity::class, FavouriteEntity::class, CountEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BusDatabase : RoomDatabase() {
    abstract fun busDao(): BusDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun countEventDao(): CountEventDao

    companion object {
        fun create(context: Context): BusDatabase =
            Room.databaseBuilder(context, BusDatabase::class.java, "bus_tracker.db").build()
    }
}
