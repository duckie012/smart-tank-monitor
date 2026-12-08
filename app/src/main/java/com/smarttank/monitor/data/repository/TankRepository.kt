package com.smarttank.monitor.data.repository

import androidx.lifecycle.LiveData
import com.smarttank.monitor.data.local.entity.AlertEntity
import com.smarttank.monitor.data.local.entity.PumpEventEntity
import com.smarttank.monitor.data.local.entity.ReadingEntity
import com.smarttank.monitor.domain.model.PumpMode
import com.smarttank.monitor.domain.model.PumpState
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.model.TankState
import kotlinx.coroutines.flow.StateFlow

interface TankRepository {
    val tankStateFlow: StateFlow<TankState>
    fun getConfig(): TankConfig
    suspend fun updateConfig(config: TankConfig): Result<Unit>

    fun togglePump(isOn: Boolean, reason: String = "Manual User Toggle")
    fun setPumpMode(mode: PumpMode)

    suspend fun calibrateEmptyTank(): Result<Double>

    fun simulateRefill()
    fun simulateDrain()

    // History & Alerts (Room DB)
    fun getRecentReadings(): LiveData<List<ReadingEntity>>
    fun getRecentPumpEvents(): LiveData<List<PumpEventEntity>>
    fun getRecentAlerts(): LiveData<List<AlertEntity>>

    suspend fun saveReading(reading: ReadingEntity)
    suspend fun logPumpEvent(action: String, mode: String, reason: String)
    suspend fun logAlert(title: String, message: String, severity: String)
}
