package com.example.todolist.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todolist.data.local.entity.TaskWithCategory
import com.example.todolist.presentation.TaskViewModel
import com.example.todolist.presentation.SortType // Не забудь импортировать SortType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.tasks.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    // Состояние для выпадающего меню сортировки
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои задачи") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                // НОВОЕ: Кнопка сортировки
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Сортировка")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Сначала новые") },
                            onClick = { viewModel.setSortType(SortType.DATE_DESC); showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Сначала старые") },
                            onClick = { viewModel.setSortType(SortType.DATE_ASC); showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("По категориям") },
                            onClick = { viewModel.setSortType(SortType.CATEGORY); showMenu = false }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { paddingValues ->

        if (showDialog) {
            AddTaskDialog(
                onDismiss = { showDialog = false },
                onSave = { title, description, color ->
                    // Передаем цвет во ViewModel
                    viewModel.addTask(title, description, categoryId = 0, color = color)
                }
            )
        }

        // ... (Код с проверкой if (tasks.isEmpty()) остается таким же) ...
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (tasks.isEmpty()) {
                /* Твой пустой стейт */
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasks, key = { it.task.id }) { item ->
                        TaskItemCard(item)
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItemCard(item: TaskWithCategory) {
    // НОВОЕ: Читаем цвет из задачи (если там 0, ставим цвет по умолчанию)
    val cardColor = if (item.task.color != 0) Color(item.task.color) else MaterialTheme.colorScheme.surfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor) // ПРИМЕНЯЕМ ЦВЕТ!
    ) {
        // ... (Внутренности карточки остаются без изменений) ...
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = item.task.title, style = MaterialTheme.typography.titleLarge)
            if (item.task.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item.category?.let { cat ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), // Сделал фон категории чуть прозрачнее, чтобы не спорил с цветом карточки
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = cat.type,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}