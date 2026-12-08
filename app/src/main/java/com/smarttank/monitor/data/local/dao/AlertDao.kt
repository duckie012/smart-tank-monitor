package com.smarttank.monitor.data.local.dao

import androidx.lifecycle.LiveData
import com.smarttank.monitor.data.local.entity.AlertEntity

interface AlertDao {
    suspend fun insertAlert(alert: AlertEntity): Long
    fun getRecentAlerts(limit: Int = 50): LiveData<List<AlertEntity>>
    fun getRecentAlertsSync(limit: Int = 50): List<AlertEntity>
    suspend fun markAsRead(alertId: Long)
}
