package com.example.bustracker

import android.app.Application
import android.util.Log
import com.example.bustracker.data.AppContainer

class BusTrackerApplication : Application() {

    /** Created once when the app starts (manual dependency injection). */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        Log.d("BusTrackerApp", "Application started")
        container = AppContainer(this)
    }
}
