package com.smarttank.monitor.data.datasource

import com.smarttank.monitor.domain.model.PumpMode
import com.smarttank.monitor.domain.model.PumpState
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.domain.usecase.TankCalculator
import com.smarttank.monitor.model.TankState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SimulationDataSource(initialConfig: TankConfig = TankConfig()) {

    private var config = initialConfig
    private var currentLevelPercent = 75
    private var pumpState = PumpState.OFF
    private var pumpMode = PumpMode.AUTOMATIC

    private val _stateFlow = MutableStateFlow(createState("System Normal"))
    val stateFlow: StateFlow<TankState> = _stateFlow.asStateFlow()

    fun updateConfig(newConfig: TankConfig) {
        config = newConfig
        emitState("Config Updated")
    }

    fun setPumpState(state: PumpState, reason: String = "Manual Action") {
        pumpState = state
        emitState(reason)
    }

    fun setPumpMode(mode: PumpMode) {
        pumpMode = mode
        emitState("Mode set to ${mode.name}")
    }

    fun simulateRefill(): String {
        currentLevelPercent = (currentLevelPercent + 10).coerceAtMost(100)

        // Hysteresis check
        if (pumpMode == PumpMode.AUTOMATIC && TankCalculator.shouldStopPumpAuto(currentLevelPercent, config.highWaterThresholdPercent, pumpMode)) {
            pumpState = PumpState.OFF
            emitState("Tank Full - Auto Pump Shutdown")
            return "Tank Full - Auto Pump Shutdown"
        }

        emitState("Refilled +10%")
        return "Refilling Water Tank..."
    }

    fun simulateDrain(): String {
        currentLevelPercent = (currentLevelPercent - 10).coerceAtLeast(0)

        // Hysteresis check
        if (pumpMode == PumpMode.AUTOMATIC && TankCalculator.shouldStartPumpAuto(currentLevelPercent, config.lowWaterThresholdPercent, pumpMode)) {
            pumpState = PumpState.ON
            emitState("Low Level - Auto Pump Start")
            return "Low Level - Auto Pump Start"
        }

        val message = if (currentLevelPercent <= 15) "Warning: Critical Low Level!" else "Draining Water Tank..."
        emitState(message)
        return message
    }

    private fun createState(message: String): TankState {
        val volume = TankCalculator.calculateEstimatedVolumeLitres(currentLevelPercent, config.capacityLitres)
        val isPumpOn = pumpState == PumpState.ON
        val isAuto = pumpMode == PumpMode.AUTOMATIC

        return TankState(
            waterLevelPercentage = currentLevelPercent,
            currentVolumeLiters = volume,
            totalCapacityLiters = config.capacityLitres,
            waterTemperatureC = 24.5,
            waterTdsPpm = 145,
            isPumpOn = isPumpOn,
            isAutoRefillEnabled = isAuto,
            statusMessage = message
        )
    }

    private fun emitState(message: String) {
        _stateFlow.value = createState(message)
    }
}
