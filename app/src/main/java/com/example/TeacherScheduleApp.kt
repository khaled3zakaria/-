package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.data.TeacherRepository
import com.example.notification.NotificationHelper
import com.example.receiver.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TeacherScheduleApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var repository: TeacherRepository
        private set

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var notificationHelper: NotificationHelper
        private set

    lateinit var alarmScheduler: AlarmScheduler
        private set

    override fun onCreate() {
        super.onCreate()

        database = AppDatabase.getDatabase(this)
        repository = TeacherRepository(database.classDao(), database.schoolTaskDao())
        settingsRepository = SettingsRepository(this)
        notificationHelper = NotificationHelper(this)
        alarmScheduler = AlarmScheduler(this)

        // Pre-create notification channels
        notificationHelper.createNotificationChannels()

        // Seed initial data and setup background briefing schedule
        CoroutineScope(Dispatchers.IO).launch {
            repository.seedInitialDataIfEmpty()
            val settings = settingsRepository.settings.value
            alarmScheduler.scheduleDailyMorningBriefing(
                settings.morningBriefingTime,
                settings.morningBriefingEnabled
            )
        }
    }
}
