package com.smarttank.monitor.data.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import com.smarttank.monitor.data.datasource.SimulationDataSource
import com.smarttank.monitor.data.local.AppDatabase
import com.smarttank.monitor.data.local.TankPreferences
import com.smarttank.monitor.data.local.entity.AlertEntity
import com.smarttank.monitor.data.local.entity.PumpEventEntity
import com.smarttank.monitor.data.local.entity.ReadingEntity
import com.smarttank.monitor.data.network.Esp32NetworkClient
import com.smarttank.monitor.data.network.api.Esp32ApiService
import com.smarttank.monitor.data.network.model.Esp32ModeRequest
import com.smarttank.monitor.data.network.model.Esp32PumpRequest
import com.smarttank.monitor.data.network.model.Esp32SettingsRequest
import com.smarttank.monitor.domain.model.PumpMode
import com.smarttank.monitor.domain.model.PumpState
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.domain.usecase.TankCalculator
import com.smarttank.monitor.model.TankState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TankRepositoryImpl(
    context: Context,
    private val simulationDataSource: SimulationDataSource = SimulationDataSource()
) : TankRepository {

    private val tag = "TankRepositoryImpl"
    private val db = AppDatabase.getDatabase(context)
    private val preferences = TankPreferences(context)
    private val scope = CoroutineScope(Dispatchers.IO)

    private var currentConfig = preferences.getConfig()
    private val _tankStateFlow = MutableStateFlow(simulationDataSource.stateFlow.value)
    override val tankStateFlow: StateFlow<TankState> = _tankStateFlow.asStateFlow()

    private var apiService: Esp32ApiService = Esp32NetworkClient.createService(currentConfig.esp32BaseUrl)
    private var pollingJob: Job? = null

    init {
        simulationDataSource.updateConfig(currentConfig)
        if (!currentConfig.isSimulationMode) {
            startHardwarePolling()
        } else {
            scope.launch {
                simulationDataSource.stateFlow.collect { state ->
                    if (currentConfig.isSimulationMode) {
                        _tankStateFlow.value = state
                    }
                }
            }
        }
    }

    override fun getConfig(): TankConfig = currentConfig

    override suspend fun updateConfig(config: TankConfig): Result<Unit> = withContext(Dispatchers.IO) {
        currentConfig = config
        preferences.saveConfig(config)
        simulationDataSource.updateConfig(config)
        apiService = Esp32NetworkClient.createService(config.esp32BaseUrl)

        if (config.isSimulationMode) {
            stopHardwarePolling()
            Result.success(Unit)
        } else {
            startHardwarePolling()
            // Sync settings to ESP32
            try {
                val request = Esp32SettingsRequest(
                    tankName = config.tankName,
                    capacityLitres = config.capacityLitres,
                    emptyDistanceCm = config.emptyDistanceCm,
                    fullDistanceCm = config.fullDistanceCm,
                    pumpStartPercent = config.pumpStartPercent,
                    pumpStopPercent = config.pumpStopPercent
                )
                val response = apiService.updateSettings(request)
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("ESP32 rejected settings: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(tag, "Failed to sync settings with ESP32", e)
                Result.failure(e)
            }
        }
    }

    override fun togglePump(isOn: Boolean, reason: String) {
        if (currentConfig.isSimulationMode) {
            val newState = if (isOn) PumpState.ON else PumpState.OFF
            simulationDataSource.setPumpState(newState, reason)
            scope.launch {
                logPumpEvent(if (isOn) "START" else "STOP", "MANUAL", reason)
            }
        } else {
            scope.launch {
                try {
                    val action = if (isOn) "START" else "STOP"
                    val response = apiService.controlPump(Esp32PumpRequest(action = action))
                    if (response.isSuccessful) {
                        logPumpEvent(action, "MANUAL", reason)
                    } else {
                        logAlert("Pump Control Error", "ESP32 rejected pump command: ${response.code()}", "WARNING")
                    }
                } catch (e: Exception) {
                    Log.e(tag, "Failed to control pump via HTTP", e)
                    logAlert("ESP32 Unreachable", "Could not connect to ESP32 at ${currentConfig.esp32BaseUrl}", "ERROR")
                }
            }
        }
    }

    override fun setPumpMode(mode: PumpMode) {
        if (currentConfig.isSimulationMode) {
            simulationDataSource.setPumpMode(mode)
        } else {
            scope.launch {
                try {
                    val modeStr = mode.name
                    val response = apiService.setMode(Esp32ModeRequest(mode = modeStr))
                    if (!response.isSuccessful) {
                        Log.w(tag, "ESP32 mode set failed: ${response.code()}")
                    }
                } catch (e: Exception) {
                    Log.e(tag, "Failed to set pump mode via HTTP", e)
                }
            }
        }
    }

    override suspend fun calibrateEmptyTank(): Result<Double> = withContext(Dispatchers.IO) {
        if (currentConfig.isSimulationMode) {
            // Simulate calibration
            delay(1000)
            val newEmpty = 210.0
            updateConfig(currentConfig.copy(emptyDistanceCm = newEmpty))
            Result.success(newEmpty)
        } else {
            try {
                val response = apiService.calibrateEmptyTank()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val calibrated = body.calibratedDistanceCm ?: currentConfig.emptyDistanceCm
                    updateConfig(currentConfig.copy(emptyDistanceCm = calibrated))
                    Result.success(calibrated)
                } else {
                    Result.failure(Exception("Calibration failed: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e(tag, "Calibration HTTP error", e)
                Result.failure(e)
            }
        }
    }

    override fun simulateRefill() {
        if (currentConfig.isSimulationMode) {
            simulationDataSource.simulateRefill()
            recordCurrentReading("SIMULATION")
        }
    }

    override fun simulateDrain() {
        if (currentConfig.isSimulationMode) {
            simulationDataSource.simulateDrain()
            recordCurrentReading("SIMULATION")
            val state = _tankStateFlow.value
            if (state.waterLevelPercentage <= 15) {
                scope.launch {
                    logAlert("Low Water Warning", "Tank water level critically low (${state.waterLevelPercentage}%)", "WARNING")
                }
            }
        }
    }

    private fun startHardwarePolling() {
        stopHardwarePolling()
        pollingJob = scope.launch {
            while (!currentConfig.isSimulationMode) {
                try {
                    val response = apiService.getStatus()
                    if (response.isSuccessful && response.body() != null) {
                        val status = response.body()!!
                        if (status.sensorValid) {
                            val percentage = status.waterPercentage.coerceIn(0, 100)
                            val volume = status.volumeLitres.coerceAtLeast(0.0)
                            val isPumpOn = status.pumpState.equals("ON", ignoreCase = true)
                            val isAuto = status.pumpMode.equals("AUTOMATIC", ignoreCase = true)

                            val tankState = TankState(
                                waterLevelPercentage = percentage,
                                currentVolumeLiters = volume,
                                totalCapacityLiters = currentConfig.capacityLitres,
                                waterTemperatureC = 25.0,
                                waterTdsPpm = 150,
                                isPumpOn = isPumpOn,
                                isAutoRefillEnabled = isAuto,
                                statusMessage = status.statusMessage
                            )
                            _tankStateFlow.value = tankState

                            saveReading(
                                ReadingEntity(
                                    distanceCm = status.distanceCm,
                                    waterLevelPercent = percentage,
                                    volumeLitres = volume,
                                    source = "HARDWARE"
                                )
                            )
                        } else {
                            _tankStateFlow.value = _tankStateFlow.value.copy(
                                statusMessage = "Warning: HC-SR04 Sensor Invalid / Out of Range"
                            )
                        }
                    } else {
                        _tankStateFlow.value = _tankStateFlow.value.copy(
                            statusMessage = "ESP32 Offline (HTTP ${response.code()})"
                        )
                    }
                } catch (e: Exception) {
                    Log.w(tag, "Polling ESP32 failed: ${e.message}")
                    _tankStateFlow.value = _tankStateFlow.value.copy(
                        statusMessage = "Connecting to ESP32..."
                    )
                }
                delay(3000) // Poll every 3 seconds
            }
        }
    }

    private fun stopHardwarePolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun recordCurrentReading(source: String) {
        scope.launch {
            val state = _tankStateFlow.value
            saveReading(
                ReadingEntity(
                    distanceCm = currentConfig.emptyDistanceCm - ((state.waterLevelPercentage / 100.0) * (currentConfig.emptyDistanceCm - currentConfig.fullDistanceCm)),
                    waterLevelPercent = state.waterLevelPercentage,
                    volumeLitres = state.currentVolumeLiters,
                    source = source
                )
            )
        }
    }

    override fun getRecentReadings(): LiveData<List<ReadingEntity>> = db.readingDao().getRecentReadings()

    override fun getRecentPumpEvents(): LiveData<List<PumpEventEntity>> = db.pumpEventDao().getRecentEvents()

    override fun getRecentAlerts(): LiveData<List<AlertEntity>> = db.alertDao().getRecentAlerts()

    override suspend fun saveReading(reading: ReadingEntity) {
        db.readingDao().insertReading(reading)
    }

    override suspend fun logPumpEvent(action: String, mode: String, reason: String) {
        db.pumpEventDao().insertEvent(PumpEventEntity(action = action, mode = mode, reason = reason))
    }

    override suspend fun logAlert(title: String, message: String, severity: String) {
        db.alertDao().insertAlert(AlertEntity(title = title, message = message, severity = severity))
    }
}
