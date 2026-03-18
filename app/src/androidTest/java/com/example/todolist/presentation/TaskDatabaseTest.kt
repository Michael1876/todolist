package com.example.todolist.presentation

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.database.AppDatabase
import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.data.local.entity.TaskWithCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var taskDao: TaskDao // Называем переменную четко

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        taskDao = db.taskDao() // Инициализируем
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun writeAndReadTask() = runBlocking {
        // ИСПРАВЛЕННЫЙ ЗАПРОС:
        // 1. Если color - это String, пишем его в одинарных кавычках: '#000000'
        // 2. Если priority - это число, пишем без кавычек: 1
        db.openHelper.writableDatabase.execSQL(
            "INSERT INTO categories (id, type, priority, color) VALUES (0, 'Test', 1, '#000000')"
        )

        val task = TaskEntity(
            title = "Test Task",
            description = "Test Desc",
            categoryId = 0,
            timestamp = 123456789L
        )
        taskDao.insertTask(task)

        // Получаем результат и проверяем
        val allTasks = taskDao.getTasksWithCategory().first()

        assert(allTasks.isNotEmpty())
        assert(allTasks[0].task.title == "Test Task")
        assert(allTasks[0].category?.type == "Test")
    }
}