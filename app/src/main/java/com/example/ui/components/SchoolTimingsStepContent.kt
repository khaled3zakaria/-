package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.model.PeriodTiming
import com.example.model.SchoolStage
import com.example.model.TimingProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppGradients
import com.example.ui.theme.BrightMint
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.RoseMagenta
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VibrantCoral
import com.example.ui.viewmodel.TimingExtractionUiState
import com.example.util.ScheduleUtils

/**
 * Step 2 content supporting:
 * 1. Uploading any image format or PDF of school timings for automatic Gemini AI extraction
 * 2. Teacher review, editing, and explicit approval of extracted timings
 * 3. Multiple timing profiles per week (1, 2, 3+ timings) AND per-grade timing differences
 * 4. Variable period counts (6, 7, 8+), custom period names (نشاط، قرآن، فسحة، إضافية...), and varying durations.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SchoolTimingsStepContent(
    schoolStage: SchoolStage,
    teacherGrades: Set<Int> = emptySet(),
    profiles: List<TimingProfile>,
    extractionState: TimingExtractionUiState,
    needsApproval: Boolean,
    extractionSummaryNote: String,
    onUploadFileUris: (uris: List<Uri>, mergeWithExisting: Boolean) -> Unit,
    onApproveExtractedTimings: () -> Unit,
    onDismissExtractionError: () -> Unit,
    onReplaceAllProfiles: (List<TimingProfile>) -> Unit,
    onUpdateProfile: (index: Int, updated: TimingProfile) -> Unit,
    onAddProfile: () -> Unit,
    onDeleteProfile: (index: Int) -> Unit,
    onEditPeriodStartTime: (profileIndex: Int, periodIndex: Int) -> Unit,
    onEditPeriodEndTime: (profileIndex: Int, periodIndex: Int) -> Unit
) {
    var selectedProfileIndex by remember(profiles.size) {
        mutableIntStateOf(0.coerceAtMost((profiles.size - 1).coerceAtLeast(0)))
    }
    if (selectedProfileIndex >= profiles.size && profiles.isNotEmpty()) {
        selectedProfileIndex = profiles.size - 1
    }

    var mergeOnUpload by remember { mutableStateOf(false) }
    var filterMyGradesOnly by remember { mutableStateOf(false) }
    var editingPeriodTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // Zero-permission SAF Multi-Document Picker for PDF + ALL Image formats
    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onUploadFileUris(uris, mergeOnUpload)
        }
    }

    // Zero-permission Android Multi-Photo Picker for gallery images (e.g., Sun-Wed + Thu together)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onUploadFileUris(uris, mergeOnUpload)
        }
    }

    // Edit Custom Period Name & Type Dialog
    val periodEditPair = editingPeriodTarget
    if (periodEditPair != null) {
        val (pIdx, slotIdx) = periodEditPair
        val profile = profiles.getOrNull(pIdx)
        val period = profile?.periods?.getOrNull(slotIdx)
        if (profile != null && period != null) {
            EditPeriodNameDialog(
                initialName = period.periodName,
                initialType = period.periodType,
                onDismiss = { editingPeriodTarget = null },
                onSave = { newName, newType ->
                    val updatedPeriods = profile.periods.toMutableList()
                    updatedPeriods[slotIdx] = period.copy(
                        periodName = newName.ifBlank { period.periodName },
                        periodType = newType
                    )
                    onUpdateProfile(pIdx, profile.copy(periods = updatedPeriods))
                    editingPeriodTarget = null
                }
            )
        }
    }

    val activeProfile = profiles.getOrNull(selectedProfileIndex)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. AI FILE UPLOAD CARD (Images of all extensions + PDF)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppGradients.HeaderRoyal)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "رفع وتفريغ مواقيت المدرسة تلقائياً",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Text(
                                text = "ارفع صورة أو عدة صور (مثل الأحد-الأربعاء + الخميس) أو ملف PDF وسنفرّغ كل الجداول والصفوف تلقائياً",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                documentLauncher.launch(arrayOf("image/*", "application/pdf"))
                            },
                            enabled = extractionState !is TimingExtractionUiState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = Color(0xFF1E1B4B)
                            ),
                            modifier = Modifier
                                .weight(1.15f)
                                .height(48.dp)
                                .testTag("upload_timings_pdf_or_image_btn")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ملف PDF أو صور", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = extractionState !is TimingExtractionUiState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .weight(0.85f)
                                .height(48.dp)
                                .testTag("pick_timings_gallery_btn")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("المعرض", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Toggle: Replace vs Merge when uploading another school timing image (e.g. Thursday after Sun-Wed)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !mergeOnUpload,
                            onClick = { mergeOnUpload = false },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.White,
                                selectedLabelColor = RoyalIndigo,
                                containerColor = Color.White.copy(alpha = 0.16f),
                                labelColor = Color.White
                            ),
                            border = null,
                            label = { Text("استبدال المواقيت", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        FilterChip(
                            selected = mergeOnUpload,
                            onClick = { mergeOnUpload = true },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrightMint,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White.copy(alpha = 0.16f),
                                labelColor = Color.White
                            ),
                            border = null,
                            label = { Text("دمج مع المواقيت الحالية (+)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        }

        // 2. EXTRACTION LOADING / ERROR / REVIEW & APPROVAL BANNERS
        if (extractionState is TimingExtractionUiState.Loading) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalIndigo.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = RoyalIndigo,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "جاري تحليل وتفريغ ملف المواقيت...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = RoyalIndigo
                            )
                            Text(
                                text = "نقرأ الأيام المختلفة، اختلاف الصفوف، أسماء الحصص (النشاط/القرآن/الفسحة) وأوقاتها بدقة.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (extractionState is TimingExtractionUiState.Error) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تعذر تفريغ الملف",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = extractionState.message,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        TextButton(onClick = onDismissExtractionError) {
                            Text("حسناً", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (needsApproval) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrightMint.copy(alpha = 0.12f)),
                    border = BorderStroke(1.5.dp, BrightMint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timings_review_approval_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = EmeraldTeal,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تم تفريغ المواقيت! راجعها وعدّل ما يلزم ثم اعتمدها",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = EmeraldTeal
                            )
                        }
                        if (extractionSummaryNote.isNotBlank()) {
                            Text(
                                text = extractionSummaryNote,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = onApproveExtractedTimings,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrightMint,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("approve_extracted_timings_btn")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("موافق واعتماد المواقيت المستخرجة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. QUICK SCHOOL TIMING PATTERNS (1, 2, 3 timings, or Per-Grade)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "قوالب جاهزة لأنظمة مواقيت المدارس:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = RoyalIndigo
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PresetChip("نموذج مدرسة الأندلس (8 أنظمة)", RoseMagenta) {
                            onReplaceAllProfiles(ScheduleUtils.createAndalusSchoolPreset())
                            selectedProfileIndex = 0
                        }
                        PresetChip("توقيت موحد (1)", RoyalIndigo) {
                            onReplaceAllProfiles(ScheduleUtils.createSingleTimingPreset())
                            selectedProfileIndex = 0
                        }
                        PresetChip("توقيتان (أحد-أربعاء / خميس)", VibrantCoral) {
                            onReplaceAllProfiles(ScheduleUtils.createTwoTimingsPreset())
                            selectedProfileIndex = 0
                        }
                        PresetChip("3 مواقيت أسبوعية", ElectricViolet) {
                            onReplaceAllProfiles(ScheduleUtils.createThreeTimingsPreset())
                            selectedProfileIndex = 0
                        }
                        PresetChip("مختلف حسب الصفوف", EmeraldTeal) {
                            onReplaceAllProfiles(ScheduleUtils.createMultiGradePreset(schoolStage))
                            selectedProfileIndex = 0
                        }
                    }
                }
            }
        }

        // 4. PROFILE TABS STRIP + GRADE FILTER + ADD PROFILE BUTTON
        item {
            val indexedProfiles = profiles.mapIndexed { idx, prof -> idx to prof }
            val visibleProfiles = if (filterMyGradesOnly && teacherGrades.isNotEmpty()) {
                indexedProfiles.filter { (_, prof) ->
                    prof.applicableGrades.isEmpty() || prof.applicableGrades.any { it in teacherGrades }
                }.ifEmpty { indexedProfiles }
            } else {
                indexedProfiles
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "المواقيت المضافة (${profiles.size}):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    OutlinedButton(
                        onClick = {
                            onAddProfile()
                            selectedProfileIndex = profiles.size
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, SkyCyan),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("add_timing_profile_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = SkyCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إضافة توقيت آخر", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SkyCyan)
                    }
                }

                if (teacherGrades.isNotEmpty() && profiles.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !filterMyGradesOnly,
                            onClick = { filterMyGradesOnly = false },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalIndigo,
                                selectedLabelColor = Color.White
                            ),
                            label = { Text("جميع الصفوف (${profiles.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        val myCount = profiles.count { p ->
                            p.applicableGrades.isEmpty() || p.applicableGrades.any { it in teacherGrades }
                        }
                        FilterChip(
                            selected = filterMyGradesOnly,
                            onClick = {
                                filterMyGradesOnly = true
                                val firstMatch = profiles.indexOfFirst { p ->
                                    p.applicableGrades.isEmpty() || p.applicableGrades.any { it in teacherGrades }
                                }
                                if (firstMatch >= 0) selectedProfileIndex = firstMatch
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldTeal,
                                selectedLabelColor = Color.White
                            ),
                            label = { Text("مواقيت صفوفي فقط ($myCount)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(visibleProfiles) { _, (origIdx, prof) ->
                        val isSelected = origIdx == selectedProfileIndex
                        val matchesTeacher = teacherGrades.isNotEmpty() && (
                            prof.applicableGrades.isEmpty() || prof.applicableGrades.any { it in teacherGrades }
                        )
                        val color = AppGradients.PeriodBadgeColors[origIdx % AppGradients.PeriodBadgeColors.size]
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) color else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                if (matchesTeacher) 1.6.dp else 1.2.dp,
                                if (isSelected) color else if (matchesTeacher) EmeraldTeal else color.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedProfileIndex = origIdx }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = prof.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (matchesTeacher) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isSelected) Color.White.copy(alpha = 0.22f) else EmeraldTeal.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "صفوفك ✓",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else EmeraldTeal,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${prof.periods.size} فترات • ${ScheduleUtils.formatGradesSummary(prof.applicableGrades, schoolStage)}",
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. ACTIVE PROFILE EDITOR (Name, Days, Grades, Periods)
        if (activeProfile != null) {
            val profileIdx = selectedProfileIndex
            val profileAccent = AppGradients.PeriodBadgeColors[profileIdx % AppGradients.PeriodBadgeColors.size]

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, profileAccent.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تخصيص التوقيت المختار",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = profileAccent
                            )
                            if (profiles.size > 1) {
                                TextButton(
                                    onClick = {
                                        onDeleteProfile(profileIdx)
                                        selectedProfileIndex = (profileIdx - 1).coerceAtLeast(0)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "حذف هذا التوقيت",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("حذف التوقيت", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        // Editable Profile Name
                        OutlinedTextField(
                            value = activeProfile.name,
                            onValueChange = { incoming ->
                                val processed = ArabicKeyboardConverter.processInput(activeProfile.name, incoming, true)
                                onUpdateProfile(profileIdx, activeProfile.copy(name = processed))
                            },
                            label = { Text("اسم التوقيت (مثلاً: توقيت الخميس أو صفوف 1-2)") },
                            textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                            keyboardOptions = ArabicTextKeyboardOptions,
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Applicable Days multi-select
                        Text(
                            text = "الأيام التي ينطبق عليها هذا التوقيت:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ScheduleUtils.DAYS_OF_WEEK.forEach { (dayId, dayName) ->
                                val selected = dayId in activeProfile.daysOfWeek
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val nextDays = if (selected) {
                                            (activeProfile.daysOfWeek - dayId).ifEmpty { listOf(dayId) }
                                        } else {
                                            (activeProfile.daysOfWeek + dayId).distinct().sorted()
                                        }
                                        onUpdateProfile(profileIdx, activeProfile.copy(daysOfWeek = nextDays))
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = profileAccent,
                                        selectedLabelColor = Color.White
                                    ),
                                    label = { Text(dayName, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }

                        // Applicable Grades multi-select (All grades OR specific grades within Stage)
                        Text(
                            text = "الصفوف التي ينطبق عليها هذا التوقيت (${schoolStage.arabicName}):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val isAllGrades = activeProfile.applicableGrades.isEmpty()
                            FilterChip(
                                selected = isAllGrades,
                                onClick = {
                                    onUpdateProfile(profileIdx, activeProfile.copy(applicableGrades = emptyList()))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldTeal,
                                    selectedLabelColor = Color.White
                                ),
                                label = { Text("جميع الصفوف", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )

                            schoolStage.gradeNumbers().forEach { gradeNum ->
                                val gradeSelected = gradeNum in activeProfile.applicableGrades
                                FilterChip(
                                    selected = gradeSelected,
                                    onClick = {
                                        val nextGrades = if (gradeSelected) {
                                            activeProfile.applicableGrades - gradeNum
                                        } else {
                                            (activeProfile.applicableGrades + gradeNum).distinct().sorted()
                                        }
                                        onUpdateProfile(profileIdx, activeProfile.copy(applicableGrades = nextGrades))
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricViolet,
                                        selectedLabelColor = Color.White
                                    ),
                                    label = {
                                        Text(
                                            text = "صف ${schoolStage.shortGradeLabel(gradeNum)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Periods of the Active Profile
            itemsIndexed(activeProfile.periods) { periodIdx, timing ->
                val periodColor = when (timing.periodType) {
                    "ACTIVITY" -> VibrantCoral
                    "QURAN" -> EmeraldTeal
                    "BREAK", "PRAYER" -> AmberGold
                    "ASSEMBLY" -> SkyCyan
                    "DISMISSAL" -> RoseMagenta
                    "EXTRA" -> ElectricViolet
                    else -> AppGradients.PeriodBadgeColors[periodIdx % AppGradients.PeriodBadgeColors.size]
                }
                val duration = timing.durationMinutes()

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, periodColor.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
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
                                        .background(periodColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${timing.periodNumber}",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = timing.periodName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    if (duration > 0) {
                                        Text(
                                            text = "المدة: $duration دقيقة",
                                            fontSize = 11.sp,
                                            color = periodColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = { editingPeriodTarget = profileIdx to periodIdx }
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "تعديل اسم الحصة",
                                        tint = RoyalIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (activeProfile.periods.size > 1) {
                                    IconButton(
                                        onClick = {
                                            val updated = activeProfile.periods
                                                .toMutableList()
                                                .apply { removeAt(periodIdx) }
                                                .mapIndexed { i, p -> p.copy(periodNumber = i + 1) }
                                            onUpdateProfile(profileIdx, activeProfile.copy(periods = updated))
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "حذف الفترة",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = periodColor.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onEditPeriodStartTime(profileIdx, periodIdx) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = periodColor
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "تبدأ ${timing.startTime}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = periodColor
                                    )
                                }
                            }

                            Text("←", fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onEditPeriodEndTime(profileIdx, periodIdx) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "تنتهي ${timing.endTime}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Add Custom Period / Activity / Quran / Break button
            item {
                OutlinedButton(
                    onClick = {
                        val nextNum = activeProfile.periods.size + 1
                        val lastEnd = activeProfile.periods.lastOrNull()?.endTime ?: "13:35"
                        val newPeriod = PeriodTiming(
                            periodNumber = nextNum,
                            periodName = "حصة إضافية $nextNum",
                            startTime = lastEnd,
                            endTime = addMinutesToTime(lastEnd, 40),
                            periodType = "EXTRA"
                        )
                        onUpdateProfile(
                            profileIdx,
                            activeProfile.copy(periods = activeProfile.periods + newPeriod)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_period_to_profile_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, profileAccent.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = profileAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "إضافة حصة / نشاط / قرآن / فسحة لهذا التوقيت",
                        fontWeight = FontWeight.Bold,
                        color = profileAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditPeriodNameDialog(
    initialName: String,
    initialType: String,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var type by remember { mutableStateOf(initialType) }

    val typeOptions = listOf(
        "CLASS" to "حصة دراسية",
        "ACTIVITY" to "حصة نشاط",
        "QURAN" to "قرآن كريم",
        "BREAK" to "استراحة / فسحة",
        "PRAYER" to "صلاة",
        "ASSEMBLY" to "طابور صباحي",
        "DISMISSAL" to "انصراف الطلبة",
        "EXTRA" to "حصة إضافية"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("تعديل اسم ونوع الحصة", fontWeight = FontWeight.Bold, color = RoyalIndigo)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { incoming ->
                        name = ArabicKeyboardConverter.processInput(name, incoming, true)
                    },
                    label = { Text("اسم الحصة / الفترة") },
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                    keyboardOptions = ArabicTextKeyboardOptions,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("أسماء سريعة:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScheduleUtils.CUSTOM_PERIOD_NAME_SUGGESTIONS.forEach { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RoyalIndigo.copy(alpha = 0.1f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    name = suggestion
                                    type = when {
                                        suggestion.contains("نشاط") -> "ACTIVITY"
                                        suggestion.contains("قرآن") -> "QURAN"
                                        suggestion.contains("استراحة") || suggestion.contains("فسحة") -> "BREAK"
                                        suggestion.contains("صلاة") -> "PRAYER"
                                        suggestion.contains("طابور") -> "ASSEMBLY"
                                        suggestion.contains("انصراف") -> "DISMISSAL"
                                        suggestion.contains("إضافية") || suggestion.contains("تقوية") -> "EXTRA"
                                        else -> "CLASS"
                                    }
                                }
                        ) {
                            Text(
                                text = suggestion,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalIndigo,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Text("نوع الفترة:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    typeOptions.forEach { (code, label) ->
                        FilterChip(
                            selected = type == code,
                            onClick = { type = code },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), type) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo)
            ) {
                Text("حفظ", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

private fun addMinutesToTime(time: String, minutesToAdd: Int): String {
    val parts = time.split(":")
    if (parts.size != 2) return "14:15"
    val total = ((parts[0].toIntOrNull() ?: 13) * 60 + (parts[1].toIntOrNull() ?: 35) + minutesToAdd)
        .coerceAtMost(23 * 59)
    return String.format("%02d:%02d", total / 60, total % 60)
}
