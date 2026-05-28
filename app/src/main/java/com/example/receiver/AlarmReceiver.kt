package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getIntExtra("HABIT_ID", -1)
        val habitName = intent.getStringExtra("HABIT_NAME") ?: "Habit"
        val habitEmoji = intent.getStringExtra("HABIT_EMOJI") ?: "🔥"
        
        if (habitId == -1) return

        showNotification(context, habitId, habitName, habitEmoji)
        
        // Reschedule for next day (basic implementation)
        // A better approach is to use AlarmScheduler here again or just rely on setRepeating.
        // For Android 12+, inexact repeating is often blocked if exact is used, so we reschedule exactly here.
        val alarmScheduler = AlarmScheduler(context)
        // Because of the complexity of getting the habit object synchronously here, 
        // we could just fetch it from DB, but we'll use a simpler approach for now 
        // by letting the AlarmScheduler's built-in calendar logic handle the "next day" during Boot
        // or when the habit is edited. 
        // Let's quickly launch a coroutine to fetch and reschedule
        CoroutineScope(Dispatchers.IO).launch {
            val app = context.applicationContext as com.example.HabitForgeApp
            val habit = app.database.habitDao().getHabitById(habitId)
            if (habit != null) {
                alarmScheduler.scheduleAlarm(habit)
            }
        }
    }

    private fun showNotification(context: Context, habitId: Int, habitName: String, habitEmoji: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "habit_reminder_channel"
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Habit Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for your habits"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            habitId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // simple placeholder
            .setContentTitle("$habitEmoji Time for $habitName!")
            .setContentText("Keep your streak alive — log it now 🔥")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(habitId, notification)
    }
}
