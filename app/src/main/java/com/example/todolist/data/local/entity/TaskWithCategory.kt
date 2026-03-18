package com.example.todolist.data.local.entity

import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Relation
import kotlinx.coroutines.flow.Flow


data class TaskWithCategory(
    @Embedded val task: TaskEntity,

    @Relation(
        parentColumn = "category_id", // ID в таблице задач
        entityColumn = "id"           // ID в таблице категорий
    )
    val category: CategoryEntity
)