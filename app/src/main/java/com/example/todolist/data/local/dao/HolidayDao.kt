package com.example.todolist.data.local.dao

import androidx.room.*
import com.example.todolist.data.local.entity.HolidayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HolidayDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHolidays(holidays: List<HolidayEntity>)

    @Query("SELECT * FROM holidays_cache")
    fun getAllHolidays(): Flow<List<HolidayEntity>>

    @Query("DELETE FROM holidays_cache")
    suspend fun clearAllHolidays()
}