package com.example.todolist.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.todolist.data.local.database.AppDatabase
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.dao.CategoryDao
import com.example.todolist.data.local.dao.HolidayDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // Эти объекты живут, пока живо само приложение
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "smart_calendar_db"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // При самом первом создании базы вставляем дефолтную категорию
                    db.execSQL("INSERT INTO categories (id, type, priority, color) VALUES (0, 'Общее', 1, '#808080')")
                }
            })
            .build()
    }

    @Provides
    fun provideTaskDao(database: AppDatabase): TaskDao {
        return database.taskDao()
    }

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideHolidayDao(database: AppDatabase): HolidayDao {
        return database.holidayDao()
    }
}