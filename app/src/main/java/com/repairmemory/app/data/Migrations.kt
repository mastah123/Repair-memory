package com.repairmemory.app.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Step ADD COLUMN warning INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE Step ADD COLUMN audio TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE Photo ADD COLUMN marks TEXT NOT NULL DEFAULT ''")
    }
}
