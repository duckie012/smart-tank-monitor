package com.smarttank.monitor.data.local.entity

data class PumpEventEntity(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val action: String, // "START" or "STOP"
    val mode: String,   // "AUTOMATIC" or "MANUAL"
    val reason: String  // e.g. "Low threshold reached", "Manual command", "Full threshold auto-stop"
)
