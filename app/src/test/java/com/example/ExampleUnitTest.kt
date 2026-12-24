package com.example

import com.example.model.ClassSession
import com.example.model.PeriodTiming
import com.example.util.ScheduleUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testPeriodTimingsEncodingAndDecoding() {
        val originalTimings = listOf(
            PeriodTiming(1, "الحصة الأولى", "07:30", "08:15"),
            PeriodTiming(2, "الحصة الثانية", "08:20", "09:05"),
            PeriodTiming(3, "الحصة الثالثة", "09:10", "09:55")
        )
        val encoded = ScheduleUtils.encodePeriodTimings(originalTimings)
        val decoded = ScheduleUtils.decodePeriodTimings(encoded)

        assertEquals(3, decoded.size)
        assertEquals("07:30", decoded[0].startTime)
        assertEquals("08:15", decoded[0].endTime)
        assertEquals("الحصة الثانية", decoded[1].periodName)
    }

    @Test
    fun testClassSessionDualRemindersDefaults() {
        val session = ClassSession(
            dayOfWeek = 1, // الأحد
            periodNumber = 1,
            periodTitle = "الحصة الأولى",
            subjectName = "رياضيات",
            sectionName = "أول ثانوي أ",
            startTime = "07:30",
            endTime = "08:15",
            customReminderOffsetMinutes = 5,
            isLeadReminderEnabled = true,
            isExactReminderEnabled = true
        )

        assertTrue(session.isReminderEnabled)
        assertTrue(session.isLeadReminderEnabled)
        assertTrue(session.isExactReminderEnabled)
        assertEquals(5, session.getEffectiveOffsetMinutes(5))
    }

    @Test
    fun testNextUpcomingClassCalculation() {
        val sessions = listOf(
            ClassSession(
                dayOfWeek = 1,
                periodNumber = 1,
                periodTitle = "الحصة الأولى",
                subjectName = "فيزياء",
                sectionName = "1/أ",
                startTime = "07:30",
                endTime = "08:15"
            ),
            ClassSession(
                dayOfWeek = 1,
                periodNumber = 2,
                periodTitle = "الحصة الثانية",
                subjectName = "كيمياء",
                sectionName = "2/ب",
                startTime = "23:59",
                endTime = "23:59"
            )
        )

        val next = ScheduleUtils.findNextUpcomingClass(sessions)
        assertNotNull(next)
    }

    @Test
    fun testArabicKeyboardConverterMapsPhysicalKeysAndPreservesArabic() {
        // Typing "محمد" on Arabic-101 keyboard sends "lpl]"
        var text = ""
        text = com.example.ui.components.ArabicKeyboardConverter.processInput(text, "l", true)
        text = com.example.ui.components.ArabicKeyboardConverter.processInput(text, "${text}p", true)
        text = com.example.ui.components.ArabicKeyboardConverter.processInput(text, "${text}l", true)
        text = com.example.ui.components.ArabicKeyboardConverter.processInput(text, "${text}]", true)
        assertEquals("محمد", text)

        // Native Arabic input passes through completely untouched
        val nativeArabic = com.example.ui.components.ArabicKeyboardConverter.processInput("", "مدرسة النور", true)
        assertEquals("مدرسة النور", nativeArabic)

        // When disabled, English letters pass through untouched
        val english = com.example.ui.components.ArabicKeyboardConverter.processInput("", "School", false)
        assertEquals("School", english)
    }

    @Test
    fun testSchoolStageGradeCountsAndSectionLimit() {
        assertEquals(6, com.example.model.SchoolStage.PRIMARY.gradeCount)
        assertEquals(3, com.example.model.SchoolStage.MIDDLE.gradeCount)
        assertEquals(3, com.example.model.SchoolStage.HIGH.gradeCount)
        assertEquals(20, com.example.model.SchoolStage.MAX_SECTIONS_PER_GRADE)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), com.example.model.SchoolStage.PRIMARY.gradeNumbers())
        assertEquals(listOf(1, 2, 3), com.example.model.SchoolStage.MIDDLE.gradeNumbers())
        assertEquals(listOf(1, 2, 3), com.example.model.SchoolStage.HIGH.gradeNumbers())
    }

    @Test
    fun testPeriodDurationAndAssignedClassFormatting() {
        val quranPeriod = PeriodTiming(2, "حصة قرآن", "08:20", "08:50", "QURAN")
        val extraPeriod = PeriodTiming(7, "حصة إضافية", "13:15", "14:05", "EXTRA")
        assertEquals(30, quranPeriod.durationMinutes())
        assertEquals(50, extraPeriod.durationMinutes())

        val group = com.example.model.AssignedClassGroup(gradeNumber = 4, sectionNumber = 12)
        assertEquals("الرابع / شعبة 12", group.displayLabel(com.example.model.SchoolStage.PRIMARY))
        assertEquals("الصف الرابع ابتدائي - شعبة 12", group.fullDisplayLabel(com.example.model.SchoolStage.PRIMARY))
    }

    @Test
    fun testMultiDayAndMultiGradeTimingProfileResolution() {
        // 3-timing scenario: Sun-Mon, Tue-Wed, Thu
        val threeTimings = ScheduleUtils.createThreeTimingsPreset()
        val sunProfile = ScheduleUtils.resolveProfileForDayAndGrade(threeTimings, dayOfWeek = 1, gradeNumber = 2)
        val tueProfile = ScheduleUtils.resolveProfileForDayAndGrade(threeTimings, dayOfWeek = 3, gradeNumber = 2)
        val thuProfile = ScheduleUtils.resolveProfileForDayAndGrade(threeTimings, dayOfWeek = 5, gradeNumber = 2)

        assertEquals("profile_sun_mon", sunProfile?.id)
        assertEquals("profile_tue_wed", tueProfile?.id)
        assertEquals("profile_thu_3", thuProfile?.id)

        // Multi-grade scenario within the same school/day: Grades 1-2 vs 3-4 vs 5-6
        val multiGrade = ScheduleUtils.createMultiGradePreset(com.example.model.SchoolStage.PRIMARY)
        val grade1Profile = ScheduleUtils.resolveProfileForDayAndGrade(multiGrade, dayOfWeek = 1, gradeNumber = 1)
        val grade3Profile = ScheduleUtils.resolveProfileForDayAndGrade(multiGrade, dayOfWeek = 1, gradeNumber = 3)
        val grade6Profile = ScheduleUtils.resolveProfileForDayAndGrade(multiGrade, dayOfWeek = 1, gradeNumber = 6)

        assertEquals("profile_grades_1_2", grade1Profile?.id)
        assertEquals("profile_grades_3_4", grade3Profile?.id)
        assertEquals("profile_grades_5_6", grade6Profile?.id)
        assertEquals(6, grade1Profile?.periods?.size)
        assertEquals(7, grade3Profile?.periods?.size)
        assertEquals(7, grade6Profile?.periods?.size)
        assertEquals("ACTIVITY", grade6Profile?.periods?.last()?.periodType)
    }

    @Test
    fun testAndalusSchoolEightProfilesResolution() {
        val andalus = ScheduleUtils.createAndalusSchoolPreset()
        assertEquals(8, andalus.size)

        // Sunday Grade 1: has القرآن الكريم (20m), 2 breaks (08:00-08:20 & 11:00-11:10), 7 classes × 40m
        val sunG1 = ScheduleUtils.resolveProfileForDayAndGrade(andalus, dayOfWeek = 1, gradeNumber = 1)
        assertEquals("andalus_sun_wed_g1_2", sunG1?.id)
        assertEquals(8, sunG1?.periods?.count { it.isTeachingPeriod() }) // Quran + 7 classes
        assertEquals(2, sunG1?.periods?.count { it.periodType == "BREAK" })
        assertEquals("07:00", sunG1?.periods?.first { it.periodType == "QURAN" }?.startTime)
        assertEquals(20, sunG1?.periods?.first { it.periodType == "QURAN" }?.durationMinutes())

        // Wednesday Grade 5: Break 1 is 09:20 - 09:40, Prayer is 12:20 - 12:30
        val wedG5 = ScheduleUtils.resolveProfileForDayAndGrade(andalus, dayOfWeek = 4, gradeNumber = 5)
        assertEquals("andalus_sun_wed_g5", wedG5?.id)
        assertEquals("09:20", wedG5?.periods?.first { it.periodType == "BREAK" }?.startTime)
        assertEquals("12:20", wedG5?.periods?.first { it.periodType == "PRAYER" }?.startTime)

        // Thursday Grade 6: 6 classes × 45m + حصة نشاط (07:45 - 08:15, 30m), Break 1 is 10:30 - 10:50
        val thuG6 = ScheduleUtils.resolveProfileForDayAndGrade(andalus, dayOfWeek = 5, gradeNumber = 6)
        assertEquals("andalus_thu_g6", thuG6?.id)
        assertEquals(7, thuG6?.periods?.count { it.isTeachingPeriod() }) // 6 classes + Activity
        val activity = thuG6?.periods?.first { it.periodType == "ACTIVITY" }
        assertEquals("حصة نشاط", activity?.periodName)
        assertEquals("07:45", activity?.startTime)
        assertEquals(30, activity?.durationMinutes())
        assertEquals("10:30", thuG6?.periods?.first { it.periodType == "BREAK" }?.startTime)
    }

    @Test
    fun testExtraClassCategoriesAndRecurrenceClassification() {
        val substituteToday = ClassSession(
            dayOfWeek = 1,
            periodNumber = 3,
            subjectName = "حصة احتياطي",
            sectionName = "الخامس / شعبة 2",
            startTime = "08:40",
            endTime = "09:20",
            sessionCategory = com.example.model.SessionCategory.SUBSTITUTE.code,
            recurrenceType = com.example.model.RecurrenceType.TODAY_ONLY.code
        )
        assertEquals(com.example.model.SessionCategory.SUBSTITUTE, substituteToday.categoryEnum())
        assertEquals(com.example.model.RecurrenceType.TODAY_ONLY, substituteToday.recurrenceEnum())
        assertTrue(substituteToday.recurrenceEnum().isOneTime())

        val monthlyActivity = ClassSession(
            dayOfWeek = 5,
            periodNumber = 2,
            subjectName = "حصة نشاط",
            sectionName = "الرابع / شعبة 1",
            startTime = "07:45",
            endTime = "08:15",
            sessionCategory = com.example.model.SessionCategory.ACTIVITY.code,
            recurrenceType = com.example.model.RecurrenceType.MONTHLY.code
        )
        assertEquals(com.example.model.SessionCategory.ACTIVITY, monthlyActivity.categoryEnum())
        assertEquals(com.example.model.RecurrenceType.MONTHLY, monthlyActivity.recurrenceEnum())
        assertEquals(false, monthlyActivity.recurrenceEnum().isOneTime())
    }
}

