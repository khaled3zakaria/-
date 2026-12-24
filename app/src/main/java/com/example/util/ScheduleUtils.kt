package com.example.util

import com.example.model.AssignedClassGroup
import com.example.model.ClassSession
import com.example.model.PeriodTiming
import com.example.model.SchoolStage
import com.example.model.TimingProfile
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ScheduleUtils {

    val DAYS_OF_WEEK = listOf(
        1 to "الأحد",
        2 to "الإثنين",
        3 to "الثلاثاء",
        4 to "الأربعاء",
        5 to "الخميس",
        6 to "الجمعة",
        7 to "السبت"
    )

    // Standard school week in Arab countries
    val DEFAULT_SCHOOL_DAYS = listOf(1, 2, 3, 4, 5)

    val CUSTOM_PERIOD_NAME_SUGGESTIONS = listOf(
        "الطابور الصباحي",
        "القرآن الكريم",
        "حصة نشاط",
        "استراحة 1",
        "استراحة 2",
        "صلاة الظهر",
        "انصراف الطلبة",
        "حصة إضافية",
        "حصة تقوية",
        "الحصة السابعة"
    )

    fun getDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            1 -> "الأحد"
            2 -> "الإثنين"
            3 -> "الثلاثاء"
            4 -> "الأربعاء"
            5 -> "الخميس"
            6 -> "الجمعة"
            7 -> "السبت"
            else -> "اليوم"
        }
    }

    fun parseDayName(name: String): Int {
        val clean = name.trim()
        return when {
            clean.contains("أحد") || clean.contains("احد") -> 1
            clean.contains("إثنين") || clean.contains("اثنين") -> 2
            clean.contains("ثلاثاء") || clean.contains("تلاتاء") -> 3
            clean.contains("أربعاء") || clean.contains("اربعاء") -> 4
            clean.contains("خميس") -> 5
            clean.contains("جمعة") -> 6
            clean.contains("سبت") -> 7
            else -> 1
        }
    }

    fun getCurrentDayOfWeek(): Int {
        return Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    }

    fun getTodayArabicFormatted(): String {
        val calendar = Calendar.getInstance()
        val dayName = getDayName(calendar.get(Calendar.DAY_OF_WEEK))
        val sdf = SimpleDateFormat("d MMMM yyyy", Locale("ar"))
        return "$dayName، ${sdf.format(Date())}"
    }

    // Default 7 school period timing slots
    fun getDefaultPeriodTimings(): List<PeriodTiming> {
        return listOf(
            PeriodTiming(1, "الحصة الأولى", "07:30", "08:15", "CLASS"),
            PeriodTiming(2, "الحصة الثانية", "08:20", "09:05", "CLASS"),
            PeriodTiming(3, "الحصة الثالثة", "09:10", "09:55", "CLASS"),
            PeriodTiming(4, "الحصة الرابعة", "10:25", "11:10", "CLASS"),
            PeriodTiming(5, "الحصة الخامسة", "11:15", "12:00", "CLASS"),
            PeriodTiming(6, "الحصة السادسة", "12:05", "12:50", "CLASS"),
            PeriodTiming(7, "الحصة السابعة", "12:55", "13:35", "CLASS")
        )
    }

    fun getSixPeriodTimings(): List<PeriodTiming> {
        return listOf(
            PeriodTiming(1, "الحصة الأولى", "07:30", "08:10", "CLASS"),
            PeriodTiming(2, "الحصة الثانية", "08:15", "08:55", "CLASS"),
            PeriodTiming(3, "الحصة الثالثة", "09:00", "09:40", "CLASS"),
            PeriodTiming(4, "الحصة الرابعة", "10:05", "10:45", "CLASS"),
            PeriodTiming(5, "الحصة الخامسة", "10:50", "11:30", "CLASS"),
            PeriodTiming(6, "حصة نشاط", "11:35", "12:15", "ACTIVITY")
        )
    }

    fun getDefaultPeriodSlots(): List<PeriodTiming> = getDefaultPeriodTimings()

    fun createSingleTimingPreset(): List<TimingProfile> {
        return listOf(
            TimingProfile(
                id = "profile_unified",
                name = "التوقيت الموحد (طوال الأسبوع)",
                daysOfWeek = listOf(1, 2, 3, 4, 5),
                applicableGrades = emptyList(),
                periods = getDefaultPeriodTimings()
            )
        )
    }

    fun createTwoTimingsPreset(): List<TimingProfile> {
        return listOf(
            TimingProfile(
                id = "profile_sun_wed",
                name = "توقيت الأحد - الأربعاء",
                daysOfWeek = listOf(1, 2, 3, 4),
                applicableGrades = emptyList(),
                periods = getDefaultPeriodTimings()
            ),
            TimingProfile(
                id = "profile_thu",
                name = "توقيت يوم الخميس",
                daysOfWeek = listOf(5),
                applicableGrades = emptyList(),
                periods = getSixPeriodTimings()
            )
        )
    }

    fun createThreeTimingsPreset(): List<TimingProfile> {
        return listOf(
            TimingProfile(
                id = "profile_sun_mon",
                name = "توقيت الأحد والإثنين",
                daysOfWeek = listOf(1, 2),
                applicableGrades = emptyList(),
                periods = getDefaultPeriodTimings()
            ),
            TimingProfile(
                id = "profile_tue_wed",
                name = "توقيت الثلاثاء والأربعاء",
                daysOfWeek = listOf(3, 4),
                applicableGrades = emptyList(),
                periods = listOf(
                    PeriodTiming(1, "حصة قرآن", "07:30", "08:00", "QURAN"),
                    PeriodTiming(2, "الحصة الأولى", "08:05", "08:45", "CLASS"),
                    PeriodTiming(3, "الحصة الثانية", "08:50", "09:30", "CLASS"),
                    PeriodTiming(4, "الحصة الثالثة", "09:35", "10:15", "CLASS"),
                    PeriodTiming(5, "الحصة الرابعة", "10:40", "11:20", "CLASS"),
                    PeriodTiming(6, "الحصة الخامسة", "11:25", "12:05", "CLASS"),
                    PeriodTiming(7, "الحصة السادسة", "12:10", "12:50", "CLASS")
                )
            ),
            TimingProfile(
                id = "profile_thu_3",
                name = "توقيت يوم الخميس",
                daysOfWeek = listOf(5),
                applicableGrades = emptyList(),
                periods = getSixPeriodTimings()
            )
        )
    }

    fun createMultiGradePreset(stage: SchoolStage): List<TimingProfile> {
        return if (stage == SchoolStage.PRIMARY) {
            listOf(
                TimingProfile(
                    id = "profile_grades_1_2",
                    name = "توقيت الصفوف الأولية (1 - 2)",
                    daysOfWeek = listOf(1, 2, 3, 4, 5),
                    applicableGrades = listOf(1, 2),
                    periods = getSixPeriodTimings()
                ),
                TimingProfile(
                    id = "profile_grades_3_4",
                    name = "توقيت الصفوف المتوسطة (3 - 4)",
                    daysOfWeek = listOf(1, 2, 3, 4, 5),
                    applicableGrades = listOf(3, 4),
                    periods = getDefaultPeriodTimings()
                ),
                TimingProfile(
                    id = "profile_grades_5_6",
                    name = "توقيت الصفوف العليا (5 - 6)",
                    daysOfWeek = listOf(1, 2, 3, 4, 5),
                    applicableGrades = listOf(5, 6),
                    periods = listOf(
                        PeriodTiming(1, "الحصة الأولى", "07:30", "08:20", "CLASS"),
                        PeriodTiming(2, "الحصة الثانية", "08:25", "09:15", "CLASS"),
                        PeriodTiming(3, "الحصة الثالثة", "09:20", "10:10", "CLASS"),
                        PeriodTiming(4, "الحصة الرابعة", "10:35", "11:25", "CLASS"),
                        PeriodTiming(5, "الحصة الخامسة", "11:30", "12:20", "CLASS"),
                        PeriodTiming(6, "الحصة السادسة", "12:25", "13:15", "CLASS"),
                        PeriodTiming(7, "حصة نشاط / تقوية", "13:20", "14:00", "ACTIVITY")
                    )
                )
            )
        } else {
            listOf(
                TimingProfile(
                    id = "profile_grade_1",
                    name = "توقيت ${stage.gradeLabel(1)}",
                    daysOfWeek = listOf(1, 2, 3, 4, 5),
                    applicableGrades = listOf(1),
                    periods = getSixPeriodTimings()
                ),
                TimingProfile(
                    id = "profile_grades_2_3",
                    name = "توقيت ${stage.shortGradeLabel(2)} و${stage.shortGradeLabel(3)}",
                    daysOfWeek = listOf(1, 2, 3, 4, 5),
                    applicableGrades = listOf(2, 3),
                    periods = getDefaultPeriodTimings()
                )
            )
        }
    }

    /**
     * Exact multi-day & multi-grade school bell schedule for
     * مدرسة الأندلس الابتدائية الخاصة للبنين (العام الدراسي 2026 / 2027 م):
     * - 4 grade-specific profiles for الأحد - الأربعاء (7 classes × 40m + القرآن الكريم 20m)
     * - 4 grade-specific profiles for الخميس (6 classes × 45m + حصة نشاط 30m)
     */
    fun createAndalusSchoolPreset(): List<TimingProfile> {
        val sunToWed = listOf(1, 2, 3, 4)
        val thursday = listOf(5)
        return listOf(
            // ==================== الأحد - الأربعاء ====================
            TimingProfile(
                id = "andalus_sun_wed_g1_2",
                name = "الأحد - الأربعاء • صفوف (1 - 2)",
                daysOfWeek = sunToWed,
                applicableGrades = listOf(1, 2),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:00", "ASSEMBLY"),
                    PeriodTiming(2, "القرآن الكريم", "07:00", "07:20", "QURAN"),
                    PeriodTiming(3, "الحصة الأولى", "07:20", "08:00", "CLASS"),
                    PeriodTiming(4, "استراحة 1", "08:00", "08:20", "BREAK"),
                    PeriodTiming(5, "الحصة الثانية", "08:20", "09:00", "CLASS"),
                    PeriodTiming(6, "الحصة الثالثة", "09:00", "09:40", "CLASS"),
                    PeriodTiming(7, "الحصة الرابعة", "09:40", "10:20", "CLASS"),
                    PeriodTiming(8, "الحصة الخامسة", "10:20", "11:00", "CLASS"),
                    PeriodTiming(9, "استراحة 2", "11:00", "11:10", "BREAK"),
                    PeriodTiming(10, "الحصة السادسة", "11:10", "11:50", "CLASS"),
                    PeriodTiming(11, "الحصة السابعة", "11:50", "12:30", "CLASS"),
                    PeriodTiming(12, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            ),
            TimingProfile(
                id = "andalus_sun_wed_g3_4",
                name = "الأحد - الأربعاء • صفوف (3 - 4)",
                daysOfWeek = sunToWed,
                applicableGrades = listOf(3, 4),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:00", "ASSEMBLY"),
                    PeriodTiming(2, "القرآن الكريم", "07:00", "07:20", "QURAN"),
                    PeriodTiming(3, "الحصة الأولى", "07:20", "08:00", "CLASS"),
                    PeriodTiming(4, "الحصة الثانية", "08:00", "08:40", "CLASS"),
                    PeriodTiming(5, "استراحة 1", "08:40", "09:00", "BREAK"),
                    PeriodTiming(6, "الحصة الثالثة", "09:00", "09:40", "CLASS"),
                    PeriodTiming(7, "الحصة الرابعة", "09:40", "10:20", "CLASS"),
                    PeriodTiming(8, "الحصة الخامسة", "10:20", "11:00", "CLASS"),
                    PeriodTiming(9, "الحصة السادسة", "11:00", "11:40", "CLASS"),
                    PeriodTiming(10, "الحصة السابعة", "11:40", "12:20", "CLASS"),
                    PeriodTiming(11, "صلاة الظهر", "12:20", "12:30", "PRAYER"),
                    PeriodTiming(12, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            ),
            TimingProfile(
                id = "andalus_sun_wed_g5",
                name = "الأحد - الأربعاء • الصف الخامس",
                daysOfWeek = sunToWed,
                applicableGrades = listOf(5),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:00", "ASSEMBLY"),
                    PeriodTiming(2, "القرآن الكريم", "07:00", "07:20", "QURAN"),
                    PeriodTiming(3, "الحصة الأولى", "07:20", "08:00", "CLASS"),
                    PeriodTiming(4, "الحصة الثانية", "08:00", "08:40", "CLASS"),
                    PeriodTiming(5, "الحصة الثالثة", "08:40", "09:20", "CLASS"),
                    PeriodTiming(6, "استراحة 1", "09:20", "09:40", "BREAK"),
                    PeriodTiming(7, "الحصة الرابعة", "09:40", "10:20", "CLASS"),
                    PeriodTiming(8, "الحصة الخامسة", "10:20", "11:00", "CLASS"),
                    PeriodTiming(9, "الحصة السادسة", "11:00", "11:40", "CLASS"),
                    PeriodTiming(10, "الحصة السابعة", "11:40", "12:20", "CLASS"),
                    PeriodTiming(11, "صلاة الظهر", "12:20", "12:30", "PRAYER"),
                    PeriodTiming(12, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            ),
            TimingProfile(
                id = "andalus_sun_wed_g6",
                name = "الأحد - الأربعاء • الصف السادس",
                daysOfWeek = sunToWed,
                applicableGrades = listOf(6),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:00", "ASSEMBLY"),
                    PeriodTiming(2, "القرآن الكريم", "07:00", "07:20", "QURAN"),
                    PeriodTiming(3, "الحصة الأولى", "07:20", "08:00", "CLASS"),
                    PeriodTiming(4, "الحصة الثانية", "08:00", "08:40", "CLASS"),
                    PeriodTiming(5, "الحصة الثالثة", "08:40", "09:20", "CLASS"),
                    PeriodTiming(6, "الحصة الرابعة", "09:20", "10:00", "CLASS"),
                    PeriodTiming(7, "استراحة 1", "10:00", "10:20", "BREAK"),
                    PeriodTiming(8, "الحصة الخامسة", "10:20", "11:00", "CLASS"),
                    PeriodTiming(9, "الحصة السادسة", "11:00", "11:40", "CLASS"),
                    PeriodTiming(10, "الحصة السابعة", "11:40", "12:20", "CLASS"),
                    PeriodTiming(11, "صلاة الظهر", "12:20", "12:30", "PRAYER"),
                    PeriodTiming(12, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            ),
            // ==================== الخميس ====================
            TimingProfile(
                id = "andalus_thu_g1_2",
                name = "الخميس • صفوف (1 - 2)",
                daysOfWeek = thursday,
                applicableGrades = listOf(1, 2),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:05", "ASSEMBLY"),
                    PeriodTiming(2, "الحصة الأولى", "07:00", "07:45", "CLASS"),
                    PeriodTiming(3, "حصة نشاط", "07:45", "08:15", "ACTIVITY"),
                    PeriodTiming(4, "استراحة 1", "08:15", "08:35", "BREAK"),
                    PeriodTiming(5, "الحصة الثانية", "08:35", "09:20", "CLASS"),
                    PeriodTiming(6, "الحصة الثالثة", "09:20", "10:05", "CLASS"),
                    PeriodTiming(7, "الحصة الرابعة", "10:05", "10:50", "CLASS"),
                    PeriodTiming(8, "الحصة الخامسة", "10:50", "11:35", "CLASS"),
                    PeriodTiming(9, "استراحة 2", "11:35", "11:45", "BREAK"),
                    PeriodTiming(10, "الحصة السادسة", "11:45", "12:30", "CLASS"),
                    PeriodTiming(11, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            ),
            TimingProfile(
                id = "andalus_thu_g3_4",
                name = "الخميس • صفوف (3 - 4)",
                daysOfWeek = thursday,
                applicableGrades = listOf(3, 4),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:00", "ASSEMBLY"),
                    PeriodTiming(2, "الحصة الأولى", "07:00", "07:45", "CLASS"),
                    PeriodTiming(3, "حصة نشاط", "07:45", "08:15", "ACTIVITY"),
                    PeriodTiming(4, "الحصة الثانية", "08:15", "09:00", "CLASS"),
                    PeriodTiming(5, "استراحة 1", "09:00", "09:20", "BREAK"),
                    PeriodTiming(6, "الحصة الثالثة", "09:20", "10:05", "CLASS"),
                    PeriodTiming(7, "الحصة الرابعة", "10:05", "10:50", "CLASS"),
                    PeriodTiming(8, "الحصة الخامسة", "10:50", "11:35", "CLASS"),
                    PeriodTiming(9, "الحصة السادسة", "11:35", "12:20", "CLASS"),
                    PeriodTiming(10, "صلاة الظهر", "12:20", "12:30", "PRAYER"),
                    PeriodTiming(11, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            ),
            TimingProfile(
                id = "andalus_thu_g5",
                name = "الخميس • الصف الخامس",
                daysOfWeek = thursday,
                applicableGrades = listOf(5),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:00", "ASSEMBLY"),
                    PeriodTiming(2, "الحصة الأولى", "07:00", "07:45", "CLASS"),
                    PeriodTiming(3, "حصة نشاط", "07:45", "08:15", "ACTIVITY"),
                    PeriodTiming(4, "الحصة الثانية", "08:15", "09:00", "CLASS"),
                    PeriodTiming(5, "الحصة الثالثة", "09:00", "09:45", "CLASS"),
                    PeriodTiming(6, "استراحة 1", "09:45", "10:05", "BREAK"),
                    PeriodTiming(7, "الحصة الرابعة", "10:05", "10:50", "CLASS"),
                    PeriodTiming(8, "الحصة الخامسة", "10:50", "11:35", "CLASS"),
                    PeriodTiming(9, "الحصة السادسة", "11:35", "12:20", "CLASS"),
                    PeriodTiming(10, "صلاة الظهر", "12:20", "12:30", "PRAYER"),
                    PeriodTiming(11, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            ),
            TimingProfile(
                id = "andalus_thu_g6",
                name = "الخميس • الصف السادس",
                daysOfWeek = thursday,
                applicableGrades = listOf(6),
                periods = listOf(
                    PeriodTiming(1, "الطابور الصباحي", "06:45", "07:00", "ASSEMBLY"),
                    PeriodTiming(2, "الحصة الأولى", "07:00", "07:45", "CLASS"),
                    PeriodTiming(3, "حصة نشاط", "07:45", "08:15", "ACTIVITY"),
                    PeriodTiming(4, "الحصة الثانية", "08:15", "09:00", "CLASS"),
                    PeriodTiming(5, "الحصة الثالثة", "09:00", "09:45", "CLASS"),
                    PeriodTiming(6, "الحصة الرابعة", "09:45", "10:30", "CLASS"),
                    PeriodTiming(7, "استراحة 1", "10:30", "10:50", "BREAK"),
                    PeriodTiming(8, "الحصة الخامسة", "10:50", "11:35", "CLASS"),
                    PeriodTiming(9, "الحصة السادسة", "11:35", "12:20", "CLASS"),
                    PeriodTiming(10, "صلاة الظهر", "12:20", "12:30", "PRAYER"),
                    PeriodTiming(11, "انصراف الطلبة", "12:30", "12:30", "DISMISSAL")
                )
            )
        )
    }

    fun resolveProfileForDayAndGrade(
        profiles: List<TimingProfile>,
        dayOfWeek: Int,
        gradeNumber: Int?
    ): TimingProfile? {
        if (profiles.isEmpty()) return null
        if (gradeNumber != null) {
            profiles.firstOrNull { dayOfWeek in it.daysOfWeek && gradeNumber in it.applicableGrades }
                ?.let { return it }
        }
        profiles.firstOrNull { dayOfWeek in it.daysOfWeek && it.applicableGrades.isEmpty() }
            ?.let { return it }
        profiles.firstOrNull { dayOfWeek in it.daysOfWeek }
            ?.let { return it }
        if (gradeNumber != null) {
            profiles.firstOrNull { gradeNumber in it.applicableGrades }?.let { return it }
        }
        return profiles.firstOrNull()
    }

    fun resolvePeriodsForDayAndGrade(
        profiles: List<TimingProfile>,
        dayOfWeek: Int,
        gradeNumber: Int?
    ): List<PeriodTiming> {
        return resolveProfileForDayAndGrade(profiles, dayOfWeek, gradeNumber)?.periods
            ?: getDefaultPeriodTimings()
    }

    fun formatDaysSummary(days: List<Int>): String {
        val sorted = days.distinct().sorted()
        if (sorted.isEmpty()) return "بدون أيام محددة"
        if (sorted == DEFAULT_SCHOOL_DAYS) return "الأحد - الخميس (طوال الأسبوع)"
        return sorted.joinToString("، ") { getDayName(it) }
    }

    fun formatGradesSummary(grades: List<Int>, stage: SchoolStage): String {
        val sorted = grades.distinct().sorted().filter { it in 1..stage.gradeCount }
        if (sorted.isEmpty() || sorted.size == stage.gradeCount) return "جميع الصفوف"
        return "الصفوف: " + sorted.joinToString("، ") { stage.shortGradeLabel(it) }
    }

    fun encodeTimingProfiles(profiles: List<TimingProfile>): String {
        val rootArray = JSONArray()
        profiles.forEach { profile ->
            val obj = JSONObject().apply {
                put("id", profile.id)
                put("name", profile.name)
                put("daysOfWeek", JSONArray(profile.daysOfWeek))
                put("applicableGrades", JSONArray(profile.applicableGrades))
                val periodsArr = JSONArray()
                profile.periods.forEach { period ->
                    periodsArr.put(
                        JSONObject().apply {
                            put("periodNumber", period.periodNumber)
                            put("periodName", period.periodName)
                            put("startTime", period.startTime)
                            put("endTime", period.endTime)
                            put("periodType", period.periodType)
                        }
                    )
                }
                put("periods", periodsArr)
            }
            rootArray.put(obj)
        }
        return rootArray.toString()
    }

    fun decodeTimingProfiles(json: String, legacyFlatTimings: String = ""): List<TimingProfile> {
        if (json.isBlank()) {
            if (legacyFlatTimings.isBlank()) {
                return createAndalusSchoolPreset()
            }
            val fallbackPeriods = decodePeriodTimings(legacyFlatTimings)
            return listOf(
                TimingProfile(
                    id = "profile_default",
                    name = "التوقيت الموحد (طوال الأسبوع)",
                    daysOfWeek = DEFAULT_SCHOOL_DAYS,
                    applicableGrades = emptyList(),
                    periods = fallbackPeriods
                )
            )
        }
        return try {
            val arr = JSONArray(json)
            val result = mutableListOf<TimingProfile>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val daysArr = obj.optJSONArray("daysOfWeek") ?: JSONArray()
                val days = (0 until daysArr.length()).map { daysArr.getInt(it) }.ifEmpty { DEFAULT_SCHOOL_DAYS }
                val gradesArr = obj.optJSONArray("applicableGrades") ?: JSONArray()
                val grades = (0 until gradesArr.length()).map { gradesArr.getInt(it) }
                val periodsArr = obj.optJSONArray("periods") ?: JSONArray()
                val periods = mutableListOf<PeriodTiming>()
                for (p in 0 until periodsArr.length()) {
                    val pObj = periodsArr.getJSONObject(p)
                    periods.add(
                        PeriodTiming(
                            periodNumber = pObj.optInt("periodNumber", p + 1),
                            periodName = pObj.optString("periodName", "الحصة ${p + 1}"),
                            startTime = pObj.optString("startTime", "07:30"),
                            endTime = pObj.optString("endTime", "08:15"),
                            periodType = pObj.optString("periodType", "CLASS")
                        )
                    )
                }
                result.add(
                    TimingProfile(
                        id = obj.optString("id", "profile_$i"),
                        name = obj.optString("name", "توقيت ${i + 1}"),
                        daysOfWeek = days,
                        applicableGrades = grades,
                        periods = periods.ifEmpty { getDefaultPeriodTimings() }
                    )
                )
            }
            result.ifEmpty { createSingleTimingPreset() }
        } catch (_: Exception) {
            createSingleTimingPreset()
        }
    }

    fun encodeAssignedClasses(classes: List<AssignedClassGroup>): String {
        val arr = JSONArray()
        classes.forEach { group ->
            arr.put(
                JSONObject().apply {
                    put("gradeNumber", group.gradeNumber)
                    put("sectionNumber", group.sectionNumber)
                }
            )
        }
        return arr.toString()
    }

    fun decodeAssignedClasses(
        json: String,
        fallbackGrade: Int = 1,
        fallbackSection: Int = 1
    ): List<AssignedClassGroup> {
        if (json.isBlank()) {
            return listOf(AssignedClassGroup(fallbackGrade, fallbackSection))
        }
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<AssignedClassGroup>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    AssignedClassGroup(
                        gradeNumber = obj.optInt("gradeNumber", fallbackGrade).coerceAtLeast(1),
                        sectionNumber = obj.optInt("sectionNumber", fallbackSection)
                            .coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)
                    )
                )
            }
            list.ifEmpty { listOf(AssignedClassGroup(fallbackGrade, fallbackSection)) }
        } catch (_: Exception) {
            listOf(AssignedClassGroup(fallbackGrade, fallbackSection))
        }
    }

    fun encodePeriodTimings(timings: List<PeriodTiming>): String {
        return timings.joinToString(";") { "${it.periodNumber}|${it.periodName}|${it.startTime}|${it.endTime}" }
    }

    fun decodePeriodTimings(encoded: String): List<PeriodTiming> {
        if (encoded.isBlank()) return getDefaultPeriodTimings()
        return try {
            encoded.split(";").mapNotNull { part ->
                val tokens = part.split("|")
                if (tokens.size >= 4) {
                    PeriodTiming(
                        periodNumber = tokens[0].toIntOrNull() ?: 1,
                        periodName = tokens[1],
                        startTime = tokens[2],
                        endTime = tokens[3]
                    )
                } else null
            }
        } catch (_: Exception) {
            getDefaultPeriodTimings()
        }
    }

    val SUBJECT_COLORS = listOf(
        "#2563EB", // Electric Royal Blue - الرياضيات
        "#059669", // Emerald Green - العلوم
        "#7C3AED", // Vivid Violet - اللغة العربية
        "#E11D48", // Vibrant Rose - اللغة الإنجليزية
        "#EA580C", // Warm Tangerine - الدراسات الإسلامية
        "#0891B2", // Tropical Cyan - الحاسب وتقنية المعلومات
        "#C026D3", // Radiant Fuchsia - الاجتماعيات والتاريخ
        "#0D9488"  // Deep Teal - التربية الفنية/البدنية
    )

    /**
     * Finds the next upcoming class for today based on current time
     */
    fun findNextUpcomingClass(todayClasses: List<ClassSession>): ClassSession? {
        val now = Calendar.getInstance()
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        return todayClasses
            .filter { session ->
                val parts = session.startTime.split(":")
                if (parts.size == 2) {
                    val classMinutes = (parts[0].toIntOrNull() ?: 0) * 60 + (parts[1].toIntOrNull() ?: 0)
                    classMinutes >= currentMinutes
                } else false
            }
            .minByOrNull { session ->
                val parts = session.startTime.split(":")
                (parts[0].toIntOrNull() ?: 0) * 60 + (parts[1].toIntOrNull() ?: 0)
            }
    }

    /**
     * Minutes until class starts (negative if passed)
     */
    fun getMinutesUntilClass(session: ClassSession): Int {
        val now = Calendar.getInstance()
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val parts = session.startTime.split(":")
        if (parts.size == 2) {
            val classMinutes = (parts[0].toIntOrNull() ?: 0) * 60 + (parts[1].toIntOrNull() ?: 0)
            return classMinutes - currentMinutes
        }
        return 0
    }
}
