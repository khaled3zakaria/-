package com.example.model

data class TeacherSettings(
    val teacherName: String = "المعلم الفاضل",
    val schoolName: String = "مدرستي",
    val schoolStage: SchoolStage = SchoolStage.PRIMARY,
    val primaryGradeNumber: Int = 1,
    val primarySectionNumber: Int = 1,
    val assignedClassesJson: String = "",
    val isSetupCompleted: Boolean = false,
    val defaultReminderOffsetMinutes: Int = 5, // دقائق التذكير المسبق قبل الحصة (5، 10، 15...)
    val defaultExactReminderEnabled: Boolean = true, // تذكير بوقت الحصة بالضبط (ثابت عند وقت البدء)
    val morningBriefingEnabled: Boolean = true, // تفعيل التذكير الصباحي المجمع
    val morningBriefingTime: String = "06:30", // وقت التذكير الصباحي المجمع (HH:mm)
    val vibrateEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val schoolTimingsString: String = "", // Legacy flat timings fallback
    val timingProfilesJson: String = ""   // JSON array of TimingProfile supporting multi-day & multi-grade schedules
)
