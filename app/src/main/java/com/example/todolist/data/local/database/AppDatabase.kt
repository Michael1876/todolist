package com.example.todolist.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.todolist.data.local.dao.CategoryDao
import com.example.todolist.data.local.dao.HolidayDao
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.entity.CategoryEntity
import com.example.todolist.data.local.entity.HolidayEntity
import com.example.todolist.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class, CategoryEntity::class, HolidayEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
    abstract fun holidayDao(): HolidayDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // Если база уже создана  возвращаем её, если нет создаем
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_calendar_db" // Имя файла на телефоне
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}