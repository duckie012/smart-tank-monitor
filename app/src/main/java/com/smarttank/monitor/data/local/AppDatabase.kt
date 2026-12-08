package com.smarttank.monitor.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.smarttank.monitor.data.local.dao.AlertDao
import com.smarttank.monitor.data.local.dao.PumpEventDao
import com.smarttank.monitor.data.local.dao.ReadingDao
import com.smarttank.monitor.data.local.entity.AlertEntity
import com.smarttank.monitor.data.local.entity.PumpEventEntity
import com.smarttank.monitor.data.local.entity.ReadingEntity

class AppDatabase private constructor(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "smart_tank_database"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE readings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp INTEGER NOT NULL,
                distanceCm REAL NOT NULL,
                waterLevelPercent INTEGER NOT NULL,
                volumeLitres REAL NOT NULL,
                source TEXT NOT NULL
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE pump_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp INTEGER NOT NULL,
                `action` TEXT NOT NULL,
                mode TEXT NOT NULL,
                reason TEXT NOT NULL
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE alerts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp INTEGER NOT NULL,
                title TEXT NOT NULL,
                message TEXT NOT NULL,
                severity TEXT NOT NULL,
                isRead INTEGER NOT NULL DEFAULT 0
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS readings")
        db.execSQL("DROP TABLE IF EXISTS pump_events")
        db.execSQL("DROP TABLE IF EXISTS alerts")
        onCreate(db)
    }

    private val readingsLiveData = MutableLiveData<List<ReadingEntity>>(emptyList())
    private val pumpEventsLiveData = MutableLiveData<List<PumpEventEntity>>(emptyList())
    private val alertsLiveData = MutableLiveData<List<AlertEntity>>(emptyList())

    init {
        refreshAll()
    }

    fun refreshAll() {
        try {
            readingsLiveData.postValue(readingDao().getRecentReadingsSync(100))
            pumpEventsLiveData.postValue(pumpEventDao().getRecentEventsSync(100))
            alertsLiveData.postValue(alertDao().getRecentAlertsSync(100))
        } catch (_: Exception) {}
    }

    private val readingDaoImpl = object : ReadingDao {
        override suspend fun insertReading(reading: ReadingEntity): Long {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("timestamp", reading.timestamp)
                put("distanceCm", reading.distanceCm)
                put("waterLevelPercent", reading.waterLevelPercent)
                put("volumeLitres", reading.volumeLitres)
                put("source", reading.source)
            }
            val id = db.insert("readings", null, values)
            refreshAll()
            return id
        }

        override fun getRecentReadings(limit: Int): LiveData<List<ReadingEntity>> {
            refreshAll()
            return readingsLiveData
        }

        override fun getRecentReadingsSync(limit: Int): List<ReadingEntity> {
            val list = mutableListOf<ReadingEntity>()
            try {
                val db = readableDatabase
                val cursor = db.rawQuery("SELECT * FROM readings ORDER BY timestamp DESC LIMIT ?", arrayOf(limit.toString()))
                cursor.use {
                    while (it.moveToNext()) {
                        list.add(
                            ReadingEntity(
                                id = it.getLong(it.getColumnIndexOrThrow("id")),
                                timestamp = it.getLong(it.getColumnIndexOrThrow("timestamp")),
                                distanceCm = it.getDouble(it.getColumnIndexOrThrow("distanceCm")),
                                waterLevelPercent = it.getInt(it.getColumnIndexOrThrow("waterLevelPercent")),
                                volumeLitres = it.getDouble(it.getColumnIndexOrThrow("volumeLitres")),
                                source = it.getString(it.getColumnIndexOrThrow("source"))
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
            return list
        }

        override suspend fun deleteOldReadings(cutoffTimestamp: Long) {
            try {
                val db = writableDatabase
                db.delete("readings", "timestamp < ?", arrayOf(cutoffTimestamp.toString()))
                refreshAll()
            } catch (_: Exception) {}
        }
    }

    private val pumpEventDaoImpl = object : PumpEventDao {
        override suspend fun insertEvent(event: PumpEventEntity): Long {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("timestamp", event.timestamp)
                put("action", event.action)
                put("mode", event.mode)
                put("reason", event.reason)
            }
            val id = db.insert("pump_events", null, values)
            refreshAll()
            return id
        }

        override fun getRecentEvents(limit: Int): LiveData<List<PumpEventEntity>> {
            refreshAll()
            return pumpEventsLiveData
        }

        override fun getRecentEventsSync(limit: Int): List<PumpEventEntity> {
            val list = mutableListOf<PumpEventEntity>()
            try {
                val db = readableDatabase
                val cursor = db.rawQuery("SELECT * FROM pump_events ORDER BY timestamp DESC LIMIT ?", arrayOf(limit.toString()))
                cursor.use {
                    while (it.moveToNext()) {
                        list.add(
                            PumpEventEntity(
                                id = it.getLong(it.getColumnIndexOrThrow("id")),
                                timestamp = it.getLong(it.getColumnIndexOrThrow("timestamp")),
                                action = it.getString(it.getColumnIndexOrThrow("action")),
                                mode = it.getString(it.getColumnIndexOrThrow("mode")),
                                reason = it.getString(it.getColumnIndexOrThrow("reason"))
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
            return list
        }
    }

    private val alertDaoImpl = object : AlertDao {
        override suspend fun insertAlert(alert: AlertEntity): Long {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("timestamp", alert.timestamp)
                put("title", alert.title)
                put("message", alert.message)
                put("severity", alert.severity)
                put("isRead", if (alert.isRead) 1 else 0)
            }
            val id = db.insert("alerts", null, values)
            refreshAll()
            return id
        }

        override fun getRecentAlerts(limit: Int): LiveData<List<AlertEntity>> {
            refreshAll()
            return alertsLiveData
        }

        override fun getRecentAlertsSync(limit: Int): List<AlertEntity> {
            val list = mutableListOf<AlertEntity>()
            try {
                val db = readableDatabase
                val cursor = db.rawQuery("SELECT * FROM alerts ORDER BY timestamp DESC LIMIT ?", arrayOf(limit.toString()))
                cursor.use {
                    while (it.moveToNext()) {
                        list.add(
                            AlertEntity(
                                id = it.getLong(it.getColumnIndexOrThrow("id")),
                                timestamp = it.getLong(it.getColumnIndexOrThrow("timestamp")),
                                title = it.getString(it.getColumnIndexOrThrow("title")),
                                message = it.getString(it.getColumnIndexOrThrow("message")),
                                severity = it.getString(it.getColumnIndexOrThrow("severity")),
                                isRead = it.getInt(it.getColumnIndexOrThrow("isRead")) == 1
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
            return list
        }

        override suspend fun markAsRead(alertId: Long) {
            try {
                val db = writableDatabase
                val values = ContentValues().apply { put("isRead", 1) }
                db.update("alerts", values, "id = ?", arrayOf(alertId.toString()))
                refreshAll()
            } catch (_: Exception) {}
        }
    }

    fun readingDao(): ReadingDao = readingDaoImpl
    fun pumpEventDao(): PumpEventDao = pumpEventDaoImpl
    fun alertDao(): AlertDao = alertDaoImpl
}
