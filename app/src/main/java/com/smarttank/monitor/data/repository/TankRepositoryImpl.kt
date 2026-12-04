package com.smarttank.monitor.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.smarttank.monitor.data.datasource.SimulationDataSource
import com.smarttank.monitor.data.local.AppDatabase
import com.smarttank.monitor.data.local.entity.AlertEntity
import com.smarttank.monitor.data.local.entity.PumpEventEntity
import com.smarttank.monitor.data.local.entity.ReadingEntity
import com.smarttank.monitor.domain.model.PumpMode
import com.smarttank.monitor.domain.model.PumpState
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.model.TankState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TankRepositoryImpl(
    context: Context,
    private val simulationDataSource: SimulationDataSource = SimulationDataSource()
) : TankRepository {

    private val db = AppDatabase.getDatabase(context)
    private val scope = CoroutineScope(Dispatchers.IO)
    private var currentConfig = TankConfig()

    override val tankStateFlow: StateFlow<TankState> = simulationDataSource.stateFlow

    override fun getConfig(): TankConfig = currentConfig

    override fun updateConfig(config: TankConfig) {
        currentConfig = config
        simulationDataSource.updateConfig(config)
    }

    override fun togglePump(isOn: Boolean, reason: String) {
        val newState = if (isOn) PumpState.ON else PumpState.OFF
        simulationDataSource.setPumpState(newState, reason)

        scope.launch {
            logPumpEvent(if (isOn) "START" else "STOP", "MANUAL", reason)
        }
    }

    override fun setPumpMode(mode: PumpMode) {
        simulationDataSource.setPumpMode(mode)
    }

    override fun simulateRefill() {
        simulationDataSource.simulateRefill()
        scope.launch {
            val currentState = tankStateFlow.value
            saveReading(
                ReadingEntity(
                    distanceCm = 50.0,
                    waterLevelPercent = currentState.waterLevelPercentage,
                    volumeLitres = currentState.currentVolumeLiters,
                    source = if (currentConfig.isSimulationMode) "SIMULATION" else "HARDWARE"
                )
            )
        }
    }

    override fun simulateDrain() {
        simulationDataSource.simulateDrain()
        scope.launch {
            val currentState = tankStateFlow.value
            saveReading(
                ReadingEntity(
                    distanceCm = 150.0,
                    waterLevelPercent = currentState.waterLevelPercentage,
                    volumeLitres = currentState.currentVolumeLiters,
                    source = if (currentConfig.isSimulationMode) "SIMULATION" else "HARDWARE"
                )
            )
            if (currentState.waterLevelPercentage <= 15) {
                logAlert("Low Water Warning", "Tank water level is critically low (${currentState.waterLevelPercentage}%)", "WARNING")
            }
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
