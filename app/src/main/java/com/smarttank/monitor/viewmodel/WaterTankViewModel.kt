package com.smarttank.monitor.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.smarttank.monitor.model.TankState

class WaterTankViewModel : ViewModel() {

    private val _tankState = MutableLiveData(TankState())
    val tankState: LiveData<TankState> get() = _tankState

    fun togglePump(isOn: Boolean) {
        val current = _tankState.value ?: return
        val message = if (isOn) "Pump Activated" else "Pump Stopped"
        _tankState.value = current.copy(isPumpOn = isOn, statusMessage = message)
    }

    fun toggleAutoRefill(isEnabled: Boolean) {
        val current = _tankState.value ?: return
        val message = if (isEnabled) "Auto-Refill Enabled" else "Auto-Refill Disabled"
        _tankState.value = current.copy(isAutoRefillEnabled = isEnabled, statusMessage = message)
    }

    fun simulateRefill() {
        val current = _tankState.value ?: return
        val newLevel = (current.waterLevelPercentage + 10).coerceAtMost(100)
        val newVolume = (current.totalCapacityLiters * (newLevel / 100.0))

        val autoStop = current.isAutoRefillEnabled && newLevel >= 100
        val isPumpStillOn = if (autoStop) false else current.isPumpOn
        val message = if (autoStop) "Tank Full - Auto Pump Shutdown" else "Refilling Water Tank..."

        _tankState.value = current.copy(
            waterLevelPercentage = newLevel,
            currentVolumeLiters = newVolume,
            isPumpOn = isPumpStillOn,
            statusMessage = message
        )
    }

    fun simulateDrain() {
        val current = _tankState.value ?: return
        val newLevel = (current.waterLevelPercentage - 10).coerceAtLeast(0)
        val newVolume = (current.totalCapacityLiters * (newLevel / 100.0))

        val message = if (newLevel <= 15) "Warning: Critical Low Water Level!" else "Draining Water Tank..."

        _tankState.value = current.copy(
            waterLevelPercentage = newLevel,
            currentVolumeLiters = newVolume,
            statusMessage = message
        )
    }
}
