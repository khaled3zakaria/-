package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CircularProgressIndicator
import com.example.model.AssignedClassGroup
import com.example.model.ClassSession
import com.example.model.RecurrenceType
import com.example.model.SchoolStage
import com.example.model.SchoolTask
import com.example.model.SessionCategory
import com.example.ui.components.AddEditClassDialog
import com.example.ui.components.AddEditTaskDialog
import com.example.ui.components.ArabicSmartTextField
import com.example.ui.components.ArabicVirtualKeyboard
import com.example.ui.components.DailyTimingProfileCard
import androidx.compose.material.icons.filled.RestartAlt
import com.example.ui.components.QuickScheduleDialog
import com.example.ui.components.SchoolStageGradeSectionCard
import com.example.ui.components.StartNewScheduleDialog
import com.example.ui.components.TimePickerDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppGradients
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrightMint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoseMagenta
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VibrantCoral
import com.example.ui.viewmodel.ScheduleExtractionUiState
import com.example.ui.viewmodel.TeacherViewModel
import com.example.util.ScheduleUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherMainScreen(
    viewModel: TeacherViewModel,
    onOpenSetupWizard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableIntStateOf(0) } // 0: Schedule, 1: Tasks, 2: Settings

    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedDayClasses by viewModel.selectedDayClasses.collectAsStateWithLifecycle()
    val todayClasses by viewModel.todayClasses.collectAsStateWithLifecycle()
    val allClasses by viewModel.allClasses.collectAsStateWithLifecycle()
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val pendingTasks by viewModel.pendingTasks.collectAsStateWithLifecycle()
    val scheduleExtractionState by viewModel.scheduleExtractionState.collectAsStateWithLifecycle()

    var showAddClassDialog by remember { mutableStateOf(false) }
    var classToEdit by remember { mutableStateOf<ClassSession?>(null) }
    var quickAddCategory by remember { mutableStateOf(SessionCategory.REGULAR) }
    var quickAddRecurrence by remember { mutableStateOf(RecurrenceType.WEEKLY) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<SchoolTask?>(null) }
    var showQuickScheduleDialog by remember { mutableStateOf(false) }
    var showMorningTimePicker by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showStartNewScheduleDialog by remember { mutableStateOf(false) }
    var morningBriefingExpanded by remember { mutableStateOf(true) }

    val mainSchedulePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.extractTeacherScheduleFromFiles(uris = uris, mergeWithExisting = true)
        }
    }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("تم تفعيل إذن الإشعارات بنجاح!")
            }
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val nextUpcomingClass = remember(todayClasses) {
        ScheduleUtils.findNextUpcomingClass(todayClasses)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            val primaryGroupLabel = AssignedClassGroup(
                settings.primaryGradeNumber,
                settings.primarySectionNumber
            ).displayLabel(settings.schoolStage)
            VibrantMainTopHeader(
                teacherName = settings.teacherName,
                schoolName = settings.schoolName,
                stageAndClassLabel = "${settings.schoolStage.arabicName} • $primaryGroupLabel",
                todayDate = ScheduleUtils.getTodayArabicFormatted(),
                onOpenSetupWizard = onOpenSetupWizard,
                onOpenQuickSchedule = { showQuickScheduleDialog = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalIndigo,
                        selectedTextColor = RoyalIndigo,
                        indicatorColor = RoyalIndigo.copy(alpha = 0.14f)
                    ),
                    icon = {
                        BadgedBox(
                            badge = {
                                if (todayClasses.isNotEmpty()) {
                                    Badge(
                                        containerColor = VibrantCoral,
                                        contentColor = Color.White
                                    ) {
                                        Text("${todayClasses.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.School, contentDescription = "الحصص والجدول")
                        }
                    },
                    label = { Text("جدول الحصص", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )

                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ElectricViolet,
                        selectedTextColor = ElectricViolet,
                        indicatorColor = ElectricViolet.copy(alpha = 0.14f)
                    ),
                    icon = {
                        BadgedBox(
                            badge = {
                                if (pendingTasks.isNotEmpty()) {
                                    Badge(
                                        containerColor = RoseMagenta,
                                        contentColor = Color.White
                                    ) {
                                        Text("${pendingTasks.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Assignment, contentDescription = "التكليفات والمهام")
                        }
                    },
                    label = { Text("التكليفات", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )

                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldTeal,
                        selectedTextColor = EmeraldTeal,
                        indicatorColor = EmeraldTeal.copy(alpha = 0.14f)
                    ),
                    icon = { Icon(Icons.Default.Settings, contentDescription = "إعدادات التذكير") },
                    label = { Text("الإعدادات", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        },
        floatingActionButton = {
            when (currentTab) {
                0 -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            classToEdit = null
                            showAddClassDialog = true
                        },
                        containerColor = RoyalIndigo,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("إضافة حصة", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("add_class_fab")
                    )
                }
                1 -> {
                    FloatingActionButton(
                        onClick = {
                            taskToEdit = null
                            showAddTaskDialog = true
                        },
                        containerColor = ElectricViolet,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("add_task_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "إضافة تكليف")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "إذن التنبيهات غير مفعّل — فعّله لتصلك تذكيرات الحصص.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("تفعيل", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            when (currentTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. SUNRISE GRADIENT MORNING BRIEFING CARD
                        item {
                            MorningBriefingHeroCard(
                                morningBriefingEnabled = settings.morningBriefingEnabled,
                                morningBriefingTime = settings.morningBriefingTime,
                                todayClasses = todayClasses,
                                pendingTasksCount = pendingTasks.size,
                                expanded = morningBriefingExpanded,
                                onToggleExpand = { morningBriefingExpanded = !morningBriefingExpanded },
                                onTestMorningBriefing = {
                                    viewModel.testMorningBriefing()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("تم إرسال إشعار الموجز الصباحي بنجاح")
                                    }
                                }
                            )
                        }

                        // 2. SPOTLIGHT: NEXT UPCOMING CLASS TODAY
                        if (nextUpcomingClass != null) {
                            item {
                                UpcomingClassSpotlightCard(session = nextUpcomingClass)
                            }
                        }

                        // 3. COLORFUL DAY SELECTOR CHIPS
                        item {
                            Column {
                                Text(
                                    text = "أيام الأسبوع الدراسي",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ScheduleUtils.DAYS_OF_WEEK.forEach { (dayId, name) ->
                                        val count = allClasses.count { it.dayOfWeek == dayId }
                                        val isCurrentRealDay = dayId == ScheduleUtils.getCurrentDayOfWeek()
                                        val isSelected = selectedDay == dayId

                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.selectDay(dayId) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = RoyalIndigo,
                                                selectedLabelColor = Color.White,
                                                containerColor = MaterialTheme.colorScheme.surface
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = isSelected,
                                                borderColor = if (isCurrentRealDay) EmeraldTeal else MaterialTheme.colorScheme.outlineVariant,
                                                borderWidth = if (isCurrentRealDay) 1.5.dp else 1.dp
                                            ),
                                            label = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = name,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    if (count > 0) {
                                                        Spacer(modifier = Modifier.width(5.dp))
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = if (isSelected) Color.White.copy(alpha = 0.25f)
                                                            else RoyalIndigo.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                text = "$count",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isSelected) Color.White else RoyalIndigo,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                    if (isCurrentRealDay) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Box(
                                                            modifier = Modifier
                                                                .size(7.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) AmberGold else BrightMint)
                                                        )
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                val schoolTimingProfiles = remember(settings) {
                                    viewModel.getSchoolTimingProfiles()
                                }
                                DailyTimingProfileCard(
                                    selectedDay = selectedDay,
                                    schoolStage = settings.schoolStage,
                                    defaultGradeNumber = settings.primaryGradeNumber,
                                    allProfiles = schoolTimingProfiles,
                                    onEditTimings = onOpenSetupWizard
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Quick Actions: Upload Schedule Image OR Add Unlisted Extra Classes (Activity/Quran/Substitute)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            mainSchedulePhotoLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Image, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("رفع صورة الجدول", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricViolet) },
                                        modifier = Modifier.testTag("main_upload_schedule_photo_chip")
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            classToEdit = null
                                            quickAddCategory = SessionCategory.SUBSTITUTE
                                            quickAddRecurrence = RecurrenceType.TODAY_ONLY
                                            showAddClassDialog = true
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = RoseMagenta, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("احتياطي اليوم", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoseMagenta) },
                                        modifier = Modifier.testTag("main_add_substitute_chip")
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            classToEdit = null
                                            quickAddCategory = SessionCategory.ACTIVITY
                                            quickAddRecurrence = RecurrenceType.WEEKLY
                                            showAddClassDialog = true
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = VibrantCoral, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("حصة نشاط", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VibrantCoral) },
                                        modifier = Modifier.testTag("main_add_activity_chip")
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            classToEdit = null
                                            quickAddCategory = SessionCategory.QURAN
                                            quickAddRecurrence = RecurrenceType.WEEKLY
                                            showAddClassDialog = true
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = EmeraldTeal, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("حصة قرآن", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldTeal) },
                                        modifier = Modifier.testTag("main_add_quran_chip")
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = { showStartNewScheduleDialog = true },
                                        leadingIcon = {
                                            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("بدء جدول جديد", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AmberGold) },
                                        modifier = Modifier.testTag("main_start_new_schedule_chip")
                                    )
                                }

                                // Inline AI Schedule Extraction Status & Approval Banner on Main Screen
                                when (val st = scheduleExtractionState) {
                                    is ScheduleExtractionUiState.Loading -> {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = ElectricViolet.copy(alpha = 0.1f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                CircularProgressIndicator(
                                                    color = ElectricViolet,
                                                    strokeWidth = 2.5.dp,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = "جاري تفريغ صورة الجدول وربطها بمواقيت مدرستك...",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ElectricViolet
                                                )
                                            }
                                        }
                                    }
                                    is ScheduleExtractionUiState.Success -> {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = BrightMint.copy(alpha = 0.12f)),
                                            border = BorderStroke(1.2.dp, BrightMint),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EmeraldTeal, modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "تم تفريغ ${st.classes.size} حصة من الصورة!",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = EmeraldTeal
                                                    )
                                                }
                                                if (st.summaryNote.isNotBlank()) {
                                                    Text(text = st.summaryNote, fontSize = 11.sp)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = {
                                                            viewModel.addClassesBatch(st.classes)
                                                            viewModel.clearScheduleExtractionState()
                                                            coroutineScope.launch {
                                                                snackbarHostState.showSnackbar("تم اعتماد وإضافة ${st.classes.size} حصة لجدولك")
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = BrightMint),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text("اعتماد وإضافة للجدول", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    TextButton(onClick = { viewModel.clearScheduleExtractionState() }) {
                                                        Text("إلغاء", fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    is ScheduleExtractionUiState.Error -> {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = st.message,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TextButton(onClick = { viewModel.clearScheduleExtractionState() }) {
                                                    Text("إغلاق", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                    ScheduleExtractionUiState.Idle -> Unit
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "حصص يوم ${ScheduleUtils.getDayName(selectedDay)} (${selectedDayClasses.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalIndigo
                                    )

                                    TextButton(onClick = { showQuickScheduleDialog = true }) {
                                        Icon(
                                            Icons.Default.FlashOn,
                                            contentDescription = null,
                                            tint = VibrantCoral,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "تعبئة سريعة",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VibrantCoral
                                        )
                                    }
                                }
                            }
                        }

                        // 4. CLASSES LIST
                        if (selectedDayClasses.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.18f)),
                                    shape = RoundedCornerShape(22.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(RoyalIndigo.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.School,
                                                contentDescription = null,
                                                modifier = Modifier.size(34.dp),
                                                tint = RoyalIndigo
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "لا توجد حصص مجدولة ليوم ${ScheduleUtils.getDayName(selectedDay)}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "أضف حصة جديدة أو استخدم التعبئة السريعة لبناء يومك الدراسي فوراً.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Button(
                                                onClick = {
                                                    classToEdit = null
                                                    showAddClassDialog = true
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("إضافة حصة", fontWeight = FontWeight.Bold)
                                            }

                                            OutlinedButton(
                                                onClick = { showQuickScheduleDialog = true },
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.2.dp, VibrantCoral)
                                            ) {
                                                Text("توليد سريع", color = VibrantCoral, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(selectedDayClasses, key = { it.id }) { cls ->
                                ClassCard(
                                    classSession = cls,
                                    defaultOffset = settings.defaultReminderOffsetMinutes,
                                    onEdit = {
                                        classToEdit = cls
                                        showAddClassDialog = true
                                    },
                                    onDelete = {
                                        viewModel.deleteClass(cls)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("تم حذف الحصة")
                                        }
                                    },
                                    onToggleReminder = {
                                        viewModel.toggleClassReminder(cls)
                                    },
                                    onTestLeadNotification = {
                                        viewModel.testLeadReminder(cls)
                                        coroutineScope.launch {
                                            val off = cls.getEffectiveOffsetMinutes(settings.defaultReminderOffsetMinutes)
                                            snackbarHostState.showSnackbar("تم إرسال تنبيه مسبق قبل الحصة بـ $off دقيقة")
                                        }
                                    },
                                    onTestExactNotification = {
                                        viewModel.testExactReminder(cls)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("تم إرسال تنبيه في وقت الحصة (${cls.startTime})")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: SCHOOL TASKS & DUTIES
                    val completedCount = allTasks.count { it.isCompleted }
                    val progress = if (allTasks.isEmpty()) 0f else completedCount.toFloat() / allTasks.size.toFloat()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(AppGradients.TasksBanner)
                                    .drawBehind {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.14f),
                                            radius = size.height * 0.7f,
                                            center = Offset(size.width * 0.1f, size.height * 0.2f)
                                        )
                                    }
                                    .padding(18.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color.White.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Assignment,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "التكليفات والمهام المدرسية",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "تُدرج المهام المتبقية تلقائياً في الإشعار الصباحي قبل الدوام",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.9f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "الإنجاز: $completedCount من ${allTasks.size}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${pendingTasks.size} متبقية",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFDE047)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = Color(0xFFFDE047),
                                        trackColor = Color.White.copy(alpha = 0.25f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }

                        if (allTasks.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.22f)),
                                    shape = RoundedCornerShape(22.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(ElectricViolet.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Assignment,
                                                contentDescription = null,
                                                modifier = Modifier.size(34.dp),
                                                tint = ElectricViolet
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("لا توجد تكليفات مسجلة حالياً", fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "أضف مهام المناوبة، الإشراف، تصحيح الدفاتر، والاجتماعات.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(
                                            onClick = {
                                                taskToEdit = null
                                                showAddTaskDialog = true
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("إضافة تكليف", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(allTasks, key = { it.id }) { task ->
                                TaskItemCard(
                                    task = task,
                                    onToggleCompleted = { viewModel.toggleTaskCompleted(task) },
                                    onDelete = {
                                        viewModel.deleteTask(task)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("تم حذف التكليف")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: REMINDER & PROFILE SETTINGS
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(AppGradients.SettingsBanner)
                                    .padding(18.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Tune,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "إعدادات التذكير والملف الشخصي",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "تحكم كامل بالتنبيهات الذكية وبيانات المعلم والمدرسة",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }

                        // Teacher & School Profile Card (Editable in Arabic!)
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.22f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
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
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(RoyalIndigo.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = RoyalIndigo,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = settings.teacherName,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = RoyalIndigo
                                                )
                                                Text(
                                                    text = settings.schoolName,
                                                    fontSize = 13.sp,
                                                    color = EmeraldTeal,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = { showEditProfileDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.2.dp, RoyalIndigo),
                                            modifier = Modifier.testTag("edit_teacher_school_button")
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("تعديل", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    val assignedGroups = remember(settings) { viewModel.getAssignedClasses() }
                                    val timingProfilesCount = remember(settings) { viewModel.getSchoolTimingProfiles().size }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ElectricViolet.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = settings.schoolStage.arabicName,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ElectricViolet,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        assignedGroups.forEach { group ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = RoyalIndigo.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = group.displayLabel(settings.schoolStage),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = RoyalIndigo,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = EmeraldTeal.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = "أنظمة المواقيت: $timingProfilesCount",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldTeal,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = onOpenSetupWizard,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
                                    ) {
                                        Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("فتح معالج المواقيت الذكي والجدول", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // End Old Schedule & Start New Schedule Card (Ramadan / New Term / Changed Sections)
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.3.dp, VibrantCoral.copy(alpha = 0.45f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_new_schedule_settings_card")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(VibrantCoral.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.RestartAlt,
                                                contentDescription = null,
                                                tint = VibrantCoral,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "انتهاء الجدول السابق وبدء جدول جديد",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "عند تغيّر الجدول أو الشعب أو حلول شهر رمضان أو فصل جديد — يلغي التذكيرات القديمة ويبدأ إعداد جدول جديد من البداية",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = { showStartNewScheduleDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("start_new_schedule_settings_btn"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VibrantCoral,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("إنهاء الجدول السابق وبدء جدول جديد", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Class Lead Reminder Offset Card
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.22f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(ElectricViolet.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Alarm,
                                                contentDescription = null,
                                                tint = ElectricViolet,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "التذكير المسبق قبل موعد الحصص",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                            Text(
                                                text = "يمكن أيضاً تخصيص كل حصة على حدة",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    val leadTimes = listOf(0, 3, 5, 10, 15, 20, 30)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        leadTimes.forEach { mins ->
                                            val label = when (mins) {
                                                0 -> "في موعد الحصة بالضبط"
                                                5 -> "قبل 5 دقائق (افتراضي)"
                                                else -> "قبل $mins دقيقة"
                                            }
                                            FilterChip(
                                                selected = settings.defaultReminderOffsetMinutes == mins,
                                                onClick = {
                                                    viewModel.updateDefaultOffsetMinutes(mins)
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar("تم تعيين التذكير المسبق: $label")
                                                    }
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = ElectricViolet,
                                                    selectedLabelColor = Color.White
                                                ),
                                                label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Morning Consolidated Briefing Card
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, VibrantCoral.copy(alpha = 0.25f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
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
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(VibrantCoral.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.WbSunny,
                                                    contentDescription = null,
                                                    tint = VibrantCoral,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = "التذكير الصباحي المجمع",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "ملخص الحصص والشعب والمهام قبل الدوام",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Switch(
                                            checked = settings.morningBriefingEnabled,
                                            onCheckedChange = { enabled ->
                                                viewModel.updateMorningBriefing(enabled, settings.morningBriefingTime)
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = VibrantCoral
                                            )
                                        )
                                    }

                                    if (settings.morningBriefingEnabled) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "وقت الإرسال الصباحي:",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Button(
                                                onClick = { showMorningTimePicker = true },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = VibrantCoral)
                                            ) {
                                                Icon(
                                                    Icons.Default.AccessTime,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(settings.morningBriefingTime, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Instant Notification Testing Lab
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.25f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "تجربة واختبار الإشعارات فوراً",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = SkyCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "تأكد من ظهور التنبيهات بصوت واهتزاز الآن:",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            viewModel.testMorningBriefing()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("تم إرسال إشعار الموجز الصباحي بنجاح")
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Color(0xFF1E1B4B))
                                    ) {
                                        Icon(Icons.Default.WbSunny, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("تجربة الموجز الصباحي المجمع", fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val sampleClass = todayClasses.firstOrNull() ?: allClasses.firstOrNull()

                                        Button(
                                            onClick = {
                                                if (sampleClass != null) {
                                                    viewModel.testLeadReminder(sampleClass)
                                                    coroutineScope.launch {
                                                        val off = sampleClass.getEffectiveOffsetMinutes(settings.defaultReminderOffsetMinutes)
                                                        snackbarHostState.showSnackbar("تم إرسال تنبيه مسبق قبل الحصة بـ $off دقيقة")
                                                    }
                                                } else {
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar("يرجى إضافة حصة أولاً لتجربتها")
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo)
                                        ) {
                                            Text("التذكير المسبق", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                if (sampleClass != null) {
                                                    viewModel.testExactReminder(sampleClass)
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar("تم إرسال تنبيه وقت الحصة بالضبط")
                                                    }
                                                } else {
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar("يرجى إضافة حصة أولاً لتجربتها")
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
                                        ) {
                                            Text("وقت الحصة بالضبط", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddClassDialog) {
        val suggestedSections = remember(settings) {
            viewModel.getAssignedClasses().map { it.displayLabel(settings.schoolStage) }
        }
        val currentProfiles = remember(settings) {
            viewModel.getSchoolTimingProfiles()
        }
        AddEditClassDialog(
            initialClass = classToEdit,
            defaultDayOfWeek = selectedDay,
            globalDefaultOffsetMinutes = settings.defaultReminderOffsetMinutes,
            timingProfiles = currentProfiles,
            defaultGradeNumber = settings.primaryGradeNumber,
            defaultCategory = quickAddCategory,
            defaultRecurrence = quickAddRecurrence,
            suggestedSections = suggestedSections,
            onDismiss = {
                showAddClassDialog = false
                classToEdit = null
                quickAddCategory = SessionCategory.REGULAR
                quickAddRecurrence = RecurrenceType.WEEKLY
            },
            onSave = { updatedSession ->
                if (classToEdit == null) {
                    viewModel.addClass(updatedSession)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("تمت إضافة الحصة (${updatedSession.recurrenceEnum().shortBadge}) بنجاح")
                    }
                } else {
                    viewModel.updateClass(updatedSession)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("تم تحديث بيانات الحصة")
                    }
                }
                showAddClassDialog = false
                classToEdit = null
                quickAddCategory = SessionCategory.REGULAR
                quickAddRecurrence = RecurrenceType.WEEKLY
            }
        )
    }

    if (showAddTaskDialog) {
        AddEditTaskDialog(
            initialTask = taskToEdit,
            onDismiss = {
                showAddTaskDialog = false
                taskToEdit = null
            },
            onSave = { task ->
                if (taskToEdit == null) {
                    viewModel.addTask(task)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("تمت إضافة التكليف المدرسي بنجاح")
                    }
                }
                showAddTaskDialog = false
                taskToEdit = null
            }
        )
    }

    if (showQuickScheduleDialog) {
        QuickScheduleDialog(
            selectedDayOfWeek = selectedDay,
            onDismiss = { showQuickScheduleDialog = false },
            onApplyTemplate = { day, subject, section ->
                viewModel.applyDefaultSlotsToDay(day, subject, section)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("تم توليد جدول الحصص اليومي بنجاح")
                }
            },
            onImportClasses = { importedList ->
                importedList.forEach { cls ->
                    viewModel.addClass(cls)
                }
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("تم استيراد ${importedList.size} حصة بنجاح")
                }
            }
        )
    }

    if (showMorningTimePicker) {
        TimePickerDialog(
            initialTime = settings.morningBriefingTime,
            title = "تحديد وقت التذكير الصباحي المجمع",
            onTimeSelected = { newTime ->
                viewModel.updateMorningBriefing(settings.morningBriefingEnabled, newTime)
                showMorningTimePicker = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("تم تعيين وقت التذكير الصباحي: $newTime")
                }
            },
            onDismiss = { showMorningTimePicker = false }
        )
    }

    if (showEditProfileDialog) {
        EditTeacherSchoolArabicDialog(
            initialTeacherName = settings.teacherName,
            initialSchoolName = settings.schoolName,
            initialStage = settings.schoolStage,
            initialGrade = settings.primaryGradeNumber,
            initialSection = settings.primarySectionNumber,
            initialAssignedClasses = viewModel.getAssignedClasses(),
            onDismiss = { showEditProfileDialog = false },
            onSave = { newTeacher, newSchool, newStage, newGrade, newSection, newAssigned ->
                viewModel.updateTeacherAndSchool(
                    teacherName = newTeacher.trim(),
                    schoolName = newSchool.trim(),
                    schoolStage = newStage,
                    primaryGradeNumber = newGrade,
                    primarySectionNumber = newSection,
                    assignedClasses = newAssigned
                )
                showEditProfileDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("تم حفظ بيانات المعلم والمرحلة والصفوف بنجاح")
                }
            }
        )
    }

    if (showStartNewScheduleDialog) {
        StartNewScheduleDialog(
            currentClassesCount = allClasses.size,
            onDismiss = { showStartNewScheduleDialog = false },
            onConfirmStartNew = { keepProfile, resetSections, resetTimings, clearTasks ->
                showStartNewScheduleDialog = false
                viewModel.startNewSchedule(
                    keepTeacherAndSchool = keepProfile,
                    resetAssignedSections = resetSections,
                    resetTimingProfiles = resetTimings,
                    clearSchoolTasks = clearTasks
                )
            }
        )
    }
}

@Composable
private fun VibrantMainTopHeader(
    teacherName: String,
    schoolName: String,
    stageAndClassLabel: String,
    todayDate: String,
    onOpenSetupWizard: () -> Unit,
    onOpenQuickSchedule: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(AppGradients.HeaderRoyal)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.11f),
                    radius = size.height * 0.72f,
                    center = Offset(size.width * 0.08f, size.height * 0.25f)
                )
                drawCircle(
                    color = RoseMagenta.copy(alpha = 0.22f),
                    radius = size.height * 0.5f,
                    center = Offset(size.width * 0.92f, size.height * 0.85f)
                )
            }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "جدول وتذكير المعلم",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "$teacherName • $schoolName",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$stageAndClassLabel • $todayDate",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = onOpenSetupWizard,
                    modifier = Modifier.testTag("open_setup_wizard_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = "معالج تفريغ الجدول والمواقيت",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenQuickSchedule,
                    modifier = Modifier.testTag("quick_schedule_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FlashOn,
                            contentDescription = "الجدول والتوقيت السريع",
                            tint = Color(0xFF1E1B4B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MorningBriefingHeroCard(
    morningBriefingEnabled: Boolean,
    morningBriefingTime: String,
    todayClasses: List<ClassSession>,
    pendingTasksCount: Int,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onTestMorningBriefing: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AppGradients.MorningSunrise)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.18f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.08f, size.height * 0.15f)
                )
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = 0.2f),
                    radius = size.height * 0.45f,
                    center = Offset(size.width * 0.92f, size.height * 0.9f)
                )
            }
            .testTag("morning_briefing_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "الموجز الصباحي لدوام اليوم",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = if (morningBriefingEnabled) "مجدول يومياً الساعة $morningBriefingTime"
                            else "التذكير الصباحي غير مفعّل",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                IconButton(onClick = onToggleExpand) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "تبديل التفاصيل",
                        tint = Color.White
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FrostedStatTile(
                            label = "حصص اليوم",
                            value = "${todayClasses.size} حصة",
                            modifier = Modifier.weight(1f)
                        )

                        val distinctSections = todayClasses
                            .map { it.sectionName }
                            .filter { it.isNotBlank() }
                            .distinct()
                        val sectionsText = if (distinctSections.isNotEmpty()) {
                            distinctSections.joinToString("، ")
                        } else "لا توجد شعب"

                        FrostedStatTile(
                            label = "الشعب اليوم",
                            value = sectionsText,
                            modifier = Modifier.weight(1.35f)
                        )

                        FrostedStatTile(
                            label = "التكليفات",
                            value = "$pendingTasksCount مهمة",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onTestMorningBriefing,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFFC2410C)
                            )
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اختبار الإشعار الصباحي الآن", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostedStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UpcomingClassSpotlightCard(session: ClassSession) {
    val minutesLeft = ScheduleUtils.getMinutesUntilClass(session)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppGradients.UpcomingSpotlight)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Alarm,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "الحصة القادمة: ${session.subjectName} (${session.sectionName})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                val timeDesc = if (minutesLeft > 0) {
                    "تبدأ في ${session.startTime} • متبقي $minutesLeft دقيقة"
                } else {
                    "جاري موعد الحصة الآن (${session.startTime} - ${session.endTime})"
                }
                Text(
                    text = timeDesc,
                    fontSize = 12.sp,
                    color = Color(0xFFCCFBF1),
                    fontWeight = FontWeight.SemiBold
                )
                if (session.classroom.isNotBlank()) {
                    Text(
                        text = "القاعة: ${session.classroom}",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
fun ClassCard(
    classSession: ClassSession,
    defaultOffset: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleReminder: () -> Unit,
    onTestLeadNotification: () -> Unit,
    onTestExactNotification: () -> Unit
) {
    val stripColor = try {
        Color(android.graphics.Color.parseColor(classSession.colorHex))
    } catch (_: Exception) {
        RoyalIndigo
    }

    val offsetMinutes = classSession.getEffectiveOffsetMinutes(defaultOffset)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, stripColor.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .fillMaxHeight()
                    .background(stripColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp)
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
                            color = stripColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = classSession.periodTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = stripColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = classSession.subjectName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Switch(
                        checked = classSession.isReminderEnabled,
                        onCheckedChange = { onToggleReminder() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = stripColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Category & Recurrence pills (shows Activity / Quran / Substitute / Extra + Weekly / Monthly / This Week / Today Only)
                val catEnum = classSession.categoryEnum()
                val recEnum = classSession.recurrenceEnum()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (catEnum != SessionCategory.REGULAR) {
                        val catColor = Color(android.graphics.Color.parseColor(catEnum.defaultColorHex))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = catColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, catColor.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = catEnum.arabicLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = catColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val recColor = when (recEnum) {
                        RecurrenceType.WEEKLY -> RoyalIndigo
                        RecurrenceType.MONTHLY -> ElectricViolet
                        RecurrenceType.THIS_WEEK_ONLY -> VibrantCoral
                        RecurrenceType.TODAY_ONLY -> RoseMagenta
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = recColor.copy(alpha = 0.12f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                Icons.Default.EventRepeat,
                                contentDescription = null,
                                tint = recColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = recEnum.shortBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = recColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (classSession.sectionName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RoyalIndigo.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = classSession.sectionName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalIndigo,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldTeal.copy(alpha = 0.1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = EmeraldTeal
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${classSession.startTime} - ${classSession.endTime}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldTeal
                            )
                        }
                    }

                    if (classSession.classroom.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = ElectricViolet
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = classSession.classroom,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (classSession.isReminderEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (classSession.isLeadReminderEnabled) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = VibrantCoral.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "تذكير مسبق (قبل $offsetMinutes د)",
                                    fontSize = 10.sp,
                                    color = VibrantCoral,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (classSession.isExactReminderEnabled) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrightMint.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "في الموعد (${classSession.startTime})",
                                    fontSize = 10.sp,
                                    color = EmeraldTeal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (classSession.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AmberGold.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ملاحظات: ${classSession.notes}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onTestLeadNotification,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, VibrantCoral.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) {
                            Text("جرّب المسبق", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VibrantCoral)
                        }

                        OutlinedButton(
                            onClick = onTestExactNotification,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldTeal.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) {
                            Text("جرّب الموعد", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldTeal)
                        }
                    }

                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "تعديل الحصة",
                                tint = RoyalIndigo,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "حذف الحصة",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItemCard(
    task: SchoolTask,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (task.priority) {
        "HIGH" -> BerryRose
        "LOW" -> BrightMint
        else -> AmberGold
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, priorityColor.copy(alpha = if (task.isCompleted) 0.15f else 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(if (task.isCompleted) MaterialTheme.colorScheme.outline else priorityColor)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleCompleted) {
                    Icon(
                        if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "تبديل الإنجاز",
                        tint = if (task.isCompleted) BrightMint else priorityColor
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = priorityColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = task.category,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = priorityColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = task.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (task.isCompleted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "حذف",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

private enum class ProfileDialogField {
    NONE, TEACHER, SCHOOL
}

@Composable
private fun EditTeacherSchoolArabicDialog(
    initialTeacherName: String,
    initialSchoolName: String,
    initialStage: SchoolStage,
    initialGrade: Int,
    initialSection: Int,
    initialAssignedClasses: List<AssignedClassGroup>,
    onDismiss: () -> Unit,
    onSave: (String, String, SchoolStage, Int, Int, List<AssignedClassGroup>) -> Unit
) {
    var teacherName by remember { mutableStateOf(initialTeacherName) }
    var schoolName by remember { mutableStateOf(initialSchoolName) }
    var selectedStage by remember { mutableStateOf(initialStage) }
    var selectedGrade by remember { mutableIntStateOf(initialGrade.coerceIn(1, initialStage.gradeCount)) }
    var selectedSection by remember { mutableIntStateOf(initialSection.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)) }
    var assignedClasses by remember {
        mutableStateOf(
            initialAssignedClasses.ifEmpty { listOf(AssignedClassGroup(selectedGrade, selectedSection)) }
        )
    }
    var autoArabicMapping by remember { mutableStateOf(true) }
    var activeKeyboardField by remember { mutableStateOf(ProfileDialogField.NONE) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppGradients.HeaderRoyal)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "تعديل بيانات المعلم والمرحلة والصفوف",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Translate,
                                contentDescription = null,
                                tint = ElectricViolet,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "كتابة عربية تلقائية",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = autoArabicMapping,
                            onCheckedChange = { autoArabicMapping = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ElectricViolet
                            )
                        )
                    }

                    ArabicSmartTextField(
                        value = teacherName,
                        onValueChange = { teacherName = it },
                        label = "اسم المعلم الكريم",
                        placeholder = "مثال: أ. خالد زكريا",
                        leadingIcon = Icons.Default.Person,
                        accentColor = RoyalIndigo,
                        isVirtualKeyboardActive = activeKeyboardField == ProfileDialogField.TEACHER,
                        onToggleVirtualKeyboard = {
                            activeKeyboardField = if (activeKeyboardField == ProfileDialogField.TEACHER) {
                                ProfileDialogField.NONE
                            } else ProfileDialogField.TEACHER
                        },
                        autoArabicMapping = autoArabicMapping,
                        testTagName = "dialog_teacher_name"
                    )

                    ArabicSmartTextField(
                        value = schoolName,
                        onValueChange = { schoolName = it },
                        label = "اسم المدرسة",
                        placeholder = "مثال: مدرسة النور النموذجية",
                        leadingIcon = Icons.Default.AccountBalance,
                        accentColor = EmeraldTeal,
                        isVirtualKeyboardActive = activeKeyboardField == ProfileDialogField.SCHOOL,
                        onToggleVirtualKeyboard = {
                            activeKeyboardField = if (activeKeyboardField == ProfileDialogField.SCHOOL) {
                                ProfileDialogField.NONE
                            } else ProfileDialogField.SCHOOL
                        },
                        autoArabicMapping = autoArabicMapping,
                        testTagName = "dialog_school_name"
                    )

                    if (activeKeyboardField != ProfileDialogField.NONE) {
                        val isTeacher = activeKeyboardField == ProfileDialogField.TEACHER
                        ArabicVirtualKeyboard(
                            visible = true,
                            activeFieldLabel = if (isTeacher) "اسم المعلم" else "اسم المدرسة",
                            accentColor = if (isTeacher) RoyalIndigo else EmeraldTeal,
                            onCharClick = { ch ->
                                if (isTeacher) teacherName += ch else schoolName += ch
                            },
                            onBackspace = {
                                if (isTeacher && teacherName.isNotEmpty()) {
                                    teacherName = teacherName.dropLast(1)
                                } else if (!isTeacher && schoolName.isNotEmpty()) {
                                    schoolName = schoolName.dropLast(1)
                                }
                            },
                            onClear = {
                                if (isTeacher) teacherName = "" else schoolName = ""
                            },
                            onDone = { activeKeyboardField = ProfileDialogField.NONE }
                        )
                    }

                    SchoolStageGradeSectionCard(
                        selectedStage = selectedStage,
                        onStageSelected = { newStage ->
                            selectedStage = newStage
                            selectedGrade = selectedGrade.coerceIn(1, newStage.gradeCount)
                            val updated = assignedClasses
                                .map {
                                    AssignedClassGroup(
                                        gradeNumber = it.gradeNumber.coerceIn(1, newStage.gradeCount),
                                        sectionNumber = it.sectionNumber.coerceIn(1, SchoolStage.MAX_SECTIONS_PER_GRADE)
                                    )
                                }
                                .distinct()
                            assignedClasses = updated.ifEmpty {
                                listOf(AssignedClassGroup(selectedGrade, selectedSection))
                            }
                        },
                        selectedGrade = selectedGrade,
                        onGradeSelected = { newGrade ->
                            selectedGrade = newGrade
                        },
                        selectedSection = selectedSection,
                        onSectionSelected = { newSection ->
                            selectedSection = newSection
                        },
                        assignedClasses = assignedClasses,
                        onAddAssignedClass = { group ->
                            if (!assignedClasses.contains(group)) {
                                assignedClasses = assignedClasses + group
                            }
                        },
                        onRemoveAssignedClass = { group ->
                            assignedClasses = assignedClasses.filterNot { it == group }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("إلغاء", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onSave(
                                    teacherName,
                                    schoolName,
                                    selectedStage,
                                    selectedGrade,
                                    selectedSection,
                                    assignedClasses.ifEmpty {
                                        listOf(AssignedClassGroup(selectedGrade, selectedSection))
                                    }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo)
                        ) {
                            Text("حفظ التعديلات", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
