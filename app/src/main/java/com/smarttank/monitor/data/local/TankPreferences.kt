package com.smarttank.monitor.data.local

import android.content.Context
import android.content.SharedPreferences
import com.smarttank.monitor.domain.model.TankConfig

class TankPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("smart_tank_prefs", Context.MODE_PRIVATE)

    fun getConfig(): TankConfig {
        return TankConfig(
            tankName = prefs.getString("tank_name", "Main Tank") ?: "Main Tank",
            capacityLitres = prefs.getFloat("capacity_litres", 1000f).toDouble(),
            emptyDistanceCm = prefs.getFloat("empty_distance_cm", 200f).toDouble(),
            fullDistanceCm = prefs.getFloat("full_distance_cm", 20f).toDouble(),
            pumpStartPercent = prefs.getInt("pump_start_percent", 30),
            pumpStopPercent = prefs.getInt("pump_stop_percent", 95),
            esp32BaseUrl = prefs.getString("esp32_base_url", "http://192.168.1.100") ?: "http://192.168.1.100",
            isSimulationMode = prefs.getBoolean("is_simulation_mode", true)
        )
    }

    fun saveConfig(config: TankConfig) {
        prefs.edit().apply {
            putString("tank_name", config.tankName)
            putFloat("capacity_litres", config.capacityLitres.toFloat())
            putFloat("empty_distance_cm", config.emptyDistanceCm.toFloat())
            putFloat("full_distance_cm", config.fullDistanceCm.toFloat())
            putInt("pump_start_percent", config.pumpStartPercent)
            putInt("pump_stop_percent", config.pumpStopPercent)
            putString("esp32_base_url", config.esp32BaseUrl)
            putBoolean("is_simulation_mode", config.isSimulationMode)
            apply()
        }
    }
}
