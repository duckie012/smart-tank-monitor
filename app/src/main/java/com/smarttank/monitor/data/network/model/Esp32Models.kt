package com.smarttank.monitor.data.network.model

import com.google.gson.annotations.SerializedName

data class Esp32StatusResponse(
    @SerializedName("distance_cm") val distanceCm: Double,
    @SerializedName("water_percentage") val waterPercentage: Int,
    @SerializedName("volume_litres") val volumeLitres: Double,
    @SerializedName("pump_state") val pumpState: String, // "ON", "OFF", "UNKNOWN"
    @SerializedName("pump_mode") val pumpMode: String,   // "AUTOMATIC", "MANUAL"
    @SerializedName("sensor_valid") val sensorValid: Boolean,
    @SerializedName("device_uptime_sec") val deviceUptimeSec: Long,
    @SerializedName("status_message") val statusMessage: String
)

data class Esp32SettingsResponse(
    @SerializedName("tank_name") val tankName: String,
    @SerializedName("capacity_litres") val capacityLitres: Double,
    @SerializedName("empty_distance_cm") val emptyDistanceCm: Double,
    @SerializedName("full_distance_cm") val fullDistanceCm: Double,
    @SerializedName("low_threshold_percent") val lowThresholdPercent: Int,
    @SerializedName("high_threshold_percent") val highThresholdPercent: Int
)

data class Esp32PumpRequest(
    @SerializedName("action") val action: String, // "START" or "STOP"
    @SerializedName("request_id") val requestId: String = System.currentTimeMillis().toString()
)

data class Esp32ModeRequest(
    @SerializedName("mode") val mode: String // "AUTOMATIC" or "MANUAL"
)

data class Esp32SettingsRequest(
    @SerializedName("empty_distance_cm") val emptyDistanceCm: Double,
    @SerializedName("full_distance_cm") val fullDistanceCm: Double,
    @SerializedName("low_threshold_percent") val lowThresholdPercent: Int,
    @SerializedName("high_threshold_percent") val highThresholdPercent: Int
)

data class Esp32ActionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)
