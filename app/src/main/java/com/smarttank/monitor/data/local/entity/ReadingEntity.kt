package com.smarttank.monitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val distanceCm: Double,
    val waterLevelPercent: Int,
    val volumeLitres: Double,
    val source: String
)
