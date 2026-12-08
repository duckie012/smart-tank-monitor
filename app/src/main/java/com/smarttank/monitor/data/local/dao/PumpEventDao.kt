package com.smarttank.monitor.data.local.dao

import androidx.lifecycle.LiveData
import com.smarttank.monitor.data.local.entity.PumpEventEntity

interface PumpEventDao {
    suspend fun insertEvent(event: PumpEventEntity): Long
    fun getRecentEvents(limit: Int = 50): LiveData<List<PumpEventEntity>>
    fun getRecentEventsSync(limit: Int = 50): List<PumpEventEntity>
}
