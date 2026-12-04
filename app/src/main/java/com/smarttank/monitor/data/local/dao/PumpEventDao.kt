package com.smarttank.monitor.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.smarttank.monitor.data.local.entity.PumpEventEntity

@Dao
interface PumpEventDao {
    @Insert
    suspend fun insertEvent(event: PumpEventEntity): Long

    @Query("SELECT * FROM pump_events ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEvents(limit: Int = 50): LiveData<List<PumpEventEntity>>
}
