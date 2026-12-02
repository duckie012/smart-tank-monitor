package com.smarttank.monitor.model

enum class WaterStatus {
    OPTIMAL,
    LOW,
    CRITICAL_LOW,
    FULL
}

data class TankState(
    val waterLevelPercentage: Int = 75,
    val currentVolumeLiters: Double = 750.0,
    val totalCapacityLiters: Double = 1000.0,
    val waterTemperatureC: Double = 24.5,
    val waterTdsPpm: Int = 145,
    val isPumpOn: Boolean = false,
    val isAutoRefillEnabled: Boolean = true,
    val statusMessage: String = "System Normal"
) {
    val waterStatus: WaterStatus
        get() = when {
            waterLevelPercentage >= 95 -> WaterStatus.FULL
            waterLevelPercentage <= 15 -> WaterStatus.CRITICAL_LOW
            waterLevelPercentage <= 30 -> WaterStatus.LOW
            else -> WaterStatus.OPTIMAL
        }
}
