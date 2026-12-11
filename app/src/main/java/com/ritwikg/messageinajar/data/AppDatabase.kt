package com.ritwikg.messageinajar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Jar::class, Entry::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun jarDao(): JarDao
    abstract fun entryDao(): EntryDao

    companion object {
        /** 1.10 allows several notes a day: (jarId, day) is no longer unique. Only pre-release debug installs have v1. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP INDEX IF EXISTS index_entries_jarId_day")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_entries_jarId_day ON entries (jarId, day)")
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jar.db",
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
