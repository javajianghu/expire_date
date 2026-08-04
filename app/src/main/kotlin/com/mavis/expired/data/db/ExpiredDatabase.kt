package com.mavis.expired.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mavis.expired.data.model.ExpireItem
import com.mavis.expired.data.model.HistoryRecord

@Database(
    entities = [ExpireItem::class, HistoryRecord::class],
    version = 1,
    exportSchema = true
)
abstract class ExpiredDatabase : RoomDatabase() {
    abstract fun expireDao(): ExpireDao

    companion object {
        const val DB_NAME = "expired.db"
    }
}
