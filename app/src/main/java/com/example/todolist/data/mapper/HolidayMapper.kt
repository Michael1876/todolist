// Файл: HolidayMapper.kt
package com.example.todolist.data.mapper

import HolidayDto
import com.example.todolist.data.local.entity.HolidayEntity
import java.text.SimpleDateFormat
import java.util.Locale

// Делаем функцию расширения "свободной" (top-level), так её удобнее использовать
fun HolidayDto.toEntity(): HolidayEntity {
    return HolidayEntity(
        id = "${this.date}_${this.countryCode}",
        name = this.localName,
        dateMillis = parseDateToMillis(this.date),
        country = this.countryCode
    )
}


// Создаем один раз на уровне файла
private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

private fun parseDateToMillis(dateStr: String): Long {
    return try {
        dateFormat.parse(dateStr)?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}
