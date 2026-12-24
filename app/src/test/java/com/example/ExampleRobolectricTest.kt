package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("جدول وتذكير المعلم", appName)
  }

  @Test
  fun `encode and decode timing profiles with custom periods and grades`() {
    val profiles = listOf(
      com.example.model.TimingProfile(
        id = "sun_mon",
        name = "توقيت الأحد والاثنين",
        daysOfWeek = listOf(1, 2),
        applicableGrades = listOf(1, 2),
        periods = listOf(
          com.example.model.PeriodTiming(1, "الحصة الأولى", "07:30", "08:15", "CLASS"),
          com.example.model.PeriodTiming(2, "حصة قرآن", "08:20", "08:50", "QURAN"),
          com.example.model.PeriodTiming(3, "حصة نشاط", "09:00", "09:40", "ACTIVITY")
        )
      ),
      com.example.model.TimingProfile(
        id = "thu_upper",
        name = "توقيت الخميس (خامس وسادس)",
        daysOfWeek = listOf(5),
        applicableGrades = listOf(5, 6),
        periods = listOf(
          com.example.model.PeriodTiming(1, "الحصة الأولى", "07:30", "08:10", "CLASS"),
          com.example.model.PeriodTiming(2, "حصة إضافية", "08:15", "09:05", "EXTRA")
        )
      )
    )

    val encoded = com.example.util.ScheduleUtils.encodeTimingProfiles(profiles)
    val decoded = com.example.util.ScheduleUtils.decodeTimingProfiles(encoded, "")

    assertEquals(2, decoded.size)
    assertEquals("توقيت الأحد والاثنين", decoded[0].name)
    assertEquals(listOf(1, 2), decoded[0].daysOfWeek)
    assertEquals(listOf(1, 2), decoded[0].applicableGrades)
    assertEquals(3, decoded[0].periods.size)
    assertEquals("حصة قرآن", decoded[0].periods[1].periodName)
    assertEquals("QURAN", decoded[0].periods[1].periodType)
    assertEquals(30, decoded[0].periods[1].durationMinutes())
    assertEquals(50, decoded[1].periods[1].durationMinutes())
  }
}
