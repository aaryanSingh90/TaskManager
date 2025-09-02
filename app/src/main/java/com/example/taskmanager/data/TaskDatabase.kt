package com.example.taskmanager.storage // <-- CORRECTED to use the 'storage' package

import android.content.Context
import androidx.room.*
import com.example.taskmanager.data.TaskDao
import com.example.taskmanager.data.TodoTask
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

// Helper to convert LocalDateTime to a Long that Room can store
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): LocalDateTime? {
        return value?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.systemDefault()) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): Long? {
        return date?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
    }
}

// Helper to convert UUID to a String that Room can store
class UUIDConverter {
    @TypeConverter
    fun fromUUID(uuid: UUID): String = uuid.toString()

    @TypeConverter
    fun toUUID(string: String): UUID = UUID.fromString(string)
}


@Database(entities = [TodoTask::class], version = 3, exportSchema = false) // Version updated to 3
@TypeConverters(Converters::class, UUIDConverter::class)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: TaskDatabase? = null

        fun getDatabase(context: Context): TaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "task_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}