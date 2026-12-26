package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.TeacherScheduleApp
import com.example.data.SchoolTimingsAiExtractor
import com.example.data.TeacherScheduleAiExtractor
import com.example.model.AssignedClassGroup
import com.example.model.ClassSession
import com.example.model.PeriodTiming
import com.example.model.SchoolStage
import com.example.model.SchoolTask
import com.example.model.TeacherSettings
import com.example.model.TimingProfile
import com.example.util.ScheduleUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "TeacherViewModel"

sealed interface TimingExtractionUiState {
    data object Idle : TimingExtractionUiState
    data object Loading : TimingExtractionUiState
    data class Success(
        val profiles: List<TimingProfile>,
        val summaryNote: String,
        val mergeWithExisting: Boolean = false
    ) : TimingExtractionUiState
    data class Error(val message: String) : TimingExtractionUiState
}

sealed interface ScheduleExtractionUiState {
    data object Idle : ScheduleExtractionUiState
    data object Loading : ScheduleExtractionUiState
    data class Success(
        val classes: List<ClassSession>,
        val summaryNote: String,
        val mergeWithExisting: Boolean = false
    ) : ScheduleExtractionUiState
    data class Error(val message: String) : ScheduleExtractionUiState
}

class TeacherViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as TeacherScheduleApp
    private val repository = app.repository
    private val settingsRepository = app.settingsRepository
    private val notificationHelper = app.notificationHelper
    private val alarmScheduler = app.alarmScheduler
    private val timingsAiExtractor by lazy { SchoolTimingsAiExtractor() }
    private val scheduleAiExtractor by lazy { TeacherScheduleAiExtractor() }

    private val _selectedDay = MutableStateFlow(ScheduleUtils.getCurrentDayOfWeek())
    val selectedDay: StateFlow<Int> = _selectedDay.asStateFlow()

    private val _timingExtractionState = MutableStateFlow<TimingExtractionUiState>(TimingExtractionUiState.Idle)
    val timingExtractionState: StateFlow<TimingExtractionUiState> = _timingExtractionState.asStateFlow()

    private val _scheduleExtractionState = MutableStateFlow<ScheduleExtractionUiState>(ScheduleExtractionUiState.Idle)
    val scheduleExtractionState: StateFlow<ScheduleExtractionUiState> = _scheduleExtractionState.asStateFlow()

    val settings: StateFlow<TeacherSettings> = settingsRepository.settings

    val allClasses: StateFlow<List<ClassSession>> = repository.allClasses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTasks: StateFlow<List<SchoolTask>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val pendingTasks: StateFlow<List<SchoolTask>> = repository.pendingTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedDayClasses: StateFlow<List<ClassSession>> = combine(allClasses, _selectedDay) { classes, day ->
        classes.filter { it.dayOfWeek == day }.sortedBy { it.startTime }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val todayClasses: StateFlow<List<ClassSession>> = allClasses.combine(_selectedDay) { classes, _ ->
        val currentDay = ScheduleUtils.getCurrentDayOfWeek()
        classes.filter { it.dayOfWeek == currentDay }.sortedBy { it.startTime }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectDay(dayOfWeek: Int) {
        _selectedDay.value = dayOfWeek
    }

    fun clearTimingExtractionState() {
        _timingExtractionState.value = TimingExtractionUiState.Idle
    }

    fun extractSchoolTimingsFromFile(uri: Uri, stage: SchoolStage, mergeWithExisting: Boolean = false) {
        extractSchoolTimingsFromFiles(listOf(uri), stage, mergeWithExisting)
    }

    fun extractSchoolTimingsFromFiles(
        uris: List<Uri>,
        stage: SchoolStage,
        mergeWithExisting: Boolean = false
    ) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _timingExtractionState.value = TimingExtractionUiState.Loading
            try {
                val result = timingsAiExtractor.extractTimingsFromUris(
                    context = app.applicationContext,
                    uris = uris,
                    stage = stage
                )
                _timingExtractionState.value = TimingExtractionUiState.Success(
                    profiles = result.profiles,
                    summaryNote = result.summaryNote,
                    mergeWithExisting = mergeWithExisting
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "School timing extraction timed out", e)
                _timingExtractionState.value = TimingExtractionUiState.Error(
                    "استغرق تحليل الملف وقتاً طويلاً. يرجى المحاولة مجدداً أو اختيار ملف أوضح."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "School timing extraction failed", e)
                _timingExtractionState.value = TimingExtractionUiState.Error(
                    e.localizedMessage ?: "تعذر تفريغ المواقيت من الملف. يرجى التحقق من الاتصال والمحاولة مجدداً."
                )
            }
        }
    }

    fun clearScheduleExtractionState() {
        _scheduleExtractionState.value = ScheduleExtractionUiState.Idle
    }

    fun extractTeacherScheduleFromFiles(
        uris: List<Uri>,
        stage: SchoolStage = settings.value.schoolStage,
        assignedClasses: List<AssignedClassGroup> = getAssignedClasses(),
        timingProfiles: List<TimingProfile> = getSchoolTimingProfiles(),
        defaultGradeNumber: Int = settings.value.primaryGradeNumber,
        mergeWithExisting: Boolean = false
    ) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _scheduleExtractionState.value = ScheduleExtractionUiState.Loading
            try {
                val result = scheduleAiExtractor.extractScheduleFromUris(
                    context = app.applicationContext,
                    uris = uris,
                    stage = stage,
                    assignedClasses = assignedClasses,
                    timingProfiles = timingProfiles,
                    defaultGradeNumber = defaultGradeNumber
                )
                _scheduleExtractionState.value = ScheduleExtractionUiState.Success(
                    classes = result.classes,
                    summaryNote = result.summaryNote,
                    mergeWithExisting = mergeWithExisting
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Teacher schedule extraction timed out", e)
                _scheduleExtractionState.value = ScheduleExtractionUiState.Error(
                    "استغرق تفريغ صورة الجدول وقتاً طويلاً. يرجى المحاولة مجدداً أو اختيار صورة أوضح."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teacher schedule extraction failed", e)
                _scheduleExtractionState.value = ScheduleExtractionUiState.Error(
                    e.localizedMessage ?: "تعذر تفريغ جدول الحصص من الملف. يرجى التحقق من الاتصال والمحاولة مجدداً."
                )
            }
        }
    }

    fun addClassesBatch(sessions: List<ClassSession>) {
        if (sessions.isEmpty()) return
        viewModelScope.launch {
            val defaultOffset = settings.value.defaultReminderOffsetMinutes
            sessions.forEach { session ->
                val id = repository.insertClass(session)
                alarmScheduler.scheduleClassReminder(session.copy(id = id), defaultOffset)
            }
        }
    }

    fun addClass(session: ClassSession) {
        viewModelScope.launch {
            val id = repository.insertClass(session)
            val insertedSession = session.copy(id = id)
            alarmScheduler.scheduleClassReminder(
                insertedSession,
                settings.value.defaultReminderOffsetMinutes
            )
        }
    }

    fun updateClass(session: ClassSession) {
        viewModelScope.launch {
            repository.updateClass(session)
            alarmScheduler.scheduleClassReminder(
                session,
                settings.value.defaultReminderOffsetMinutes
            )
        }
    }

    fun deleteClass(session: ClassSession) {
        viewModelScope.launch {
            alarmScheduler.cancelClassReminder(session.id)
            repository.deleteClass(session)
        }
    }

    fun toggleClassReminder(session: ClassSession) {
        val updated = session.copy(isReminderEnabled = !session.isReminderEnabled)
        updateClass(updated)
    }

    fun addTask(task: SchoolTask) {
        viewModelScope.launch {
            repository.insertTask(task)
        }
    }

    fun toggleTaskCompleted(task: SchoolTask) {
        viewModelScope.launch {
            repository.setTaskCompleted(task.id, !task.isCompleted)
        }
    }

    fun deleteTask(task: SchoolTask) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun updateDefaultOffsetMinutes(minutes: Int) {
        settingsRepository.updateDefaultOffsetMinutes(minutes)
        viewModelScope.launch {
            allClasses.value.forEach { cls ->
                if (cls.customReminderOffsetMinutes == null) {
                    alarmScheduler.scheduleClassReminder(cls, minutes)
                }
            }
        }
    }

    fun updateMorningBriefing(enabled: Boolean, time: String) {
        settingsRepository.updateMorningBriefing(enabled, time)
        alarmScheduler.scheduleDailyMorningBriefing(time, enabled)
    }

    fun updateTeacherName(name: String) {
        settingsRepository.updateTeacherName(name)
    }

    fun updateTeacherAndSchool(
        teacherName: String,
        schoolName: String,
        schoolStage: SchoolStage = settings.value.schoolStage,
        primaryGradeNumber: Int = settings.value.primaryGradeNumber,
        primarySectionNumber: Int = settings.value.primarySectionNumber,
        assignedClasses: List<AssignedClassGroup> = getAssignedClasses()
    ) {
        val safeGrade = primaryGradeNumber.coerceIn(1, schoolStage.gradeCount)
        val safeSection = primarySectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)
        val normalizedGroups = assignedClasses
            .map {
                AssignedClassGroup(
                    gradeNumber = it.gradeNumber.coerceIn(1, schoolStage.gradeCount),
                    sectionNumber = it.sectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)
                )
            }
            .distinct()
            .ifEmpty { listOf(AssignedClassGroup(safeGrade, safeSection)) }

        settingsRepository.updateTeacherAndSchool(
            teacherName = teacherName.ifBlank { "المعلم الفاضل" },
            schoolName = schoolName.ifBlank { "مدرستي" },
            schoolStage = schoolStage,
            primaryGradeNumber = safeGrade,
            primarySectionNumber = safeSection,
            assignedClassesJson = ScheduleUtils.encodeAssignedClasses(normalizedGroups)
        )
    }

    fun getAssignedClasses(): List<AssignedClassGroup> {
        val current = settings.value
        return ScheduleUtils.decodeAssignedClasses(
            json = current.assignedClassesJson,
            fallbackGrade = current.primaryGradeNumber,
            fallbackSection = current.primarySectionNumber
        )
    }

    fun getSchoolTimingProfiles(): List<TimingProfile> {
        val current = settings.value
        return ScheduleUtils.decodeTimingProfiles(
            json = current.timingProfilesJson,
            legacyFlatTimings = current.schoolTimingsString
        )
    }

    fun getSchoolTimings(): List<PeriodTiming> {
        val profiles = getSchoolTimingProfiles()
        val current = settings.value
        return ScheduleUtils.resolvePeriodsForDayAndGrade(
            profiles = profiles,
            dayOfWeek = _selectedDay.value,
            gradeNumber = current.primaryGradeNumber
        )
    }

    fun resolveProfileForDayAndGrade(dayOfWeek: Int, gradeNumber: Int?): TimingProfile? {
        return ScheduleUtils.resolveProfileForDayAndGrade(
            profiles = getSchoolTimingProfiles(),
            dayOfWeek = dayOfWeek,
            gradeNumber = gradeNumber
        )
    }

    fun resolvePeriodsForDayAndGrade(dayOfWeek: Int, gradeNumber: Int?): List<PeriodTiming> {
        return ScheduleUtils.resolvePeriodsForDayAndGrade(
            profiles = getSchoolTimingProfiles(),
            dayOfWeek = dayOfWeek,
            gradeNumber = gradeNumber
        )
    }

    fun saveOnboardingSchedule(
        teacherName: String,
        schoolName: String,
        schoolStage: SchoolStage,
        primaryGradeNumber: Int,
        primarySectionNumber: Int,
        assignedClasses: List<AssignedClassGroup>,
        timingProfiles: List<TimingProfile>,
        extractedClasses: List<ClassSession>
    ) {
        viewModelScope.launch {
            val safeProfiles = timingProfiles.ifEmpty { ScheduleUtils.createSingleTimingPreset() }
            val profilesJson = ScheduleUtils.encodeTimingProfiles(safeProfiles)
            val legacyTimings = ScheduleUtils.encodePeriodTimings(safeProfiles.first().periods)
            val safeGrade = primaryGradeNumber.coerceIn(1, schoolStage.gradeCount)
            val safeSection = primarySectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)
            val safeAssigned = assignedClasses
                .map {
                    AssignedClassGroup(
                        gradeNumber = it.gradeNumber.coerceIn(1, schoolStage.gradeCount),
                        sectionNumber = it.sectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)
                    )
                }
                .distinct()
                .ifEmpty { listOf(AssignedClassGroup(safeGrade, safeSection)) }

            settingsRepository.updateSettings(
                settings.value.copy(
                    teacherName = teacherName.ifBlank { "المعلم الفاضل" },
                    schoolName = schoolName.ifBlank { "مدرستي" },
                    schoolStage = schoolStage,
                    primaryGradeNumber = safeGrade,
                    primarySectionNumber = safeSection,
                    assignedClassesJson = ScheduleUtils.encodeAssignedClasses(safeAssigned),
                    schoolTimingsString = legacyTimings,
                    timingProfilesJson = profilesJson,
                    isSetupCompleted = true
                )
            )

            if (extractedClasses.isNotEmpty()) {
                val currentOffset = settings.value.defaultReminderOffsetMinutes
                extractedClasses.forEach { cls ->
                    val insertedId = repository.insertClass(cls.copy(id = 0L))
                    alarmScheduler.scheduleClassReminder(cls.copy(id = insertedId), currentOffset)
                }
            }

            alarmScheduler.scheduleDailyMorningBriefing(
                settings.value.morningBriefingTime,
                settings.value.morningBriefingEnabled
            )
        }
    }

    /**
     * Ends the previous schedule (e.g., Ramadan timings, new term, added/changed sections,
     * or full reset): cancels all old class alarms immediately, wipes old classes, optionally
     * resets sections/timings/profile/tasks, and opens the setup wizard from Step 1.
     */
    fun startNewSchedule(
        keepTeacherAndSchool: Boolean = true,
        resetAssignedSections: Boolean = true,
        resetTimingProfiles: Boolean = true,
        clearSchoolTasks: Boolean = false
    ) {
        viewModelScope.launch {
            val existingClasses = allClasses.value
            existingClasses.forEach { cls ->
                alarmScheduler.cancelClassReminder(cls.id)
            }
            alarmScheduler.scheduleDailyMorningBriefing(
                settings.value.morningBriefingTime,
                false
            )

            repository.clearAllClasses()
            if (clearSchoolTasks) {
                repository.clearAllTasks()
            }

            clearTimingExtractionState()
            clearScheduleExtractionState()

            val current = settings.value
            val updatedSettings = current.copy(
                teacherName = if (keepTeacherAndSchool) current.teacherName else "",
                schoolName = if (keepTeacherAndSchool) current.schoolName else "",
                primaryGradeNumber = if (resetAssignedSections) 1 else current.primaryGradeNumber,
                primarySectionNumber = if (resetAssignedSections) 1 else current.primarySectionNumber,
                assignedClassesJson = if (resetAssignedSections) "" else current.assignedClassesJson,
                timingProfilesJson = if (resetTimingProfiles) "" else current.timingProfilesJson,
                schoolTimingsString = if (resetTimingProfiles) "" else current.schoolTimingsString,
                isSetupCompleted = false
            )
            settingsRepository.updateSettings(updatedSettings)
        }
    }

    fun resetSetupWizard() {
        settingsRepository.markSetupCompleted(false)
    }

    fun testLeadReminder(session: ClassSession) {
        val offset = session.getEffectiveOffsetMinutes(settings.value.defaultReminderOffsetMinutes)
        notificationHelper.showClassReminderNotification(
            classSession = session,
            minutesBefore = offset,
            isExactTime = false
        )
    }

    fun testExactReminder(session: ClassSession) {
        notificationHelper.showClassReminderNotification(
            classSession = session,
            minutesBefore = 0,
            isExactTime = true
        )
    }

    fun testClassReminder(session: ClassSession) {
        testLeadReminder(session)
    }

    fun testMorningBriefing() {
        val today = todayClasses.value
        val tasks = pendingTasks.value
        notificationHelper.showMorningBriefingNotification(today, tasks)
    }

    fun applyDefaultSlotsToDay(dayOfWeek: Int, subject: String, section: String) {
        viewModelScope.launch {
            val currentSettings = settings.value
            val resolvedSlots = ScheduleUtils.resolvePeriodsForDayAndGrade(
                profiles = getSchoolTimingProfiles(),
                dayOfWeek = dayOfWeek,
                gradeNumber = currentSettings.primaryGradeNumber
            ).filter { it.isTeachingPeriod() }
            val fallbackSection = AssignedClassGroup(
                currentSettings.primaryGradeNumber,
                currentSettings.primarySectionNumber
            ).displayLabel(currentSettings.schoolStage)

            val newClasses = resolvedSlots.mapIndexed { index, slot ->
                ClassSession(
                    dayOfWeek = dayOfWeek,
                    periodNumber = slot.periodNumber,
                    periodTitle = slot.periodName,
                    subjectName = if (slot.periodType == "QURAN" || slot.periodType == "ACTIVITY") {
                        slot.periodName
                    } else if (subject.isNotBlank()) {
                        subject
                    } else {
                        slot.periodName
                    },
                    sectionName = if (section.isNotBlank()) section else fallbackSection,
                    startTime = slot.startTime,
                    endTime = slot.endTime,
                    classroom = "قاعة ${100 + index + 1}",
                    colorHex = ScheduleUtils.SUBJECT_COLORS[index % ScheduleUtils.SUBJECT_COLORS.size]
                )
            }
            repository.insertClasses(newClasses)
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TeacherViewModel::class.java)) {
                return TeacherViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
