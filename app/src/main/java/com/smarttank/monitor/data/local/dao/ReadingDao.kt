package com.smarttank.monitor.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.smarttank.monitor.data.local.entity.ReadingEntity

@Dao
interface ReadingDao {
    @Insert
    suspend fun insertReading(reading: ReadingEntity): Long

    @Query("SELECT * FROM readings ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentReadings(limit: Int = 100): LiveData<List<ReadingEntity>>

    @Query("SELECT * FROM readings ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentReadingsSync(limit: Int = 100): List<ReadingEntity>

    @Query("DELETE FROM readings WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteOldReadings(cutoffTimestamp: Long)
}
