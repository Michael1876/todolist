package com.example.todolist.data.repository

import com.example.todolist.data.local.dao.CategoryDao
import com.example.todolist.data.local.dao.HolidayDao
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.data.remote.HolidayApi
import com.example.todolist.data.mapper.toEntity // ВАЖНО: импорт маппера
import java.time.LocalDate
import java.util.Locale
import javax.inject.Inject

class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao,
    private val holidayDao: HolidayDao,
    private val api: HolidayApi
) {

    val allTasks = taskDao.getTasksWithCategory()

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    suspend fun addTask(task: TaskEntity) = taskDao.insertTask(task)

    suspend fun refreshHolidays() {
        try {
            val currentYear = LocalDate.now().year

            val deviceCountry = Locale.getDefault().country

            val remoteHolidays = api.getHolidays(currentYear, deviceCountry)

            val entities = remoteHolidays.map { it.toEntity() }

            holidayDao.clearAllHolidays()
            holidayDao.insertHolidays(entities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}