package com.smarttank.monitor.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.smarttank.monitor.data.local.entity.AlertEntity
import com.smarttank.monitor.data.local.entity.PumpEventEntity
import com.smarttank.monitor.data.local.entity.ReadingEntity
import com.smarttank.monitor.data.repository.TankRepository
import com.smarttank.monitor.data.repository.TankRepositoryImpl
import com.smarttank.monitor.domain.model.PumpMode
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.model.TankState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WaterTankViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TankRepository = TankRepositoryImpl(application)

    val tankState: LiveData<TankState> = repository.tankStateFlow.asLiveData()

    private val _configFlow = MutableStateFlow(repository.getConfig())
    val configFlow: StateFlow<TankConfig> = _configFlow

    val recentReadings: LiveData<List<ReadingEntity>> = repository.getRecentReadings()
    val recentPumpEvents: LiveData<List<PumpEventEntity>> = repository.getRecentPumpEvents()
    val recentAlerts: LiveData<List<AlertEntity>> = repository.getRecentAlerts()

    fun getConfig(): TankConfig = repository.getConfig()

    fun updateConfig(config: TankConfig, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = repository.updateConfig(config)
            _configFlow.value = config
            if (result.isSuccess) {
                onResult(true, null)
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to update config")
            }
        }
    }

    fun togglePump(isOn: Boolean) {
        repository.togglePump(isOn)
    }

    fun setPumpMode(mode: PumpMode) {
        repository.setPumpMode(mode)
    }

    fun toggleAutoRefill(isEnabled: Boolean) {
        val mode = if (isEnabled) PumpMode.AUTOMATIC else PumpMode.MANUAL
        repository.setPumpMode(mode)
    }

    fun calibrateEmptyTank(onResult: (Boolean, Double?, String?) -> Unit) {
        viewModelScope.launch {
            val result = repository.calibrateEmptyTank()
            if (result.isSuccess) {
                _configFlow.value = repository.getConfig()
                onResult(true, result.getOrNull(), null)
            } else {
                onResult(false, null, result.exceptionOrNull()?.message ?: "Calibration failed")
            }
        }
    }

    fun simulateRefill() {
        repository.simulateRefill()
    }

    fun simulateDrain() {
        repository.simulateDrain()
    }
}
