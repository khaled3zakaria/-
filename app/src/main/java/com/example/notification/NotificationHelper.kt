package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.model.ClassSession
import com.example.model.SchoolTask
import com.example.util.ScheduleUtils

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_CLASS_REMINDERS = "channel_teacher_class_reminders"
        const val CHANNEL_MORNING_BRIEFING = "channel_teacher_morning_briefing"
        const val NOTIFICATION_ID_MORNING_BRIEFING = 10001
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Class Reminders Channel
            val classChannel = NotificationChannel(
                CHANNEL_CLASS_REMINDERS,
                "تذكيرات مواعيد الحصص للمعلم",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات تذكيرية قبل بدء الحصة بالوقت المحدد مع الملاحظات والقاعة"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }

            // Morning Briefing Channel
            val briefingChannel = NotificationChannel(
                CHANNEL_MORNING_BRIEFING,
                "التذكير الصباحي المجمع قبل الدوام",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "رسالة صباحية يومية مجمعة بعدد الحصص والشعب والتكليفات المدرسية"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 400, 250, 400)
            }

            notificationManager.createNotificationChannel(classChannel)
            notificationManager.createNotificationChannel(briefingChannel)
        }
    }

    fun showClassReminderNotification(
        classSession: ClassSession,
        minutesBefore: Int,
        isExactTime: Boolean = false
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val notificationId = if (isExactTime) {
            (classSession.id * 10 + 2).toInt()
        } else {
            (classSession.id * 10 + 1).toInt()
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isExactTime) {
            "🔔 حان الآن موعد الحصة! ${classSession.subjectName}"
        } else {
            "⏰ تذكير: موعد الحصة بعد $minutesBefore دقائق (${classSession.subjectName})"
        }

        val subtitle = if (isExactTime) {
            "بدأت الحصة الآن (الساعة ${classSession.startTime}) • شعبة: ${classSession.sectionName}"
        } else {
            "تبدأ في ${classSession.startTime} • شعبة: ${classSession.sectionName}"
        }

        val locationString = if (classSession.classroom.isNotBlank()) {
            " • القاعة: ${classSession.classroom}"
        } else ""

        val bigText = buildString {
            if (isExactTime) {
                append("🔔 بدأ الآن توقيت ${classSession.periodTitle} (${classSession.subjectName})\n")
            } else {
                append("⏰ تذكير مسبق قبل الحصة بـ $minutesBefore دقائق\n")
            }
            append("⏰ وقت الحصة: ${classSession.startTime} - ${classSession.endTime}\n")
            append("👥 الشعبة / الفصل: ${classSession.sectionName}$locationString\n")
            if (classSession.notes.isNotBlank()) {
                append("📝 معلومات وملاحظات المعلم للحصة:\n${classSession.notes}")
            }
        }

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_CLASS_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setBigContentTitle(title)
                    .setSummaryText(classSession.periodTitle)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .build()

        notificationManager.notify(notificationId, notification)
    }

    fun showMorningBriefingNotification(
        todayClasses: List<ClassSession>,
        pendingTasks: List<SchoolTask>
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_MORNING_BRIEFING,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dayName = ScheduleUtils.getDayName(ScheduleUtils.getCurrentDayOfWeek())
        val classCount = todayClasses.size

        val sectionsList = todayClasses.map { it.sectionName }.distinct().joinToString("، ")
        val contentSnippet = if (classCount > 0) {
            "لديك اليوم $classCount حصص للشعب: $sectionsList"
        } else {
            "لا توجد حصص مجدولة لليوم • استمتع بيومك المريح"
        }

        val bigText = buildString {
            append("☀️ تحية صباحية مباركة يا معلمنا الفاضل\n")
            append("📅 يوم $dayName • إجمالي الحصص اليوم: $classCount حصة\n\n")

            if (todayClasses.isNotEmpty()) {
                append("📋 جدول حصص اليوم:\n")
                todayClasses.forEach { cls ->
                    val room = if (cls.classroom.isNotBlank()) " [${cls.classroom}]" else ""
                    append("• ${cls.periodTitle} (${cls.startTime}): ${cls.subjectName} - ${cls.sectionName}$room\n")
                }
            } else {
                append("• لا توجد حصص دراسية مسجلة لهذا اليوم.\n")
            }

            if (pendingTasks.isNotEmpty()) {
                append("\n📌 التكليفات والمهام اليومية (${pendingTasks.size}):\n")
                pendingTasks.take(4).forEach { task ->
                    append("• [${task.category}] ${task.title}\n")
                }
                if (pendingTasks.size > 4) {
                    append("• و ${pendingTasks.size - 4} مهام وتكليفات أخرى...\n")
                }
            }
        }

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_MORNING_BRIEFING)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("☀️ الموجز الصباحي للمعلم ($dayName)")
            .setContentText(contentSnippet)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setBigContentTitle("☀️ الموجز الصباحي للمعلم - $dayName ($classCount حصص)")
                    .setSummaryText("جدول اليوم والتكليفات")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setVibrate(longArrayOf(0, 400, 250, 400))
            .build()

        notificationManager.notify(NOTIFICATION_ID_MORNING_BRIEFING, notification)
    }
}
