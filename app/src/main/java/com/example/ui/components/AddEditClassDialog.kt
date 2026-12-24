package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ClassSession
import com.example.model.RecurrenceType
import com.example.model.SessionCategory
import com.example.model.TimingProfile
import com.example.ui.theme.AppGradients
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoseMagenta
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.VibrantCoral
import com.example.util.ScheduleUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditClassDialog(
    initialClass: ClassSession? = null,
    defaultDayOfWeek: Int = ScheduleUtils.getCurrentDayOfWeek(),
    globalDefaultOffsetMinutes: Int = 5,
    timingProfiles: List<TimingProfile> = emptyList(),
    defaultGradeNumber: Int = 1,
    defaultCategory: SessionCategory = SessionCategory.REGULAR,
    defaultRecurrence: RecurrenceType = RecurrenceType.WEEKLY,
    suggestedSections: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (ClassSession) -> Unit
) {
    var sessionCategory by remember {
        mutableStateOf(initialClass?.categoryEnum() ?: defaultCategory)
    }
    var recurrenceType by remember {
        mutableStateOf(initialClass?.recurrenceEnum() ?: defaultRecurrence)
    }
    var dayOfWeek by remember {
        mutableIntStateOf(
            if (recurrenceType == RecurrenceType.TODAY_ONLY && initialClass == null) {
                ScheduleUtils.getCurrentDayOfWeek()
            } else {
                initialClass?.dayOfWeek ?: defaultDayOfWeek
            }
        )
    }
    var periodNumber by remember {
        mutableIntStateOf(initialClass?.periodNumber ?: 1)
    }

    fun resolveTimingSlot(day: Int, pNum: Int, cat: SessionCategory) =
        if (timingProfiles.isNotEmpty()) {
            val slots = ScheduleUtils.resolvePeriodsForDayAndGrade(timingProfiles, day, defaultGradeNumber)
            when (cat) {
                SessionCategory.QURAN -> slots.firstOrNull { it.periodType == "QURAN" }
                SessionCategory.ACTIVITY -> slots.firstOrNull { it.periodType == "ACTIVITY" }
                else -> {
                    val regular = slots.filter { it.periodType == "CLASS" }
                    regular.getOrNull(pNum - 1) ?: slots.filter { it.isTeachingPeriod() }.getOrNull(pNum - 1)
                }
            }
        } else null

    val initialSlot = remember {
        if (initialClass == null) resolveTimingSlot(dayOfWeek, periodNumber, sessionCategory) else null
    }

    var periodTitle by remember {
        mutableStateOf(initialClass?.periodTitle ?: initialSlot?.periodName ?: "الحصة $periodNumber")
    }
    var subjectName by remember {
        mutableStateOf(
            initialClass?.subjectName ?: when (defaultCategory) {
                SessionCategory.ACTIVITY -> "حصة نشاط"
                SessionCategory.QURAN -> "القرآن الكريم"
                SessionCategory.SUBSTITUTE -> "حصة احتياطي"
                else -> ""
            }
        )
    }
    var sectionName by remember {
        mutableStateOf(initialClass?.sectionName ?: suggestedSections.firstOrNull().orEmpty())
    }
    var startTime by remember {
        mutableStateOf(initialClass?.startTime ?: initialSlot?.startTime ?: "07:20")
    }
    var endTime by remember {
        mutableStateOf(initialClass?.endTime ?: initialSlot?.endTime ?: "08:00")
    }
    var classroom by remember {
        mutableStateOf(initialClass?.classroom ?: "")
    }
    var notes by remember {
        mutableStateOf(initialClass?.notes ?: "")
    }
    var isReminderEnabled by remember {
        mutableStateOf(initialClass?.isReminderEnabled ?: true)
    }
    var isLeadReminderEnabled by remember {
        mutableStateOf(initialClass?.isLeadReminderEnabled ?: true)
    }
    var isExactReminderEnabled by remember {
        mutableStateOf(initialClass?.isExactReminderEnabled ?: true)
    }
    var selectedOffsetMinutes by remember {
        mutableStateOf(initialClass?.customReminderOffsetMinutes ?: globalDefaultOffsetMinutes)
    }
    var selectedColor by remember {
        mutableStateOf(initialClass?.colorHex ?: sessionCategory.defaultColorHex)
    }

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var subjectError by remember { mutableStateOf(false) }

    val quickSubjectSuggestions = listOf(
        "الرياضيات", "اللغة العربية", "العلوم", "اللغة الإنجليزية",
        "التربية الإسلامية", "القرآن الكريم", "حصة نشاط", "حصة احتياطي", "الحاسب الآلي"
    )

    val quickSectionSuggestions = suggestedSections.ifEmpty {
        listOf("الأول / شعبة 1", "الثاني / شعبة 1", "الثالث / شعبة 1", "الرابع / شعبة 1", "الخامس / شعبة 1", "السادس / شعبة 1")
    }

    val reminderOptions = listOf(3, 5, 10, 15, 20, 30)

    if (showStartTimePicker) {
        TimePickerDialog(
            initialTime = startTime,
            title = "تحديد وقت بدء الحصة",
            onTimeSelected = {
                startTime = it
                showStartTimePicker = false
            },
            onDismiss = { showStartTimePicker = false }
        )
    }

    if (showEndTimePicker) {
        TimePickerDialog(
            initialTime = endTime,
            title = "تحديد وقت نهاية الحصة",
            onTimeSelected = {
                endTime = it
                showEndTimePicker = false
            },
            onDismiss = { showEndTimePicker = false }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Vibrant Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppGradients.HeaderRoyal)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Column {
                        Text(
                            text = if (initialClass == null) "إضافة حصة / نشاط / احتياطي" else "تعديل بيانات الحصة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "أضف حصصاً إضافية خارج الجدول وحدّد هل هي دورية أم مؤقتة للتذكير بها",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                Column(modifier = Modifier.padding(18.dp)) {
                    // 1. Session Category Classification (Regular, Activity, Quran, Substitute, Extra)
                    Text(
                        text = "تصنيف الحصة:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = RoyalIndigo
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SessionCategory.entries.forEach { cat ->
                            val catColor = Color(android.graphics.Color.parseColor(cat.defaultColorHex))
                            val isSelected = sessionCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    sessionCategory = cat
                                    selectedColor = cat.defaultColorHex
                                    if (initialClass == null) {
                                        when (cat) {
                                            SessionCategory.ACTIVITY -> {
                                                if (subjectName.isBlank() || subjectName in listOf("القرآن الكريم", "حصة احتياطي")) {
                                                    subjectName = "حصة نشاط"
                                                }
                                            }
                                            SessionCategory.QURAN -> {
                                                if (subjectName.isBlank() || subjectName in listOf("حصة نشاط", "حصة احتياطي")) {
                                                    subjectName = "القرآن الكريم"
                                                }
                                            }
                                            SessionCategory.SUBSTITUTE -> {
                                                if (subjectName.isBlank() || subjectName in listOf("حصة نشاط", "القرآن الكريم")) {
                                                    subjectName = "حصة احتياطي"
                                                }
                                                recurrenceType = RecurrenceType.TODAY_ONLY
                                                dayOfWeek = ScheduleUtils.getCurrentDayOfWeek()
                                            }
                                            else -> Unit
                                        }
                                        resolveTimingSlot(dayOfWeek, periodNumber, cat)?.let { slot ->
                                            startTime = slot.startTime
                                            endTime = slot.endTime
                                            periodTitle = slot.periodName
                                        }
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = catColor,
                                    selectedLabelColor = Color.White
                                ),
                                label = { Text(cat.arabicLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("category_chip_${cat.code.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Recurrence Classification (Weekly, Monthly, This Week Only, Today Only)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ElectricViolet.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.EventRepeat,
                                    contentDescription = null,
                                    tint = ElectricViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "تكرار التذكير لهذه الحصة:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ElectricViolet
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                RecurrenceType.entries.forEach { rec ->
                                    val recColor = when (rec) {
                                        RecurrenceType.WEEKLY -> RoyalIndigo
                                        RecurrenceType.MONTHLY -> ElectricViolet
                                        RecurrenceType.THIS_WEEK_ONLY -> VibrantCoral
                                        RecurrenceType.TODAY_ONLY -> RoseMagenta
                                    }
                                    FilterChip(
                                        selected = recurrenceType == rec,
                                        onClick = {
                                            recurrenceType = rec
                                            if (rec == RecurrenceType.TODAY_ONLY) {
                                                dayOfWeek = ScheduleUtils.getCurrentDayOfWeek()
                                                resolveTimingSlot(dayOfWeek, periodNumber, sessionCategory)?.let { slot ->
                                                    startTime = slot.startTime
                                                    endTime = slot.endTime
                                                    periodTitle = slot.periodName
                                                }
                                            }
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = recColor,
                                            selectedLabelColor = Color.White
                                        ),
                                        label = { Text(rec.arabicLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.testTag("recurrence_chip_${rec.code.lowercase()}")
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = recurrenceType.helperText,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Day of Week Selector
                    Text(
                        text = if (recurrenceType == RecurrenceType.TODAY_ONLY) {
                            "اليوم الدراسي (اليوم الحالي: ${ScheduleUtils.getDayName(dayOfWeek)}):"
                        } else {
                            "اليوم الدراسي:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ScheduleUtils.DAYS_OF_WEEK.take(5).forEach { (dayId, name) ->
                            FilterChip(
                                selected = dayOfWeek == dayId,
                                onClick = {
                                    dayOfWeek = dayId
                                    resolveTimingSlot(dayId, periodNumber, sessionCategory)?.let { slot ->
                                        startTime = slot.startTime
                                        endTime = slot.endTime
                                        periodTitle = slot.periodName
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldTeal,
                                    selectedLabelColor = Color.White
                                ),
                                label = { Text(name, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 4. Period selection (auto-resolves exact school timing for that day!)
                    Text(
                        text = "الحصة (يُحدّد وقتها تلقائياً من مواقيت المدرسة):",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..7).forEach { num ->
                            FilterChip(
                                selected = periodNumber == num,
                                onClick = {
                                    periodNumber = num
                                    val resolved = resolveTimingSlot(dayOfWeek, num, SessionCategory.REGULAR)
                                    if (resolved != null) {
                                        startTime = resolved.startTime
                                        endTime = resolved.endTime
                                        periodTitle = resolved.periodName
                                    } else {
                                        periodTitle = "الحصة $num"
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalIndigo,
                                    selectedLabelColor = Color.White
                                ),
                                label = { Text("$num", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 5. Subject Name
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = {
                            subjectName = ArabicKeyboardConverter.processInput(subjectName, it, true)
                            if (subjectName.isNotBlank()) subjectError = false
                        },
                        label = { Text("اسم المادة / النشاط / الاحتياطي *") },
                        placeholder = { Text("مثال: الرياضيات، حصة نشاط، حصة احتياطي...") },
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        keyboardOptions = ArabicTextKeyboardOptions,
                        isError = subjectError,
                        supportingText = if (subjectError) {
                            { Text("يرجى إدخال اسم المادة أو النشاط") }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("class_subject_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickSubjectSuggestions.forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        subjectName = suggestion
                                        subjectError = false
                                    }
                            ) {
                                Text(
                                    text = suggestion,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 6. Section / Class Name
                    OutlinedTextField(
                        value = sectionName,
                        onValueChange = { sectionName = ArabicKeyboardConverter.processInput(sectionName, it, true) },
                        label = { Text("الصف والشعبة") },
                        placeholder = { Text("مثال: الخامس / شعبة 2") },
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        keyboardOptions = ArabicTextKeyboardOptions,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickSectionSuggestions.forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { sectionName = suggestion }
                            ) {
                                Text(
                                    text = suggestion,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 7. Start and End Timings
                    Text(
                        text = "توقيت الحصة ($periodTitle):",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showStartTimePicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("البداية", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                Text(startTime, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = { showEndTimePicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("النهاية", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                Text(endTime, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 8. Classroom Location
                    OutlinedTextField(
                        value = classroom,
                        onValueChange = { classroom = ArabicKeyboardConverter.processInput(classroom, it, true) },
                        label = { Text("القاعة / المعمل / الفصل") },
                        placeholder = { Text("مثال: قاعة 102، المصلى، ساحة النشاط") },
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        keyboardOptions = ArabicTextKeyboardOptions,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 9. Notes / Reminder details
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = ArabicKeyboardConverter.processInput(notes, it, true) },
                        label = { Text("ملاحظات التذكير مع الحصة") },
                        placeholder = { Text("مثال: حصة احتياطي بدلاً عن أ. أحمد، أوراق عمل، تسميع سورة...") },
                        textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        keyboardOptions = ArabicTextKeyboardOptions,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 10. Reminder Dual Settings
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "تفعيل إشعارات هذه الحصة",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Switch(
                                    checked = isReminderEnabled,
                                    onCheckedChange = { isReminderEnabled = it }
                                )
                            }

                            if (isReminderEnabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("تذكير مسبق قبل الحصة", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Switch(
                                        checked = isLeadReminderEnabled,
                                        onCheckedChange = { isLeadReminderEnabled = it }
                                    )
                                }
                                if (isLeadReminderEnabled) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        reminderOptions.forEach { mins ->
                                            FilterChip(
                                                selected = selectedOffsetMinutes == mins,
                                                onClick = { selectedOffsetMinutes = mins },
                                                label = { Text("قبل $mins د", fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("تذكير في وقت الحصة بالضبط ($startTime)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Switch(
                                        checked = isExactReminderEnabled,
                                        onCheckedChange = { isExactReminderEnabled = it }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 11. Subject Color Palette
                    Text(
                        text = "لون تمييز الحصة:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScheduleUtils.SUBJECT_COLORS.forEach { hex ->
                            val color = Color(android.graphics.Color.parseColor(hex))
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { selectedColor = hex }
                                    .then(
                                        if (selectedColor == hex) {
                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else Modifier
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Save & Cancel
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
                                if (subjectName.isBlank()) {
                                    subjectError = true
                                    return@Button
                                }
                                val dateTag = if (recurrenceType.isOneTime()) {
                                    ScheduleUtils.getTodayArabicFormatted()
                                } else {
                                    initialClass?.specificDateLabel ?: ""
                                }
                                val updated = ClassSession(
                                    id = initialClass?.id ?: 0,
                                    dayOfWeek = dayOfWeek,
                                    periodNumber = periodNumber,
                                    periodTitle = periodTitle,
                                    subjectName = subjectName.trim(),
                                    sectionName = sectionName.trim(),
                                    startTime = startTime,
                                    endTime = endTime,
                                    classroom = classroom.trim(),
                                    notes = notes.trim(),
                                    customReminderOffsetMinutes = selectedOffsetMinutes,
                                    isReminderEnabled = isReminderEnabled,
                                    isLeadReminderEnabled = isLeadReminderEnabled,
                                    isExactReminderEnabled = isExactReminderEnabled,
                                    colorHex = selectedColor,
                                    sessionCategory = sessionCategory.code,
                                    recurrenceType = recurrenceType.code,
                                    specificDateLabel = dateTag
                                )
                                onSave(updated)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("save_class_dialog_btn")
                        ) {
                            Text("حفظ الحصة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
