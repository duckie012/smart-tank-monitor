package com.smarttank.monitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pump_events")
data class PumpEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val action: String, // "START" or "STOP"
    val mode: String,   // "AUTOMATIC" or "MANUAL"
    val reason: String  // e.g. "Low threshold reached", "Manual command", "Full threshold auto-stop"
)
