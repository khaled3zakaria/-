package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AssignedClassGroup
import com.example.model.ClassSession
import com.example.model.PeriodTiming
import com.example.model.RecurrenceType
import com.example.model.SchoolStage
import com.example.model.SessionCategory
import com.example.model.TimingProfile
import com.example.ui.components.AddEditClassDialog
import com.example.ui.components.ArabicKeyboardConverter
import com.example.ui.components.ArabicSmartTextField
import com.example.ui.components.ArabicTextKeyboardOptions
import com.example.ui.components.ArabicVirtualKeyboard
import com.example.ui.components.SchedulePhotoUploadStepContent
import com.example.ui.components.SchoolStageGradeSectionCard
import com.example.ui.components.SchoolTimingsStepContent
import com.example.ui.components.TimePickerDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppGradients
import com.example.ui.theme.BrightMint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoseMagenta
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VibrantCoral
import com.example.ui.viewmodel.ScheduleExtractionUiState
import com.example.ui.viewmodel.TeacherViewModel
import com.example.ui.viewmodel.TimingExtractionUiState
import com.example.util.ScheduleUtils

private enum class WizardArabicField {
    NONE, TEACHER_NAME, SCHOOL_NAME
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherSetupWizardScreen(
    viewModel: TeacherViewModel,
    onFinish: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }

    val initialSettings = remember { viewModel.settings.value }
    val extractionState by viewModel.timingExtractionState.collectAsStateWithLifecycle()
    val scheduleExtractionState by viewModel.scheduleExtractionState.collectAsStateWithLifecycle()

    // Step 1: Teacher, School, Stage, Grade & Section (1..20)
    var teacherName by remember { mutableStateOf(initialSettings.teacherName) }
    var schoolName by remember { mutableStateOf(initialSettings.schoolName) }
    var schoolStage by remember { mutableStateOf(initialSettings.schoolStage) }
    var primaryGrade by remember { mutableIntStateOf(initialSettings.primaryGradeNumber.coerceIn(1, initialSettings.schoolStage.gradeCount)) }
    var primarySection by remember { mutableIntStateOf(initialSettings.primarySectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)) }
    val assignedClasses = remember {
        mutableStateListOf<AssignedClassGroup>().apply {
            addAll(viewModel.getAssignedClasses())
        }
    }
    var autoArabicMapping by remember { mutableStateOf(true) }
    var activeArabicKeyboardField by remember { mutableStateOf(WizardArabicField.NONE) }

    // Step 2: Multi-Day & Multi-Grade School Timing Profiles + AI Extraction Review
    val timingProfiles = remember {
        mutableStateListOf<TimingProfile>().apply {
            addAll(viewModel.getSchoolTimingProfiles())
        }
    }
    var needsTimingApproval by remember { mutableStateOf(false) }
    var extractionSummaryNote by remember { mutableStateOf("") }

    LaunchedEffect(extractionState) {
        val state = extractionState
        if (state is TimingExtractionUiState.Success) {
            if (!state.mergeWithExisting) {
                timingProfiles.clear()
            }
            timingProfiles.addAll(state.profiles)
            extractionSummaryNote = state.summaryNote
            needsTimingApproval = true
            viewModel.clearTimingExtractionState()
        }
    }

    // Step 3 & 4: Teacher schedule extracted from photo/PDF + extra/unlisted classes
    val extractedClasses = remember { mutableStateListOf<ClassSession>() }
    var needsScheduleApproval by remember { mutableStateOf(false) }
    var scheduleSummaryNote by remember { mutableStateOf("") }

    LaunchedEffect(scheduleExtractionState) {
        val state = scheduleExtractionState
        if (state is ScheduleExtractionUiState.Success) {
            if (!state.mergeWithExisting) {
                extractedClasses.clear()
            }
            extractedClasses.addAll(state.classes)
            scheduleSummaryNote = state.summaryNote
            needsScheduleApproval = true
            viewModel.clearScheduleExtractionState()
        }
    }

    // Dialog states
    var editingClassSession by remember { mutableStateOf<ClassSession?>(null) }
    var showAddClassDialogInStep4 by remember { mutableStateOf(false) }
    var quickAddCategory by remember { mutableStateOf(SessionCategory.REGULAR) }
    var quickAddRecurrence by remember { mutableStateOf(RecurrenceType.WEEKLY) }
    var quickAddDay by remember { mutableIntStateOf(ScheduleUtils.getCurrentDayOfWeek()) }

    // Time picker target: Pair(profileIndex, periodIndex)
    var editingTimeTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var isEditingStartTime by remember { mutableStateOf(true) }

    BackHandler(enabled = currentStep > 1 || activeArabicKeyboardField != WizardArabicField.NONE) {
        if (activeArabicKeyboardField != WizardArabicField.NONE) {
            activeArabicKeyboardField = WizardArabicField.NONE
        } else if (currentStep > 1) {
            currentStep--
        }
    }

    val timeTarget = editingTimeTarget
    if (timeTarget != null) {
        val (profIdx, perIdx) = timeTarget
        val profile = timingProfiles.getOrNull(profIdx)
        val timing = profile?.periods?.getOrNull(perIdx)
        if (profile != null && timing != null) {
            TimePickerDialog(
                initialTime = if (isEditingStartTime) timing.startTime else timing.endTime,
                title = if (isEditingStartTime) "تحديد وقت بدء ${timing.periodName}" else "تحديد وقت انتهاء ${timing.periodName}",
                onTimeSelected = { newTime ->
                    val updatedPeriods = profile.periods.toMutableList()
                    updatedPeriods[perIdx] = if (isEditingStartTime) {
                        timing.copy(startTime = newTime)
                    } else {
                        timing.copy(endTime = newTime)
                    }
                    timingProfiles[profIdx] = profile.copy(periods = updatedPeriods)
                    editingTimeTarget = null
                },
                onDismiss = { editingTimeTarget = null }
            )
        }
    }

    val suggestedSectionLabels = assignedClasses.map { it.displayLabel(schoolStage) }

    if (editingClassSession != null) {
        AddEditClassDialog(
            initialClass = editingClassSession,
            timingProfiles = timingProfiles.toList(),
            defaultGradeNumber = primaryGrade,
            suggestedSections = suggestedSectionLabels,
            onDismiss = { editingClassSession = null },
            onSave = { updated ->
                val idx = extractedClasses.indexOfFirst {
                    it === editingClassSession ||
                        (it.id == updated.id && it.id != 0L)
                }
                if (idx != -1) {
                    extractedClasses[idx] = updated
                } else {
                    extractedClasses.add(updated)
                }
                editingClassSession = null
            }
        )
    }

    if (showAddClassDialogInStep4) {
        AddEditClassDialog(
            initialClass = null,
            defaultDayOfWeek = quickAddDay,
            timingProfiles = timingProfiles.toList(),
            defaultGradeNumber = primaryGrade,
            defaultCategory = quickAddCategory,
            defaultRecurrence = quickAddRecurrence,
            suggestedSections = suggestedSectionLabels,
            onDismiss = { showAddClassDialogInStep4 = false },
            onSave = { newClass ->
                extractedClasses.add(newClass)
                showAddClassDialogInStep4 = false
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            WizardVibrantHeader(
                currentStep = currentStep,
                onBack = {
                    activeArabicKeyboardField = WizardArabicField.NONE
                    if (currentStep > 1) currentStep--
                }
            )
        },
        bottomBar = {
            if (currentStep == 1 && activeArabicKeyboardField != WizardArabicField.NONE) {
                val isTeacherField = activeArabicKeyboardField == WizardArabicField.TEACHER_NAME
                ArabicVirtualKeyboard(
                    visible = true,
                    activeFieldLabel = if (isTeacherField) "اسم المعلم الكريم" else "اسم المدرسة",
                    accentColor = if (isTeacherField) RoyalIndigo else EmeraldTeal,
                    onCharClick = { ch ->
                        if (isTeacherField) {
                            teacherName += ch
                        } else {
                            schoolName += ch
                        }
                    },
                    onBackspace = {
                        if (isTeacherField && teacherName.isNotEmpty()) {
                            teacherName = teacherName.dropLast(1)
                        } else if (!isTeacherField && schoolName.isNotEmpty()) {
                            schoolName = schoolName.dropLast(1)
                        }
                    },
                    onClear = {
                        if (isTeacherField) teacherName = "" else schoolName = ""
                    },
                    onDone = { activeArabicKeyboardField = WizardArabicField.NONE }
                )
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    shadowElevation = 10.dp,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStep > 1) {
                            OutlinedButton(
                                onClick = {
                                    activeArabicKeyboardField = WizardArabicField.NONE
                                    currentStep--
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, RoyalIndigo.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("wizard_prev_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("السابق", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        if (currentStep < 4) {
                            Button(
                                onClick = {
                                    activeArabicKeyboardField = WizardArabicField.NONE
                                    if (currentStep == 2 && needsTimingApproval) {
                                        needsTimingApproval = false
                                    }
                                    if (currentStep == 3 && needsScheduleApproval) {
                                        needsScheduleApproval = false
                                    }
                                    currentStep++
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if ((currentStep == 2 && needsTimingApproval) || (currentStep == 3 && needsScheduleApproval)) BrightMint else RoyalIndigo,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("wizard_next_button")
                            ) {
                                Text(
                                    text = when {
                                        currentStep == 2 && needsTimingApproval -> "اعتماد المواقيت والمتابعة"
                                        currentStep == 3 && needsScheduleApproval -> "اعتماد الجدول والمتابعة"
                                        currentStep == 3 && extractedClasses.isEmpty() -> "تخطي والمتابعة"
                                        currentStep == 3 -> "مراجعة الجدول والمتابعة"
                                        else -> "التالي"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.saveOnboardingSchedule(
                                        teacherName = teacherName,
                                        schoolName = schoolName,
                                        schoolStage = schoolStage,
                                        primaryGradeNumber = primaryGrade,
                                        primarySectionNumber = primarySection,
                                        assignedClasses = assignedClasses.toList(),
                                        timingProfiles = timingProfiles.toList(),
                                        extractedClasses = extractedClasses.toList()
                                    )
                                    onFinish()
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrightMint,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("wizard_finish_button")
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("اعتماد الجدول وتفعيل التنبيهات", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (currentStep) {
                1 -> Step1TeacherDetails(
                    teacherName = teacherName,
                    onTeacherNameChange = { teacherName = it },
                    schoolName = schoolName,
                    onSchoolNameChange = { schoolName = it },
                    selectedStage = schoolStage,
                    onStageSelected = { newStage ->
                        schoolStage = newStage
                        primaryGrade = primaryGrade.coerceIn(1, newStage.gradeCount)
                        val clamped = assignedClasses
                            .map { it.copy(gradeNumber = it.gradeNumber.coerceIn(1, newStage.gradeCount)) }
                            .distinct()
                        assignedClasses.clear()
                        assignedClasses.addAll(clamped.ifEmpty { listOf(AssignedClassGroup(primaryGrade, primarySection)) })
                    },
                    selectedGrade = primaryGrade,
                    onGradeSelected = { newGrade ->
                        primaryGrade = newGrade
                        if (assignedClasses.size <= 1) {
                            assignedClasses.clear()
                            assignedClasses.add(AssignedClassGroup(newGrade, primarySection))
                        }
                    },
                    selectedSection = primarySection,
                    onSectionSelected = { newSection ->
                        primarySection = newSection
                        if (assignedClasses.size <= 1) {
                            assignedClasses.clear()
                            assignedClasses.add(AssignedClassGroup(primaryGrade, newSection))
                        }
                    },
                    assignedClasses = assignedClasses,
                    onAddAssignedClass = { group ->
                        if (group !in assignedClasses) assignedClasses.add(group)
                    },
                    onRemoveAssignedClass = { group ->
                        if (assignedClasses.size > 1) assignedClasses.remove(group)
                    },
                    autoArabicMapping = autoArabicMapping,
                    onToggleAutoArabicMapping = { autoArabicMapping = !autoArabicMapping },
                    activeKeyboardField = activeArabicKeyboardField,
                    onSelectKeyboardField = { field ->
                        activeArabicKeyboardField = if (activeArabicKeyboardField == field) {
                            WizardArabicField.NONE
                        } else {
                            field
                        }
                    }
                )

                2 -> SchoolTimingsStepContent(
                    schoolStage = schoolStage,
                    teacherGrades = assignedClasses.map { it.gradeNumber }.toSet().ifEmpty { setOf(primaryGrade) },
                    profiles = timingProfiles,
                    extractionState = extractionState,
                    needsApproval = needsTimingApproval,
                    extractionSummaryNote = extractionSummaryNote,
                    onUploadFileUris = { uris, mergeWithExisting ->
                        viewModel.extractSchoolTimingsFromFiles(uris, schoolStage, mergeWithExisting)
                    },
                    onApproveExtractedTimings = {
                        needsTimingApproval = false
                    },
                    onDismissExtractionError = {
                        viewModel.clearTimingExtractionState()
                    },
                    onReplaceAllProfiles = { newProfiles ->
                        timingProfiles.clear()
                        timingProfiles.addAll(newProfiles)
                        needsTimingApproval = false
                    },
                    onUpdateProfile = { index, updated ->
                        if (index in timingProfiles.indices) {
                            timingProfiles[index] = updated
                        }
                    },
                    onAddProfile = {
                        val nextNum = timingProfiles.size + 1
                        timingProfiles.add(
                            TimingProfile(
                                id = "profile_custom_${System.currentTimeMillis()}",
                                name = "توقيت إضافي $nextNum",
                                daysOfWeek = listOf(5),
                                applicableGrades = emptyList(),
                                periods = ScheduleUtils.getSixPeriodTimings()
                            )
                        )
                    },
                    onDeleteProfile = { index ->
                        if (timingProfiles.size > 1 && index in timingProfiles.indices) {
                            timingProfiles.removeAt(index)
                        }
                    },
                    onEditPeriodStartTime = { profIdx, perIdx ->
                        editingTimeTarget = profIdx to perIdx
                        isEditingStartTime = true
                    },
                    onEditPeriodEndTime = { profIdx, perIdx ->
                        editingTimeTarget = profIdx to perIdx
                        isEditingStartTime = false
                    }
                )

                3 -> SchedulePhotoUploadStepContent(
                    schoolStage = schoolStage,
                    assignedClasses = assignedClasses.ifEmpty {
                        listOf(AssignedClassGroup(primaryGrade, primarySection))
                    },
                    timingProfiles = timingProfiles.toList(),
                    extractedClasses = extractedClasses.toList(),
                    scheduleExtractionState = scheduleExtractionState,
                    needsApproval = needsScheduleApproval,
                    extractionSummaryNote = scheduleSummaryNote,
                    onUploadScheduleUris = { uris, mergeWithExisting ->
                        viewModel.extractTeacherScheduleFromFiles(
                            uris = uris,
                            stage = schoolStage,
                            assignedClasses = assignedClasses.ifEmpty {
                                listOf(AssignedClassGroup(primaryGrade, primarySection))
                            },
                            timingProfiles = timingProfiles.toList(),
                            defaultGradeNumber = primaryGrade,
                            mergeWithExisting = mergeWithExisting
                        )
                    },
                    onApproveSchedule = {
                        needsScheduleApproval = false
                    },
                    onDismissError = {
                        viewModel.clearScheduleExtractionState()
                    },
                    onAddExtraClass = { category, recurrence, day ->
                        quickAddCategory = category
                        quickAddRecurrence = recurrence
                        quickAddDay = day
                        showAddClassDialogInStep4 = true
                    },
                    onEditClass = { session ->
                        editingClassSession = session
                    },
                    onDeleteClass = { session ->
                        extractedClasses.remove(session)
                    }
                )

                4 -> Step4ReviewAndDualReminders(
                    extractedClasses = extractedClasses,
                    onEditClass = { session ->
                        editingClassSession = session
                    },
                    onDeleteClass = { session ->
                        extractedClasses.remove(session)
                    },
                    onAddNewClass = {
                        showAddClassDialogInStep4 = true
                    },
                    onToggleLeadReminder = { session ->
                        val idx = extractedClasses.indexOf(session)
                        if (idx != -1) {
                            extractedClasses[idx] = session.copy(
                                isLeadReminderEnabled = !session.isLeadReminderEnabled
                            )
                        }
                    },
                    onToggleExactReminder = { session ->
                        val idx = extractedClasses.indexOf(session)
                        if (idx != -1) {
                            extractedClasses[idx] = session.copy(
                                isExactReminderEnabled = !session.isExactReminderEnabled
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun WizardVibrantHeader(
    currentStep: Int,
    onBack: () -> Unit
) {
    val steps = listOf("البيانات", "المواقيت", "الجدول", "التنبيهات")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(AppGradients.WizardBanner)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.12f, size.height * 0.2f)
                )
                drawCircle(
                    color = AmberGold.copy(alpha = 0.18f),
                    radius = size.height * 0.48f,
                    center = Offset(size.width * 0.92f, size.height * 0.85f)
                )
            }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 1) {
                    IconButton(onClick = onBack) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "إعداد وتفريغ جدول المعلم",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "الخطوة $currentStep من 4 • مساعدك المدرسي الذكي",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { index, stepTitle ->
                    val stepNum = index + 1
                    val isActive = currentStep == stepNum
                    val isDone = currentStep > stepNum
                    val badgeColor by animateColorAsState(
                        targetValue = when {
                            isDone -> BrightMint
                            isActive -> AmberGold
                            else -> Color.White.copy(alpha = 0.24f)
                        },
                        label = "step_badge_color"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(badgeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = "$stepNum",
                                    color = if (isActive) Color(0xFF1E1B4B) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stepTitle,
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isActive) Color(0xFFFDE047) else Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step1TeacherDetails(
    teacherName: String,
    onTeacherNameChange: (String) -> Unit,
    schoolName: String,
    onSchoolNameChange: (String) -> Unit,
    selectedStage: SchoolStage,
    onStageSelected: (SchoolStage) -> Unit,
    selectedGrade: Int,
    onGradeSelected: (Int) -> Unit,
    selectedSection: Int,
    onSectionSelected: (Int) -> Unit,
    assignedClasses: List<AssignedClassGroup>,
    onAddAssignedClass: (AssignedClassGroup) -> Unit,
    onRemoveAssignedClass: (AssignedClassGroup) -> Unit,
    autoArabicMapping: Boolean,
    onToggleAutoArabicMapping: () -> Unit,
    activeKeyboardField: WizardArabicField,
    onSelectKeyboardField: (WizardArabicField) -> Unit
) {
    val teacherPrefixes = listOf("أ. ", "أستاذ ", "أستاذة ", "د. ")
    val schoolPrefixes = listOf("مدرسة ", "ثانوية ", "متوسطة ", "ابتدائية ", "مجمع ")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppGradients.MorningSunrise)
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.16f),
                            radius = size.height * 0.7f,
                            center = Offset(size.width * 0.08f, size.height * 0.15f)
                        )
                    }
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "أهلاً بك يا معلمنا الفاضل",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "سجّل اسمك ومدرستك والمرحلة الدراسية والصفوف والشعب التي تدرّسها، لنضبط مواقيتك وجدولك بدقة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.95f)
                        )
                    }
                }
            }
        }

        // Arabic Input Smart Bar
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.2f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElectricViolet.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Translate,
                                    contentDescription = null,
                                    tint = ElectricViolet,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "وضع الكتابة باللغة العربية",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (autoArabicMapping) "مفعّل: يحول لوحة المفاتيح للعربية تلقائياً"
                                    else "إنجليزي / عادي (يمكنك فتح اللوحة العربية)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = autoArabicMapping,
                            onCheckedChange = { onToggleAutoArabicMapping() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ElectricViolet
                            ),
                            modifier = Modifier.testTag("arabic_auto_mapping_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalIndigo.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val target = if (activeKeyboardField == WizardArabicField.NONE) {
                                    WizardArabicField.TEACHER_NAME
                                } else {
                                    WizardArabicField.NONE
                                }
                                onSelectKeyboardField(target)
                            }
                            .testTag("open_built_in_arabic_keyboard_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Keyboard,
                                contentDescription = null,
                                tint = RoyalIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (activeKeyboardField == WizardArabicField.NONE)
                                    "اضغط هنا لفتح لوحة المفاتيح العربية المدمجة"
                                else "إخفاء لوحة المفاتيح العربية المدمجة",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalIndigo
                            )
                        }
                    }
                }
            }
        }

        // Teacher Name Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (activeKeyboardField == WizardArabicField.TEACHER_NAME) 2.dp else 1.dp,
                    color = if (activeKeyboardField == WizardArabicField.TEACHER_NAME) RoyalIndigo
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ArabicSmartTextField(
                        value = teacherName,
                        onValueChange = onTeacherNameChange,
                        label = "اسم المعلم الكريم *",
                        placeholder = "مثال: أ. محمد عبدالله",
                        leadingIcon = Icons.Default.Person,
                        accentColor = RoyalIndigo,
                        isVirtualKeyboardActive = activeKeyboardField == WizardArabicField.TEACHER_NAME,
                        onToggleVirtualKeyboard = { onSelectKeyboardField(WizardArabicField.TEACHER_NAME) },
                        autoArabicMapping = autoArabicMapping,
                        testTagName = "teacher_name_input"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        teacherPrefixes.forEach { prefix ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RoyalIndigo.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (!teacherName.startsWith(prefix)) {
                                            val cleaned = teacherPrefixes.fold(teacherName) { acc, p ->
                                                acc.removePrefix(p)
                                            }
                                            onTeacherNameChange(prefix + cleaned)
                                        }
                                    }
                            ) {
                                Text(
                                    text = "+ ${prefix.trim()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalIndigo,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // School Name Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (activeKeyboardField == WizardArabicField.SCHOOL_NAME) 2.dp else 1.dp,
                    color = if (activeKeyboardField == WizardArabicField.SCHOOL_NAME) EmeraldTeal
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ArabicSmartTextField(
                        value = schoolName,
                        onValueChange = onSchoolNameChange,
                        label = "اسم المدرسة *",
                        placeholder = "مثال: مدرسة الأندلس النموذجية",
                        leadingIcon = Icons.Default.AccountBalance,
                        accentColor = EmeraldTeal,
                        isVirtualKeyboardActive = activeKeyboardField == WizardArabicField.SCHOOL_NAME,
                        onToggleVirtualKeyboard = { onSelectKeyboardField(WizardArabicField.SCHOOL_NAME) },
                        autoArabicMapping = autoArabicMapping,
                        testTagName = "school_name_input"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        schoolPrefixes.forEach { prefix ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldTeal.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (!schoolName.startsWith(prefix)) {
                                            val cleaned = schoolPrefixes.fold(schoolName) { acc, p ->
                                                acc.removePrefix(p)
                                            }
                                            onSchoolNameChange(prefix + cleaned)
                                        }
                                    }
                            ) {
                                Text(
                                    text = "+ ${prefix.trim()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldTeal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // School Stage (Primary 6 / Middle 3 / High 3), Grade & Section (1..20) Dropdown Card
        item {
            SchoolStageGradeSectionCard(
                selectedStage = selectedStage,
                onStageSelected = onStageSelected,
                selectedGrade = selectedGrade,
                onGradeSelected = onGradeSelected,
                selectedSection = selectedSection,
                onSectionSelected = onSectionSelected,
                assignedClasses = assignedClasses,
                onAddAssignedClass = onAddAssignedClass,
                onRemoveAssignedClass = onRemoveAssignedClass
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step3TeacherScheduleInput(
    schoolStage: SchoolStage,
    assignedClasses: List<AssignedClassGroup>,
    timingProfiles: List<TimingProfile>,
    extractedClasses: List<ClassSession>,
    autoArabicMapping: Boolean,
    onScheduleExtracted: (List<ClassSession>) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(1) }
    var selectedGroupIndex by remember(assignedClasses.size) { mutableIntStateOf(0) }
    val activeGroup = assignedClasses.getOrElse(selectedGroupIndex) {
        AssignedClassGroup(1, 1)
    }

    val resolvedProfile = remember(timingProfiles.toList(), selectedDay, activeGroup.gradeNumber) {
        ScheduleUtils.resolveProfileForDayAndGrade(
            profiles = timingProfiles,
            dayOfWeek = selectedDay,
            gradeNumber = activeGroup.gradeNumber
        )
    }
    val dayTimings = resolvedProfile?.periods ?: ScheduleUtils.getDefaultPeriodTimings()

    var rawTextSchedule by remember {
        mutableStateOf(
            """الأحد:
1: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 101 - إحضار كراسة الواجب
2: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 102
4: علوم - ${activeGroup.displayLabel(schoolStage)} - معمل العلوم

الإثنين:
1: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 103
2: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 101
3: نشاط مدرسي - قاعة الأنشطة

الثلاثاء:
1: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 102
3: علوم - ${activeGroup.displayLabel(schoolStage)} - معمل العلوم

الأربعاء:
2: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 101
4: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 102

الخميس:
1: رياضيات - ${activeGroup.displayLabel(schoolStage)} - قاعة 103
3: مراجعة عامة واختبار قصير - قاعة 101"""
        )
    }

    var activeInputTab by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "إدخال وتفريغ جدولك الأسبوعي",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = RoyalIndigo
            )
            Text(
                text = "يتم اختيار توقيت كل يوم وكل صف تلقائياً من المواقيت المعتمدة",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = activeInputTab == 0,
                    onClick = { activeInputTab = 0 },
                    label = { Text("الجدول البصري السريع", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalIndigo,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = activeInputTab == 1,
                    onClick = { activeInputTab = 1 },
                    label = { Text("لصق نص الجدول", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (activeInputTab == 0) {
            // Assigned Grade/Section selector if teacher teaches multiple grades/sections
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "الصف والشعبة المطبّق عليهما التوقيت:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        assignedClasses.forEachIndexed { idx, group ->
                            FilterChip(
                                selected = idx == selectedGroupIndex,
                                onClick = { selectedGroupIndex = idx },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricViolet,
                                    selectedLabelColor = Color.White
                                ),
                                label = {
                                    Text(
                                        text = group.displayLabel(schoolStage),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Day selector
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScheduleUtils.DAYS_OF_WEEK.take(5).forEach { (dayId, dayName) ->
                        val count = extractedClasses.count { it.dayOfWeek == dayId }
                        FilterChip(
                            selected = selectedDay == dayId,
                            onClick = { selectedDay = dayId },
                            label = {
                                Text(
                                    text = if (count > 0) "$dayName ($count)" else dayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldTeal,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Active Timing Profile Indicator Banner
            if (resolvedProfile != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SkyCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                tint = SkyCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "التوقيت المطبّق: ${resolvedProfile.name} (${dayTimings.size} فترات)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SkyCyan
                            )
                        }
                    }
                }
            }

            itemsIndexed(dayTimings) { idx, timing ->
                val accent = AppGradients.PeriodBadgeColors[idx % AppGradients.PeriodBadgeColors.size]
                val existing = extractedClasses.find {
                    it.dayOfWeek == selectedDay && it.periodNumber == timing.periodNumber
                }
                val defaultSectionLabel = activeGroup.displayLabel(schoolStage)
                var subject by remember(selectedDay, timing.periodNumber, existing) {
                    mutableStateOf(existing?.subjectName ?: "")
                }
                var section by remember(selectedDay, timing.periodNumber, existing, defaultSectionLabel) {
                    mutableStateOf(existing?.sectionName ?: defaultSectionLabel)
                }
                var room by remember(selectedDay, timing.periodNumber, existing) {
                    mutableStateOf(existing?.classroom ?: "")
                }
                var notes by remember(selectedDay, timing.periodNumber, existing) {
                    mutableStateOf(existing?.notes ?: "")
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (subject.isNotBlank()) accent.copy(alpha = 0.08f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (subject.isNotBlank()) 1.5.dp else 1.dp,
                        color = if (subject.isNotBlank()) accent.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${timing.periodNumber}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${timing.periodName} (${timing.startTime} - ${timing.endTime})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = accent
                                )
                            }

                            if (subject.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        subject = ""
                                        room = ""
                                        notes = ""
                                        val updated = extractedClasses.filterNot {
                                            it.dayOfWeek == selectedDay && it.periodNumber == timing.periodNumber
                                        }
                                        onScheduleExtracted(updated)
                                    }
                                ) {
                                    Text("مسح", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = subject,
                                onValueChange = { incoming ->
                                    val processed = ArabicKeyboardConverter.processInput(subject, incoming, autoArabicMapping)
                                    subject = processed
                                    updateOrAddClass(
                                        list = extractedClasses,
                                        day = selectedDay,
                                        timing = timing,
                                        subject = processed,
                                        section = section,
                                        room = room,
                                        notes = notes,
                                        onExtracted = onScheduleExtracted
                                    )
                                },
                                label = { Text("المادة", fontSize = 11.sp) },
                                placeholder = { Text("رياضيات", fontSize = 11.sp) },
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                                keyboardOptions = ArabicTextKeyboardOptions,
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = section,
                                onValueChange = { incoming ->
                                    val processed = ArabicKeyboardConverter.processInput(section, incoming, autoArabicMapping)
                                    section = processed
                                    updateOrAddClass(
                                        list = extractedClasses,
                                        day = selectedDay,
                                        timing = timing,
                                        subject = subject,
                                        section = processed,
                                        room = room,
                                        notes = notes,
                                        onExtracted = onScheduleExtracted
                                    )
                                },
                                label = { Text("الصف/الشعبة", fontSize = 11.sp) },
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                                keyboardOptions = ArabicTextKeyboardOptions,
                                modifier = Modifier.weight(1.1f),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = room,
                                onValueChange = { incoming ->
                                    val processed = ArabicKeyboardConverter.processInput(room, incoming, autoArabicMapping)
                                    room = processed
                                    updateOrAddClass(
                                        list = extractedClasses,
                                        day = selectedDay,
                                        timing = timing,
                                        subject = subject,
                                        section = section,
                                        room = processed,
                                        notes = notes,
                                        onExtracted = onScheduleExtracted
                                    )
                                },
                                label = { Text("القاعة", fontSize = 11.sp) },
                                placeholder = { Text("101", fontSize = 11.sp) },
                                textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                                keyboardOptions = ArabicTextKeyboardOptions,
                                modifier = Modifier.weight(0.8f),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val parsed = parseScheduleText(
                            text = rawTextSchedule,
                            profiles = timingProfiles,
                            gradeNumber = activeGroup.gradeNumber
                        )
                        onScheduleExtracted(parsed)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VibrantCoral,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تعبئة جدول أسبوعي نموذجي حسب مواقيتك", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ElectricViolet.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "الصق نص جدولك هنا وسيفرّغه التطبيق تلقائياً حسب مواقيت كل يوم:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricViolet
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "الصيغة: اليوم: رقم الحصة: المادة - الشعبة - القاعة - ملاحظات",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = rawTextSchedule,
                    onValueChange = { rawTextSchedule = it },
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                    keyboardOptions = ArabicTextKeyboardOptions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp),
                    shape = RoundedCornerShape(16.dp),
                    label = { Text("نص الجدول المدرسي") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val parsed = parseScheduleText(
                            text = rawTextSchedule,
                            profiles = timingProfiles,
                            gradeNumber = activeGroup.gradeNumber
                        )
                        onScheduleExtracted(parsed)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricViolet,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("استخراج وتفريغ الحصص من النص", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun updateOrAddClass(
    list: List<ClassSession>,
    day: Int,
    timing: PeriodTiming,
    subject: String,
    section: String,
    room: String,
    notes: String,
    onExtracted: (List<ClassSession>) -> Unit
) {
    val current = list.toMutableList()
    val idx = current.indexOfFirst { it.dayOfWeek == day && it.periodNumber == timing.periodNumber }

    if (subject.isBlank()) {
        if (idx != -1) current.removeAt(idx)
    } else {
        val session = ClassSession(
            id = if (idx != -1) current[idx].id else 0L,
            dayOfWeek = day,
            periodNumber = timing.periodNumber,
            periodTitle = timing.periodName,
            subjectName = subject.trim(),
            sectionName = section.trim(),
            startTime = timing.startTime,
            endTime = timing.endTime,
            classroom = room.trim(),
            notes = notes.trim(),
            customReminderOffsetMinutes = 5,
            isReminderEnabled = true,
            isLeadReminderEnabled = true,
            isExactReminderEnabled = true,
            colorHex = ScheduleUtils.SUBJECT_COLORS[(timing.periodNumber - 1) % ScheduleUtils.SUBJECT_COLORS.size]
        )
        if (idx != -1) {
            current[idx] = session
        } else {
            current.add(session)
        }
    }
    onExtracted(current)
}

@Composable
private fun Step4ReviewAndDualReminders(
    extractedClasses: List<ClassSession>,
    onEditClass: (ClassSession) -> Unit,
    onDeleteClass: (ClassSession) -> Unit,
    onAddNewClass: () -> Unit,
    onToggleLeadReminder: (ClassSession) -> Unit,
    onToggleExactReminder: (ClassSession) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppGradients.UpcomingSpotlight)
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "تم تفريغ الحصص وتفعيل التذكيرين الذكيين",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• تذكير مسبق قبل الحصة للاستعداد\n• تذكير دقيق عند وقت بدء الحصة بالضبط\nيمكنك تعديل أي حصة أو تخصيص تنبيهاتها أدناه.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الحصص المستخرجة (${extractedClasses.size} حصة)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                OutlinedButton(
                    onClick = onAddNewClass,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, RoyalIndigo)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة حصة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (extractedClasses.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("لم يتم تفريغ أي حصص بعد", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ارجع للخطوة السابقة لتعبئة الجدول أو أضف حصة جديدة الآن.",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            val grouped = extractedClasses.groupBy { it.dayOfWeek }.toSortedMap()

            grouped.forEach { (dayId, classes) ->
                item {
                    val dayColor = AppGradients.PeriodBadgeColors[(dayId - 1) % AppGradients.PeriodBadgeColors.size]
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = dayColor.copy(alpha = 0.14f),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = "يوم ${ScheduleUtils.getDayName(dayId)} • ${classes.size} حصص",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = dayColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                items(classes.sortedBy { it.periodNumber }) { session ->
                    ExtractedClassCard(
                        session = session,
                        onEdit = { onEditClass(session) },
                        onDelete = { onDeleteClass(session) },
                        onToggleLead = { onToggleLeadReminder(session) },
                        onToggleExact = { onToggleExactReminder(session) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtractedClassCard(
    session: ClassSession,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleLead: () -> Unit,
    onToggleExact: () -> Unit
) {
    val accent = try {
        Color(android.graphics.Color.parseColor(session.colorHex))
    } catch (_: Exception) {
        RoyalIndigo
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accent)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = session.periodTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = session.subjectName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "تعديل",
                                modifier = Modifier.size(18.dp),
                                tint = RoyalIndigo
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "حذف",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${session.startTime} - ${session.endTime}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    if (session.sectionName.isNotBlank()) {
                        Text(
                            text = session.sectionName,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (session.classroom.isNotBlank()) {
                        Text(
                            text = session.classroom,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (session.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ملاحظات: ${session.notes}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = session.isLeadReminderEnabled,
                        onClick = onToggleLead,
                        label = {
                            Text(
                                text = "قبل ${session.customReminderOffsetMinutes ?: 5} د",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VibrantCoral.copy(alpha = 0.16f),
                            selectedLabelColor = VibrantCoral
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = session.isExactReminderEnabled,
                        onClick = onToggleExact,
                        label = {
                            Text(
                                text = "وقت البدء (${session.startTime})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldTeal.copy(alpha = 0.16f),
                            selectedLabelColor = EmeraldTeal
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun parseScheduleText(
    text: String,
    profiles: List<TimingProfile>,
    gradeNumber: Int
): List<ClassSession> {
    val result = mutableListOf<ClassSession>()
    var currentDay = 1

    text.lines().forEach { rawLine ->
        val line = rawLine.trim()
        if (line.isBlank()) return@forEach

        if (line.contains(":") && !line.first().isDigit()) {
            val potentialDay = line.substringBefore(":")
            currentDay = ScheduleUtils.parseDayName(potentialDay)
            return@forEach
        }

        val periodNum = line.takeWhile { it.isDigit() }.toIntOrNull()
        if (periodNum != null) {
            val content = line.substringAfter(":").trim()
            val tokens = content.split("-").map { it.trim() }

            val subject = tokens.getOrNull(0) ?: "مادة دراسية"
            val section = tokens.getOrNull(1)?.trim() ?: "شعبة 1"
            val room = tokens.getOrNull(2) ?: ""
            val notes = tokens.getOrNull(3) ?: ""

            val dayPeriods = ScheduleUtils.resolvePeriodsForDayAndGrade(
                profiles = profiles,
                dayOfWeek = currentDay,
                gradeNumber = gradeNumber
            )
            val timing = dayPeriods.firstOrNull { it.periodNumber == periodNum }
                ?: PeriodTiming(
                    periodNumber = periodNum,
                    periodName = "الحصة $periodNum",
                    startTime = "08:00",
                    endTime = "08:45"
                )

            result.add(
                ClassSession(
                    dayOfWeek = currentDay,
                    periodNumber = periodNum,
                    periodTitle = timing.periodName,
                    subjectName = subject,
                    sectionName = section,
                    startTime = timing.startTime,
                    endTime = timing.endTime,
                    classroom = room,
                    notes = notes,
                    customReminderOffsetMinutes = 5,
                    isReminderEnabled = true,
                    isLeadReminderEnabled = true,
                    isExactReminderEnabled = true,
                    colorHex = ScheduleUtils.SUBJECT_COLORS[(periodNum - 1) % ScheduleUtils.SUBJECT_COLORS.size]
                )
            )
        }
    }
    return result
}

private fun generateDefaultClassesFromProfiles(
    profiles: List<TimingProfile>,
    stage: SchoolStage,
    assignedClasses: List<AssignedClassGroup>
): List<ClassSession> {
    val classes = mutableListOf<ClassSession>()
    val subjects = listOf("الرياضيات", "العلوم", "اللغة العربية", "التربية الإسلامية", "اللغة الإنجليزية")
    val safeAssigned = assignedClasses.ifEmpty { listOf(AssignedClassGroup(1, 1)) }

    listOf(1, 2, 3, 4, 5).forEach { day ->
        val group = safeAssigned[(day - 1) % safeAssigned.size]
        val resolvedPeriods = ScheduleUtils.resolvePeriodsForDayAndGrade(
            profiles = profiles,
            dayOfWeek = day,
            gradeNumber = group.gradeNumber
        )
        val teachingSlots = resolvedPeriods
            .filter { it.isTeachingPeriod() }
            .take(5)

        teachingSlots.forEachIndexed { idx, timing ->
            val currentGroup = safeAssigned[(idx + day) % safeAssigned.size]
            classes.add(
                ClassSession(
                    dayOfWeek = day,
                    periodNumber = timing.periodNumber,
                    periodTitle = timing.periodName,
                    subjectName = if (timing.periodType == "ACTIVITY" || timing.periodType == "QURAN") {
                        timing.periodName
                    } else {
                        subjects[idx % subjects.size]
                    },
                    sectionName = currentGroup.displayLabel(stage),
                    startTime = timing.startTime,
                    endTime = timing.endTime,
                    classroom = "قاعة ${100 + timing.periodNumber}",
                    notes = if (idx == 0) "إحضار كراسات الواجب" else "",
                    customReminderOffsetMinutes = 5,
                    isReminderEnabled = true,
                    isLeadReminderEnabled = true,
                    isExactReminderEnabled = true,
                    colorHex = ScheduleUtils.SUBJECT_COLORS[idx % ScheduleUtils.SUBJECT_COLORS.size]
                )
            )
        }
    }
    return classes
}
