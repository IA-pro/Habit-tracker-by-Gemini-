package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.HabitRepository

class HabitForgeApp : Application() {
    lateinit var database: AppDatabase
    lateinit var repository: HabitRepository

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "habitforge-db"
        ).fallbackToDestructiveMigration().build()
        repository = HabitRepository(database.habitDao())
    }
}
