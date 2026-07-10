package com.ridecalc.app

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.MutableStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RideCalcRepository constructor(
    private val context: Context
) {

    private val dataStore = context.preferencesDataStore("ridecalc_settings")

    private val MIN_PER_KM_KEY = floatPreferencesKey("min_per_km")
    private val COST_PER_KM_KEY = floatPreferencesKey("cost_per_km")
    private val COST_PER_MIN_KEY = floatPreferencesKey("cost_per_min")
    private val FIXED_COST_KEY = floatPreferencesKey("fixed_cost")
    private val OVERLAY_ENABLED_KEY = booleanPreferencesKey("overlay_enabled")
    private val SHOW_OVER_DIDI_KEY = booleanPreferencesKey("show_over_didi")

    val minPerKm = MutableStateFlow(35f)
    val costPerKm = MutableStateFlow(12f)
    val costPerMin = MutableStateFlow(2.5f)
    val fixedCost = MutableStateFlow(50f)
    val overlayEnabled = MutableStateFlow(true)
    val showOverDiDi = MutableStateFlow(true)

    init {
        loadSettings()
    }

    private fun loadSettings() {
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            val prefs = dataStore.data.first()
            minPerKm.value = prefs[MIN_PER_KM_KEY] ?: 35f
            costPerKm.value = prefs[COST_PER_KM_KEY] ?: 12f
            costPerMin.value = prefs[COST_PER_MIN_KEY] ?: 2.5f
            fixedCost.value = prefs[FIXED_COST_KEY] ?: 50f
            overlayEnabled.value = prefs[OVERLAY_ENABLED_KEY] ?: true
            showOverDiDi.value = prefs[SHOW_OVER_DIDI_KEY] ?: true
        }
    }

    suspend fun setMinPerKm(value: Float) {
        dataStore.edit { it[MIN_PER_KM_KEY] = value }
        minPerKm.value = value
    }

    suspend fun setCostPerKm(value: Float) {
        dataStore.edit { it[COST_PER_KM_KEY] = value }
        costPerKm.value = value
    }

    suspend fun setCostPerMin(value: Float) {
        dataStore.edit { it[COST_PER_MIN_KEY] = value }
        costPerMin.value = value
    }

    suspend fun setFixedCost(value: Float) {
        dataStore.edit { it[FIXED_COST_KEY] = value }
        fixedCost.value = value
    }

    suspend fun setOverlayEnabled(value: Boolean) {
        dataStore.edit { it[OVERLAY_ENABLED_KEY] = value }
        overlayEnabled.value = value
    }

    suspend fun setShowOverDiDi(value: Boolean) {
        dataStore.edit { it[SHOW_OVER_DIDI_KEY] = value }
        showOverDiDi.value = value
    }

    data class CalculationResult(
        val isProfitable: Boolean,
        val netEarnings: Float,
        val earningsPerHour: Float,
        val earningsPerKm: Float
    )

    fun calculate(tripAmount: Float, km: Float, minutes: Float): CalculationResult {
        val cost = (km * costPerKm.value) + (minutes / 60 * costPerMin.value) + fixedCost.value
        val netEarnings = tripAmount - cost
        val hours = minutes / 60
        val earningsPerHour = if (hours > 0) netEarnings / hours else 0f
        val earningsPerKm = if (km > 0) netEarnings / km else 0f
        val minPerKmRequired = tripAmount / km
        val isProfitable = minPerKmRequired >= minPerKm.value && earningsPerHour >= 500f

        return CalculationResult(isProfitable, netEarnings, earningsPerHour, earningsPerKm)
    }
}