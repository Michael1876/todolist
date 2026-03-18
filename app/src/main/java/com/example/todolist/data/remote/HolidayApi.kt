
package com.example.todolist.data.remote

import HolidayDto
import retrofit2.http.GET
import retrofit2.http.Path

interface HolidayApi {
    @GET("PublicHolidays/{year}/{countryCode}")
    suspend fun getHolidays(
        @Path("year") year: Int,
        @Path("countryCode") countryCode: String
    ): List<HolidayDto>
}