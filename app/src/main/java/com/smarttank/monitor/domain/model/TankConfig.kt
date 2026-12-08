package com.smarttank.monitor.domain.model

data class TankConfig(
    val tankName: String = "Main Tank",
    val capacityLitres: Double = 1000.0,
    val emptyDistanceCm: Double = 200.0,
    val fullDistanceCm: Double = 20.0,
    val pumpStartPercent: Int = 30,
    val pumpStopPercent: Int = 95,
    val esp32BaseUrl: String = "http://192.168.1.100",
    val isSimulationMode: Boolean = true
) {
    val isValid: Boolean
        get() = tankName.isNotBlank() &&
                capacityLitres > 0 &&
                emptyDistanceCm > fullDistanceCm &&
                emptyDistanceCm > 0 &&
                fullDistanceCm >= 0 &&
                pumpStartPercent in 1..99 &&
                pumpStopPercent in 1..100 &&
                pumpStartPercent < pumpStopPercent
}
