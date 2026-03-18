package com.example.todolist.presentation
import kotlinx.coroutines.flow.StateFlow
import com.example.todolist.data.local.entity.TaskWithCategory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// 1. Создаем варианты сортировки
enum class SortType { DATE_DESC, DATE_ASC, CATEGORY }

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    // 2. Храним текущий тип сортировки (по умолчанию - сначала новые)
    private val _sortType = MutableStateFlow(SortType.DATE_DESC)
    val sortType: StateFlow<SortType> = _sortType.asStateFlow()

    // 3. Магия реактивности: объединяем задачи из БД и текущую сортировку
    val tasks: StateFlow<List<TaskWithCategory>> = combine(
        repository.allTasks,
        _sortType
    ) { tasksList, sort ->
        when (sort) {
            SortType.DATE_DESC -> tasksList.sortedByDescending { it.task.timestamp }
            SortType.DATE_ASC -> tasksList.sortedBy { it.task.timestamp }
            SortType.CATEGORY -> tasksList.sortedBy { it.category?.type ?: "" } // Сортируем по имени категории
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // 4. Метод для смены сортировки с экрана
    fun setSortType(type: SortType) {
        _sortType.value = type
    }

    // 5. Обновляем добавление задачи (добавили параметр color)
    fun addTask(title: String, description: String, categoryId: Int, color: Int) {
        viewModelScope.launch {
            val newTask = TaskEntity(
                title = title,
                description = description,
                categoryId = categoryId,
                timestamp = System.currentTimeMillis(),
                color = color // Сохраняем цвет
            )
            repository.addTask(newTask)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun syncHolidays() {
        viewModelScope.launch {
            repository.refreshHolidays()
        }
    }
}