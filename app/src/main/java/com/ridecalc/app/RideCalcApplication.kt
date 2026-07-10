package com.ridecalc.app

import android.app.Application
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class RideCalcApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: RideCalcApplication
            private set

        val dataStore = preferencesDataStore("ridecalc_settings")

        val coroutineScope = CoroutineScope(SupervisorJob())
    }
}