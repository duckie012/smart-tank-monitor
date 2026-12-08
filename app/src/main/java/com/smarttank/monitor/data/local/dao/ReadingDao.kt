package com.smarttank.monitor.data.local.dao

import androidx.lifecycle.LiveData
import com.smarttank.monitor.data.local.entity.ReadingEntity

interface ReadingDao {
    suspend fun insertReading(reading: ReadingEntity): Long
    fun getRecentReadings(limit: Int = 100): LiveData<List<ReadingEntity>>
    fun getRecentReadingsSync(limit: Int = 100): List<ReadingEntity>
    suspend fun deleteOldReadings(cutoffTimestamp: Long)
}
