package com.example.todolist.data.local

import HolidayDto
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.todolist.data.local.dao.CategoryDao
import com.example.todolist.data.local.dao.HolidayDao
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.database.AppDatabase
import com.example.todolist.data.local.entity.CategoryEntity
import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.data.local.entity.HolidayEntity
import com.example.todolist.data.mapper.toEntity // Твой маппер
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataLayerTest {

    private lateinit var db: AppDatabase
    private lateinit var taskDao: TaskDao
    private lateinit var categoryDao: CategoryDao
    private lateinit var holidayDao: HolidayDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        taskDao = db.taskDao()
        categoryDao = db.categoryDao()
        holidayDao = db.holidayDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    // --- 1. ТЕСТЫ БАЗЫ ДАННЫХ (ЗАДАЧИ И КАТЕГОРИИ) ---

    @Test
    fun tasksAndCategoriesFullCycle() = runTest {
        // Создаем категорию
        val cat = CategoryEntity(id = 1, type = "Учеба", priority = "High", color = "Red")
        categoryDao.insertCategory(cat)

        // Добавляем задачу
        val task = TaskEntity(1, "Тест", 1, "Описание", 1000L, false)
        taskDao.insertTask(task)

        // Проверяем связь (TaskWithCategory)
        val result = taskDao.getTasksWithCategory().first()
        assertEquals(1, result.size)
        assertEquals("Учеба", result[0].category.type)

        // Проверяем каскадное удаление
        categoryDao.deleteCategory(cat)
        val tasksAfterDelete = taskDao.getAllTasks().first()
        assertTrue(tasksAfterDelete.isEmpty())
    }

    @Test
    fun searchAndFiltersWork() = runTest {
        categoryDao.insertCategory(CategoryEntity(1, "Work", "Low", "Blue"))
        taskDao.insertTask(TaskEntity(1, "Купить хлеб", 1, "", 500L, false))
        taskDao.insertTask(TaskEntity(2, "Купить молоко", 1, "", 1500L, false))

        // Тест поиска по слову
        val searchResult = taskDao.searchTasks("хлеб").first()
        assertEquals(1, searchResult.size)
        assertEquals("Купить хлеб", searchResult[0].task.title)

        // Тест фильтра по времени (от 1000 до 2000)
        val dateResult = taskDao.getTasksByDate(1000, 2000).first()
        assertEquals(1, dateResult.size)
        assertEquals("Купить молоко", dateResult[0].task.title)
    }

    // --- 2. ТЕСТЫ КЭША (ПРАЗДНИКИ) ---

    @Test
    fun holidayCacheCycle() = runTest {
        val holidays = listOf(
            HolidayEntity("2026-01-01_RU", 1000L, "New Year", "RU")
        )
        holidayDao.insertHolidays(holidays)

        val saved = holidayDao.getAllHolidays().first()
        assertEquals(1, saved.size)

        holidayDao.clearAllHolidays()
        assertTrue(holidayDao.getAllHolidays().first().isEmpty())
    }

    // --- 3. ТЕСТ ЛОГИКИ (МАППЕР) ---

    @Test
    fun mapperConvertsDataCorrectly() {
        val dto = HolidayDto("2026-05-09", "День Победы", "Victory Day", "RU")
        val entity = dto.toEntity()

        assertEquals("2026-05-09_RU", entity.id)
        assertEquals("День Победы", entity.name)
        assertTrue(entity.dateMillis > 0)
    }
}