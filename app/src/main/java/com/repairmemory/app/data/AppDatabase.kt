package com.repairmemory.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Repair::class, Step::class, Photo::class, Item::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): RepairDao
}
