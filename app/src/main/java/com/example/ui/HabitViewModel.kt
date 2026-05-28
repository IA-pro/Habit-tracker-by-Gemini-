package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {
    
    val userProfile = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeHabits = repository.activeHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val todayString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val todayLogs = repository.getLogsForDate(todayString)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    fun addHabit(habit: Habit, context: android.content.Context) {
        viewModelScope.launch {
            val id = repository.saveHabit(habit)
            val repoHabit = habit.copy(id = id.toInt())
            com.example.receiver.AlarmScheduler(context).scheduleAlarm(repoHabit)
        }
    }
    
    fun addCategory(name: String) {
        viewModelScope.launch {
            repository.saveCategory(HabitCategory(name = name))
        }
    }
    
    fun deleteHabit(habit: Habit, context: android.content.Context) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
            com.example.receiver.AlarmScheduler(context).cancelAlarm(habit.id)
        }
    }

    fun updateHabit(habit: Habit, context: android.content.Context) {
        viewModelScope.launch {
            repository.updateHabit(habit)
            com.example.receiver.AlarmScheduler(context).scheduleAlarm(habit)
        }
    }

    fun logHabit(habitId: Int, isCompleted: Boolean, value: Float? = null, xpEarned: Int) {
        viewModelScope.launch {
            repository.logProgress(
                habitId = habitId,
                isCompleted = isCompleted,
                value = value,
                xpEarned = xpEarned
            )
        }
    }
    
    fun initProfile(username: String) {
        viewModelScope.launch {
            repository.saveProfile(UserProfile(username = username))
        }
    }
}
