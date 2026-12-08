package com.smarttank.monitor.data.local.entity

data class AlertEntity(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val title: String,
    val message: String,
    val severity: String, // "INFO", "WARNING", "CRITICAL"
    val isRead: Boolean = false
)
