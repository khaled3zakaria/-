package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SessionCategory(val code: String, val arabicLabel: String, val defaultColorHex: String) {
    REGULAR("REGULAR", "حصة أساسية", "#4F46E5"),
    ACTIVITY("ACTIVITY", "حصة نشاط", "#F97316"),
    QURAN("QURAN", "حصة قرآن", "#0D9488"),
    SUBSTITUTE("SUBSTITUTE", "حصة احتياطي", "#E11D48"),
    EXTRA("EXTRA", "حصة إضافية", "#7C3AED");

    companion object {
        fun fromCode(code: String?): SessionCategory {
            return entries.firstOrNull { it.code == code } ?: REGULAR
        }
    }
}

enum class RecurrenceType(val code: String, val arabicLabel: String, val shortBadge: String, val helperText: String) {
    WEEKLY(
        code = "WEEKLY",
        arabicLabel = "دورية كل أسبوع",
        shortBadge = "كل أسبوع",
        helperText = "تتكرر تلقائياً كل أسبوع في نفس اليوم والوقت"
    ),
    MONTHLY(
        code = "MONTHLY",
        arabicLabel = "دورية كل شهر",
        shortBadge = "كل شهر",
        helperText = "تتكرر تلقائياً مرة كل شهر في نفس الموعد"
    ),
    THIS_WEEK_ONLY(
        code = "THIS_WEEK_ONLY",
        arabicLabel = "لهذا الأسبوع فقط",
        shortBadge = "هذا الأسبوع فقط",
        helperText = "تُذكّرك مرة واحدة خلال هذا الأسبوع ثم تتوقف تلقائياً"
    ),
    TODAY_ONLY(
        code = "TODAY_ONLY",
        arabicLabel = "لهذا اليوم فقط",
        shortBadge = "اليوم فقط",
        helperText = "مخصصة لهذا اليوم فقط (مثل الاحتياطي أو نشاط طارئ) ولا تتكرر لاحقاً"
    );

    fun isOneTime(): Boolean = this == THIS_WEEK_ONLY || this == TODAY_ONLY

    companion object {
        fun fromCode(code: String?): RecurrenceType {
            return entries.firstOrNull { it.code == code } ?: WEEKLY
        }
    }
}

@Entity(tableName = "class_sessions")
data class ClassSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dayOfWeek: Int, // 1 = Sunday, 2 = Monday, ... 7 = Saturday (Calendar constants)
    val periodNumber: Int, // 1, 2, 3, 4, 5, 6, 7, 8...
    val periodTitle: String = "الحصة $periodNumber",
    val subjectName: String, // e.g. رياضيات، لغة عربية، علوم، حصة نشاط، حصة احتياطي...
    val sectionName: String, // الشعبة / الصف e.g. 1/أ، الصف الخامس / شعبة 2
    val startTime: String, // "08:00"
    val endTime: String, // "08:45"
    val classroom: String = "", // القاعة / المعمل / رقم الفصل
    val notes: String = "", // معلومات إضافية للتذكير بها مع الحصة
    val customReminderOffsetMinutes: Int? = null, // دقائق التذكير المسبق
    val isReminderEnabled: Boolean = true, // مفتاح التذكير العام
    val isLeadReminderEnabled: Boolean = true, // تذكير قبل الحصة
    val isExactReminderEnabled: Boolean = true, // تذكير بوقت الحصة بالضبط
    val colorHex: String = "#4F46E5", // Color for subject chip/card
    val sessionCategory: String = SessionCategory.REGULAR.code, // REGULAR, ACTIVITY, QURAN, SUBSTITUTE, EXTRA
    val recurrenceType: String = RecurrenceType.WEEKLY.code, // WEEKLY, MONTHLY, THIS_WEEK_ONLY, TODAY_ONLY
    val specificDateLabel: String = "" // Optional Arabic date tag for one-time / monthly sessions
) {
    fun getEffectiveOffsetMinutes(defaultOffset: Int): Int {
        return customReminderOffsetMinutes ?: defaultOffset
    }

    fun categoryEnum(): SessionCategory = SessionCategory.fromCode(sessionCategory)

    fun recurrenceEnum(): RecurrenceType = RecurrenceType.fromCode(recurrenceType)
}
