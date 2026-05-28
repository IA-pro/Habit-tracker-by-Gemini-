package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitRepository(private val habitDao: HabitDao) {
    val activeHabits: Flow<List<Habit>> = habitDao.getActiveHabits()
    val userProfile: Flow<UserProfile?> = habitDao.getUserProfile()
    val categories: Flow<List<HabitCategory>> = habitDao.getCategories()

    fun getLogsForDate(date: String): Flow<List<HabitLog>> = habitDao.getLogsForDate(date)
    fun getLogsForHabit(habitId: Int): Flow<List<HabitLog>> = habitDao.getLogsForHabit(habitId)

    suspend fun saveCategory(category: HabitCategory): Long = habitDao.insertCategory(category)
    suspend fun deleteCategory(category: HabitCategory) = habitDao.deleteCategory(category)

    suspend fun saveProfile(profile: UserProfile) = habitDao.insertUserProfile(profile)

    suspend fun saveHabit(habit: Habit): Long = habitDao.insertHabit(habit)
    suspend fun deleteHabit(habit: Habit) = habitDao.deleteHabit(habit)
    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)
    
    suspend fun logProgress(habitId: Int, isCompleted: Boolean, value: Float? = null, xpEarned: Int, note: String? = null) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val log = HabitLog(
            habitId = habitId,
            date = today,
            isCompleted = isCompleted,
            valueAchieved = value,
            xpEarned = xpEarned,
            note = note
        )
        habitDao.insertLog(log)
        
        // Update user XP
        val profile = habitDao.getUserProfileSync()
        if (profile != null) {
            val totalXp = profile.totalXP + xpEarned
            var level = 1
            if (totalXp > 2000) level = 5
            else if (totalXp > 1200) level = 4
            else if (totalXp > 700) level = 3
            else if (totalXp > 300) level = 2
            
            val updated = profile.copy(totalXP = totalXp, currentLevel = level)
            habitDao.updateUserProfile(updated)
        }
    }
}
