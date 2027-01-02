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

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Repair ADD COLUMN done INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `Item` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`repairId` INTEGER NOT NULL, `name` TEXT NOT NULL, `tool` INTEGER NOT NULL, " +
                "`checked` INTEGER NOT NULL, FOREIGN KEY(`repairId`) REFERENCES `Repair`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Item_repairId` ON `Item` (`repairId`)")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Step ADD COLUMN rebuild TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Step ADD COLUMN position INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE Step ADD COLUMN skipped INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE Step SET position = id")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        listOf("screw", "stepId", "missing").forEach {
            db.execSQL("ALTER TABLE Item ADD COLUMN $it INTEGER NOT NULL DEFAULT 0")
        }
        db.execSQL("ALTER TABLE Item ADD COLUMN quantity INTEGER NOT NULL DEFAULT 1")
        listOf("details", "state", "notes", "photo").forEach {
            db.execSQL("ALTER TABLE Item ADD COLUMN $it TEXT NOT NULL DEFAULT ''")
        }
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `LogEntry` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`repairId` INTEGER NOT NULL, `kind` TEXT NOT NULL, `category` TEXT NOT NULL, `title` TEXT NOT NULL, `details` TEXT NOT NULL, `expected` TEXT NOT NULL, `actual` TEXT NOT NULL, `unit` TEXT NOT NULL, `component` TEXT NOT NULL, `location` TEXT NOT NULL, " +
                "`linkId` INTEGER NOT NULL, `photos` TEXT NOT NULL, `time` INTEGER NOT NULL, " +
                "FOREIGN KEY(`repairId`) REFERENCES `Repair`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_LogEntry_repairId` ON `LogEntry` (`repairId`)")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Repair ADD COLUMN status TEXT NOT NULL DEFAULT 'In progress'")
        db.execSQL("UPDATE Repair SET status = 'Completed' WHERE done = 1")
        listOf("created", "completed").forEach {
            db.execSQL("ALTER TABLE Repair ADD COLUMN $it INTEGER NOT NULL DEFAULT 0")
        }
        listOf("maker", "model", "serial", "category", "initialCondition", "finalCondition").forEach {
            db.execSQL("ALTER TABLE Repair ADD COLUMN $it TEXT NOT NULL DEFAULT ''")
        }
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `StepDocument` (`stepId` INTEGER NOT NULL, `entryId` INTEGER NOT NULL, " +
                "PRIMARY KEY(`stepId`, `entryId`), " +
                "FOREIGN KEY(`stepId`) REFERENCES `Step`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`entryId`) REFERENCES `LogEntry`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_StepDocument_entryId` ON `StepDocument` (`entryId`)")
    }
}
