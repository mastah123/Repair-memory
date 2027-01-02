package com.repairmemory.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Repair::class, Step::class, Photo::class, Item::class, LogEntry::class, StepDocument::class], version = 9, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): RepairDao

    companion object {
        private var instance: AppDatabase? = null

        @Synchronized
        fun get(context: Context): AppDatabase = instance
            ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "repairs.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9).build()
                .also { instance = it }
    }
}
