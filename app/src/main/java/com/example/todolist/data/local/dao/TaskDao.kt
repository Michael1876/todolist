package com.example.todolist.data.local.dao

import androidx.room.*
import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.data.local.entity.TaskWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Transaction
    @Query("SELECT * FROM tasks")
    fun getTasksWithCategory(): Flow<List<TaskWithCategory>>

    @Query("SELECT * FROM tasks")
    fun getAllTasks(): Flow<List<TaskEntity>>

    /**
     * 1. Поиск по названию или описанию
     */
    @Transaction
    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :searchQuery || '%' OR description LIKE '%' || :searchQuery || '%'")
    fun searchTasks(searchQuery: String): Flow<List<TaskWithCategory>>

    /**
     * 2. Фильтр по категории
     */
    @Transaction
    @Query("SELECT * FROM tasks WHERE category_id = :catId")
    fun getTasksByCategory(catId: Int): Flow<List<TaskWithCategory>>

    /**
     * 3. Фильтр по дате (за конкретный день)
     */
    @Transaction
    @Query("SELECT * FROM tasks WHERE timestamp BETWEEN :dayStart AND :dayEnd ORDER BY timestamp ASC")
    fun getTasksByDate(dayStart: Long, dayEnd: Long): Flow<List<TaskWithCategory>>

    /**
     * 4. Комбинированный фильтр: Категория + Статус (если добавишь isCompleted)
     */
    @Transaction
    @Query("SELECT * FROM tasks WHERE category_id = :catId AND is_completed = :completed")
    fun getTasksByStatusAndCategory(catId: Int, completed: Boolean): Flow<List<TaskWithCategory>>
}