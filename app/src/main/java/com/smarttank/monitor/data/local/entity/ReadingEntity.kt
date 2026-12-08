package com.smarttank.monitor.data.local.entity

data class ReadingEntity(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val distanceCm: Double,
    val waterLevelPercent: Int,
    val volumeLitres: Double,
    val source: String
)
