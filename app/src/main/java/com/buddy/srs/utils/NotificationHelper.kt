package com.buddy.srs.utils

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.buddy.srs.data.Task

object NotificationHelper {
    @SuppressLint("ScheduleExactAlarm")
    fun scheduleNotification(context: Context, task: Task) {
        val intent = Intent(context, TaskAlarmReceiver::class.java)
        intent.putExtra("title", task.title)
        intent.putExtra("desc", task.description)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (task.dueDateTime > System.currentTimeMillis()) {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                task.dueDateTime,
                pendingIntent
            )
        }
    }

}
