package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class LauncherTypeConverters {
    @TypeConverter
    fun fromFileType(type: LauncherFileType): String = type.name

    @TypeConverter
    fun toFileType(value: String): LauncherFileType = LauncherFileType.valueOf(value)
}

@Database(entities = [LauncherFile::class], version = 1, exportSchema = false)
@TypeConverters(LauncherTypeConverters::class)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun launcherDao(): LauncherDao

    companion object {
        @Volatile
        private var INSTANCE: LauncherDatabase? = null

        fun getDatabase(context: Context): LauncherDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "launcher_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
