package com.example.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.model.ClassSession
import java.util.Calendar

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    companion object {
        const val ACTION_CLASS_REMINDER = "com.aistudio.teacherschedule.ACTION_CLASS_REMINDER"
        const val ACTION_MORNING_BRIEFING = "com.aistudio.teacherschedule.ACTION_MORNING_BRIEFING"
        const val EXTRA_CLASS_ID = "extra_class_id"
        const val EXTRA_OFFSET_MINUTES = "extra_offset_minutes"
        const val EXTRA_IS_EXACT_TIME = "extra_is_exact_time"

        const val BASE_LEAD_REQUEST_CODE = 20000
        const val BASE_EXACT_REQUEST_CODE = 40000
        const val MORNING_BRIEFING_REQUEST_CODE = 99999
    }

    /**
     * Schedule dual reminder alarms for a class:
     * 1) Lead reminder (e.g. 5 minutes before class)
     * 2) Exact time reminder (at the exact moment class starts)
     */
    fun scheduleClassReminder(classSession: ClassSession, defaultOffsetMinutes: Int) {
        if (!classSession.isReminderEnabled) {
            cancelClassReminder(classSession.id)
            return
        }

        val offsetMinutes = classSession.getEffectiveOffsetMinutes(defaultOffsetMinutes)
        val timeParts = classSession.startTime.split(":")
        if (timeParts.size != 2) return

        val hour = timeParts[0].toIntOrNull() ?: return
        val minute = timeParts[1].toIntOrNull() ?: return

        // 1. Schedule Lead Reminder (e.g. 5 mins before)
        if (classSession.isLeadReminderEnabled && offsetMinutes > 0) {
            scheduleSpecificAlarm(
                classSession = classSession,
                hour = hour,
                minute = minute,
                offsetMinutes = offsetMinutes,
                isExactTime = false,
                requestCode = (BASE_LEAD_REQUEST_CODE + classSession.id).toInt()
            )
        } else {
            cancelSpecificAlarm(
                requestCode = (BASE_LEAD_REQUEST_CODE + classSession.id).toInt()
            )
        }

        // 2. Schedule Exact Time Reminder (fixed at exact class start time)
        if (classSession.isExactReminderEnabled) {
            scheduleSpecificAlarm(
                classSession = classSession,
                hour = hour,
                minute = minute,
                offsetMinutes = 0,
                isExactTime = true,
                requestCode = (BASE_EXACT_REQUEST_CODE + classSession.id).toInt()
            )
        } else {
            cancelSpecificAlarm(
                requestCode = (BASE_EXACT_REQUEST_CODE + classSession.id).toInt()
            )
        }
    }

    private fun scheduleSpecificAlarm(
        classSession: ClassSession,
        hour: Int,
        minute: Int,
        offsetMinutes: Int,
        isExactTime: Boolean,
        requestCode: Int
    ) {
        val recurrence = classSession.recurrenceEnum()
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply {
            if (recurrence == com.example.model.RecurrenceType.TODAY_ONLY) {
                // Keep today's date; if already passed today, do not push to next week
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, -offsetMinutes)
            } else {
                set(Calendar.DAY_OF_WEEK, classSession.dayOfWeek)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, -offsetMinutes)

                if (timeInMillis <= now) {
                    when (recurrence) {
                        com.example.model.RecurrenceType.WEEKLY -> add(Calendar.WEEK_OF_YEAR, 1)
                        com.example.model.RecurrenceType.MONTHLY -> add(Calendar.MONTH, 1)
                        com.example.model.RecurrenceType.THIS_WEEK_ONLY -> {
                            // Keep within upcoming 7 days if dayOfWeek was earlier in the week
                            add(Calendar.WEEK_OF_YEAR, 1)
                        }
                        com.example.model.RecurrenceType.TODAY_ONLY -> Unit
                    }
                }
            }
        }

        if (recurrence == com.example.model.RecurrenceType.TODAY_ONLY && calendar.timeInMillis <= now) {
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_CLASS_REMINDER
            putExtra(EXTRA_CLASS_ID, classSession.id)
            putExtra(EXTRA_OFFSET_MINUTES, offsetMinutes)
            putExtra(EXTRA_IS_EXACT_TIME, isExactTime)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    private fun cancelSpecificAlarm(requestCode: Int) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_CLASS_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancelClassReminder(classId: Long) {
        cancelSpecificAlarm((BASE_LEAD_REQUEST_CODE + classId).toInt())
        cancelSpecificAlarm((BASE_EXACT_REQUEST_CODE + classId).toInt())
    }

    /**
     * Schedule daily morning briefing
     */
    fun scheduleDailyMorningBriefing(morningTime: String, enabled: Boolean) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_MORNING_BRIEFING
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            MORNING_BRIEFING_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val timeParts = morningTime.split(":")
        val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 6
        val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 30

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // If morning time has already passed today, schedule for tomorrow morning
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }
}

