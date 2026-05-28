package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.HabitForgeApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val app = context.applicationContext as HabitForgeApp
            val repository = app.repository
            
            CoroutineScope(Dispatchers.IO).launch {
                val habits = repository.activeHabits.first()
                val alarmScheduler = AlarmScheduler(context)
                
                habits.forEach { habit ->
                    if (habit.reminderEnabled && habit.reminderHour != null && habit.reminderMinute != null) {
                        alarmScheduler.scheduleAlarm(habit)
                    }
                }
            }
        }
    }
}
