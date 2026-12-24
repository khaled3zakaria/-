package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.SchoolStage
import com.example.model.TeacherSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("teacher_settings_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<TeacherSettings> = _settings.asStateFlow()

    private fun loadSettings(): TeacherSettings {
        return TeacherSettings(
            teacherName = prefs.getString("teacher_name", "المعلم الفاضل") ?: "المعلم الفاضل",
            schoolName = prefs.getString("school_name", "مدرسة الأندلس الابتدائية الخاصة للبنين")
                ?: "مدرسة الأندلس الابتدائية الخاصة للبنين",
            schoolStage = SchoolStage.fromCode(prefs.getString("school_stage", SchoolStage.PRIMARY.code)),
            primaryGradeNumber = prefs.getInt("primary_grade_number", 1).coerceAtLeast(1),
            primarySectionNumber = prefs.getInt("primary_section_number", 1)
                .coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE),
            assignedClassesJson = prefs.getString("assigned_classes_json", "") ?: "",
            isSetupCompleted = prefs.getBoolean("is_setup_completed", false),
            defaultReminderOffsetMinutes = prefs.getInt("default_offset_minutes", 5),
            defaultExactReminderEnabled = prefs.getBoolean("default_exact_reminder_enabled", true),
            morningBriefingEnabled = prefs.getBoolean("morning_briefing_enabled", true),
            morningBriefingTime = prefs.getString("morning_briefing_time", "06:30") ?: "06:30",
            vibrateEnabled = prefs.getBoolean("vibrate_enabled", true),
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            schoolTimingsString = prefs.getString("school_timings_string", "") ?: "",
            timingProfilesJson = prefs.getString("timing_profiles_json", "") ?: ""
        )
    }

    fun updateSettings(newSettings: TeacherSettings) {
        prefs.edit()
            .putString("teacher_name", newSettings.teacherName)
            .putString("school_name", newSettings.schoolName)
            .putString("school_stage", newSettings.schoolStage.code)
            .putInt("primary_grade_number", newSettings.primaryGradeNumber)
            .putInt(
                "primary_section_number",
                newSettings.primarySectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)
            )
            .putString("assigned_classes_json", newSettings.assignedClassesJson)
            .putBoolean("is_setup_completed", newSettings.isSetupCompleted)
            .putInt("default_offset_minutes", newSettings.defaultReminderOffsetMinutes)
            .putBoolean("default_exact_reminder_enabled", newSettings.defaultExactReminderEnabled)
            .putBoolean("morning_briefing_enabled", newSettings.morningBriefingEnabled)
            .putString("morning_briefing_time", newSettings.morningBriefingTime)
            .putBoolean("vibrate_enabled", newSettings.vibrateEnabled)
            .putBoolean("sound_enabled", newSettings.soundEnabled)
            .putString("school_timings_string", newSettings.schoolTimingsString)
            .putString("timing_profiles_json", newSettings.timingProfilesJson)
            .apply()
        _settings.value = newSettings
    }

    fun updateDefaultOffsetMinutes(minutes: Int) {
        updateSettings(_settings.value.copy(defaultReminderOffsetMinutes = minutes))
    }

    fun updateDefaultExactReminderEnabled(enabled: Boolean) {
        updateSettings(_settings.value.copy(defaultExactReminderEnabled = enabled))
    }

    fun updateMorningBriefing(enabled: Boolean, time: String) {
        updateSettings(
            _settings.value.copy(
                morningBriefingEnabled = enabled,
                morningBriefingTime = time
            )
        )
    }

    fun updateTeacherAndSchool(
        teacherName: String,
        schoolName: String,
        schoolStage: SchoolStage = _settings.value.schoolStage,
        primaryGradeNumber: Int = _settings.value.primaryGradeNumber,
        primarySectionNumber: Int = _settings.value.primarySectionNumber,
        assignedClassesJson: String = _settings.value.assignedClassesJson
    ) {
        updateSettings(
            _settings.value.copy(
                teacherName = teacherName,
                schoolName = schoolName,
                schoolStage = schoolStage,
                primaryGradeNumber = primaryGradeNumber.coerceIn(1, schoolStage.gradeCount),
                primarySectionNumber = primarySectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE),
                assignedClassesJson = assignedClassesJson
            )
        )
    }

    fun updateTeacherName(name: String) {
        updateSettings(_settings.value.copy(teacherName = name))
    }

    fun markSetupCompleted(completed: Boolean = true) {
        updateSettings(_settings.value.copy(isSetupCompleted = completed))
    }

    fun updateSchoolTimings(timingsString: String) {
        updateSettings(_settings.value.copy(schoolTimingsString = timingsString))
    }

    fun updateTimingProfiles(profilesJson: String, legacyTimingsString: String = _settings.value.schoolTimingsString) {
        updateSettings(
            _settings.value.copy(
                timingProfilesJson = profilesJson,
                schoolTimingsString = legacyTimingsString
            )
        )
    }
}
