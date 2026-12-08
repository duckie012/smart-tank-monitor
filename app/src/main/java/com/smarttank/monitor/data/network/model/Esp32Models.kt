package com.smarttank.monitor.data.network.model

import com.google.gson.annotations.SerializedName

data class Esp32StatusResponse(
    @SerializedName("distance_cm") val distanceCm: Double = 0.0,
    @SerializedName("water_level_cm") val waterLevelCm: Double = 0.0,
    @SerializedName(value = "percentage", alternate = ["water_percentage"]) val waterPercentage: Int = 0,
    @SerializedName("volume_litres") val volumeLitres: Double = 0.0,
    @SerializedName("pump_state") val pumpState: String = "OFF",
    @SerializedName("pump_mode") val pumpMode: String = "AUTOMATIC",
    @SerializedName("sensor_valid") val sensorValid: Boolean = false,
    @SerializedName("device_uptime_sec") val deviceUptimeSec: Long = 0L,
    @SerializedName("status_message") val statusMessage: String = "Normal"
)

data class Esp32SettingsResponse(
    @SerializedName("tank_name") val tankName: String = "Main Tank",
    @SerializedName("capacity_litres") val capacityLitres: Double = 1000.0,
    @SerializedName("empty_distance_cm") val emptyDistanceCm: Double = 200.0,
    @SerializedName("full_distance_cm") val fullDistanceCm: Double = 20.0,
    @SerializedName(value = "pump_start_percent", alternate = ["low_threshold_percent"]) val pumpStartPercent: Int = 30,
    @SerializedName(value = "pump_stop_percent", alternate = ["high_threshold_percent"]) val pumpStopPercent: Int = 95
)

data class Esp32SettingsRequest(
    @SerializedName("tank_name") val tankName: String,
    @SerializedName("capacity_litres") val capacityLitres: Double,
    @SerializedName("empty_distance_cm") val emptyDistanceCm: Double,
    @SerializedName("full_distance_cm") val fullDistanceCm: Double,
    @SerializedName("pump_start_percent") val pumpStartPercent: Int,
    @SerializedName("pump_stop_percent") val pumpStopPercent: Int
)

data class Esp32PumpRequest(
    @SerializedName("action") val action: String, // "START" or "STOP"
    @SerializedName("request_id") val requestId: String = System.currentTimeMillis().toString()
)

data class Esp32ModeRequest(
    @SerializedName("mode") val mode: String // "AUTOMATIC" or "MANUAL"
)

data class Esp32ActionResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("calibrated_distance_cm") val calibratedDistanceCm: Double? = null
)
