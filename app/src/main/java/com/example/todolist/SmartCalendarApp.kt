package com.example.todolist


import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Эта аннотация говорит Hilt: "Начинай работать отсюда!"
@HiltAndroidApp
class SmartCalendarApp : Application()