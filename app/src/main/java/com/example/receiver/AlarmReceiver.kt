package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.notification.NotificationHelper
import com.example.util.ScheduleUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val notificationHelper = NotificationHelper(context)
        val database = AppDatabase.getDatabase(context)
        val settingsRepo = SettingsRepository(context)

        when (intent.action) {
            AlarmScheduler.ACTION_CLASS_REMINDER -> {
                val classId = intent.getLongExtra(AlarmScheduler.EXTRA_CLASS_ID, -1L)
                val offsetMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_OFFSET_MINUTES, 5)
                val isExactTime = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_EXACT_TIME, false)

                if (classId != -1L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val classSession = database.classDao().getClassById(classId)
                            if (classSession != null && classSession.isReminderEnabled) {
                                notificationHelper.showClassReminderNotification(
                                    classSession = classSession,
                                    minutesBefore = offsetMinutes,
                                    isExactTime = isExactTime
                                )
                                val scheduler = AlarmScheduler(context)
                                val defaultOffset = settingsRepo.settings.value.defaultReminderOffsetMinutes
                                if (classSession.recurrenceEnum().isOneTime()) {
                                    // After the exact-time notification (or lead-only notification) fires, disable one-time reminder
                                    if (isExactTime || !classSession.isExactReminderEnabled) {
                                        database.classDao().updateClass(classSession.copy(isReminderEnabled = false))
                                        scheduler.cancelClassReminder(classSession.id)
                                    }
                                } else {
                                    // Reschedule recurring (WEEKLY / MONTHLY) session
                                    scheduler.scheduleClassReminder(classSession, defaultOffset)
                                }
                            }
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }

            AlarmScheduler.ACTION_MORNING_BRIEFING -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val currentDay = ScheduleUtils.getCurrentDayOfWeek()
                        val todayClasses = database.classDao().getClassesForDaySync(currentDay)
                        val pendingTasks = database.schoolTaskDao().getPendingTasksSync()
                        val currentSettings = settingsRepo.settings.value

                        if (currentSettings.morningBriefingEnabled) {
                            notificationHelper.showMorningBriefingNotification(
                                todayClasses,
                                pendingTasks
                            )
                        }

                        // Reschedule for next day
                        val scheduler = AlarmScheduler(context)
                        scheduler.scheduleDailyMorningBriefing(
                            currentSettings.morningBriefingTime,
                            currentSettings.morningBriefingEnabled
                        )
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            Intent.ACTION_BOOT_COMPLETED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val currentSettings = settingsRepo.settings.value
                        val scheduler = AlarmScheduler(context)

                        // Reschedule morning briefing
                        scheduler.scheduleDailyMorningBriefing(
                            currentSettings.morningBriefingTime,
                            currentSettings.morningBriefingEnabled
                        )

                        // Reschedule all active classes
                        for (day in 1..7) {
                            val classes = database.classDao().getClassesForDaySync(day)
                            classes.forEach { cls ->
                                scheduler.scheduleClassReminder(
                                    cls,
                                    currentSettings.defaultReminderOffsetMinutes
                                )
                            }
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
