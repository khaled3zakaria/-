package com.example.model

enum class SchoolStage(
    val code: String,
    val arabicName: String,
    val gradeCount: Int,
    val shortSuffix: String
) {
    PRIMARY("PRIMARY", "المرحلة الابتدائية", 6, "ابتدائي"),
    MIDDLE("MIDDLE", "المرحلة الإعدادية / المتوسطة", 3, "إعدادي"),
    HIGH("HIGH", "المرحلة الثانوية", 3, "ثانوي");

    fun gradeNumbers(): List<Int> = (1..gradeCount).toList()

    fun gradeLabel(gradeNumber: Int): String {
        val ordinal = when (gradeNumber) {
            1 -> "الصف الأول"
            2 -> "الصف الثاني"
            3 -> "الصف الثالث"
            4 -> "الصف الرابع"
            5 -> "الصف الخامس"
            6 -> "الصف السادس"
            else -> "الصف $gradeNumber"
        }
        return "$ordinal $shortSuffix"
    }

    fun shortGradeLabel(gradeNumber: Int): String = when (gradeNumber) {
        1 -> "الأول"
        2 -> "الثاني"
        3 -> "الثالث"
        4 -> "الرابع"
        5 -> "الخامس"
        6 -> "السادس"
        else -> "صف $gradeNumber"
    }

    companion object {
        const val MAX_SECTIONS_PER_GRADE = 20

        fun fromCode(code: String?): SchoolStage {
            return entries.firstOrNull { it.code == code } ?: PRIMARY
        }
    }
}

data class AssignedClassGroup(
    val gradeNumber: Int,
    val sectionNumber: Int
) {
    fun displayLabel(stage: SchoolStage): String {
        return "${stage.shortGradeLabel(gradeNumber)} / شعبة $sectionNumber"
    }

    fun fullDisplayLabel(stage: SchoolStage): String {
        return "${stage.gradeLabel(gradeNumber)} - شعبة $sectionNumber"
    }
}

data class PeriodTiming(
    val periodNumber: Int,
    val periodName: String = "الحصة $periodNumber",
    val startTime: String, // "HH:mm"
    val endTime: String,   // "HH:mm"
    val periodType: String = "CLASS" // CLASS, ACTIVITY, QURAN, BREAK, PRAYER, ASSEMBLY, DISMISSAL, EXTRA
) {
    fun isTeachingPeriod(): Boolean {
        return periodType !in setOf("ASSEMBLY", "BREAK", "PRAYER", "DISMISSAL")
    }

    fun durationMinutes(): Int {
        val start = parseMinutes(startTime) ?: return 0
        val end = parseMinutes(endTime) ?: return 0
        return (end - start).coerceAtLeast(0)
    }

    private fun parseMinutes(time: String): Int? {
        val parts = time.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 60 + m
    }
}

/**
 * Represents a school bell schedule profile that applies to specific days of the week
 * and optionally specific grades within the school stage.
 */
data class TimingProfile(
    val id: String,
    val name: String,
    val daysOfWeek: List<Int>, // 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri, 7=Sat
    val applicableGrades: List<Int> = emptyList(), // empty = all grades
    val periods: List<PeriodTiming>
)
