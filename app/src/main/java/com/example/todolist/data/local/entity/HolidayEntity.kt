package com.example.todolist.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * @Entity — эта аннотация говорит Room, что данный класс является таблицей в базе данных.
 * tableName = "holidays_cache" — задаем имя таблицы. Если не указать, Room назовет её так же, как класс.
 */
@Entity(tableName = "holidays_cache")
data class HolidayEntity(

    /**
     * @PrimaryKey — уникальный "паспорт" записи. По нему база отличает один праздник от другого.
     * Здесь мы не ставим autoGenerate, так как ID будет приходить из API (например, "2026-01-01_RU").
     */
    @PrimaryKey
    val id: String,

    /**
     * @ColumnInfo — позволяет дать столбцу в базе данных имя, отличное от имени переменной в коде.
     * В Kotlin мы пишем camelCase (dateMillis), а в SQL принято snake_case (date_millis).
     */
    @ColumnInfo(name = "date_millis")
    val dateMillis: Long,

    val name: String,

    val country: String

)