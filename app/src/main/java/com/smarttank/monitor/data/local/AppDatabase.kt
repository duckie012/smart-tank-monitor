package com.smarttank.monitor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.smarttank.monitor.data.local.dao.AlertDao
import com.smarttank.monitor.data.local.dao.PumpEventDao
import com.smarttank.monitor.data.local.dao.ReadingDao
import com.smarttank.monitor.data.local.entity.AlertEntity
import com.smarttank.monitor.data.local.entity.PumpEventEntity
import com.smarttank.monitor.data.local.entity.ReadingEntity

@Database(
    entities = [ReadingEntity::class, PumpEventEntity::class, AlertEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun readingDao(): ReadingDao
    abstract fun pumpEventDao(): PumpEventDao
    abstract fun alertDao(): AlertDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_tank_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
