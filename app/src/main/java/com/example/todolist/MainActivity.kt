package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.todolist.presentation.TaskViewModel
import com.example.todolist.presentation.screens.TaskListScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint // МАГИЯ HILT: позволяет внедрять ViewModel в Activity
class MainActivity : ComponentActivity() {

    // Получаем нашу ViewModel через делегат hilt
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaskListScreen(viewModel = viewModel)
        }
    }
}